package ru.ariamis.homesickness;

import net.minecraft.core.block.Blocks;
import net.minecraft.core.entity.EntityItem;
import net.minecraft.core.item.Item;
import net.minecraft.core.item.block.ItemBlock;
import net.minecraft.core.block.material.Materials;
import net.minecraft.core.world.pos.TilePos;
import org.joml.primitives.AABBd;

public final class RitualTile extends PortalTile {
    @Override public double centerX() { return tilePos.x() + 1; }
    @Override public double centerY() { return tilePos.y(); }
    @Override public double centerZ() { return tilePos.z() + 1; }

    @Override public void tick() {
        if (worldObj == null || worldObj.isClientSide) return;
        if (!intact()) {
            removePortalLight();
            expire();
            return;
        }
        if (openedAt < 0) {
            double x = centerX(), y = centerY(), z = centerZ();
            var offerings = worldObj.getEntitiesWithinAABB(EntityItem.class,
                new AABBd(x - 1, y - .1, z - 1, x + 1, y + 1.15, z + 1));
            for (EntityItem offering : offerings) {
                if (offering.removed || offering.item == null || offering.item.stackSize < 1
                    || !isGold(offering.item.getItem())) continue;
                if (--offering.item.stackSize == 0) offering.remove();
                openedAt = worldObj.getTotalWorldTime() + OPENING_TICKS;
                sync();
                playOpeningSound();
                break;
            }
        }
        super.tick();
    }

    private boolean intact() {
        for (int x = 0; x < 2; x++) {
            for (int z = 0; z < 2; z++) {
                if (!RitualBlock.supportsCircle(worldObj, tilePos.add(x, -1, z, new TilePos()))) return false;
                if ((x != 0 || z != 0) && !worldObj.isAirBlock(tilePos.add(x, 0, z, new TilePos()))) return false;
            }
        }
        return true;
    }

    private static boolean isGold(Item item) {
        if (item instanceof ItemBlock<?> block && block.getBlock().getMaterial() == Materials.GOLD) {
            return true;
        }
        String key = item.getKey();
        return java.util.Arrays.asList(key.split("[._:]")).contains("gold");
    }

    @Override void expire() { worldObj.setBlockTypeNotify(tilePos, Blocks.AIR); }
}
