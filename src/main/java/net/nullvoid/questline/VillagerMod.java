package net.nullvoid.questline;

import com.google.common.collect.ImmutableSet;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class VillagerMod {
    // Profession register
    public static final DeferredRegister<VillagerProfession> VILLAGER_PROFESSIONS =
            DeferredRegister.create(ForgeRegistries.VILLAGER_PROFESSIONS, Questline.MODID);

    // Register a custom villager profession that uses brewing stands (like clerics)
    public static final RegistryObject<VillagerProfession> GUILDMASTER =
            VILLAGER_PROFESSIONS.register("guildmaster", () -> new VillagerProfession("guildmaster",
                    holder -> holder.is(net.minecraft.world.entity.ai.village.poi.PoiTypes.CLERIC),
                    holder -> holder.is(net.minecraft.world.entity.ai.village.poi.PoiTypes.CLERIC),
                    ImmutableSet.of(),
                    ImmutableSet.of(),
                    SoundEvents.VILLAGER_WORK_ARMORER));

    // Attach to the mod event bus
    public static void register(IEventBus eventBus) {
        VILLAGER_PROFESSIONS.register(eventBus);
    }
}

