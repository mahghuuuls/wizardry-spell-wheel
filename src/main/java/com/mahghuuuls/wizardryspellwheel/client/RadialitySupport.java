package com.mahghuuuls.wizardryspellwheel.client;

import com.mahghuuuls.wizardryspellwheel.Integration;
import com.mahghuuuls.radiality.api.Radiality;
import com.mahghuuuls.radiality.api.WheelEntry;
import com.mahghuuuls.radiality.api.WheelPress;
import java.util.List;
import java.util.Optional;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.IntSupplier;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.util.ResourceLocation;

final class RadialitySupport {
    private RadialitySupport() {}
    static boolean textures, markers, timers, aimColors;

    static boolean initialize() {
        Integration integration = new Integration("radiality", "0.1.0-dev.11");
        boolean wheels = integration.feature("wheel input and presentation", () ->
                Integration.method(Radiality.class, "bind", true, void.class, KeyBinding.class, Consumer.class)
                && Integration.method(WheelPress.class, "open", false, Optional.class, List.class, BooleanSupplier.class, Consumer.class)
                && Integration.method(WheelEntry.class, "of", true, WheelEntry.class, Object.class, String.class));
        if (wheels) {
            aimColors = integration.feature("aim colors", () -> Integration.method(WheelEntry.class, "withAimColor", false, WheelEntry.class, int.class));
            textures = integration.feature("spell icons", () -> Integration.method(WheelEntry.class, "withTexture", false, WheelEntry.class, ResourceLocation.class));
            timers = integration.feature("cooldown display", () -> Integration.method(WheelEntry.class, "withCooldown", false, WheelEntry.class, IntSupplier.class));
            markers = integration.feature("prepared spell marker", () -> com.mahghuuuls.radiality.api.MarkerStyle.CORNERS != null
                    && Integration.method(WheelEntry.class, "withMarker", false, WheelEntry.class,
                    com.mahghuuuls.radiality.api.MarkerStyle.class, int.class));
        }
        integration.report();
        return wheels;
    }
}
