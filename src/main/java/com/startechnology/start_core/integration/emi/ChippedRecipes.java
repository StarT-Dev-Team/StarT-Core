package com.startechnology.start_core.integration.emi;

import com.startechnology.start_core.StarTCore;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.render.EmiTexture;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.WidgetHolder;
import earth.terrarium.chipped.common.recipes.ChippedRecipe;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;

import java.util.List;

/**
 * Native EMI categories for Chipped's workbenches.
 */
public class ChippedRecipes {

    private static final List<String> WORKBENCHES = List.of("botanist_workbench", "glassblower", "carpenters_table",
            "loom_table", "mason_table", "alchemy_bench", "tinkering_table");

    public static void register(EmiRegistry registry) {
        for (String workbench : WORKBENCHES) {
            ResourceLocation id = new ResourceLocation("chipped", workbench);
            EmiStack icon = EmiStack.of(BuiltInRegistries.ITEM.get(id));
            EmiRecipeCategory category = new Category(id, icon);

            registry.addCategory(category);
            registry.addWorkstation(category, icon);
            addRecipes(registry, category);
        }
    }

    private static void addRecipes(EmiRegistry registry, EmiRecipeCategory category) {
        ResourceLocation workbench = category.getId();
        for (var recipe : registry.getRecipeManager().getRecipes()) {
            if (!(recipe instanceof ChippedRecipe chipped) ||
                    !workbench.equals(BuiltInRegistries.RECIPE_TYPE.getKey(recipe.getType())))
                continue;

            List<? extends HolderSet<Item>> tags = chipped.tags();
            for (int tag = 0; tag < tags.size(); tag++) {
                List<EmiStack> blocks = tags.get(tag).stream().map(Holder::value).map(EmiStack::of).toList();
                if (blocks.size() < 2) continue;

                EmiIngredient input = EmiIngredient.of(blocks);
                for (int from = 0, page = 0; from < blocks.size(); from += WorkbenchRecipe.PAGE_SIZE, page++) {
                    List<EmiStack> outputs = List
                            .copyOf(blocks.subList(from, Math.min(from + WorkbenchRecipe.PAGE_SIZE, blocks.size())));
                    ResourceLocation id = StarTCore.resourceLocation("/chipped/" + recipe.getId().getNamespace() + "/" +
                            recipe.getId().getPath() + "/" + tag + "/" + page);
                    registry.addRecipe(new WorkbenchRecipe(category, id, input, outputs));
                }
            }
        }
    }

    private static class Category extends EmiRecipeCategory {

        private Category(ResourceLocation id, EmiStack icon) {
            super(id, icon);
        }

        @Override
        public Component getName() {
            return Component.translatable("container.chipped." + id.getPath());
        }
    }

    private record WorkbenchRecipe(EmiRecipeCategory category, ResourceLocation id, EmiIngredient input,
                                   List<EmiStack> outputs)
            implements EmiRecipe {

        private static final int COLUMNS = 8;
        private static final int PAGE_SIZE = COLUMNS * 5;
        private static final int SLOT = 18;
        private static final int GRID_Y = SLOT + 4;

        @Override
        public EmiRecipeCategory getCategory() {
            return category;
        }

        @Override
        public ResourceLocation getId() {
            return id;
        }

        @Override
        public List<EmiIngredient> getInputs() {
            return List.of(input);
        }

        @Override
        public List<EmiStack> getOutputs() {
            return outputs;
        }

        @Override
        public int getDisplayWidth() {
            return COLUMNS * SLOT;
        }

        @Override
        public int getDisplayHeight() {
            return GRID_Y + (outputs.size() + COLUMNS - 1) / COLUMNS * SLOT;
        }

        @Override
        public boolean supportsRecipeTree() {
            return false;
        }

        @Override
        public void addWidgets(WidgetHolder widgets) {
            widgets.addSlot(input, 0, 0);
            widgets.addTexture(EmiTexture.EMPTY_ARROW, SLOT + 4, 0);
            for (int i = 0; i < outputs.size(); i++) {
                widgets.addSlot(outputs.get(i), i % COLUMNS * SLOT, GRID_Y + i / COLUMNS * SLOT).recipeContext(this);
            }
        }
    }
}
