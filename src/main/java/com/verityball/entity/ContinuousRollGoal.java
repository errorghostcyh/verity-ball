package com.verityball.entity;

import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

/**
 * 让球灵持续寻找下一个可到达位置。
 *
 * <p>与原版 RandomStrollGoal 不同，它不会故意长时间待机。</p>
 */
public class ContinuousRollGoal extends Goal {
	private final BallEntity ball;
	private int repathCooldown;

	public ContinuousRollGoal(BallEntity ball) {
		this.ball = ball;
		setFlags(EnumSet.of(Flag.MOVE));
	}

	@Override
	public boolean canUse() {
		return true;
	}

	@Override
	public boolean canContinueToUse() {
		return true;
	}

	@Override
	public boolean requiresUpdateEveryTick() {
		return true;
	}

	@Override
	public void start() {
		chooseNextTarget();
	}

	@Override
	public void tick() {
		repathCooldown--;

		if (ball.horizontalCollision
				|| ball.getNavigation().isDone()
				|| repathCooldown <= 0) {
			chooseNextTarget();
		}
	}

	private void chooseNextTarget() {
		for (int attempt = 0; attempt < 5; attempt++) {
			Vec3 target = DefaultRandomPos.getPos(ball, 10, 4);
			if (target != null
					&& ball.getNavigation().moveTo(target.x, target.y, target.z, 1.0D)) {
				repathCooldown = 60;
				return;
			}
		}

		// 周围暂时没有有效路径时，很快再尝试，而不是长时间停住。
		repathCooldown = 10;
	}
}
