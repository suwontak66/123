package com.example.demonmod.init;

import com.example.demonmod.DemonMod;
import com.example.demonmod.item.LuciferHeartItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, DemonMod.MODID);

    public static final RegistryObject<Item> LUCIFER_HEART = ITEMS.register("lucifer_heart",
            () -> new LuciferHeartItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant()));
}
