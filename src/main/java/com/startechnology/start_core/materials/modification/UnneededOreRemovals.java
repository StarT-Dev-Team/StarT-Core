package com.startechnology.start_core.materials.modification;

import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.data.chemical.material.properties.PropertyKey;
import com.gregtechceu.gtceu.api.registry.GTRegistries;
import com.startechnology.start_core.StarTCore;

import static com.gregtechceu.gtceu.common.data.GTMaterials.*;

public class UnneededOreRemovals {

    public static void register() {
        removeUnneededOres();
    }

    private static void removeUnneededOres() {
        removeOreProperty(Almandine);
        removeOreProperty(Aluminium);
        removeOreProperty(Alunite);
        removeOreProperty(Amethyst);
        removeOreProperty(Asbestos);
        removeOreProperty(BasalticMineralSand);
        removeOreProperty(Bentonite);
        removeOreProperty(CassiteriteSand);
        removeOreProperty(Chalcocite);
        removeOreProperty(Cinnabar);
        removeOreProperty(Cobalt);
        removeOreProperty(Diatomite);
        removeOreProperty(FullersEarth);
        removeOreProperty(GarnetRed);
        removeOreProperty(GarnetSand);
        removeOreProperty(GarnetYellow);
        removeOreProperty(Garnierite);
        removeOreProperty(GlauconiteSand);
        removeOreProperty(Goethite);
        removeOreProperty(GraniticMineralSand);
        removeOreProperty(Graphite);
        removeOreProperty(Grossular);
        removeOreProperty(Hematite);
        removeOreProperty(Kyanite);
        removeOreProperty(Lapis);
        removeOreProperty(Lazurite);
        removeOreProperty(Lead);
        removeOreProperty(Limonite);
        removeOreProperty(Lithium);
        removeOreProperty(Malachite);
        removeOreProperty(Mica);
        removeOreProperty(Molybdenum);
        removeOreProperty(Neodymium);
        removeOreProperty(NetherQuartz);
        removeOreProperty(Nickel);
        removeOreProperty(Oilsands);
        removeOreProperty(Olivine);
        removeOreProperty(Opal);
        removeOreProperty(Palladium);
        removeOreProperty(Platinum);
        removeOreProperty(Powellite);
        removeOreProperty(Pyrite);
        removeOreProperty(Pyrope);
        removeOreProperty(Redstone);
        removeOreProperty(Soapstone);
        removeOreProperty(Spodumene);
        removeOreProperty(Sulfur);
        removeOreProperty(Talc);
        removeOreProperty(Tetrahedrite);
        removeOreProperty(TricalciumPhosphate);
        removeOreProperty(Trona);
        removeOreProperty(Uraninite);
        removeOreProperty(Wulfenite);
        removeOreProperty(Zeolite);
    }

    private static void removeOreProperty(Material material) {
        if (material.hasProperty(PropertyKey.ORE)) {
            material.removeProperty(PropertyKey.ORE);
            GTRegistries.ORE_VEINS.forEach(vein -> {

            });

            StarTCore.LOGGER.debug("Removed ore property from material {}", material.toString());
        } else {
            StarTCore.LOGGER.info("Failed to remove ore property from {}, material does not have the property",
                    material.toString());
        }
    }
}
