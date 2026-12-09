package com.mahghuuuls.wizardryspellwheel.server;

import com.mahghuuuls.wizardryspellwheel.network.SelectorChannel.Select;
import electroblob.wizardry.spell.Spell;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SelectionOrderTest {
    @Test void onlyFreshSequencesOnLiveGenerationsCanAddressBoundPositions() {
        WandAuthority.Session session = new WandAuthority.Session();
        session.generation = 34;
        session.spells = new Spell[2];
        assertFalse(session.acceptsSelection(new Select(33, 1, 0)));
        assertFalse(session.acceptsSelection(new Select(34, 2, -1)));
        assertFalse(session.acceptsSelection(new Select(34, 4, 2)));
        assertFalse(session.acceptsSelection(new Select(34, 4, 1)));
        assertFalse(session.acceptsSelection(new Select(34, 3, 1)));
        assertTrue(session.acceptsSelection(new Select(34, 5, 1)));
        session.retire();
        assertFalse(session.acceptsSelection(new Select(34, 6, 0)));
    }
}
