package com.aid;

import net.fabricmc.api.ModInitializer;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import org.apache.commons.compress.harmony.pack200.NewAttribute;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import org.jetbrains.annotations.Nullable;

import javax.naming.directory.Attribute;


public class HardcoreMod implements ModInitializer {
	public static final String MOD_ID = "hardcoremod";

	// This logger is used to write text to the console and the log file.
	// It is considered best practice to use your mod id as the logger's name.
	// That way, it's clear which mod wrote info, warnings, and errors.
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
        ServerLivingEntityEvents.ALLOW_DEATH.register((livingEntity, damageSource, v) -> {
            if (livingEntity instanceof Player player){
                AttributeInstance MH = player.getAttribute(Attributes.MAX_HEALTH);
                float hp = player.getMaxHealth();
                MH.setBaseValue(hp - 2);
                player.setHealth(hp - 2);
                return false;
            }

            return true;
        });

        TeleportOnDamageHandler.register();

		LOGGER.info("Hello Fabric world!");
	}
}