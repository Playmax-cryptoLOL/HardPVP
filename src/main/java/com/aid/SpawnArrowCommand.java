package com.aid;

import com.aid.ManagedArrowManager;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;

public class SpawnArrowCommand {

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
                Commands.literal("spawnarrow")
                        .executes(context -> {
                            if (context.getSource().getEntity() instanceof net.minecraft.world.entity.player.Player player) {
                                ManagedArrowManager.spawnManagedArrow(player);
                                player.sendSystemMessage(Component.literal("§a✨ Стрела создана! Нажмите палкой, чтобы запустить!"));
                                return 1;
                            }
                            return 0;
                        })
        );
    }
}