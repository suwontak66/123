package com.example.demonmod.init;

import com.example.demonmod.DemonMod;
import com.example.demonmod.entity.LesserDemonEntity;
import com.example.demonmod.entity.LuciferEntity;
import com.example.demonmod.entity.MidDemonEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, DemonMod.MODID);

    public static final RegistryObject<EntityType<LesserDemonEntity>> LESSER_DEMON =
            ENTITY_TYPES.register("lesser_demon", () -> EntityType.Builder
                    .of(LesserDemonEntity::new, MobCategory.MONSTER)
                    .sized(0.6F, 1.8F)
                    .build("lesser_demon"));

    public static final RegistryObject<EntityType<MidDemonEntity>> MID_DEMON =
            ENTITY_TYPES.register("mid_demon", () -> EntityType.Builder
                    .of(MidDemonEntity::new, MobCategory.MONSTER)
                    .sized(0.75F, 2.1F)
                    .build("mid_demon"));

    public static final RegistryObject<EntityType<LuciferEntity>> LUCIFER =
            ENTITY_TYPES.register("lucifer", () -> EntityType.Builder
                    .of(LuciferEntity::new, MobCategory.MONSTER)
                    .sized(1.1F, 3.6F)
                    .fireImmune()
                    .build("lucifer"));
}
