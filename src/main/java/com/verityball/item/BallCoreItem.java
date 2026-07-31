package com.verityball.item;

import net.minecraft.network.chat.Component;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.ChatFormatting;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import com.verityball.VerityBallMod;
import com.verityball.entity.BallEntity;

import java.util.List;

/**
 * 玩家右键使用“球灵核心”时执行的互动逻辑。
 */
public class BallCoreItem extends Item {
	private static final String CHARACTER_ID_TAG = "VerityCharacterId";

	public BallCoreItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult useOn(UseOnContext context) {
		Level level = context.getLevel();
		BlockPos spawnPos = context.getClickedPos().relative(context.getClickedFace());

		if (!level.isClientSide()) {
			BallEntity ball = VerityBallMod.BALL_ENTITY.create(level);
			if (ball == null) {
				return InteractionResult.FAIL;
			}

			ball.setPos(spawnPos.getX() + 0.5D, spawnPos.getY(), spawnPos.getZ() + 0.5D);
			ball.setYRot(context.getRotation());
			ball.setCharacterId(getCharacterId(context.getItemInHand()));
			ball.setPersistenceRequired();

			if (!level.noCollision(ball, ball.getBoundingBox())) {
				return InteractionResult.FAIL;
			}

			level.addFreshEntity(ball);

			Player player = context.getPlayer();
			if (player == null || !player.getAbilities().instabuild) {
				context.getItemInHand().shrink(1);
			}
		}

		return InteractionResult.sidedSuccess(level.isClientSide());
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);

		if (!level.isClientSide()) {
			player.sendSystemMessage(Component.translatable("message.verity_ball.core_hello"));
		}

		return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
	}

	@Override
	public void appendHoverText(
			ItemStack stack,
			TooltipContext context,
			List<Component> tooltip,
			TooltipFlag flag
	) {
		tooltip.add(Component.translatable("tooltip.verity_ball.place").withStyle(ChatFormatting.GRAY));
		tooltip.add(Component.translatable("tooltip.verity_ball.pick_up").withStyle(ChatFormatting.DARK_GRAY));
		tooltip.add(
				Component.literal("角色：" + getCharacterId(stack))
						.withStyle(ChatFormatting.AQUA)
		);
	}

	public static String getCharacterId(ItemStack stack) {
		CustomData data = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
		return BallEntity.normalizeCharacterId(data.copyTag().getString(CHARACTER_ID_TAG));
	}

	public static void setCharacterId(ItemStack stack, String characterId) {
		String normalizedId = BallEntity.normalizeCharacterId(characterId);
		CustomData.update(
				DataComponents.CUSTOM_DATA,
				stack,
				tag -> tag.putString(CHARACTER_ID_TAG, normalizedId)
		);
	}
}
