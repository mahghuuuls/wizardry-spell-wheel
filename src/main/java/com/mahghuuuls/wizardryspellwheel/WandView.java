package com.mahghuuuls.wizardryspellwheel;

import electroblob.wizardry.item.ItemWand;
import electroblob.wizardry.item.ISpellCastingItem;
import electroblob.wizardry.registry.Spells;
import electroblob.wizardry.spell.Spell;
import electroblob.wizardry.util.WandHelper;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

public final class WandView {
    private WandView() {}

    public static int position(EntityPlayer player) {
        ItemStack main = player.getHeldItemMainhand();
        if (main.getItem() instanceof ItemWand) return player.inventory.currentItem;
        // Wizardry's shortcut targets a main-hand casting item before considering the offhand.
        if (main.getItem() instanceof ISpellCastingItem) return -1;
        return player.getHeldItemOffhand().getItem() instanceof ItemWand ? 40 : -1;
    }

    public static Spell[] bindings(ItemStack stack) {
        return ((ItemWand) stack.getItem()).getSpells(stack);
    }

    public static boolean bound(Spell spell) {
        return spell != null && spell != Spells.none;
    }

    public static int selectedIndex(ItemStack wand) {
        return wand.hasTagCompound() ? wand.getTagCompound().getInteger(WandHelper.SELECTED_SPELL_KEY) : -1;
    }
}
