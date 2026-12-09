package com.mahghuuuls.wizardryspellwheel.network;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import net.minecraft.init.Bootstrap;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SelectorRevisionTest {
    @Test void unknownRevisionNeedsNoVersionSpecificPayload() {
        Bootstrap.register();
        int later = SelectorChannel.REVISION + 1;
        SelectorChannel.Observe observe = new SelectorChannel.Observe();
        SelectorChannel.Select select = new SelectorChannel.Select();
        SelectorChannel.Refresh refresh = new SelectorChannel.Refresh();
        for (IMessage message : new IMessage[]{observe, select, refresh}) {
            ByteBuf buffer = Unpooled.buffer().writeByte(later);
            try {
                message.fromBytes(buffer);
                assertEquals(0, buffer.readableBytes());
            } finally {
                buffer.release();
            }
        }
        assertEquals(later, observe.revision);
        assertEquals(later, select.revision);
        assertEquals(later, refresh.revision);
    }

    @Test void selectionKeepsGenerationSequenceAndWandSlotIndependent() {
        ByteBuf buffer = Unpooled.buffer();
        try {
            new SelectorChannel.Select(81L, 3L, 6).toBytes(buffer);
            SelectorChannel.Select decoded = new SelectorChannel.Select();
            decoded.fromBytes(buffer);
            assertEquals(SelectorChannel.REVISION, decoded.revision);
            assertEquals(81L, decoded.generation);
            assertEquals(3L, decoded.sequence);
            assertEquals(6, decoded.slot);
            assertEquals(0, buffer.readableBytes());
        } finally {
            buffer.release();
        }
    }
}
