package com.aid;

import com.aid.ManagedArrowManager;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

public class StickClickHandler {

    public static void register() {
        UseItemCallback.EVENT.register((player, level, hand) -> {
            if (player.getItemInHand(hand).is(Items.STICK)) {
                // Запускаем стрелы
                ManagedArrowManager.launchArrows(player);
                player.sendSystemMessage(
                        net.minecraft.network.chat.Component.literal("§b🏹 Стрелы запущены!")
                );
                return InteractionResultHolder.success(player.getItemInHand(hand));
            }
            return InteractionResultHolder.pass(player.getItemInHand(hand));
        });
    }
}