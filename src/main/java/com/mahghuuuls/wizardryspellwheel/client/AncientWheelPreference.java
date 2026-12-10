package com.mahghuuuls.wizardryspellwheel.client;

import com.mahghuuuls.wizardryspellwheel.Integration;
import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.function.BooleanSupplier;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.client.settings.IKeyConflictContext;
import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.fml.common.Loader;

final class AncientWheelPreference {
    private AncientWheelPreference() {}

    static void configure(KeyBinding wheel, KeyBinding[] bindings, BooleanSupplier compatibleServer) {
        Configuration config = new Configuration(new File(Loader.instance().getConfigDir(), "wizardryspellwheel-client.cfg"));
        config.load();
        boolean replace = config.getBoolean("replaceAncientSpellWheel", "client", true,
                "Use Wizardry Spell Wheel in place of Ancient Spellcraft's wheel on compatible servers. "
                + "When false, Ancient keeps a shared shortcut. Assign different keys to use both. Restart after editing.");
        if (config.hasChanged()) config.save();
        if (!Loader.isModLoaded("ancientspellcraft")) return;

        Integration integration = new Integration("ancientspellcraft", "1.8.3");
        for (KeyBinding ancient : bindings) {
            if (!"key.ancientspellcraft.open_radial_spell_menu".equals(ancient.getKeyDescription())) continue;
            BooleanSupplier nativeEnabled = nativeMenuSetting(integration);
            BooleanSupplier replacing = () -> replace && compatibleServer.getAsBoolean();
            // Forge awards each press to the first active binding. Keep saved assignments intact
            // and let the preferred wheel receive a shared shortcut regardless of registration order.
            gate(ancient, () -> !replacing.getAsBoolean());
            gate(wheel, () -> replacing.getAsBoolean() || wheel.getKeyCode() != ancient.getKeyCode()
                    || !nativeEnabled.getAsBoolean() || !ancient.isActiveAndMatches(wheel.getKeyCode())
                    || (wheel.getKeyModifier() != net.minecraftforge.client.settings.KeyModifier.NONE
                    && wheel.getKeyModifier() != ancient.getKeyModifier()));
            integration.report();
            return;
        }
        integration.feature("wheel shortcut preference", () -> false);
        integration.report();
    }

    private static BooleanSupplier nativeMenuSetting(Integration integration) {
        // The provider can disable its menu while keeping the C binding registered.
        try {
            Field settings = Class.forName("com.windanesz.ancientspellcraft.Settings").getField("clientSettings");
            Field enabled = settings.getType().getField("radial_menu_enabled");
            if (Modifier.isStatic(settings.getModifiers()) && enabled.getType() == boolean.class) {
                return () -> {
                    try {
                        Object clientSettings = settings.get(null);
                        return clientSettings == null || enabled.getBoolean(clientSettings);
                    } catch (IllegalAccessException inaccessible) {
                        return true;
                    }
                };
            }
        } catch (ReflectiveOperationException | LinkageError unavailable) {
            // An unknown provider keeps priority when the player chooses its shared shortcut.
        }
        integration.feature("native menu enabled setting", () -> false);
        return () -> true;
    }

    private static void gate(KeyBinding binding, BooleanSupplier allowed) {
        IKeyConflictContext original = binding.getKeyConflictContext();
        binding.setKeyConflictContext(new IKeyConflictContext() {
            @Override public boolean isActive() {
                return allowed.getAsBoolean() && original.isActive();
            }

            @Override public boolean conflicts(IKeyConflictContext other) {
                return original.conflicts(other);
            }
        });
    }
}
