package com.mintmachine.missionpaths.mixin;

import com.kryeit.missions.DataStorage;
import com.mintmachine.missionpaths.StorageSwitch;
import com.mintmachine.missionpaths.WorldStorage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Missions 0.5.2's DataStorage reads and saves {@code <world>/missions/mission_data.nbt}, but the path is a static final
 * field set once per game session. This keeps the path per instance and lets {@link StorageSwitch} move it to the world
 * that is starting. Saving also recreates the missions folder if it is missing, instead of crashing.
 */
@Mixin(value = DataStorage.class, remap = false)
public abstract class DataStorageFileMixin implements WorldStorage {

    @Shadow
    @Final
    private static File FILE;

    @Shadow
    @Final
    private CompoundTag data;

    @Unique
    private File missionsPaths$file;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void missionsPaths$remember(CallbackInfo ci) {
        this.missionsPaths$file = FILE;
        StorageSwitch.track(this);
    }

    /** Same as Missions' own save, but to this world's file, and the folder is created if it's gone. */
    @Inject(method = "save", at = @At("HEAD"), cancellable = true)
    private void missionsPaths$save(CallbackInfo ci) {
        File file = this.missionsPaths$file();
        try {
            File dir = file.getParentFile();
            if (dir != null) dir.mkdirs();
            NbtIo.writeCompressed(this.data, file.toPath());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        ci.cancel();
    }

    @Override
    public File missionsPaths$file() {
        return this.missionsPaths$file != null ? this.missionsPaths$file : FILE;
    }

    @Override
    public boolean missionsPaths$switchTo(File file) {
        if (missionsPaths$same(this.missionsPaths$file(), file)) return false;
        // What's in memory belongs to the previous world and was saved when that world stopped.
        for (String key : new ArrayList<>(this.data.getAllKeys())) {
            this.data.remove(key);
        }
        if (file.exists()) {
            try {
                this.data.merge(NbtIo.readCompressed(file.toPath(), NbtAccounter.unlimitedHeap()));
            } catch (IOException e) {
                // Same as Missions when it can't read the file: stop rather than save empty data over it
                throw new RuntimeException(e);
            }
        }
        this.missionsPaths$file = file;
        return true;
    }

    @Unique
    private static boolean missionsPaths$same(File a, File b) {
        return a.toPath().toAbsolutePath().normalize().equals(b.toPath().toAbsolutePath().normalize());
    }
}
