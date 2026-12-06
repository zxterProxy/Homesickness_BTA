package ru.ariamis.homesickness;

import net.minecraft.core.block.Block;
import net.minecraft.core.block.BlockLogic;
import net.minecraft.core.block.material.Materials;
import net.minecraft.core.enums.EnumDropCause;
import net.minecraft.core.block.entity.TileEntity;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.world.World;
import net.minecraft.core.world.WorldSource;
import net.minecraft.core.world.pos.TilePos;
import net.minecraft.core.world.pos.TilePosc;
import org.joml.primitives.AABBdc;

public final class RitualBlock extends BlockLogic {
    RitualBlock(Block<?> block) {
        super(block, Materials.DECORATION);
        setBlockBounds(0, 0, 0, 1, 0.035, 1);
    }

    static boolean canDrawAt(World world, TilePosc anchor) {
        for (int x = 0; x < 2; x++) {
            for (int z = 0; z < 2; z++) {
                TilePos top = anchor.add(x, 0, z, new TilePos());
                TilePos support = top.down(new TilePos());
                if (!top.inBounds(world) || !world.isAirBlock(top) || !supportsCircle(world, support)) return false;
            }
        }
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                if (world.getBlockType(anchor.add(x, 0, z, new TilePos())) == Homesickness.circle) return false;
            }
        }
        return true;
    }

    static boolean supportsCircle(World world, TilePosc support) {
        return !world.isAirBlock(support) && world.getBlockMaterial(support).blocksMotion();
    }

    @Override public boolean isCubeShaped() { return false; }
    @Override public boolean isSolidRender() { return false; }
    @Override public AABBdc getCollisionAABB(WorldSource world, TilePosc pos) { return null; }
    @Override public ItemStack[] getBreakResult(World world, EnumDropCause cause, TilePosc pos,
                                               int data, TileEntity tile) { return new ItemStack[0]; }
}
