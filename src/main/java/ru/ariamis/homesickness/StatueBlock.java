package ru.ariamis.homesickness;

import net.minecraft.core.block.Block;
import net.minecraft.core.block.BlockLogic;
import net.minecraft.core.block.material.Material;
import net.minecraft.core.block.material.Materials;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.util.helper.Side;
import net.minecraft.core.world.World;
import net.minecraft.core.world.WorldSource;
import net.minecraft.core.world.pos.TilePosc;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.primitives.AABBd;
import org.joml.primitives.AABBdc;

public final class StatueBlock extends BlockLogic {
    StatueBlock(Block<?> block) {
        super(block, Materials.STONE);
    }

    public static Matrix4f rotation(int data) {
        float quarter = (float) (Math.PI * .5);
        Matrix4f rotation = new Matrix4f();
        switch (data % 6) {
            case 0 -> rotation.rotateX(quarter * 2);
            case 2 -> rotation.rotateX(-quarter);
            case 3 -> rotation.rotateX(quarter);
            case 4 -> rotation.rotateZ(quarter);
            case 5 -> rotation.rotateZ(-quarter);
            default -> { }
        }
        return rotation.rotateY(-quarter * (data / 6));
    }

    static Side arrivalSide(int data) {
        Matrix4f rotation = rotation(data);
        // The supplied model faces local -Z. If it faces vertically, use its head direction.
        Vector3f front = rotation.transformDirection(new Vector3f(0, 0, -1));
        if (Math.abs(front.y()) > .5f) {
            rotation.transformDirection(front.set(0, 1, 0));
        }
        if (front.x() > .5f) return Side.EAST;
        if (front.x() < -.5f) return Side.WEST;
        return front.z() > 0 ? Side.SOUTH : Side.NORTH;
    }

    @Override public boolean isCubeShaped() { return false; }
    @Override public boolean isSolidRender() { return false; }

    @Override
    public AABBdc getBoundsFromState(WorldSource world, TilePosc pos) {
        int facing = world.getBlockData(pos) % 6;
        return switch (facing) {
            case 0 -> new AABBd(.15, -1, .15, .85, 1, .85);
            case 2 -> new AABBd(.15, .15, -1, .85, .85, 1);
            case 3 -> new AABBd(.15, .15, 0, .85, .85, 2);
            case 4 -> new AABBd(-1, .15, .15, 1, .85, .85);
            case 5 -> new AABBd(0, .15, .15, 2, .85, .85);
            default -> new AABBd(.15, 0, .15, .85, 2, .85);
        };
    }

    @Override
    public int getPlacedData(Player player, ItemStack stack, World world, TilePosc pos,
                             Side side, double hitX, double hitY) {
        if (side == Side.TOP || side == Side.BOTTOM) {
            return side.id + 6 * (Math.round(player.yRot / 90f) & 3);
        }
        return side.id;
    }

    @Override
    public boolean onInteracted(World world, TilePosc pos, Player player, Side side, double u, double v) {
        ItemStack held = player.inventory.getCurrentItem();
        if (held != null && held.getItem() == Homesickness.chalk) return false;
        if (world.isClientSide) return true;
        if (player.isSneaking() && held == null) {
            int data = world.getBlockData(pos);
            world.setBlockDataNotify(pos, (data + 1) % 6);
        } else if (world.getTileEntity(pos) instanceof StatueTile statue && statue.name.isEmpty()) {
            PortalProtocol.openName(player, statue);
        }
        return true;
    }

    static Waypoints.Key statueKey(World world, TilePosc pos) {
        return new Waypoints.Key(world.dimension.id, pos.x(), pos.y(), pos.z());
    }

    @Override
    public void onRemoved(World world, TilePosc pos, int data) {
        if (!world.isClientSide) Waypoints.get(world).remove(statueKey(world, pos));
        super.onRemoved(world, pos, data);
    }

    @Override public int getPistonPushReaction(World world, TilePosc pos) { return Material.PISTON_CANT_PUSH; }
}
