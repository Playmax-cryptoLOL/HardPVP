package com.aid.mixin;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FishingHook;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FishingHook.class)
public class FishingRodPVPMixin {

    @Shadow private Entity hookedIn;

    private static final double PULL_STRENGTH = 6;
    private static final boolean PULL_PLAYERS = true;
    private static final boolean PULL_MOBS = true;

    /**
     * При попадании удочкой в сущность - подтягиваем её к игроку
     * Используем метод pullEntity или onRetrieve с правильной сигнатурой
     */
    @Inject(
            method = "pullEntity",
            at = @At("HEAD"),
            cancellable = true
    )
    private void onPullEntity(CallbackInfo ci) {
        FishingHook hook = (FishingHook) (Object) this;

        if (hook.getOwner() instanceof Player player) {
            if (hookedIn != null && hookedIn.isAlive()) {
                Entity target = hookedIn;

                if (target instanceof LivingEntity) {
                    boolean shouldPull = false;

                    if (target instanceof Player && PULL_PLAYERS) {
                        shouldPull = true;
                    } else if (PULL_MOBS) {
                        shouldPull = true;
                    }

                    if (shouldPull) {
                        // Вычисляем направление к игроку
                        double dx = player.getX() - target.getX();
                        double dy = player.getY() + 1 - target.getY();
                        double dz = player.getZ() - target.getZ();

                        double length = Math.sqrt(dx * dx + dy * dy + dz * dz);
                        if (length > 0) {
                            dx /= length;
                            dy /= length;
                            dz /= length;
                        }

                        // Применяем силу подтягивания
                        target.setDeltaMovement(
                                dx * PULL_STRENGTH,
                                dy * PULL_STRENGTH + 0.5,
                                dz * PULL_STRENGTH
                        );
                        target.hurtMarked = true;

                        // Урон при подтягивании
                        target.hurt(player.damageSources().playerAttack(player), 2.0f);

                        // Эффект частиц
                        for (int i = 0; i < 10; i++) {
                            target.level().addParticle(
                                    net.minecraft.core.particles.ParticleTypes.PORTAL,
                                    target.getX(), target.getY() + target.getBbHeight() / 2, target.getZ(),
                                    (Math.random() - 0.5) * 0.5,
                                    Math.random() * 0.5,
                                    (Math.random() - 0.5) * 0.5
                            );
                        }

                        // Отменяем стандартное поведение
                        ci.cancel();
                    }
                }
            }
        }
    }
}