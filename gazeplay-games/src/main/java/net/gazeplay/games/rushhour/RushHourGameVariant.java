package net.gazeplay.games.rushhour;

import net.gazeplay.commons.gamevariants.GroupedGameVariant;
import net.gazeplay.commons.gamevariants.IGameVariant;
import net.gazeplay.commons.gamevariants.generators.IGameVariantGenerator;

import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Gives the variants of "Embouteillage" (3/12/2026, D12 and D13, maintainer's request): the fewest moves of the parkings
 * (buttons, see {@link RushHourLevel}), and at the bottom when it ends (see {@link RushHourEnd}), 1 time first, chosen
 * when the window opens. One group only: the window of the variants shows no switch for it. (From 9/11/2026: the ends
 * as buttons, the levels at the bottom.)
 */
public class RushHourGameVariant implements IGameVariantGenerator {

    static final String GROUP = "RushHour";

    @Override
    public Set<IGameVariant> getVariants() {
        final Set<IGameVariant> variants = new LinkedHashSet<>();
        for (final RushHourEnd end : RushHourEnd.values()) {
            for (final RushHourLevel level : RushHourLevel.values()) {
                variants.add(new GroupedGameVariant(GROUP, end.getKey(), level.getKey(), null));
            }
        }
        return variants;
    }
}
