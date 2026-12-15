package zone.bonker.snowball_fight.datagen;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import zone.bonker.snowball_fight.SnowballFight;

import java.util.concurrent.CompletableFuture;

//? if >=26.3
import net.neoforged.neoforge.data.event.GatherDataRegistryEntriesEvent;

@EventBusSubscriber(modid = SnowballFight.MODID)
public class Datagen {
    //? if <=1.21.1 {
    /*@SubscribeEvent
    public static void gatherData(GatherDataEvent event) {
        gatherData(event.includeClient(), event.includeServer(), event.getGenerator(), event.getGenerator().getPackOutput(), event.getLookupProvider());
    }
     *///? elif <26.4 {
    @SubscribeEvent
    public static void gatherData(GatherDataEvent.Client event) {
        //? if <26.3
        //gatherData(true, true, event.getGenerator(), event.getGenerator().getPackOutput(), event.getLookupProvider());
        //? else
        gatherData(true, true, event.getGenerator(), event.getGenerator().getPackOutput(), event.getWorldLookupProvider());
    }
    //?}

    //? if < 26.4 {
    private static void gatherData(boolean includeClient, boolean includeServer,
                                   DataGenerator generator, PackOutput packOutput,
                                   CompletableFuture<HolderLookup.Provider> lookupProvider) {
        generator.addProvider(includeServer, new GLMs(packOutput, lookupProvider));

        //? if <=1.21.1 {
        /*generator.addProvider(includeServer, new Recipes(packOutput, lookupProvider));
        *///?} elif <26.3 {
        /*generator.addProvider(includeServer, new Recipes.Runner(packOutput, lookupProvider));
        *///?}
    }
    //?} else {
    /*@SubscribeEvent
    public static void gatherData(GatherDataEvent.Client event) {
        event.addProvider(GLMs::new);
    }
    *///?}

    //? if >=26.3 {
    @SubscribeEvent
    static void onGatherRegistries(GatherDataRegistryEntriesEvent event) {
        event.gatherFor("minecraft", SnowballFight.MODID).recipe(Recipes::new);
    }
    //?}
}
