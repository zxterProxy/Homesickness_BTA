package ru.ariamis.homesickness;

import net.minecraft.core.block.Block;
import net.minecraft.core.block.BlockLogicAir;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.block.entity.TileEntityDispatcher;
import net.minecraft.core.block.tag.BlockTags;
import net.minecraft.core.data.registry.Registries;
import net.minecraft.core.data.registry.recipe.RecipeRegistry;
import net.minecraft.core.data.registry.recipe.RecipeSymbol;
import net.minecraft.core.data.registry.recipe.entry.RecipeEntryCraftingShapeless;
import net.minecraft.core.item.Item;
import net.minecraft.core.item.Items;
import net.minecraft.core.util.collection.NamespaceID;

import java.util.List;

public final class Homesickness {
    public static final String ID = "homesickness";
    public static Block<StatueBlock> statue;
    public static Block<RitualBlock> circle;
    public static Block<BlockLogicAir> portalLight;
    public static Item chalk;

    private Homesickness() {}

    public static void registerBlocks() {
        statue = Blocks.register(ID + ":statue", ID + ".statue", 3700, StatueBlock::new)
            .withEntity(StatueTile::new).withHardness(2f).withLightBlock(0).withLightEmission(4)
            .withTags(BlockTags.MINEABLE_BY_PICKAXE);
        circle = Blocks.register(ID + ":magic_circle", ID + ".magic_circle", 3701, RitualBlock::new)
            .withEntity(RitualTile::new).withHardness(0f).withLightBlock(0).withDisabledStats();
        portalLight = Blocks.register(ID + ":portal_light", ID + ".portal_light", 3702, BlockLogicAir::new)
            .withEntity(PortalLightTile::new).withLightBlock(0).withLightEmission(7).withDisabledStats();
        TileEntityDispatcher.addMapping(PortalLightTile.class, NamespaceID.getPermanent(ID, "portal_light"));
        TileEntityDispatcher.addMapping(StatueTile.class, NamespaceID.getPermanent(ID, "statue"));
        TileEntityDispatcher.addMapping(RitualTile.class, NamespaceID.getPermanent(ID, "magic_circle"));
    }

    public static void registerItems() {
        chalk = new ChalkItem();
    }

    public static void registerRecipes() {
        Registries.NAMESPACES.register(ID, ID);
        RecipeRegistry recipes = Registries.RECIPES;

        RecipeSymbol cobblestone = new RecipeSymbol('C', Blocks.COBBLE_STONE.getDefaultStack());
        RecipeSymbol gold = new RecipeSymbol('G', Blocks.BLOCK_GOLD.getDefaultStack());
        recipes.addCustomRecipe(ID + ":workbench/statue",
            RecipeRegistry.parseRecipe(List.of("CCC", "CGC", "CCC"), List.of(cobblestone, gold),
                statue.getDefaultStack(), false, true));
        recipes.addCustomRecipe(ID + ":workbench/magical_chalk", new RecipeEntryCraftingShapeless(
            List.of(new RecipeSymbol(Items.AMMO_PEBBLE.getDefaultStack()),
                new RecipeSymbol(Items.LEATHER.getDefaultStack())), chalk.getDefaultStack()));
    }
}
