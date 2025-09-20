package net.nullvoid.questline;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerData;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.VillagerType;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Questline.MODID)
public class CommandRegistrar {

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();

        dispatcher.register(Commands.literal("summon_guildmaster")
                .requires(src -> src.hasPermission(2))
                .executes(CommandRegistrar::summonGuildmaster));

        dispatcher.register(Commands.literal("guildmaster")
                .requires(src -> src.hasPermission(2))
                .then(Commands.literal("summon").executes(CommandRegistrar::summonGuildmaster)));
    }

    private static int summonGuildmaster(CommandContext<CommandSourceStack> ctx) {
        CommandSourceStack src = ctx.getSource();
        ServerLevel level = src.getLevel();
        BlockPos pos = BlockPos.containing(src.getPosition());

        Villager villager = net.minecraft.world.entity.EntityType.VILLAGER.create(level);
        if (villager == null) {
            src.sendFailure(Component.literal("Failed to create Villager entity"));
            return 0;
        }

        villager.setPos(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);

        // Set villager biome type from the level's biome at position for proper looks
        VillagerType type = VillagerType.byBiome(level.getBiome(pos));
        VillagerProfession profession = VillagerMod.GUILDMASTER.get();
        villager.setVillagerData(new VillagerData(type, profession, 5));
        villager.setCustomName(Component.literal("Guildmaster"));
        villager.setCustomNameVisible(true);

        // Initialize spawn like a commanded entity
        DifficultyInstance difficulty = level.getCurrentDifficultyAt(pos);
        villager.finalizeSpawn(level, difficulty, MobSpawnType.COMMAND, null, null);

        // Rebuild goals/brain after profession change
        villager.refreshBrain(level);

        boolean added = level.addFreshEntity(villager);
        if (!added) {
            src.sendFailure(Component.literal("Could not spawn Guildmaster"));
            return 0;
        }

        src.sendSuccess(() -> Component.literal("Spawned Guildmaster at " + pos.getX() + ", " + pos.getY() + ", " + pos.getZ()), true);
        return 1;
    }
}


