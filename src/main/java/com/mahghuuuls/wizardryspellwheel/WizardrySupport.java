package com.mahghuuuls.wizardryspellwheel;

import electroblob.wizardry.data.WizardData;
import electroblob.wizardry.item.ItemWand;
import electroblob.wizardry.item.ISpellCastingItem;
import electroblob.wizardry.registry.Spells;
import electroblob.wizardry.registry.WizardryPotions;
import electroblob.wizardry.spell.Spell;
import electroblob.wizardry.util.WandHelper;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

public final class WizardrySupport {
    private WizardrySupport() {}
    public static boolean selection, discovery, icons, names, schoolColors;
    private static boolean timers;
    static String selectedKey;

    private static boolean wandMethod(String name, Class<?> result, Class<?>... args) {
        try {
            java.lang.reflect.Method method = ItemWand.class.getMethod(name, args);
            return method.getDeclaringClass() != ISpellCastingItem.class && !java.lang.reflect.Modifier.isStatic(method.getModifiers())
                    && method.getReturnType() == result;
        } catch (ReflectiveOperationException missing) {
            return false;
        }
    }

    private static boolean readSelectedKey() {
        try {
            java.lang.reflect.Field field = WandHelper.class.getField("SELECTED_SPELL_KEY");
            if (field.getType() != String.class || !java.lang.reflect.Modifier.isStatic(field.getModifiers())) return false;
            selectedKey = (String) field.get(null);
            return selectedKey != null && !selectedKey.isEmpty();
        } catch (ReflectiveOperationException missing) {
            return false;
        }
    }

    static void initialize(boolean client) {
        Integration integration = new Integration("ebwizardry", "4.3.19");
        selection = integration.feature("wand preparation", () -> readSelectedKey() && Spells.none != null
                && wandMethod("getSpells", Spell[].class, ItemStack.class)
                && wandMethod("selectSpell", boolean.class, ItemStack.class, int.class));
        timers = integration.feature("slot cooldowns", () -> Integration.method(WandHelper.class, "getCooldowns", true, int[].class, ItemStack.class));
        if (client) {
            icons = integration.feature("spell icons", () -> Integration.method(Spell.class, "getIcon", false, net.minecraft.util.ResourceLocation.class));
            schoolColors = integration.feature("spell school colors", () ->
                    Integration.method(Spell.class, "getElement", false, electroblob.wizardry.constants.Element.class)
                    && Integration.method(electroblob.wizardry.constants.Element.class, "getColour", false, net.minecraft.util.text.Style.class));
            names = integration.feature("spell names", () -> Integration.method(Spell.class, "getDisplayName", false, String.class));
            discovery = integration.feature("spell identification", () -> WizardryPotions.arcane_jammer != null
                    && Integration.method(WizardData.class, "get", true, WizardData.class, EntityPlayer.class)
                    && Integration.method(WizardData.class, "hasSpellBeenDiscovered", false, boolean.class, Spell.class));
        }
        integration.report();
    }

    public static int[] cooldowns(ItemStack wand) {
        return timers ? WandHelper.getCooldowns(wand) : null;
    }
}
