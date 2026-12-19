package com.djmod;

import java.util.function.Function;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;

public final class ModBlocks {
    private static BlockBehaviour.Properties metal() {
        return BlockBehaviour.Properties.of().strength(2.5f).sound(SoundType.METAL).requiresCorrectToolForDrops();
    }

    public static final Block POWER_OUTLET = register("power_outlet", p -> new NodeBlock(p, NodeKind.OUTLET), metal());
    public static final Block RACK = register("rack", p -> new NodeBlock(p, NodeKind.RACK), metal());
    public static final Block SPEAKER = register("speaker", p -> new NodeBlock(p, NodeKind.SPEAKER), metal());
    public static final LampBlock LAMP = register("lamp", LampBlock::new,
            BlockBehaviour.Properties.of().strength(0.5f).sound(SoundType.GLASS)
                    .lightLevel(state -> state.getValue(LampBlock.LIT) ? 15 : 0));

    public static final DjMixerBlock DJ_MIXER_BASIC = register("dj_mixer_basic", p -> new DjMixerBlock(p, DjTier.BASIC), metal());
    public static final DjMixerBlock DJ_MIXER_CLUB = register("dj_mixer_club", p -> new DjMixerBlock(p, DjTier.CLUB), metal());
    public static final DjMixerBlock DJ_MIXER_PRO = register("dj_mixer_pro", p -> new DjMixerBlock(p, DjTier.PRO), metal());

    public static final LightMixerBlock LIGHT_MIXER_BASIC = register("light_mixer_basic", p -> new LightMixerBlock(p, LightTier.BASIC), metal());
    public static final LightMixerBlock LIGHT_MIXER_PRO = register("light_mixer_pro", p -> new LightMixerBlock(p, LightTier.PRO), metal());

    public static final KassaBlock KASSA = register("kassa", KassaBlock::new, metal());
    public static final ShopBlock SHOP = register("shop", ShopBlock::new, metal());

    private static <T extends Block> T register(String name, Function<BlockBehaviour.Properties, T> factory,
                                                BlockBehaviour.Properties props) {
        ResourceKey<Block> blockKey = ResourceKey.create(Registries.BLOCK, DjMod.id(name));
        T block = Registry.register(BuiltInRegistries.BLOCK, blockKey, factory.apply(props.setId(blockKey)));
        ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, DjMod.id(name));
        Registry.register(BuiltInRegistries.ITEM, itemKey,
                new BlockItem(block, new Item.Properties().setId(itemKey).useBlockDescriptionPrefix()));
        return block;
    }

    public static void init() {}
}
