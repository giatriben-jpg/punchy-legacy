package com.punchylegacy;

import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.math.MathHelper;

/**
 * Tracks the local player's movement every client tick and keeps smoothed
 * "amounts" (0..1) so the renderer can interpolate between ticks.
 * Every value exists as a "prev" and a "cur" copy for partial-tick lerping.
 */
public final class PunchyState {
	public static float prevWalk, walk;
	public static float prevSprint, sprint;
	public static float prevAir, air;
	public static float prevClimb, climb;
	public static float prevSwim, swim;
	public static float prevVy, vy;

	public static float prevWalkPhase, walkPhase;
	public static float prevClimbPhase, climbPhase;
	public static float prevSwimPhase, swimPhase;

	public static float prevYawLag, yawLag;
	public static float prevPitchLag, pitchLag;

	private static double lastX, lastY, lastZ;
	private static float lastYaw, lastPitch;
	private static boolean hasLast = false;

	private PunchyState() {
	}

	public static void tick(ClientPlayerEntity player) {
		if (player == null) {
			hasLast = false;
			return;
		}

		prevWalk = walk;
		prevSprint = sprint;
		prevAir = air;
		prevClimb = climb;
		prevSwim = swim;
		prevVy = vy;
		prevWalkPhase = walkPhase;
		prevClimbPhase = climbPhase;
		prevSwimPhase = swimPhase;
		prevYawLag = yawLag;
		prevPitchLag = pitchLag;

		double x = player.getX();
		double y = player.getY();
		double z = player.getZ();
		float yaw = player.yaw;
		float pitch = player.pitch;

		if (!hasLast) {
			lastX = x;
			lastY = y;
			lastZ = z;
			lastYaw = yaw;
			lastPitch = pitch;
			hasLast = true;
		}

		double dx = x - lastX;
		double dz = z - lastZ;
		float horizontalSpeed = (float) Math.sqrt(dx * dx + dz * dz);
		float verticalSpeed = (float) (y - lastY);

		float yawDelta = MathHelper.wrapDegrees(yaw - lastYaw);
		float pitchDelta = pitch - lastPitch;

		lastX = x;
		lastY = y;
		lastZ = z;
		lastYaw = yaw;
		lastPitch = pitch;

		boolean onGround = player.isOnGround();
		boolean swimming = player.isSwimming();
		boolean climbing = player.isClimbing() && !onGround;

		// Walk amount: only meaningful on the ground, 0..1 (about 0.22 blocks/tick = sprinting)
		float walkTarget = onGround && !swimming ? MathHelper.clamp(horizontalSpeed / 0.2f, 0.0f, 1.0f) : 0.0f;
		float sprintTarget = (player.isSprinting() && onGround && horizontalSpeed > 0.05f) ? 1.0f : 0.0f;
		float airTarget = (!onGround && !climbing && !swimming && !player.isTouchingWater()) ? 1.0f : 0.0f;
		float climbTarget = climbing ? 1.0f : 0.0f;
		float swimTarget = swimming ? 1.0f : 0.0f;

		walk += (walkTarget - walk) * 0.35f;
		sprint += (sprintTarget - sprint) * 0.25f;
		air += (airTarget - air) * 0.3f;
		climb += (climbTarget - climb) * 0.3f;
		swim += (swimTarget - swim) * 0.2f;
		vy += (verticalSpeed - vy) * 0.4f;

		walkPhase += horizontalSpeed * 3.4f + 0.02f;
		if (climbing) {
			climbPhase += Math.abs(verticalSpeed) * 7.0f + 0.01f;
		}
		if (swimming) {
			swimPhase += 0.25f + horizontalSpeed * 2.0f;
		}

		// Camera inertia: accumulate rotation speed and relax back to zero
		yawLag = yawLag * 0.7f + yawDelta * 0.5f;
		pitchLag = pitchLag * 0.7f + pitchDelta * 0.5f;
		yawLag = MathHelper.clamp(yawLag, -40.0f, 40.0f);
		pitchLag = MathHelper.clamp(pitchLag, -40.0f, 40.0f);
	}

	public static float lerp(float delta, float prev, float cur) {
		return MathHelper.lerp(delta, prev, cur);
	}
}
