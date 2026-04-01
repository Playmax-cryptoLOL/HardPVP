package com.aid.mixin;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
public class MaceItemMixin {

    private static final double MAX_RANGE = 6.0;

    /**
     * Автоматически выбираем ближайшую цель
     */
    @ModifyVariable(
            method = "attack(Lnet/minecraft/world/entity/Entity;)V",
            at = @At("HEAD"),
            argsOnly = true,
            ordinal = 0
    )
    private Entity autoTarget(Entity originalTarget) {
        Player player = (Player) (Object) this;

        LivingEntity nearest = findNearestTarget(player);

        if (nearest != null) {
            return nearest;
        }

        return originalTarget;
    }

    /**
     * Убираем задержку атаки (кулдаун)
     */
    @Inject(
            method = "getAttackStrengthScale(F)F",
            at = @At("HEAD"),
            cancellable = true
    )
    private void noCooldown(float tick, CallbackInfoReturnable<Float> cir) {
        cir.setReturnValue(1.0f);
    }

    /**
     * Поиск ближайшей живой цели
     */
    private LivingEntity findNearestTarget(Player player) {
        LivingEntity nearest = null;
        double nearestDistance = MAX_RANGE;

        for (Entity entity : player.level().getEntities(player, player.getBoundingBox().inflate(MAX_RANGE))) {
            if (entity instanceof LivingEntity living && living != player && living.isAlive()) {
                double distance = player.distanceTo(living);
                if (distance < nearestDistance) {
                    nearestDistance = distance;
                    nearest = living;
                }
            }
        }

        return nearest;
    }
}