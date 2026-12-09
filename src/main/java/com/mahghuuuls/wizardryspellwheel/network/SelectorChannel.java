package com.mahghuuuls.wizardryspellwheel.network;

import com.mahghuuuls.wizardryspellwheel.WizardrySpellWheelMod;
import com.mahghuuuls.wizardryspellwheel.server.WandAuthority;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.network.NetHandlerPlayServer;
import net.minecraftforge.fml.common.network.ByteBufUtils;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.*;
import net.minecraftforge.fml.relauncher.Side;

/** The channel announces its revision before a client requests any equipment. */
public final class SelectorChannel {
    public static final int REVISION = 3;
    public static final SimpleNetworkWrapper WIRE = NetworkRegistry.INSTANCE.newSimpleChannel("wizwheel_v1");
    private SelectorChannel() {}

    public static void register() {
        WIRE.registerMessage((msg, ctx) -> {
            NetHandlerPlayServer connection = ctx.getServerHandler();
            EntityPlayerMP player = connection.player;
            player.getServerWorld().addScheduledTask(() -> WandAuthority.observe(connection, msg));
            return null;
        }, Observe.class, 0, Side.SERVER);
        WIRE.registerMessage((msg, ctx) -> {
            NetHandlerPlayServer connection = ctx.getServerHandler();
            EntityPlayerMP player = connection.player;
            player.getServerWorld().addScheduledTask(() -> WandAuthority.select(connection, msg));
            org.apache.logging.log4j.LogManager.getLogger("WizardrySpellWheel").debug("Queued wand selection sequence {}", msg.sequence);
            return null;
        }, Select.class, 1, Side.SERVER);
        WIRE.registerMessage((msg, ctx) -> {
            WizardrySpellWheelMod.proxy.receive(msg, ctx.netHandler);
            return null;
        }, Refresh.class, 2, Side.CLIENT);
    }

    public static final class Observe implements IMessage {
        public long request;
        public int position, revision;
        public Observe() {}
        public Observe(long request, int position) { this.request=request; this.position=position; revision=REVISION; }
        public void toBytes(ByteBuf b) { b.writeByte(revision).writeLong(request).writeByte(position); }
        public void fromBytes(ByteBuf b) { revision=b.readUnsignedByte(); if(revision!=REVISION)return; request=b.readLong(); position=b.readByte(); }
    }

    public static final class Select implements IMessage {
        public long generation, sequence;
        public int slot, revision;
        public Select() {}
        public Select(long generation,long sequence,int slot) { this.generation=generation; this.sequence=sequence; this.slot=slot; revision=REVISION; }
        public void toBytes(ByteBuf b) { b.writeByte(revision).writeLong(generation).writeLong(sequence).writeInt(slot); }
        public void fromBytes(ByteBuf b) { revision=b.readUnsignedByte(); if(revision!=REVISION)return; generation=b.readLong(); sequence=b.readLong(); slot=b.readInt(); }
    }

    public static final class Refresh implements IMessage {
        public static final int HELLO=0, GRANT=1, RETIRE=2, PRESENTATION=3;
        public int kind, revision, position;
        public long request, generation;
        public ItemStack stack = ItemStack.EMPTY;
        public int[] cooldowns = new int[0];
        public int selected;
        public Refresh() {}
        public Refresh(int kind,long request,long generation,int position,ItemStack stack) {
            this.kind=kind; this.request=request; this.generation=generation; this.position=position; this.stack=stack.copy(); revision=REVISION;
        }
        public static Refresh presentation(long request, long generation, int selected, int[] ticks) {
            Refresh msg = new Refresh(PRESENTATION, request, generation, -1, ItemStack.EMPTY);
            msg.selected = selected;
            if (ticks != null) msg.cooldowns = ticks.clone();
            return msg;
        }
        public void toBytes(ByteBuf b) {
            b.writeByte(revision).writeByte(kind).writeLong(request).writeLong(generation).writeByte(position);
            if (kind==GRANT) ByteBufUtils.writeItemStack(b,stack);
            if (kind==PRESENTATION) {
                b.writeInt(selected).writeInt(cooldowns.length);
                for (int ticks : cooldowns) b.writeInt(ticks);
            }
        }
        public void fromBytes(ByteBuf b) {
            revision=b.readUnsignedByte(); if(revision!=REVISION)return; kind=b.readUnsignedByte(); request=b.readLong(); generation=b.readLong(); position=b.readByte();
            stack=kind==GRANT ? ByteBufUtils.readItemStack(b) : ItemStack.EMPTY;
            if (kind==PRESENTATION) {
                selected = b.readInt();
                int length = b.readInt();
                if (length < 0 || (long) length * Integer.BYTES != b.readableBytes()) {
                    throw new IllegalArgumentException("Invalid wand timer count");
                }
                cooldowns = new int[length];
                for (int i = 0; i < length; i++) cooldowns[i] = b.readInt();
            }
        }
    }
}
