package zone.bonker.snowball_fight.datagen;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.PackOutput;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.loot.predicates.*;
import net.neoforged.neoforge.common.data.GlobalLootModifierProvider;
import zone.bonker.snowball_fight.SnowballFight;
import zone.bonker.snowball_fight.world.IceShardLootModifier;

import java.util.Optional;
import java.util.concurrent.CompletableFuture;

class GLMs extends GlobalLootModifierProvider {
    public GLMs(PackOutput packOutput, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        //? if <26.4
        super(packOutput, lookupProvider, SnowballFight.MODID);
        //? else
        //super(packOutput, lookupProvider);
    }

    @Override
    protected void start() {
        //? if < 26.3
        //var conditionField = new LootItemCondition[]{iceCondition()};
        //? else
        var conditionField = Optional.of(Holder.direct(iceCondition()));

        //? if <=1.21.11
        //add("ice_shards", new IceShardLootModifier(conditionField, SnowballFight.ICE_SHARD.get(), 4));
        //? else
        add("ice_shards", new IceShardLootModifier(conditionField, 1000, SnowballFight.ICE_SHARD.get(), 4));
    }

    private LootItemCondition iceCondition() {
        //? if >=26.3 {
        return AnyOfCondition.anyOf(
                MatchBlock.blockMatches(registries.lookupOrThrow(Registries.BLOCK), Blocks.ICE),
                MatchBlock.blockMatches(registries.lookupOrThrow(Registries.BLOCK), Blocks.PACKED_ICE),
                MatchBlock.blockMatches(registries.lookupOrThrow(Registries.BLOCK), Blocks.BLUE_ICE)
        ).build();
        //? } else {
        /*return AnyOfCondition.anyOf(
                new LootItemBlockStatePropertyCondition.Builder(Blocks.ICE),
                new LootItemBlockStatePropertyCondition.Builder(Blocks.PACKED_ICE),
                new LootItemBlockStatePropertyCondition.Builder(Blocks.BLUE_ICE)
        ).build();
        *///?}
    }
}
