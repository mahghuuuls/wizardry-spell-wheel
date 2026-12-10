package com.mahghuuuls.wizardryspellwheel;

import com.mahghuuuls.wizardryspellwheel.network.SelectorChannel;
import com.mahghuuuls.wizardryspellwheel.server.WandAuthority;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;

@Mod(modid = Tags.MOD_ID, name = Tags.MOD_NAME, version = Tags.VERSION, acceptedMinecraftVersions = "[1.12.2]",
        acceptableRemoteVersions = "*", dependencies = "required-after:radiality@[0.1.0-dev.11,);required-after:ebwizardry@[4.3.19,)")
public final class WizardrySpellWheelMod {
    @SidedProxy(clientSide="com.mahghuuuls.wizardryspellwheel.client.ClientSelector", serverSide="com.mahghuuuls.wizardryspellwheel.SelectorProxy")
    public static SelectorProxy proxy;

    @Mod.EventHandler public void loaded(net.minecraftforge.fml.common.event.FMLLoadCompleteEvent event) {
        proxy.finishLoading();
    }

    @Mod.EventHandler public void init(FMLInitializationEvent event) {
        WizardrySupport.initialize(event.getSide().isClient());
        SelectorChannel.register();
        if (WizardrySupport.selection) MinecraftForge.EVENT_BUS.register(new WandAuthority());
        proxy.initialize();
    }
}
