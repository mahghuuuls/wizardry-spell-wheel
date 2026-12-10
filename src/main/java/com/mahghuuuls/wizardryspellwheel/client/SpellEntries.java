package com.mahghuuuls.wizardryspellwheel.client;

import com.mahghuuuls.radiality.api.MarkerStyle;
import com.mahghuuuls.radiality.api.WheelEntry;
import com.mahghuuuls.wizardryspellwheel.WandView;
import com.mahghuuuls.wizardryspellwheel.WizardrySupport;
import com.mahghuuuls.wizardryspellwheel.SlotCooldowns;
import electroblob.wizardry.data.WizardData;
import electroblob.wizardry.registry.Spells;
import electroblob.wizardry.registry.WizardryPotions;
import electroblob.wizardry.spell.Spell;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.EntityPlayer;

/** A compact menu keeps the original wand indices for selection, decoration and cooldowns. */
final class SpellEntries {
    final List<WheelEntry<Integer>> entries = new ArrayList<>();
    private final EntityPlayer player;
    private final Spell[] spells;
    private final boolean[] disclosed;

    SpellEntries(EntityPlayer player, int selected, Spell[] spells, SlotCooldowns cooldowns) {
        this.player = player;
        this.spells = spells;
        disclosed = new boolean[spells.length];
        for (int i = 0; i < spells.length; i++) {
            final int slot = i;
            Spell spell = spells[slot];
            if (!WandView.bound(spell)) continue;
            disclosed[slot] = canSee(spell);
            WheelEntry<Integer> entry;
            if (disclosed[slot]) {
                String label = WizardrySupport.names ? spell.getDisplayName() :
                        spell.getRegistryName() == null ? Integer.toString(slot + 1) : spell.getRegistryName().toString();
                entry = WheelEntry.of(slot, label);
                if (RadialitySupport.textures && WizardrySupport.icons) entry = entry.withTexture(spell.getIcon());
                if (RadialitySupport.timers) entry = entry.withCooldown(() -> cooldowns.remaining(slot));
            } else {
                entry = WheelEntry.of(slot, I18n.format("wizardryspellwheel.unknown"));
                if (RadialitySupport.textures && WizardrySupport.icons) entry = entry.withTexture(Spells.none.getIcon());
            }
            if (RadialitySupport.markers && slot == selected) entry = entry.withMarker(MarkerStyle.CORNERS, 0xffffcf62);
            entries.add(entry);
        }
    }

    boolean disclosureMatches() {
        for (int i = 0; i < spells.length; i++) {
            if (WandView.bound(spells[i]) && disclosed[i] != canSee(spells[i])) return false;
        }
        return true;
    }

    private boolean canSee(Spell spell) {
        if (!WizardrySupport.discovery) return false;
        if (player.isPotionActive(WizardryPotions.arcane_jammer)) return false;
        WizardData data = WizardData.get(player);
        return player.isCreative() || (data != null && data.hasSpellBeenDiscovered(spell));
    }
}
