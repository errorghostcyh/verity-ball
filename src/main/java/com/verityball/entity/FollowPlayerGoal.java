package com.verityball.entity;

import com.verityball.VerityBallMod;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

import java.util.Comparator;
import java.util.EnumSet;

/**
 * 让球灵跟随当前世界里离它最近的玩家。
 *
 * <p>三个距离常量是以后最常调整的“手感参数”：</p>
 * <ul>
 *     <li>超过 3 格：开始跟随；</li>
 *     <li>进入 2 格：停止跟随，恢复自主滚动；</li>
 *     <li>超过 16 格：直接传送到玩家附近的安全位置。</li>
 * </ul>
 */
public class FollowPlayerGoal extends Goal {
	public static final double FOLLOW_START_DISTANCE = 3.0D;
	public static final double FOLLOW_STOP_DISTANCE = 2.0D;
	public static final double TELEPORT_DISTANCE = 16.0D;

	private static final double FOLLOW_SPEED = 1.15D;
	private static final int[][] TELEPORT_OFFSETS = {
			{2, 0}, {-2, 0}, {0, 2}, {0, -2},
			{2, 2}, {2, -2}, {-2, 2}, {-2, -2},
			{1, 0}, {-1, 0}, {0, 1}, {0, -1}
	};

	private final BallEntity ball;
	private Player target;
	private int pathRefreshCooldown;
	private int lastFollowLogTick = -200;

	public FollowPlayerGoal(BallEntity ball) {
		this.ball = ball;
		setFlags(EnumSet.of(Flag.MOVE));
	}

	@Override
	public boolean canUse() {
		target = findNearestPlayer();
		return target != null
				&& ball.distanceToSqr(target) > square(FOLLOW_START_DISTANCE);
	}

	@Override
	public boolean canContinueToUse() {
		return isValidTarget(target)
				&& ball.distanceToSqr(target) > square(FOLLOW_STOP_DISTANCE);
	}

	@Override
	public boolean requiresUpdateEveryTick() {
		return true;
	}

	@Override
	public void start() {
		pathRefreshCooldown = 0;
		if (ball.tickCount - lastFollowLogTick >= 200) {
			lastFollowLogTick = ball.tickCount;
			VerityBallMod.LOGGER.info("球灵开始跟随玩家 {}", target.getName().getString());
		}
	}

	@Override
	public void stop() {
		ball.getNavigation().stop();
		target = null;
	}

	@Override
	public void tick() {
		if (!isValidTarget(target)) {
			return;
		}

		if (ball.distanceToSqr(target) > square(TELEPORT_DISTANCE)) {
			if (teleportNearTarget()) {
				pathRefreshCooldown = 10;
			}
			return;
		}

		if (--pathRefreshCooldown <= 0) {
			pathRefreshCooldown = 10;
			ball.getNavigation().moveTo(target, FOLLOW_SPEED);
		}
	}

	private Player findNearestPlayer() {
		return ball.level().players().stream()
				.filter(this::isValidTarget)
				.min(Comparator.comparingDouble(ball::distanceToSqr))
				.orElse(null);
	}

	private boolean isValidTarget(Player player) {
		return player != null && player.isAlive() && !player.isSpectator();
	}

	private boolean teleportNearTarget() {
		Level level = ball.level();
		BlockPos playerPos = target.blockPosition();

		for (int[] offset : TELEPORT_OFFSETS) {
			int x = playerPos.getX() + offset[0];
			int z = playerPos.getZ() + offset[1];

			// 在玩家脚下附近向上下寻找地面，这样斜坡和台阶旁也能落稳。
			for (int y = playerPos.getY() + 3; y >= playerPos.getY() - 6; y--) {
				BlockPos feet = new BlockPos(x, y, z);
				if (isSafeLandingSpot(level, feet)) {
					ball.getNavigation().stop();
					ball.teleportTo(x + 0.5D, y, z + 0.5D);
					VerityBallMod.LOGGER.info(
							"球灵与玩家距离超过 {} 格，已安全传送到玩家身边",
							TELEPORT_DISTANCE
					);
					return true;
				}
			}
		}

		return false;
	}

	private boolean isSafeLandingSpot(Level level, BlockPos feet) {
		boolean hasFloor = !level.getBlockState(feet.below())
				.getCollisionShape(level, feet.below())
				.isEmpty();
		boolean feetClear = level.getBlockState(feet)
				.getCollisionShape(level, feet)
				.isEmpty();
		boolean headClear = level.getBlockState(feet.above())
				.getCollisionShape(level, feet.above())
				.isEmpty();
		return hasFloor && feetClear && headClear;
	}

	private static double square(double value) {
		return value * value;
	}
}
