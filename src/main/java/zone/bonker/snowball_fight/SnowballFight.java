package zone.bonker.snowball_fight;

import com.mojang.serialization.Codec;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Snowball;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import zone.bonker.snowball_fight.behavior.BehaviorChanges;
import zone.bonker.snowball_fight.world.IceShardLootModifier;
import zone.bonker.snowball_fight.world.SnowballLauncherItem;

@Mod(SnowballFight.MODID)
public class SnowballFight {
    public static final String MODID = "snowball_fight";

    // items
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MODID);

    public static final RegistryObject<Item> ICE_SHARD =
            ITEMS.register("ice_shard", () -> new Item(new Item.Properties()));

    public static final RegistryObject<SnowballItem> ICY_SNOWBALL =
            ITEMS.register("icy_snowball", () -> new SnowballItem(new Item.Properties()));

    public static final RegistryObject<SnowballLauncherItem> SNOWBALL_LAUNCHER = ITEMS.register("snowball_launcher",
            () -> new SnowballLauncherItem(new Item.Properties().stacksTo(1)));

    // glms

    private static final DeferredRegister<Codec<? extends IGlobalLootModifier>> GLM_SERIALIZERS =
            DeferredRegister.create(ForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, MODID);

    static {
        GLM_SERIALIZERS.register("ice_shards", () -> IceShardLootModifier.CODEC);
    }

    // tags
    public static final TagKey<Item> SNOWBALL_LAUNCHER_AMMO = TagKey.create(Registries.ITEM, id("is_snowball_launcher_ammo"));

    public static final TagKey<Block> SNOWBALL_FIGHTER_SPAWN_BLOCKS = TagKey.create(Registries.BLOCK, id("snowball_fighter_spawn_blocks"));

    public static final TagKey<EntityType<?>> ALWAYS_SPAWNS_WITH_LAUNCHER = TagKey.create(Registries.ENTITY_TYPE, id("always_spawns_with_launcher"));
    public static final TagKey<EntityType<?>> ALWAYS_SPAWNS_WITH_ICY_SNOWBALL = TagKey.create(Registries.ENTITY_TYPE, id("always_spawns_with_icy_snowball"));

    public SnowballFight() {
        ModLoadingContext.get().registerConfig(ModConfig.Type.SERVER, Config.serverSpec);

        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();

        modEventBus.addListener(this::commonSetup);
        modEventBus.addListener(this::buildTabs);

        ITEMS.register(modEventBus);
        GLM_SERIALIZERS.register(modEventBus);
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

    public static ResourceLocation id(String path) {
        return new ResourceLocation(MODID, path);
    }

    public static Snowball snowball(Level level, LivingEntity entity) {
         return new Snowball(level, entity);
    }
}