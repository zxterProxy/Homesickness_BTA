package ru.ariamis.homesickness;

import com.mojang.nbt.tags.CompoundTag;
import net.minecraft.core.enums.LightLayer;
import net.minecraft.core.world.pos.TilePos;

public final class StatueTile extends PortalTile {
    public String name = "";
    private int exitX;
    private int exitY;
    private int exitZ;
    private boolean lightInitialized;

    @Override public void tick() {
        if (!lightInitialized && worldObj != null) {
            lightInitialized = true;
            if (worldObj.getSavedLightValue(LightLayer.Block, tilePos) < Homesickness.statue.lightEmission()) {
                worldObj.scheduleLightingUpdate(LightLayer.Block, tilePos);
            }
        }
        super.tick();
    }

    void openArrival(TilePos exit) {
        if (exitX != exit.x() || exitY != exit.y() || exitZ != exit.z()) removePortalLight();
        exitX = exit.x();
        exitY = exit.y();
        exitZ = exit.z();
        openedAt = worldObj.getTotalWorldTime();
        closesAt = openedAt + AFTER_USE_TICKS;
        placePortalLight();
        sync();
    }

    @Override public double centerX() { return exitX + .5; }
    @Override public double centerY() { return exitY; }
    @Override public double centerZ() { return exitZ + .5; }

    @Override public void readAdditionalData(CompoundTag tag) {
        super.readAdditionalData(tag);
        name = tag.getStringOrDefault("Name", "");
        exitX = tag.getIntegerOrDefault("ExitX", 0);
        exitY = tag.getIntegerOrDefault("ExitY", 0);
        exitZ = tag.getIntegerOrDefault("ExitZ", 0);
    }

    @Override public void writeAdditionalData(CompoundTag tag) {
        super.writeAdditionalData(tag);
        tag.putString("Name", name);
        tag.putInt("ExitX", exitX);
        tag.putInt("ExitY", exitY);
        tag.putInt("ExitZ", exitZ);
    }
}
