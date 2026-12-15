package zone.bonker.snowball_fight.datagen;

import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.world.item.Items;
import zone.bonker.snowball_fight.SnowballFight;

import java.util.function.Consumer;

import static net.minecraft.data.recipes.ShapedRecipeBuilder.shaped;
import static net.minecraft.data.recipes.ShapelessRecipeBuilder.shapeless;

class Recipes extends RecipeProvider {
    Recipes(PackOutput packOutput) {
        super(packOutput);
    }

    @Override
    protected void buildRecipes(Consumer<FinishedRecipe> output) {
        shapeless(RecipeCategory.COMBAT, SnowballFight.ICY_SNOWBALL.get())
                .requires(Items.SNOWBALL)
                .requires(SnowballFight.ICE_SHARD.get())
                .unlockedBy("has_snowball", has(Items.SNOWBALL))
                .unlockedBy("has_ice_shard", has(SnowballFight.ICE_SHARD.get()))
                .save(output);

        shaped(RecipeCategory.COMBAT, SnowballFight.SNOWBALL_LAUNCHER.get())
                .pattern("SIC")
                .pattern("  I")
                .define('S', Items.SNOW_BLOCK)
                .define('I', Items.IRON_INGOT)
                .define('C', Items.CROSSBOW)
                .unlockedBy("has_snowball", has(Items.SNOWBALL))
                .unlockedBy("has_snow_block", has(Items.SNOW_BLOCK))
                .save(output);

        shapeless(RecipeCategory.MISC, Items.ICE)
                .requires(SnowballFight.ICE_SHARD.get(), 9)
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
}
