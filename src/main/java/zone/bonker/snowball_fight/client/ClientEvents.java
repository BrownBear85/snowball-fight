package zone.bonker.snowball_fight.client;

import net.minecraft.client.renderer.entity.SnowGolemRenderer;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

import zone.bonker.snowball_fight.SnowballFight;
import zone.bonker.snowball_fight.Config;
import zone.bonker.snowball_fight.world.SnowballLauncherItem;

//? if <= 1.21.1 {
/*import net.minecraft.client.renderer.item.ItemProperties;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
*///?} else {
import com.mojang.serialization.MapCodec;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemStack;
import net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperty;
import org.jspecify.annotations.Nullable;
 //?}

//? if >= 26.2
import net.minecraft.world.entity.EntityTypes;
//? else
//import net.minecraft.world.entity.EntityType;

//? if >=1.21.11 <26.4
import net.neoforged.neoforge.client.event.RegisterRangeSelectItemModelPropertyEvent;

@EventBusSubscriber(modid = SnowballFight.MODID, value = Dist.CLIENT)
public class ClientEvents {
    //? if <= 1.21.1 {
    /*@SubscribeEvent
    public static void clientSetup(final FMLClientSetupEvent event) {
        ItemProperties.register(SnowballFight.SNOWBALL_LAUNCHER.get(),
                SnowballFight.id("loaded"),
                (stack, level, entity, seed) -> {
                    if (entity != null && entity.getType() != EntityTypes.PLAYER) return 0.5F;
                    int ammo = SnowballLauncherItem.getAmmo(stack);
                    if (ammo == 0) return 0;
                    if (ammo == 1) return 0.001F;
                    if (ammo == Config.getLauncherAmmoSize()) return 1;
                    return ammo / (float) Config.getLauncherAmmoSize();
                });
    }
    *///?} else {
    private static final RangeSelectItemModelProperty LAUNCHER_LOADED = new RangeSelectItemModelProperty() {
        @Override
        public float get(ItemStack stack, @Nullable ClientLevel level, @Nullable ItemOwner entity, int seed) {
            int ammo = SnowballLauncherItem.getAmmo(stack);
            if (ammo == 0) return 0;
            if (ammo == 1) return 0.001F;
            if (ammo == Config.getLauncherAmmoSize()) return 1;
            return ammo / (float) Config.getLauncherAmmoSize();
        }

        @Override
        public MapCodec<? extends RangeSelectItemModelProperty> type() {
            return LAUNCHER_LOADED_CODEC;
        }
    };

    public static final MapCodec<RangeSelectItemModelProperty> LAUNCHER_LOADED_CODEC = MapCodec.unit(LAUNCHER_LOADED);

    //? if <26.4 {
    @SubscribeEvent
    public static void registerRangeProperties(final RegisterRangeSelectItemModelPropertyEvent event) {
        event.register(SnowballFight.id("loaded"), LAUNCHER_LOADED_CODEC);
    }
     //?}

    //?}

    @SubscribeEvent
    public static void addRenderLayers(final EntityRenderersEvent.AddLayers event) {
        SnowGolemRenderer renderer = event.getRenderer(EntityTypes.SNOW_GOLEM);
        if (renderer == null) {
            return;
        }

        //? if <=1.21.1
        //renderer.addLayer(new SnowGolemItemLayer(renderer, event.getContext().getItemInHandRenderer()));
    }
}
