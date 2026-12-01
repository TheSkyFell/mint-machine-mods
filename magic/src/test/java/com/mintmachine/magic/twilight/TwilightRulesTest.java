package com.mintmachine.magic.twilight;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.List;

import org.junit.jupiter.api.Test;

class TwilightRulesTest {
    @Test
    void floatingFlowersCountAsTheSameKind() {
        assertEquals(2, TwilightRules.kinds(List.of("botania:dandelifeon", "botania:floating_dandelifeon",
                "botania:loonium", "botania:loonium")));
    }

    @Test
    void eightDifferentFlowersAreEightKinds() {
        assertEquals(8, TwilightRules.kinds(List.of("botania:dandelifeon", "botania:shulk_me_not", "botania:loonium",
                "botania:orechid_ignem", "botania:rafflowsia", "botania:spectrolus", "botania:heisei_dream", "botania:entropinnyum")));
    }

    @Test
    void drainsTheFirstPoolsFirstAndOnlyWhatIsNeeded() {
        assertArrayEquals(new int[] {1_000_000, 0}, TwilightRules.drain(new int[] {1_000_000, 400_000}, 1_000_000));
        assertArrayEquals(new int[] {700_000, 300_000, 0}, TwilightRules.drain(new int[] {700_000, 600_000, 50_000}, 1_000_000));
    }

    @Test
    void notEnoughManaTakesNothing() {
        assertNull(TwilightRules.drain(new int[] {700_000, 200_000}, 1_000_000));
    }

    @Test
    void aFreePortalTakesNothing() {
        assertArrayEquals(new int[] {0, 0}, TwilightRules.drain(new int[] {5, 7}, 0));
    }
}
