package com.example.demonmod;

import com.example.demonmod.init.ModEntities;
import com.example.demonmod.init.ModItems;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(DemonMod.MODID)
public class DemonMod {
    public static final String MODID = "demonmod";

    public DemonMod() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        ModItems.ITEMS.register(modEventBus);
        ModEntities.ENTITY_TYPES.register(modEventBus);
    }
}
