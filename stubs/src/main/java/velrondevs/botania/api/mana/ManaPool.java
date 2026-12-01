package velrondevs.botania.api.mana;

import java.util.Optional;

import net.minecraft.world.item.DyeColor;

/** Stub of Botania Revived 2.0.4 (a Mana Pool's block entity implements this). */
public interface ManaPool extends ManaReceiver {
    boolean isOutputtingPower();

    int getMaxMana();

    Optional<DyeColor> getColor();

    void setColor(Optional<DyeColor> color);
}
