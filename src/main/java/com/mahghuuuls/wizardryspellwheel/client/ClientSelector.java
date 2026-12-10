package com.mahghuuuls.wizardryspellwheel.client;

import com.mahghuuuls.radiality.api.Radiality;
import com.mahghuuuls.radiality.api.WheelPress;
import com.mahghuuuls.wizardryspellwheel.SelectorProxy;
import com.mahghuuuls.wizardryspellwheel.SlotCooldowns;
import com.mahghuuuls.wizardryspellwheel.WandView;
import com.mahghuuuls.wizardryspellwheel.network.SelectorChannel;
import com.mahghuuuls.wizardryspellwheel.network.SelectorChannel.Refresh;
import electroblob.wizardry.spell.Spell;
import com.mahghuuuls.wizardryspellwheel.WizardrySupport;
import java.util.Arrays;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.item.ItemStack;
import net.minecraft.network.INetHandler;
import net.minecraft.network.play.server.SPacketSetSlot;
import net.minecraft.world.World;
import net.minecraftforge.client.settings.KeyConflictContext;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.input.Keyboard;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class ClientSelector extends SelectorProxy {
    private static final Logger LOG = LogManager.getLogger("WizardrySpellWheel");
    private final Minecraft game = Minecraft.getMinecraft();
    private NetHandlerPlayClient peer, notified;
    private long request, sequence;
    private View pending, granted;
    private int retry;

    private static final class View {
        final EntityPlayerSP player;
        final World world;
        final int position;
        ItemStack original;
        ItemStack expectedUpdate;
        private boolean retired;
        final Spell[] spells;
        final long generation;
        final SlotCooldowns cooldowns = new SlotCooldowns();
        int selected;

        View(EntityPlayerSP player, int position, long generation) {
            this.player=player; this.world=player.world; this.position=position; this.generation=generation;
            original=player.inventory.getStackInSlot(position);
            Spell[] bound=WandView.bindings(original);
            spells=bound==null ? new Spell[0] : bound.clone();
        }
        boolean matches(Minecraft mc) {
            if (retired) return false;
            if (mc.player == player && mc.world == world && player.isEntityAlive() && WandView.position(player) == position) {
                ItemStack current = player.inventory.getStackInSlot(position);
                if (current == expectedUpdate && compatible(current)) {
                    original = current;
                    expectedUpdate = null;
                }
                if (current == original && compatible(current)) return true;
            }
            // Once an observation sees a different hand context, returning to it needs a fresh grant.
            retired = true;
            return false;
        }
        boolean compatible(ItemStack current) {
            return current != null && current.getItem() == original.getItem()
                    && Arrays.equals(spells, WandView.bindings(current));
        }
    }

    private boolean enabled;
    private KeyBinding wheelKey;

    @Override public void initialize() {
        enabled = RadialitySupport.initialize() && WizardrySupport.selection;
        if (!enabled) return;
        MinecraftForge.EVENT_BUS.register(this);
        wheelKey=new KeyBinding("key.wizardryspellwheel.open", KeyConflictContext.IN_GAME, Keyboard.KEY_C,"key.categories.wizardryspellwheel");
        ClientRegistry.registerKeyBinding(wheelKey);
        Radiality.bind(wheelKey,this::open);
    }

    @Override public void finishLoading() {
        if (enabled) AncientWheelPreference.configure(wheelKey, game.gameSettings.keyBindings,
                () -> peer != null && peer == game.getConnection());
    }

    @Override public void receive(Refresh msg, INetHandler handler) {
        if (!enabled) return;
        game.addScheduledTask(() -> {
            if(game.getConnection()!=handler) return;
            if(msg.revision!=SelectorChannel.REVISION) {
                LOG.debug("Ignoring unsupported selector protocol {}", msg.revision);
                return;
            }
            if(msg.kind==Refresh.HELLO) {
                if (peer == handler) return;
                peer=game.getConnection(); request=0; sequence=0; granted=null; pending=null; retry=0;
                peer.getNetworkManager().channel().pipeline().addBefore("packet_handler", "wizardryspellwheel_equipment",
                        new EquipmentUpdates(this, peer));
            } else if(peer==handler) {
                if (msg.request != request) {
                    if (msg.kind == Refresh.GRANT) LOG.debug("Discarded unmatched equipment refresh {}", msg.request);
                    return;
                }
                if(msg.kind==Refresh.RETIRE) {
                    granted=null; pending=null; retry=4;
                } else if(msg.kind==Refresh.GRANT && pending!=null && pending.matches(game)
                        && pending.position==msg.position && pending.compatible(msg.stack)) {
                    // Apply the authoritative snapshot and attach its generation in the same client task.
                    peer.handleSetSlot(new SPacketSetSlot(-2,msg.position,msg.stack));
                    granted=new View(game.player,msg.position,msg.generation);
                    granted.cooldowns.reset(WizardrySupport.cooldowns(msg.stack));
                    granted.selected = WandView.selectedIndex(msg.stack);
                    pending=null;
                } else if (msg.kind == Refresh.PRESENTATION && granted != null && granted.generation == msg.generation
                        && granted.matches(game)) {
                    granted.cooldowns.reset(msg.cooldowns);
                    granted.selected = msg.selected;
                } else if(msg.kind==Refresh.GRANT) {
                    LOG.debug("Discarded unmatched equipment refresh {}", msg.request);
                    pending=null;
                }
            }
        });
        if(msg.kind==Refresh.GRANT) LOG.debug("Queued equipment refresh {}", msg.request);
    }

    void expectUpdate(NetHandlerPlayClient connection, Object packet) {
        if (peer != connection || game.getConnection() != connection) return;
        View view = granted != null ? granted : pending;
        if (view == null || !view.matches(game)) return;
        ItemStack next = EquipmentUpdates.replacement(game, view.position, packet);
        if (next != null) view.expectedUpdate = next;
    }

    @SubscribeEvent public void tick(TickEvent.ClientTickEvent event) {
        if(event.phase!=TickEvent.Phase.END) return;
        if(peer==null || game.getConnection()!=peer) {
            peer=null; granted=null; pending=null;
            if(game.getConnection()==null) notified=null;
            return;
        }
        if(granted!=null && granted.matches(game)) return;
        granted=null;
        if(game.player==null || game.world==null || !game.player.isEntityAlive()) {pending=null; return;}
        int pos=WandView.position(game.player);
        if(pos<0) {pending=null; return;}
        // The reliable play connection answers each current observation. A slow round-trip must
        // not invalidate its own request while the exact local view remains eligible.
        if(pending!=null && pending.matches(game)) return;
        if(retry>0) { retry--; return; }
        pending=new View(game.player,pos,0);
        SelectorChannel.WIRE.sendToServer(new SelectorChannel.Observe(++request,pos));
    }

    private void open(WheelPress press) {
        if(peer==null && game.player!=null && WandView.position(game.player)>=0
                && game.getConnection()!=null && notified!=game.getConnection()) {
            notified=game.getConnection();
            game.player.sendStatusMessage(new net.minecraft.util.text.TextComponentTranslation("wizardryspellwheel.noSelector"),true);
        }
        View view=granted;
        if(view==null || !valid(view)) return;
        int prepared = view.selected;
        SpellEntries choices = new SpellEntries(view.player, prepared, view.spells, view.cooldowns);
        if(choices.entries.isEmpty()) return;
        press.open(choices.entries,() -> valid(view) && view.selected == prepared && choices.disclosureMatches(),choice -> choice.ifPresent(slot -> {
            if(valid(view) && view.selected == prepared && WandView.bound(view.spells[slot]))
                SelectorChannel.WIRE.sendToServer(new SelectorChannel.Select(view.generation,++sequence,slot));
        }));
    }
    private boolean valid(View view) {
        return peer!=null && peer==game.getConnection() && granted==view && view.matches(game);
    }
}
