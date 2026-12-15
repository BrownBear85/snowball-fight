package zone.bonker.snowball_fight.datagen;

import net.minecraft.advancements.Advancement;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Recipe;
import zone.bonker.snowball_fight.SnowballFight;

import java.util.concurrent.CompletableFuture;

//? if <=1.21.1 {
/*import net.minecraft.data.PackOutput;
import java.util.concurrent.CompletableFuture;

import static net.minecraft.data.recipes.ShapedRecipeBuilder.shaped;
import static net.minecraft.data.recipes.ShapelessRecipeBuilder.shapeless;
*///?}

class Recipes extends RecipeProvider {
    //? if <=1.21.1 {
    /*Recipes(PackOutput packOutput, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(packOutput, lookupProvider);
    }
    *///?} elif <26.3 {
    /*Recipes(HolderLookup.Provider registries, RecipeOutput output) {
        super(registries, output);
    }
    *///?} else {
    Recipes(BootstrapContext<Recipe<?>> recipeOutput, BootstrapContext<Advancement> advancementOutput) {
        super(recipeOutput, advancementOutput);
    }
    //?}

    //? if <=1.21.1 {
    /*@Override
    protected void buildRecipes(RecipeOutput output) {
    *///?} else {
    @Override
    protected void buildRecipes() {
    //?}

        shapeless(RecipeCategory.COMBAT, SnowballFight.ICY_SNOWBALL)
                .requires(Items.SNOWBALL)
                .requires(SnowballFight.ICE_SHARD)
                .unlockedBy("has_snowball", has(Items.SNOWBALL))
                .unlockedBy("has_ice_shard", has(SnowballFight.ICE_SHARD.get()))
                .save(output);

        shaped(RecipeCategory.COMBAT, SnowballFight.SNOWBALL_LAUNCHER)
                .pattern("SIC")
                .pattern("  I")
                .define('S', Items.SNOW_BLOCK)
                .define('I', Items.IRON_INGOT)
                .define('C', Items.CROSSBOW)
                .unlockedBy("has_snowball", has(Items.SNOWBALL))
                .unlockedBy("has_snow_block", has(Items.SNOW_BLOCK))
                .save(output);

        shapeless(RecipeCategory.MISC, Items.ICE)
                .requires(SnowballFight.ICE_SHARD, 9)
                .unlockedBy("has_ice_shard", has(SnowballFight.ICE_SHARD.get()))
                .save(output, "snowball_fight:ice_from_ice_shards");

        shaped(RecipeCategory.MISC, Items.SNOW, 16)
                .pattern("##")
                .define('#', Items.SNOW_BLOCK)
                .unlockedBy("has_snowball", has(Items.SNOWBALL))
                .unlockedBy("has_snow_block", has(Items.SNOW_BLOCK))
                .save(output);

        shaped(RecipeCategory.MISC, Items.SNOW_BLOCK, 1)
                .pattern("###")
                .pattern("###")
                .pattern("###")
                .define('#', Items.SNOWBALL)
                .unlockedBy("has_snowball", has(Items.SNOWBALL))
                .save(output);
    }

    //? if >1.21.1 <26.3 {
    /*static class Runner extends RecipeProvider.Runner {
        protected Runner(PackOutput packOutput, CompletableFuture<HolderLookup.Provider> lookupProvider) {
            super(packOutput, lookupProvider);
        }

        @Override
        protected RecipeProvider createRecipeProvider(HolderLookup.Provider registries, RecipeOutput output) {
            return new Recipes(registries, output);
        }

        @Override
        public String getName() {
            return "Snowball Fight recipes";
        }
    }
    *///?}
}
