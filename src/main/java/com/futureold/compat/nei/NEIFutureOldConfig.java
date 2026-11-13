package com.futureold.compat.nei;

import net.minecraft.item.ItemStack;

import com.futureold.Tags;
import com.futureold.content.Refs;

import codechicken.nei.api.API;
import codechicken.nei.api.IConfigureNEI;
import codechicken.nei.recipe.TemplateRecipeHandler;

/**
 * The mod's NEI plugin, found by NEI by its name (NEI*Config): recipe tabs for the workstations whose recipes are the
 * mod's own (the crafting table's and the furnace's NEI shows itself). The tabs' looks — compat/Nei.
 */
public class NEIFutureOldConfig implements IConfigureNEI {

    @Override
    public void loadConfig() {
        handler(new StonecuttingHandler(), "futureold:stonecutter:0");
        handler(new SmithingHandler(), "futureold:cube_28:5");
        handler(new CookingHandler.Blasting(), "futureold:blast_furnace:0");
        handler(new CookingHandler.Smoking(), "futureold:smoker:0");
        handler(new CampfireHandler(), "futureold:campfire:0", "futureold:soul_campfire:0");
        handler(new LoomHandler(), "futureold:loom:0");
        handler(new GrindstoneHandler(), "futureold:grindstone:0");
        handler(new MobDropsHandler());
        handler(new BarteringHandler(), "futureold:piglin_spawn_egg:0");
        // the crafting table's (handler "crafting", whose catalyst the crafter is too) and the brewing stand's
        handler(new CraftingExtrasHandler(), "futureold:crafter:0");
        // NEI has found vanilla's brewing before it loads plugins
        LingeringBrewingHandler.addRecipes();
        handler(new LingeringBrewingHandler());
        // the bundle's tooltip with its items (client/BundleClient)
        codechicken.nei.guihook.GuiContainerManager.addTooltipHandler(new BundleTooltipHandler());
    }

    private static void handler(TemplateRecipeHandler h, String... stations) {
        API.registerRecipeHandler(h);
        API.registerUsageHandler(h);
        for (String s : stations) {
            ItemStack station = Refs.stack(s, 1);
            if (station != null) {
                API.addRecipeCatalyst(station, h.getOverlayIdentifier());
            }
        }
    }

    @Override
    public String getName() {
        return Tags.MOD_NAME;
    }

    @Override
    public String getVersion() {
        return Tags.VERSION;
    }
}
