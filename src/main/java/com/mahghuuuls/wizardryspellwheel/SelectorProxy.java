package com.mahghuuuls.wizardryspellwheel;

import com.mahghuuuls.wizardryspellwheel.network.SelectorChannel;
import net.minecraft.network.INetHandler;

public class SelectorProxy {
    public void initialize() {}
    public void finishLoading() {}
    public void receive(SelectorChannel.Refresh refresh, INetHandler connection) {}
}
