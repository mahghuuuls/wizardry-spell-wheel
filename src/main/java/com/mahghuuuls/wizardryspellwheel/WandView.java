package com.mahghuuuls.wizardryspellwheel;

import electroblob.wizardry.Wizardry;
import electroblob.wizardry.data.WizardData;
import electroblob.wizardry.item.ItemWand;
import electroblob.wizardry.registry.Spells;
import electroblob.wizardry.spell.Spell;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

public final class WandView {
    private WandView() {}

    public static int position(EntityPlayer player) {
        ItemStack main = player.getHeldItemMainhand();
        return main.getItem() instanceof ItemWand ? player.inventory.currentItem : -1;
    }

    public static Spell[] bindings(ItemStack stack) {
        return ((ItemWand) stack.getItem()).getSpells(stack);
    }

    public static boolean selectable(EntityPlayer player, Spell spell) {
        if (spell == null || spell == Spells.none) return false;
        WizardData data = WizardData.get(player);
        return !Wizardry.settings.discoveryMode || player.isCreative() || (data != null && data.hasSpellBeenDiscovered(spell));
    }
}
