package com.cayadev.barrelworks.client.jei;

import com.cayadev.barrelworks.Barrelworks;
import com.cayadev.barrelworks.bench.Workbench;
import com.cayadev.barrelworks.block.ModBlocks;
import com.cayadev.barrelworks.core.Bench;
import com.cayadev.barrelworks.core.Bench.Cost;
import com.cayadev.barrelworks.core.Bench.Recipe;
import java.util.List;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;
import mezz.jei.api.recipe.types.IRecipeType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

/** Silah tezgâhının tarifleri JEI'de: solda malzemeler, sağda çıkan, altta gereken kademe. */
public final class BenchCategory extends AbstractRecipeCategory<Recipe> {
    public static final IRecipeType<Recipe> TYPE = IRecipeType.create(Barrelworks.id("gun_bench"), Recipe.class);
    private static final int COLUMNS = 4;
    private static final int SLOT = 18;
    private static final int ROWS = (Bench.all().stream().mapToInt(recipe -> recipe.costs().size()).max().orElse(1) + COLUMNS - 1) / COLUMNS;
    private static final int W = 142;
    private static final int H = ROWS * SLOT + 14;

    BenchCategory(IGuiHelper gui) {
        super(TYPE, Component.translatable("block.barrelworks.gun_bench"), gui.createDrawableItemLike(ModBlocks.GUN_BENCH.get()), W, H);
    }

    private static List<ItemStack> stacks(Cost cost) {
        if (!cost.item().startsWith("#")) {
            return List.of(new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.parse(cost.item())), cost.count()));
        }
        var matches = Workbench.matches(cost.item());
        return BuiltInRegistries.ITEM.stream().map(item -> new ItemStack(item, cost.count())).filter(matches).toList();
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, Recipe recipe, IFocusGroup focuses) {
        for (int i = 0; i < recipe.costs().size(); i++) {
            builder.addInputSlot(1 + i % COLUMNS * SLOT, 1 + i / COLUMNS * SLOT).setStandardSlotBackground().addItemStacks(stacks(recipe.costs().get(i)));
        }
        builder.addOutputSlot(W - 22, ROWS * SLOT / 2 - 8).setOutputSlotBackground().add(Workbench.result(recipe));
    }

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder builder, Recipe recipe, IFocusGroup focuses) {
        builder.addRecipeArrow().setPosition(COLUMNS * SLOT + 12, ROWS * SLOT / 2 - 8);
        builder.addText(Component.translatable("barrelworks.bench.tier", recipe.tier()), W, 10).setPosition(1, H - 10).setColor(0xFF606060);
    }

    @Override
    public Identifier getIdentifier(Recipe recipe) {
        return Barrelworks.id("bench/" + recipe.id());
    }
}
