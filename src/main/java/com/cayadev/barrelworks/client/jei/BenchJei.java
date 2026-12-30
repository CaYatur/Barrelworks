package com.cayadev.barrelworks.client.jei;

import com.cayadev.barrelworks.Barrelworks;
import com.cayadev.barrelworks.bench.Workbench;
import com.cayadev.barrelworks.block.ModBlocks;
import com.cayadev.barrelworks.core.Bench;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.resources.Identifier;

/** JEI eklentisi. JEI kurulu değilse bu sınıf hiç yüklenmez. */
@JeiPlugin
public final class BenchJei implements IModPlugin {
    private static IJeiRuntime runtime;

    @Override
    public Identifier getPluginUid() {
        return Barrelworks.id("jei");
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        registration.addRecipeCategories(new BenchCategory(registration.getJeiHelpers().getGuiHelper()));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        registration.addRecipes(BenchCategory.TYPE, Bench.all().stream().filter(Workbench::allowed).toList());
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addCraftingStation(BenchCategory.TYPE, ModBlocks.GUN_BENCH.get());
    }

    @Override
    public void onRuntimeAvailable(IJeiRuntime now) {
        runtime = now;
    }

    @Override
    public void onRuntimeUnavailable() {
        runtime = null;
    }

    /** Denemeler için; JEI hazır değilse null. */
    public static IJeiRuntime runtime() {
        return runtime;
    }
}
