package zone.bonker.snowball_fight.datagen;

import net.minecraft.data.PackOutput;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.loot.predicates.*;
import net.minecraftforge.common.data.GlobalLootModifierProvider;
import zone.bonker.snowball_fight.SnowballFight;
import zone.bonker.snowball_fight.world.IceShardLootModifier;

class GLMs extends GlobalLootModifierProvider {
    public GLMs(PackOutput packOutput) {
        super(packOutput, SnowballFight.MODID);
    }

    @Override
    protected void start() {
        var conditionField = new LootItemCondition[]{iceCondition()};
        add("ice_shards", new IceShardLootModifier(conditionField, SnowballFight.ICE_SHARD.get(), 4));
    }

    private LootItemCondition iceCondition() {
        return AnyOfCondition.anyOf(
                new LootItemBlockStatePropertyCondition.Builder(Blocks.ICE),
                new LootItemBlockStatePropertyCondition.Builder(Blocks.PACKED_ICE),
                new LootItemBlockStatePropertyCondition.Builder(Blocks.BLUE_ICE)
        ).build();
    }
}
