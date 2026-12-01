package com.mintmachine.magic.twilight;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

/** The plain-Java rules of the Twilight Forest portal cost (tested without the game). */
public final class TwilightRules {
    private TwilightRules() {}

    /** The flower an id stands for: Botania's floating version counts as the same flower. */
    static String kind(String id) {
        int colon = id.indexOf(':');
        String ns = colon < 0 ? "minecraft" : id.substring(0, colon);
        String path = colon < 0 ? id : id.substring(colon + 1);
        if (path.startsWith("floating_")) path = path.substring("floating_".length());
        return ns + ":" + path;
    }

    /** How many different flowers stand on the pool's rim. */
    public static int kinds(Collection<String> ids) {
        Set<String> out = new HashSet<>();
        for (String id : ids) out.add(kind(id));
        return out.size();
    }

    /**
     * How much to take from each pool, in the order given, to pay {@code cost}; null if they don't hold enough.
     * Fullest pools are expected first, so as few pools as possible are touched.
     */
    public static int[] drain(int[] mana, long cost) {
        long total = 0;
        for (int m : mana) total += Math.max(0, m);
        if (total < cost) return null;
        int[] take = new int[mana.length];
        long left = cost;
        for (int i = 0; i < mana.length && left > 0; i++) {
            int t = (int) Math.min(Math.max(0, mana[i]), left);
            take[i] = t;
            left -= t;
        }
        return take;
    }
}
