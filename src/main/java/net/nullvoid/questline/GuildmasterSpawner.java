package net.nullvoid.questline;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.List;

@Mod.EventBusSubscriber(modid = Questline.MODID)
public class GuildmasterSpawner {
    private static int tickCounter = 0;
    
    @SubscribeEvent
    public static void onVillagerJoin(EntityJoinLevelEvent event) {
        if (event.getEntity() instanceof Villager villager && 
            event.getLevel() instanceof ServerLevel serverLevel) {
            
            // Only process natural villager spawns (not from breeding/conversion)
            if (event.loadedFromDisk() || event.getLevel().isClientSide()) {
                return;
            }
            
            // Check if there's already a guildmaster in this village area
            if (!hasGuildmasterNearby(serverLevel, villager.blockPosition())) {
                // Make this villager a guildmaster
                villager.setVillagerData(villager.getVillagerData()
                    .setProfession(VillagerMod.GUILDMASTER.get())
                    .setType(VillagerType.PLAINS)); // Use plains type for consistency
            }
        }
    }
    
    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        tickCounter++;
        // Run every 10 seconds
        if (tickCounter % 200 != 0) return;

        for (ServerLevel level : event.getServer().getAllLevels()) {
            // For each player, look for meeting (bell) POIs nearby and ensure exactly one guildmaster
            level.players().forEach(player -> {
                BlockPos center = player.blockPosition();
                int radius = 96;
                // Find bells (meeting POIs) around the player
                level.getPoiManager().findAll(
                        holder -> holder.is(net.minecraft.world.entity.ai.village.poi.PoiTypes.MEETING),
                        pos -> pos.closerThan(center, radius),
                        center,
                        radius,
                        net.minecraft.world.entity.ai.village.poi.PoiManager.Occupancy.ANY
                ).forEach(bellPos -> ensureOneGuildmasterNear(level, bellPos, 64));
            });
        }
    }

    private static void ensureOneGuildmasterNear(ServerLevel level, BlockPos around, int radius) {
        AABB area = new AABB(around).inflate(radius);
        // If a guildmaster exists already, do nothing
        boolean exists = !level.getEntities(EntityType.VILLAGER, area,
                v -> v.getVillagerData().getProfession() == VillagerMod.GUILDMASTER.get()).isEmpty();
        if (exists) return;

        // Pick nearest eligible villager (not nitwit, alive)
        List<Villager> candidates = level.getEntities(EntityType.VILLAGER, area,
                v -> v.isAlive());
        if (candidates.isEmpty()) return;

        Villager nearest = null;
        double best = Double.MAX_VALUE;
        for (Villager v : candidates) {
            double d = v.distanceToSqr(around.getX() + 0.5, around.getY() + 0.5, around.getZ() + 0.5);
            if (d < best) {
                best = d;
                nearest = v;
            }
        }
        if (nearest != null) {
            nearest.setVillagerData(nearest.getVillagerData()
                    .setProfession(VillagerMod.GUILDMASTER.get())
                    .setType(VillagerType.PLAINS));
        }
    }

    private static boolean hasGuildmasterNearby(ServerLevel level, BlockPos pos) {
        // Check for existing guildmasters within village radius (64 blocks)
        AABB searchArea = new AABB(pos).inflate(64);
        List<Villager> nearbyVillagers = level.getEntities(EntityType.VILLAGER, searchArea, 
            villager -> villager.getVillagerData().getProfession() == VillagerMod.GUILDMASTER.get());
        
        return !nearbyVillagers.isEmpty();
    }
}
