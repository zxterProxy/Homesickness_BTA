package ru.ariamis.homesickness;

import net.minecraft.core.block.Block;
import net.minecraft.core.block.BlockLogicAir;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.block.entity.TileEntityDispatcher;
import net.minecraft.core.block.tag.BlockTags;
import net.minecraft.core.data.registry.Registries;
import net.minecraft.core.data.registry.recipe.RecipeGroup;
import net.minecraft.core.data.registry.recipe.RecipeNamespace;
import net.minecraft.core.data.registry.recipe.RecipeRegistry;
import net.minecraft.core.data.registry.recipe.RecipeSymbol;
import net.minecraft.core.data.registry.recipe.entry.RecipeEntryCrafting;
import net.minecraft.core.data.registry.recipe.entry.RecipeEntryCraftingShaped;
import net.minecraft.core.data.registry.recipe.entry.RecipeEntryCraftingShapeless;
import net.minecraft.core.item.Item;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.item.Items;
import net.minecraft.core.util.collection.NamespaceID;

import java.util.ArrayList;
import java.util.Arrays;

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
        RecipeNamespace namespace = new RecipeNamespace();
        namespace.register("workbench", new RecipeGroup<RecipeEntryCrafting<?, ?>>(recipes.WORKBENCH.getMachine()));
        recipes.register(ID, namespace);

        var stones = new ArrayList<ItemStack>();
        for (Block<?> block : Blocks.blocksList) {
            if (block != null && block != statue && block.getMaterial().isStone()
                && block.isCubeShaped() && Item.getItem(block.id()) != null) {
                stones.add(block.getDefaultStack());
            }
        }
        String group = ID + ":stone";
        Registries.ITEM_GROUPS.register(group, stones);
        RecipeSymbol[] ingredients = new RecipeSymbol[9];
        Arrays.fill(ingredients, new RecipeSymbol(group));
        ingredients[4] = new RecipeSymbol(Blocks.BLOCK_GOLD.getDefaultStack());
        recipes.addCustomRecipe(ID + ":workbench/statue",
            new RecipeEntryCraftingShaped(3, 3, ingredients, statue.getDefaultStack()));
        recipes.addCustomRecipe(ID + ":workbench/magical_chalk", new RecipeEntryCraftingShapeless(
            java.util.List.of(new RecipeSymbol(Items.AMMO_PEBBLE.getDefaultStack()),
                new RecipeSymbol(Items.LEATHER.getDefaultStack())), chalk.getDefaultStack()));
    }
}
