package mezz.jei.api;

import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.resources.ResourceLocation;

/** Stub of JEI 19.76.1.484 (only the methods the mods use). */
public interface IModPlugin {
    ResourceLocation getPluginUid();

    default void onRuntimeAvailable(IJeiRuntime jeiRuntime) {
    }
}
