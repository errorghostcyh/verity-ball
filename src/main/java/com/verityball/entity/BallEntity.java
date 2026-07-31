package com.verityball.entity;

import com.verityball.VerityBallMod;
import com.verityball.item.BallCoreItem;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
/**
 * 放在世界中的球灵实体。
 *
 * <p>第一版只负责自主移动、滚动和被玩家收回；表情与 AI 会在后续加入。</p>
 */
public class BallEntity extends PathfinderMob {
	public static final String DEFAULT_CHARACTER_ID = "default";
	private static final String CHARACTER_ID_TAG = "VerityCharacterId";
	private static final EntityDataAccessor<String> CHARACTER_ID =
			SynchedEntityData.defineId(BallEntity.class, EntityDataSerializers.STRING);

	private float rollAngle;
	private float previousRollAngle;
	private boolean movementConfirmed;

	public BallEntity(EntityType<? extends PathfinderMob> type, Level level) {
		super(type, level);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Mob.createMobAttributes()
				.add(Attributes.MAX_HEALTH, 10.0D)
				.add(Attributes.MOVEMENT_SPEED, 0.24D)
				.add(Attributes.KNOCKBACK_RESISTANCE, 0.6D)
				.add(Attributes.STEP_HEIGHT, 1.0D);
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
		builder.define(CHARACTER_ID, DEFAULT_CHARACTER_ID);
	}

	public String getCharacterId() {
		return entityData.get(CHARACTER_ID);
	}

	public void setCharacterId(String characterId) {
		entityData.set(CHARACTER_ID, normalizeCharacterId(characterId));
	}

	public static String normalizeCharacterId(String characterId) {
		if (characterId == null || !characterId.matches("[a-z0-9_-]{1,64}")) {
			return DEFAULT_CHARACTER_ID;
		}
		return characterId;
	}

	@Override
	protected void registerGoals() {
		goalSelector.addGoal(0, new FloatGoal(this));
		// 跟随比自由滚动优先级高；靠近玩家后会自动让出移动控制权。
		goalSelector.addGoal(1, new FollowPlayerGoal(this));
		goalSelector.addGoal(2, new ContinuousRollGoal(this));
	}

	@Override
	public void tick() {
		previousRollAngle = rollAngle;
		super.tick();

		double horizontalDistance = getDeltaMovement().horizontalDistance();
		if (onGround() && horizontalDistance > 0.002D) {
			// 移动得越远，旋转得越多。
			rollAngle += (float) (horizontalDistance * 3.5D);
		}

		if (!level().isClientSide() && !movementConfirmed && horizontalDistance > 0.01D) {
			movementConfirmed = true;
			VerityBallMod.LOGGER.info("球灵已产生真实水平位移，自主滚动验证成功");
		}
	}

	public float getRollAngle(float partialTick) {
		return previousRollAngle + (rollAngle - previousRollAngle) * partialTick;
	}

	@Override
	protected InteractionResult mobInteract(Player player, InteractionHand hand) {
		if (!player.getItemInHand(hand).isEmpty()) {
			return InteractionResult.PASS;
		}

		if (!level().isClientSide()) {
			ItemStack stack = new ItemStack(VerityBallMod.BALL_CORE);
			BallCoreItem.setCharacterId(stack, getCharacterId());
			player.setItemInHand(hand, stack);
			player.sendSystemMessage(Component.translatable("message.verity_ball.picked_up"));
			discard();
		}

		return InteractionResult.sidedSuccess(level().isClientSide());
	}

	@Override
	public boolean removeWhenFarAway(double distanceToClosestPlayer) {
		return false;
	}

	@Override
	public void addAdditionalSaveData(CompoundTag tag) {
		super.addAdditionalSaveData(tag);
		tag.putString(CHARACTER_ID_TAG, getCharacterId());
	}

	@Override
	public void readAdditionalSaveData(CompoundTag tag) {
		super.readAdditionalSaveData(tag);
		if (tag.contains(CHARACTER_ID_TAG)) {
			setCharacterId(tag.getString(CHARACTER_ID_TAG));
		}
	}
}
