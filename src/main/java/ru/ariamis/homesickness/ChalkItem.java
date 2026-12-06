package ru.ariamis.homesickness;

import net.minecraft.core.entity.player.Player;
import net.minecraft.core.item.Item;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.util.helper.Side;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePos;
import net.minecraft.core.world.pos.TilePosc;

final class ChalkItem extends Item {
    ChalkItem() {
        super("homesickness.magical_chalk", "homesickness:magical_chalk", 12000);
        setMaxStackSize(1);
        setMaxDamage(6);
    }

    @Override
    public boolean onUseOnBlock(ItemStack stack, World world, Player player, TilePosc block,
                                Side side, double hitX, double hitY) {
        if (world.getBlockType(block) == Homesickness.statue) {
            if (!world.isClientSide && world.getTileEntity(block) instanceof StatueTile statue) {
                PortalProtocol.openName(player, statue);
            }
            return true;
        }
        if (side != Side.TOP) return false;
        TilePos anchor = findAnchor(world, block);
        if (anchor == null) {
            if (!world.isClientSide) player.sendStatusMessageTranslated("homesickness.circle.space");
            return true;
        }
        if (!world.isClientSide && world.setBlockTypeNotify(anchor, Homesickness.circle)) {
            if (player.getGamemode().hasToolDurability()) {
                stack.setMetadata(stack.getMetadata() + 1);
                if (stack.getMetadata() >= getMaxDamage()) stack.stackSize--;
            }
        }
        return true;
    }

    private static TilePos findAnchor(World world, TilePosc block) {
        for (int x = 0; x >= -1; x--) {
            for (int z = 0; z >= -1; z--) {
                TilePos anchor = block.add(x, 1, z, new TilePos());
                if (RitualBlock.canDrawAt(world, anchor)) return anchor;
            }
        }
        return null;
    }
}
