package zone.bonker.snowball_fight;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import zone.bonker.snowball_fight.behavior.BehaviorChanges;
import zone.bonker.snowball_fight.world.IceShardLootModifier;
import zone.bonker.snowball_fight.world.SnowballLauncherItem;

import java.util.function.Supplier;

//? if >=1.21.11 {
import net.minecraft.world.entity.projectile.throwableitemprojectile.Snowball;
//?} else {
/*import net.minecraft.world.entity.projectile.Snowball;
*///?}

//? if >=26.4 {
/*import zone.bonker.snowball_fight.client.ClientEvents;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperty;
 *///?}

@Mod(SnowballFight.MODID)
public class SnowballFight {
    public static final String MODID = "snowball_fight";
    public static final String VERSION = /*$ mod_version*/"1.1";
    public static final String MINECRAFT = /*$ minecraft*/"26.3";

    public static final Logger LOGGER = LoggerFactory.getLogger(MODID);

    // items
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MODID);

    public static final DeferredItem<Item> ICE_SHARD = ITEMS.registerItem("ice_shard", Item::new);

    public static final DeferredItem<SnowballItem> ICY_SNOWBALL = ITEMS.registerItem("icy_snowball", SnowballItem::new);

    public static final DeferredItem<SnowballLauncherItem> SNOWBALL_LAUNCHER = ITEMS.registerItem("snowball_launcher",
            props -> new SnowballLauncherItem(props.stacksTo(1)));

    // glms

    private static final DeferredRegister<MapCodec<? extends IGlobalLootModifier>> GLM_SERIALIZERS =
            DeferredRegister.create(NeoForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, MODID);

    public static final Supplier<MapCodec<IceShardLootModifier>> ICE_SHARD_GLM =
            GLM_SERIALIZERS.register("ice_shards", () -> IceShardLootModifier.CODEC);

    // components

    private static final DeferredRegister.DataComponents DATA_COMPONENT_TYPES =
            DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, MODID);

    public static final Supplier<DataComponentType<Integer>> LAUNCHER_AMMO_COUNT =
            DATA_COMPONENT_TYPES.registerComponentType("ammo_count", builder -> builder
                    .persistent(Codec.INT)
                    .networkSynchronized(ByteBufCodecs.VAR_INT));

    public static final Supplier<DataComponentType<Item>> LAUNCHER_AMMO_TYPE =
            DATA_COMPONENT_TYPES.registerComponentType("ammo_type", builder -> builder
                    .persistent(BuiltInRegistries.ITEM.byNameCodec()));

    //? if >=26.4 {
    /*private static final DeferredRegister<MapCodec<? extends RangeSelectItemModelProperty>> RANGE_SELECT_PROPERTIES =
            DeferredRegister.create(ClientRegistries.RANGE_SELECT_ITEM_MODEL_PROPERTY_TYPE, MODID);

    static {
        RANGE_SELECT_PROPERTIES.register("loaded", () -> ClientEvents.LAUNCHER_LOADED_CODEC);
    }
    *///?}

    // tags
    public static final TagKey<Item> SNOWBALL_LAUNCHER_AMMO = TagKey.create(Registries.ITEM, id("is_snowball_launcher_ammo"));

    public static final TagKey<Block> SNOWBALL_FIGHTER_SPAWN_BLOCKS = TagKey.create(Registries.BLOCK, id("snowball_fighter_spawn_blocks"));

    public static final TagKey<EntityType<?>> ALWAYS_SPAWNS_WITH_LAUNCHER = TagKey.create(Registries.ENTITY_TYPE, id("always_spawns_with_launcher"));
    public static final TagKey<EntityType<?>> ALWAYS_SPAWNS_WITH_ICY_SNOWBALL = TagKey.create(Registries.ENTITY_TYPE, id("always_spawns_with_icy_snowball"));

    public SnowballFight(IEventBus modEventBus, ModContainer modContainer) {
        //? if >=26.3
        modContainer.registerConfig(ModConfig.Type.SYNCED, Config.serverSpec);
        //? else
        //modContainer.registerConfig(ModConfig.Type.SERVER, Config.serverSpec);

        modEventBus.addListener(this::commonSetup);
        modEventBus.addListener(this::buildTabs);

        ITEMS.register(modEventBus);
        GLM_SERIALIZERS.register(modEventBus);
        DATA_COMPONENT_TYPES.register(modEventBus);
        //? if >=26.4
        //RANGE_SELECT_PROPERTIES.register(modEventBus);
    }

    // events

    private void commonSetup(final FMLCommonSetupEvent event) {
        BehaviorChanges.init();
    }

    private void buildTabs(final BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey().equals(CreativeModeTabs.INGREDIENTS)) {
            event.accept(ICE_SHARD);
        }
        if (event.getTabKey().equals(CreativeModeTabs.COMBAT)) {
            event.accept(SNOWBALL_LAUNCHER);
            event.accept(ICY_SNOWBALL);
        }
    }

    // methods

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MODID, path);
    }

    public static Snowball snowball(Level level, LivingEntity entity) {
        //? if <=1.21.1
         //return new Snowball(level, entity);
        //? else
        return new Snowball(level, entity, new ItemStack(Items.SNOWBALL));
    }
}