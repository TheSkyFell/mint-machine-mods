package velrondevs.botania.api.mana;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

/** Stub of Botania Revived 2.0.4. */
public interface ManaReceiver {
    Level getManaReceiverLevel();

    BlockPos getManaReceiverPos();

    int getCurrentMana();

    boolean isFull();

    /** Adds mana; a negative amount takes it away. */
    void receiveMana(int mana);

    boolean canReceiveManaFromBursts();
}
