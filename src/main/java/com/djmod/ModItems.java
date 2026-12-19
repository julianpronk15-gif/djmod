package com.djmod;

import java.util.function.Function;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;

public final class ModItems {
    public static final Item COIN = register("coin", Item::new);
    public static final Item POWER_CABLE = register("power_cable", p -> new CableItem(p, CableType.POWER));
    public static final Item XLR_CABLE = register("xlr_cable", p -> new CableItem(p, CableType.XLR));

    private static Item register(String name, Function<Item.Properties, Item> factory) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, DjMod.id(name));
        return Registry.register(BuiltInRegistries.ITEM, key, factory.apply(new Item.Properties().setId(key)));
    }

    public static void init() {}
}
