package com.mahghuuuls.wizardryspellwheel.server;

import com.mahghuuuls.wizardryspellwheel.Tags;
import com.mahghuuuls.wizardryspellwheel.SlotCooldowns;
import com.mahghuuuls.wizardryspellwheel.WandView;
import com.mahghuuuls.wizardryspellwheel.network.SelectorChannel;
import com.mahghuuuls.wizardryspellwheel.network.SelectorChannel.Refresh;
import electroblob.wizardry.item.ItemWand;
import electroblob.wizardry.spell.Spell;
import com.mahghuuuls.wizardryspellwheel.WizardrySupport;
import java.util.Arrays;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.network.NetHandlerPlayServer;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.common.network.handshake.NetworkDispatcher;

public final class WandAuthority {
    private static final AtomicLong NEXT_GENERATION = new AtomicLong();
    private static final Map<NetHandlerPlayServer,Session> SESSIONS = new IdentityHashMap<>();

    static final class Session {
        long lastRequest, lastSequence, generation;
        EntityPlayerMP owner;
        World world;
        int position;
        ItemStack original;
        Spell[] spells;
        final SlotCooldowns cooldowns = new SlotCooldowns();
        int selected;
        boolean acceptsSelection(SelectorChannel.Select message) {
            if (message.revision != SelectorChannel.REVISION || message.sequence <= lastSequence) return false;
            lastSequence = message.sequence;
            return generation == message.generation && spells != null
                    && message.slot >= 0 && message.slot < spells.length;
        }
        boolean matches(EntityPlayerMP player) {
            return original != null && owner == player && player.isEntityAlive() && player.world == world
                    && WandView.position(player) == position && player.inventory.getStackInSlot(position) == original
                    && Arrays.equals(spells, WandView.bindings(original));
        }
        void retire() { original=null; spells=null; world=null; owner=null; }
    }

    @SubscribeEvent public void login(PlayerEvent.PlayerLoggedInEvent event) {
        EntityPlayerMP p=(EntityPlayerMP)event.player;
        NetworkDispatcher dispatcher=NetworkDispatcher.get(p.connection.netManager);
        if (!p.connection.netManager.isLocalChannel() && (dispatcher==null || !dispatcher.getModList().containsKey(Tags.MOD_ID))) return;
        SESSIONS.put(p.connection,new Session());
        SelectorChannel.WIRE.sendTo(new Refresh(Refresh.HELLO,0,0,-1,ItemStack.EMPTY),p);
    }

    @SubscribeEvent public void logout(PlayerEvent.PlayerLoggedOutEvent event) {
        if(event.player instanceof EntityPlayerMP) SESSIONS.remove(((EntityPlayerMP)event.player).connection);
    }

    @SubscribeEvent public void changedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if(event.player instanceof EntityPlayerMP) {
            EntityPlayerMP player=(EntityPlayerMP)event.player;
            Session session=SESSIONS.get(player.connection);
            if(session!=null && session.original!=null) retire(player,session);
        }
    }

    @SubscribeEvent public void tick(TickEvent.PlayerTickEvent event) {
        if(event.phase!=TickEvent.Phase.END || !(event.player instanceof EntityPlayerMP)) return;
        EntityPlayerMP p=(EntityPlayerMP)event.player;
        Session s=SESSIONS.get(p.connection);
        if (s == null || s.original == null) return;
        if (!s.matches(p)) {
            retire(p, s);
            return;
        }
        int[] current = WizardrySupport.cooldowns(s.original);
        int selected = WandView.selectedIndex(s.original);
        if (s.selected != selected || !s.cooldowns.sameDisplay(current)) {
            s.selected = selected;
            s.cooldowns.reset(current);
            SelectorChannel.WIRE.sendTo(Refresh.presentation(s.lastRequest, s.generation, selected, current), p);
        }
    }

    private static void retire(EntityPlayerMP player, Session session) {
        session.retire();
        SelectorChannel.WIRE.sendTo(new Refresh(Refresh.RETIRE,session.lastRequest,session.generation,-1,ItemStack.EMPTY),player);
    }

    public static void observe(NetHandlerPlayServer connection, SelectorChannel.Observe msg) {
        EntityPlayerMP p=connection.player;
        Session s=SESSIONS.get(connection);
        if(!connection.netManager.isChannelOpen() || s==null || msg.revision!=SelectorChannel.REVISION || msg.request<=s.lastRequest) return;
        s.lastRequest=msg.request;
        s.retire();
        int position=WandView.position(p);
        if(position<0 || position!=msg.position || !p.isEntityAlive()) {
            SelectorChannel.WIRE.sendTo(new Refresh(Refresh.RETIRE,msg.request,s.generation,-1,ItemStack.EMPTY),p);
            return;
        }
        ItemStack original=p.inventory.getStackInSlot(position);
        Spell[] spells=WandView.bindings(original);
        if(spells==null) {
            SelectorChannel.WIRE.sendTo(new Refresh(Refresh.RETIRE,msg.request,s.generation,-1,ItemStack.EMPTY),p);
            return;
        }
        s.owner=p; s.world=p.world; s.position=position; s.original=original; s.spells=spells.clone();
        s.generation=NEXT_GENERATION.incrementAndGet();
        s.selected = WandView.selectedIndex(original);
        s.cooldowns.reset(WizardrySupport.cooldowns(original));
        SelectorChannel.WIRE.sendTo(new Refresh(Refresh.GRANT,msg.request,s.generation,position,original),p);
    }

    public static void select(NetHandlerPlayServer connection, SelectorChannel.Select msg) {
        Session s=SESSIONS.get(connection);
        if(!connection.netManager.isChannelOpen() || s==null || !s.acceptsSelection(msg)) return;
        EntityPlayerMP p=connection.player;
        if(!s.matches(p)) {
            retire(p,s);
            return;
        }
        if(!WandView.bound(s.spells[msg.slot])) return;
        ItemStack original=s.original;
        if(((ItemWand)original.getItem()).selectSpell(original,msg.slot)) p.stopActiveHand();
    }
}
