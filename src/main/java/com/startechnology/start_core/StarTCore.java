package com.startechnology.start_core;

import com.gregtechceu.gtceu.api.GTCEuAPI;
import com.gregtechceu.gtceu.api.data.DimensionMarker;
import com.gregtechceu.gtceu.api.data.chemical.material.event.MaterialEvent;
import com.gregtechceu.gtceu.api.data.chemical.material.event.MaterialRegistryEvent;
import com.gregtechceu.gtceu.api.data.chemical.material.event.PostMaterialEvent;
import com.gregtechceu.gtceu.api.machine.MachineDefinition;
import com.gregtechceu.gtceu.api.recipe.GTRecipeType;
import com.gregtechceu.gtceu.api.recipe.ParallelType;
import com.gregtechceu.gtceu.api.recipe.category.GTRecipeCategory;
import com.gregtechceu.gtceu.api.registry.registrate.GTRegistrate;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;
import com.startechnology.start_core.api.StarTCreativeTab;
import com.startechnology.start_core.data.StarTDimensionMarkers;
import com.startechnology.start_core.data.dimensional_finder.StarTDimensionalFinderData;
import com.startechnology.start_core.data.gcrops.StarTGCropData;
import com.startechnology.start_core.data.gcrops.StarTTraitData;
import com.startechnology.start_core.integration.sgjourney.StargateDimensionLock;
import com.startechnology.start_core.integration.sgjourney.StargateForming;
import com.startechnology.start_core.integration.ultimine.UltimineCreatePlugin;
import com.startechnology.start_core.integration.ultimine.UltimineFramedBlocksPlugin;
import com.startechnology.start_core.integration.xei.StarTMaterialInfoWidget;
import com.startechnology.start_core.item.StarTItems;
import com.startechnology.start_core.item.claw.StarTClawKeyMappings;
import com.startechnology.start_core.item.claw.StarTClawRecipes;
import com.startechnology.start_core.item.curios.LucinducerCurioItem;
import com.startechnology.start_core.lang.LangHandler;
import com.startechnology.start_core.machine.StarTMachines;
import com.startechnology.start_core.machine.abyssal_containment.StarTAbyssalContainmentMachine;
import com.startechnology.start_core.materials.StarTMaterials;
import com.startechnology.start_core.materials.modification.StarTLateMaterialModifications;
import com.startechnology.start_core.materials.modification.StarTMaterialModifications;
import com.startechnology.start_core.recipe.StarTParallelTypes;
import com.startechnology.start_core.recipe.StarTRecipeCategories;
import com.startechnology.start_core.recipe.StarTRecipeTypes;
import com.tterrag.registrate.providers.ProviderType;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import top.theillusivec4.curios.api.CuriosApi;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.ModContainer;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@SuppressWarnings("unused")
@Mod(StarTCore.MOD_ID)
public class StarTCore {

    public static final String MOD_ID = "start_core";
    public static final Logger LOGGER = LogManager.getLogger();
    public static final GTRegistrate START_REGISTRATE = GTRegistrate.create(StarTCore.MOD_ID);
    @SuppressWarnings("deprecation")
    public static final RandomSource RNG = RandomSource.createThreadSafe();

    public static ResourceLocation resourceLocation(String path) {
        return new ResourceLocation(StarTCore.MOD_ID, path);
    }

    public StarTCore(FMLJavaModLoadingContext context) {
        IEventBus modEventBus = context.getModEventBus();

        checkGTMCompatibility();

        StarTConfig.init();

        StarTTraitData.init();
        StarTGCropData.init();
        StarTDimensionalFinderData.init();

        StarTCreativeTab.init();
        StarTClawKeyMappings.init();
        START_REGISTRATE.creativeModeTab(() -> StarTCreativeTab.START_CORE);
        START_REGISTRATE.addDataGenerator(ProviderType.LANG, LangHandler::init);

        StarTClawRecipes.register(modEventBus);

        modEventBus.addListener(this::commonSetup);
        modEventBus.addListener(this::clientSetup);
        modEventBus.addListener(this::addMaterialRegistries);
        modEventBus.addListener(this::addMaterials);
        modEventBus.addListener(this::modifyMaterials);
        modEventBus.addGenericListener(GTRecipeType.class, this::registerRecipeTypes);
        modEventBus.addGenericListener(MachineDefinition.class, this::registerMachines);
        modEventBus.addGenericListener(GTRecipeCategory.class, this::registerRecipeCategories);
        modEventBus.addGenericListener(DimensionMarker.class, this::registerDimensionalMarkers);
        modEventBus.addGenericListener(ParallelType.class, this::registerParallelTypes);
        START_REGISTRATE.registerRegistrate();

        // Most other events are fired on Forge's bus.
        // If we want to use annotations to register event listeners,
        // we need to register our object like this!
        MinecraftForge.EVENT_BUS.register(this);

        if (ModList.get().isLoaded("sgjourney")) {
            MinecraftForge.EVENT_BUS.register(StargateDimensionLock.class);
            MinecraftForge.EVENT_BUS.register(StargateForming.class);
        }

        UltimineCreatePlugin.init();
        UltimineFramedBlocksPlugin.init();

        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> StarTCoreClient::init);
    }

    private void checkGTMCompatibility() {
        ModContainer gtceu = ModList.get().getModContainerById("gtceu").orElse(null);
        if (gtceu == null) {
            LOGGER.error("GTm is not installed! Please install it!");
            // let forge handle the crash
            return;
        }

        Object forkProperty = gtceu.getModInfo().getModProperties().get("isStarTFork");

        if (!Boolean.TRUE.equals(forkProperty)) {
            throw new IllegalStateException(
                    "StarT Core requires the StarT GTm fork to be installed! If your instance contains the regular GTm mod, please uninstall it!");
        }
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        StarTAbyssalContainmentMachine.init();
        CuriosApi.registerCurio(StarTItems.TOOL_DREAM_COPY_ITEM.asItem(), new LucinducerCurioItem());
    }

    private void clientSetup(final FMLClientSetupEvent event) {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> event.enqueueWork(StarTCoreClient::registerItemProperties));
    }

    // You MUST have this for custom materials.
    // Remember to register them not to GT's namespace, but your own.
    private void addMaterialRegistries(MaterialRegistryEvent event) {
        GTCEuAPI.materialManager.createRegistry(StarTCore.MOD_ID);
    }

    // As well as this.
    private void addMaterials(MaterialEvent event) {
        StarTMaterialModifications.register();
        StarTMaterials.register();

        StarTMaterialInfoWidget.init();
    }

    // This is optional, though.
    private void modifyMaterials(PostMaterialEvent event) {
        StarTLateMaterialModifications.register();
    }

    private void registerDimensionalMarkers(GTCEuAPI.RegisterEvent<ResourceLocation, DimensionMarker> event) {
        StarTDimensionMarkers.init();
    }

    private void registerRecipeTypes(GTCEuAPI.RegisterEvent<ResourceLocation, GTRecipeType> event) {
        // Modify Electric blast furnace to have two outputs
        GTRecipeTypes.BLAST_RECIPES.setMaxIOSize(3, 3, 3, 3);
        StarTRecipeTypes.init();
    }

    private void registerRecipeCategories(GTCEuAPI.RegisterEvent<ResourceLocation, GTRecipeCategory> event) {
        StarTRecipeCategories.init();
    }

    private void registerMachines(GTCEuAPI.RegisterEvent<ResourceLocation, MachineDefinition> event) {
        StarTMachines.init();
    }

    private void registerParallelTypes(GTCEuAPI.RegisterEvent<String, ParallelType> event) {
        StarTParallelTypes.init();
    }

    @SubscribeEvent
    public void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        LucinducerCurioItem.removeAllFor(event.getEntity());
    }

    @SubscribeEvent
    public void onPlayerClone(PlayerEvent.Clone event) {
        LucinducerCurioItem.removeAllFor(event.getOriginal());
        LucinducerCurioItem.removeAllFor(event.getEntity());
    }

    @SubscribeEvent
    public void onPlayerChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        LucinducerCurioItem.removeAllFor(event.getEntity());
    }
}
