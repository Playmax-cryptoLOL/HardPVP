package com.aid;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;

public class TeleportOnDamageHandler {

    private static final double TELEPORT_RANGE = 13.0;

    public static void register() {
        ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) -> {
            if (entity instanceof ServerPlayer player) {
                teleportPlayerRandomly(player);
            }
            return true;
        });
    }

    private static void teleportPlayerRandomly(ServerPlayer player) {
        Level level = player.level();

        // Генерируем случайное смещение
        double angle = Math.random() * Math.PI * 2;
        double distance = Math.random() * TELEPORT_RANGE;

        double dx = Math.cos(angle) * distance;
        double dz = Math.sin(angle) * distance;

        // Новая позиция
        double newX = player.getX() + dx;
        double newZ = player.getZ() + dz;

        // Находим высоту поверхности (вместо getMinBuildHeight)
        double newY = getSurfaceY(level, newX, newZ);

        // Телепортируем
        player.teleportTo(newX, newY, newZ);

        // Эффект частиц
        player.level().addParticle(
                net.minecraft.core.particles.ParticleTypes.PORTAL,
                player.getX(), player.getY(), player.getZ(),
                0, 0, 0
        );
    }

    /**
     * Находит высоту блока на котором можно стоять
     */
    private static double getSurfaceY(Level level, double x, double z) {
        // Получаем высоту поверхности (верхний блок)
        int y = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, new BlockPos((int) x, 0, (int) z)).getY();

        // Проверяем, что над блоком есть место для игрока
        if (level.getBlockState(new BlockPos((int) x, y + 1, (int) z)).isAir()) {
            return y + 1;
        }

        return y;
    }
}