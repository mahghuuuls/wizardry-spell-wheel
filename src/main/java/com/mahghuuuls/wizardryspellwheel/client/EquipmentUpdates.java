package com.mahghuuuls.wizardryspellwheel.client;

import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import net.minecraft.client.Minecraft;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.network.play.server.SPacketSetSlot;
import net.minecraft.network.play.server.SPacketWindowItems;

/** Correlates a vanilla inventory refresh with the exact object vanilla installs. */
final class EquipmentUpdates extends ChannelInboundHandlerAdapter {
    private final ClientSelector selector;
    private final NetHandlerPlayClient connection;

    EquipmentUpdates(ClientSelector selector, NetHandlerPlayClient connection) {
        this.selector = selector;
        this.connection = connection;
    }

    @Override public void channelRead(ChannelHandlerContext context, Object packet) throws Exception {
        if (packet instanceof SPacketSetSlot || packet instanceof SPacketWindowItems) {
            // NetHandlerPlayClient enqueues the actual installation on the same client queue next.
            Minecraft.getMinecraft().addScheduledTask(() -> selector.expectUpdate(connection, packet));
        }
        context.fireChannelRead(packet);
    }

    static ItemStack replacement(Minecraft game, int position, Object packet) {
        boolean single = packet instanceof SPacketSetSlot;
        SPacketSetSlot slot = single ? (SPacketSetSlot) packet : null;
        SPacketWindowItems window = single ? null : (SPacketWindowItems) packet;
        int id = single ? slot.getWindowId() : window.getWindowId();
        if (single && id == -2) return slot.getSlot() == position ? slot.getStack() : null;
        Container container = id == 0 ? game.player.inventoryContainer : game.player.openContainer;
        if (container == null || id != container.windowId) return null;
        Slot target = container.getSlotFromInventory(game.player.inventory, position);
        if (target == null) return null;
        int index = target.slotNumber;
        if (single) return slot.getSlot() == index ? slot.getStack() : null;
        return index < window.getItemStacks().size() ? window.getItemStacks().get(index) : null;
    }
}
