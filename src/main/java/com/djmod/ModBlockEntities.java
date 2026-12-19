package com.djmod;

import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.entity.BlockEntityType;

public final class ModBlockEntities {
    public static final BlockEntityType<NodeBlockEntity> NODE = Registry.register(
            BuiltInRegistries.BLOCK_ENTITY_TYPE, DjMod.id("node"),
            FabricBlockEntityTypeBuilder.create(NodeBlockEntity::new,
                    ModBlocks.POWER_OUTLET, ModBlocks.RACK, ModBlocks.SPEAKER, ModBlocks.LAMP).build());

    public static final BlockEntityType<DjMixerBlockEntity> DJ_MIXER = Registry.register(
            BuiltInRegistries.BLOCK_ENTITY_TYPE, DjMod.id("dj_mixer"),
            FabricBlockEntityTypeBuilder.create(DjMixerBlockEntity::new,
                    ModBlocks.DJ_MIXER_BASIC, ModBlocks.DJ_MIXER_CLUB, ModBlocks.DJ_MIXER_PRO).build());

    public static final BlockEntityType<LightMixerBlockEntity> LIGHT_MIXER = Registry.register(
            BuiltInRegistries.BLOCK_ENTITY_TYPE, DjMod.id("light_mixer"),
            FabricBlockEntityTypeBuilder.create(LightMixerBlockEntity::new,
                    ModBlocks.LIGHT_MIXER_BASIC, ModBlocks.LIGHT_MIXER_PRO).build());

    public static final BlockEntityType<KassaBlockEntity> KASSA = Registry.register(
            BuiltInRegistries.BLOCK_ENTITY_TYPE, DjMod.id("kassa"),
            FabricBlockEntityTypeBuilder.create(KassaBlockEntity::new, ModBlocks.KASSA).build());

    public static void init() {}
}
