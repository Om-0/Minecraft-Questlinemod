package net.nullvoid.questline;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerData;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.VillagerType;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Comparator;
import java.util.List;

@Mod.EventBusSubscriber(modid = Questline.MODID)
public class GuildmasterPresence {
    private static int ticks = 0;

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        ticks++;
        if (ticks % 200 != 0) return; // every 10s

        for (ServerLevel level : event.getServer().getAllLevels()) {
            // For each player, look for a bell (meeting point) nearby and ensure one guildmaster exists
            level.players().forEach(player -> {
                BlockPos center = player.blockPosition();
                final int radius = 96;

                // Find any bell (MEETING POI) nearby as a proxy for a village center
                var anyMeeting = level.getPoiManager().find(
                        holder -> holder.is(PoiTypes.MEETING),
                        p -> p.closerThan(center, radius),
                        center,
                        radius,
                        net.minecraft.world.entity.ai.village.poi.PoiManager.Occupancy.ANY
                );

                if (anyMeeting.isEmpty()) return; // no village center near player
                BlockPos villagePos = anyMeeting.get();

                // If a guildmaster already exists near this center, do nothing
                boolean hasGuildmaster = level.getEntities(EntityType.VILLAGER, new AABB(
                                villagePos.getX() - 48, villagePos.getY() - 32, villagePos.getZ() - 48,
                                villagePos.getX() + 48, villagePos.getY() + 32, villagePos.getZ() + 48),
                        v -> v.getVillagerData().getProfession() == VillagerMod.GUILDMASTER.get()).size() > 0;
                if (hasGuildmaster) return;

                // Pick nearest regular villager and convert to guildmaster
                List<Villager> candidates = level.getEntities(EntityType.VILLAGER, new AABB(
                                villagePos.getX() - 48, villagePos.getY() - 32, villagePos.getZ() - 48,
                                villagePos.getX() + 48, villagePos.getY() + 32, villagePos.getZ() + 48),
                        v -> v.getVillagerData().getProfession() != VillagerMod.GUILDMASTER.get());

                candidates.stream()
                        .min(Comparator.comparingDouble(v -> v.distanceToSqr(villagePos.getX() + 0.5, villagePos.getY() + 0.5, villagePos.getZ() + 0.5)))
                        .ifPresent(v -> {
                            VillagerProfession profession = VillagerMod.GUILDMASTER.get();
                            VillagerType type = v.getVillagerData().getType();
                            v.setVillagerData(new VillagerData(type, profession, 5));
                            v.refreshBrain(level);
                            v.setCustomNameVisible(true);
                            v.setCustomName(net.minecraft.network.chat.Component.literal("Guildmaster"));
                        });
            });
        }
    }
}


