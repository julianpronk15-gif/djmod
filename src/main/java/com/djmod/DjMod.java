package com.djmod;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.CreativeModeTabs;

public class DjMod implements ModInitializer {
    public static final String MOD_ID = "djmod";

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        ModSounds.init();
        ModItems.init();
        ModBlocks.init();
        ModBlockEntities.init();

        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.FUNCTIONAL_BLOCKS).register(e -> {
            e.accept(ModBlocks.POWER_OUTLET);
            e.accept(ModBlocks.RACK);
            e.accept(ModBlocks.SPEAKER);
            e.accept(ModBlocks.LAMP);
            e.accept(ModBlocks.DJ_MIXER_BASIC);
            e.accept(ModBlocks.DJ_MIXER_CLUB);
            e.accept(ModBlocks.DJ_MIXER_PRO);
            e.accept(ModBlocks.LIGHT_MIXER_BASIC);
            e.accept(ModBlocks.LIGHT_MIXER_PRO);
            e.accept(ModBlocks.KASSA);
            e.accept(ModBlocks.SHOP);
            e.accept(ModItems.POWER_CABLE);
            e.accept(ModItems.XLR_CABLE);
            e.accept(ModItems.COIN);
        });
    }
}
