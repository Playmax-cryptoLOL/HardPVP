package com.aid;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class ManagedArrowManager {

    public static final List<ManagedArrow> arrows = new ArrayList<>();
    public static final String MANAGED_ARROW_TAG = "managed_arrow";

    public static void spawnManagedArrow(Player player) {
        Level level = player.level();

        // Правильный конструктор Arrow
        Arrow arrow = new Arrow(level, player);

        // Позиция перед игроком
        Vec3 lookVec = player.getViewVector(1.0F);
        Vec3 spawnPos = player.getEyePosition().add(lookVec.scale(2));

        arrow.setPos(spawnPos.x, spawnPos.y, spawnPos.z);
        arrow.setDeltaMovement(0, 0, 0);
        arrow.setNoGravity(true);

        // Сохраняем тег через CompoundTag
        CompoundTag tag = new CompoundTag();
        tag.putBoolean(MANAGED_ARROW_TAG, true);

        arrows.add(new ManagedArrow(arrow, player.getUUID()));
        level.addFreshEntity(arrow);
    }

    public static void launchArrows(Player player) {
        Vec3 lookVec = player.getViewVector(1.0F).normalize();
        float speed = 2.0f;

        arrows.removeIf(ma -> !ma.arrow.isAlive());

        for (ManagedArrow ma : arrows) {
            if (ma.owner.equals(player.getUUID())) {
                Arrow arrow = ma.arrow;
                arrow.shoot(lookVec.x, lookVec.y, lookVec.z, speed, 0.0f);
                arrow.setNoGravity(false);
            }
        }

        arrows.removeIf(ma -> ma.owner.equals(player.getUUID()));
    }

    public static class ManagedArrow {
        public final Arrow arrow;
        public final UUID owner;

        public ManagedArrow(Arrow arrow, UUID owner) {
            this.arrow = arrow;
            this.owner = owner;
        }
    }
}