package com.verityball;

import com.verityball.entity.BallEntity;
import com.verityball.item.BallCoreItem;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 模组的总入口。
 * Minecraft 启动并加载模组时，会自动调用 onInitialize()。
 */
public class VerityBallMod implements ModInitializer {
	public static final String MOD_ID = "verity_ball";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static final EntityType<BallEntity> BALL_ENTITY = Registry.register(
			BuiltInRegistries.ENTITY_TYPE,
			id("ball_spirit"),
			EntityType.Builder.of(BallEntity::new, MobCategory.CREATURE)
					.sized(0.9F, 0.9F)
					.clientTrackingRange(10)
					.updateInterval(2)
					.build(MOD_ID + ":ball_spirit")
	);

	// 第一个可互动道具。后面它会升级为“召唤球形伙伴”的入口。
	public static final Item BALL_CORE = Registry.register(
			BuiltInRegistries.ITEM,
			id("ball_core"),
			new BallCoreItem(new Item.Properties().stacksTo(1))
	);

	@Override
	public void onInitialize() {
		FabricDefaultAttributeRegistry.register(BALL_ENTITY, BallEntity.createAttributes());

		ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.TOOLS_AND_UTILITIES)
				.register(entries -> entries.accept(BALL_CORE));

		// 演示阶段：玩家进入世界时，自动把球灵核心放入物品栏。
		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
			ItemStack core = new ItemStack(BALL_CORE);
			if (!handler.getPlayer().getInventory().contains(core)) {
				handler.getPlayer().getInventory().add(core);
			}

			var player = handler.getPlayer();
			var level = player.serverLevel();
			var nearbyBalls = level.getEntitiesOfClass(
					BallEntity.class,
					player.getBoundingBox().inflate(16.0D)
			);

			if (nearbyBalls.isEmpty()) {
				BallEntity demoBall = BALL_ENTITY.create(level);
				if (demoBall != null) {
					var look = player.getLookAngle();
					demoBall.setPos(
							player.getX() + look.x * 2.0D,
							player.getY(),
							player.getZ() + look.z * 2.0D
					);
					demoBall.setPersistenceRequired();
					level.addFreshEntity(demoBall);
					LOGGER.info("已在玩家附近生成演示球灵");
				}
			}

			handler.getPlayer().sendSystemMessage(
					Component.translatable("message.verity_ball.welcome")
			);
		});

		LOGGER.info("Verity Ball 已加载：第一阶段地基搭建成功！");
	}

	public static ResourceLocation id(String path) {
		return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
	}
}
