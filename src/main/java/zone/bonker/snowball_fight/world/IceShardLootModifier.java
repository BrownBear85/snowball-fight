package zone.bonker.snowball_fight.world;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.AnyOfCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Stream;

public class IceShardLootModifier extends LootModifier {
    public static final MapCodec<IceShardLootModifier> CODEC = RecordCodecBuilder.mapCodec(inst -> codecStart(inst).and(
            inst.group(
                    BuiltInRegistries.ITEM.byNameCodec().fieldOf("item").forGetter(m -> m.item),
                    Codec.INT.fieldOf("maxRoll").forGetter(m -> m.maxRoll)
            )).apply(inst, IceShardLootModifier::new)
    );

    private final Item item;
    private final int maxRoll;

    //? if <=1.21.11 {
    /*public IceShardLootModifier(LootItemCondition[] conditionsIn, Item item, int maxRoll) {
        super(conditionsIn);
        this.item = item;
        this.maxRoll = maxRoll;
    }
    *///?} elif <26.3 {
    /*public IceShardLootModifier(LootItemCondition[] conditionsIn, int priority, Item item, int maxRoll) {
        super(conditionsIn, priority);
        this.item = item;
        this.maxRoll = maxRoll;
    }
    *///?} else {
    public IceShardLootModifier(Optional<Holder<LootItemCondition>> condition, int priority, Item item, int maxRoll) {
        super(condition, priority);
        this.item = item;
        this.maxRoll = maxRoll;
    }
    //?}

    @Override
    protected @NotNull ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> generatedLoot, LootContext context) {
        if (generatedLoot.isEmpty()) {
            generatedLoot.add(new ItemStack(item, context.getRandom().nextInt(1, maxRoll + 1)));
        }
        return generatedLoot;
    }

    @Override
    public MapCodec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }
}
