package zone.bonker.snowball_fight.datagen;

import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.minecraftforge.data.event.GatherDataEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import zone.bonker.snowball_fight.SnowballFight;

@Mod.EventBusSubscriber(modid = SnowballFight.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class Datagen {
    @SubscribeEvent
    public static void gatherData(GatherDataEvent event) {
        gatherData(event.includeClient(), event.includeServer(), event.getGenerator(), event.getGenerator().getPackOutput());
    }

    private static void gatherData(boolean includeClient, boolean includeServer,
                                   DataGenerator generator, PackOutput packOutput) {
        generator.addProvider(includeServer, new GLMs(packOutput));
        generator.addProvider(includeServer, new Recipes(packOutput));
    }
}
