package ru.ariamis.homesickness;

import com.mojang.nbt.tags.CompoundTag;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.block.entity.TileEntity;
import net.minecraft.core.world.pos.TilePos;
import net.minecraft.core.world.pos.TilePosc;

public final class PortalLightTile extends TileEntity {
    private TilePos owner;

    public PortalLightTile() {}

    PortalLightTile(TilePosc owner) { this.owner = new TilePos(owner); }

    boolean belongsTo(TilePosc pos) { return owner != null && owner.equals(pos); }

    @Override public void tick() {
        if (worldObj == null || worldObj.isClientSide || worldObj.getTotalWorldTime() % 10 != 0) return;
        if (owner != null && worldObj.isBlockLoaded(owner)
            && worldObj.getTileEntity(owner) instanceof PortalTile portal
            && portal.isOpen() && portal.lightPosition().equals(tilePos)) return;
        if (worldObj.getBlockType(tilePos) == Homesickness.portalLight) {
            worldObj.setBlockTypeNotify(tilePos, Blocks.AIR);
        }
    }

    @Override public void readAdditionalData(CompoundTag tag) {
        owner = tag.getBooleanOrDefault("HasOwner", false)
            ? new TilePos(tag.getInteger("OwnerX"), tag.getInteger("OwnerY"), tag.getInteger("OwnerZ"))
            : null;
    }

    @Override public void writeAdditionalData(CompoundTag tag) {
        tag.putBoolean("HasOwner", owner != null);
        if (owner != null) {
            tag.putInt("OwnerX", owner.x());
            tag.putInt("OwnerY", owner.y());
            tag.putInt("OwnerZ", owner.z());
        }
    }
}
