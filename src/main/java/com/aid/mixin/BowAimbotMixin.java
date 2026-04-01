package com.aid.mixin;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Arrow.class)
public class BowAimbotMixin {

    private static final float ARROW_SPEED = 3.0f;
    private static final double AIM_RANGE = 50.0;
    private static final double AIM_CONE_ANGLE = 30.0; // Угол обзора в градусах

    @Inject(
            method = "tick",
            at = @At("HEAD")
    )
    private void onTick(CallbackInfo ci) {
        Arrow arrow = (Arrow) (Object) this;

        if (arrow.tickCount == 1 && arrow.getOwner() instanceof Player player) {
            LivingEntity target = findNearestTargetInView(player);

            if (target != null) {
                Vec3 startPos = arrow.position();
                Vec3 targetPos = target.position().add(0, target.getBbHeight() / 2, 0);
                Vec3 direction = targetPos.subtract(startPos).normalize();

                arrow.shoot(direction.x, direction.y, direction.z, ARROW_SPEED, 0.0f);
                arrow.setNoGravity(true);
            }
        }
    }

    /**
     * Ищет ближайшую цель в направлении взгляда игрока
     */
    private LivingEntity findNearestTargetInView(Player player) {
        Vec3 lookVec = player.getViewVector(1.0F).normalize();
        LivingEntity nearest = null;
        double nearestDistance = AIM_RANGE;
        double maxAngleCos = Math.cos(Math.toRadians(AIM_CONE_ANGLE));

        for (Entity entity : player.level().getEntities(player, player.getBoundingBox().inflate(AIM_RANGE))) {
            if (entity instanceof LivingEntity living && living != player && living.isAlive()) {
                // Вектор от игрока к цели
                Vec3 toTarget = living.position().add(0, living.getBbHeight() / 2, 0)
                        .subtract(player.getEyePosition()).normalize();

                // Проверяем угол между взглядом и целью
                double dot = lookVec.dot(toTarget);

                if (dot >= maxAngleCos) { // Цель в угле обзора
                    double distance = player.distanceTo(living);
                    if (distance < nearestDistance) {
                        nearestDistance = distance;
                        nearest = living;
                    }
                }
            }
        }

        return nearest;
    }
}