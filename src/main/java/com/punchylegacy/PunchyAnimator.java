package com.punchylegacy;

import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.util.math.Vector3f;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;

/**
 * Builds the extra pose transform for one first-person hand.
 * The transform is applied before vanilla's own arm/item transforms,
 * in view space (origin = camera, -Z = forward, +X = right, +Y = up).
 */
public final class PunchyAnimator {
	// Approximate shoulder position of a first-person arm in view space.
	private static final double SHOULDER_X = 0.45;
	private static final double SHOULDER_Y = -0.35;
	private static final double SHOULDER_Z = 0.0;

	private PunchyAnimator() {
	}

	public static void apply(AbstractClientPlayerEntity player, Hand hand, float td,
							 float equipProgress, MatrixStack matrices) {
		PunchyConfig cfg = PunchyConfig.get();
		float g = cfg.intensity;

		Arm arm = hand == Hand.MAIN_HAND ? player.getMainArm() : player.getMainArm().getOpposite();
		float side = arm == Arm.RIGHT ? 1.0f : -1.0f;
		// Offset of the limb cycle: the two arms are opposite in phase.
		float off = side > 0 ? 0.0f : (float) Math.PI;

		// Accumulated pose, in degrees / blocks
		float tx = 0, ty = 0, tz = 0;
		float rx = 0, ry = 0, rz = 0;

		float time = player.age + td;

		float walk = PunchyState.lerp(td, PunchyState.prevWalk, PunchyState.walk);
		float sprint = PunchyState.lerp(td, PunchyState.prevSprint, PunchyState.sprint);
		float air = PunchyState.lerp(td, PunchyState.prevAir, PunchyState.air);
		float climb = PunchyState.lerp(td, PunchyState.prevClimb, PunchyState.climb);
		float swim = PunchyState.lerp(td, PunchyState.prevSwim, PunchyState.swim);
		float vy = PunchyState.lerp(td, PunchyState.prevVy, PunchyState.vy);
		float walkPhase = PunchyState.lerp(td, PunchyState.prevWalkPhase, PunchyState.walkPhase);
		float climbPhase = PunchyState.lerp(td, PunchyState.prevClimbPhase, PunchyState.climbPhase);
		float swimPhase = PunchyState.lerp(td, PunchyState.prevSwimPhase, PunchyState.swimPhase);
		float yawLag = PunchyState.lerp(td, PunchyState.prevYawLag, PunchyState.yawLag);
		float pitchLag = PunchyState.lerp(td, PunchyState.prevPitchLag, PunchyState.pitchLag);

		float busy = Math.max(Math.max(climb, swim), 0.0f); // special locomotion overrides ground sway
		float groundFactor = 1.0f - busy;

		// ---------- Idle breathing ----------
		{
			float k = cfg.idle * (1.0f - walk) * groundFactor;
			float s = MathHelper.sin(time * 0.09f + off);
			float c = MathHelper.cos(time * 0.07f + off);
			ty += s * 0.006f * k;
			tx += c * 0.004f * k * side;
			rz += s * 0.9f * k * side;
			rx += c * 0.7f * k;
		}

		// ---------- Walk sway ----------
		{
			float k = cfg.walk * walk * groundFactor;
			float s = MathHelper.sin(walkPhase + off);
			float c = MathHelper.cos(walkPhase + off);
			tz += s * 0.04f * k;
			ty += -Math.abs(c) * 0.02f * k;
			tx += c * 0.015f * k * side;
			rx += s * 5.0f * k;
			rz += c * 2.5f * k * side;
		}

		// ---------- Sprint pose ----------
		{
			float k = cfg.sprint * sprint * groundFactor;
			float s = MathHelper.sin(walkPhase + off);
			ty += -0.05f * k;
			tz += -0.03f * k + s * 0.06f * k;
			rx += 14.0f * k + s * 10.0f * k;
			rz += -6.0f * k * side;
			ry += 5.0f * k * side;
		}

		// ---------- Air (jump / fall) ----------
		{
			float k = cfg.air * air;
			// falling (vy < 0) lifts the arms, rising drops them a little
			ty += MathHelper.clamp(-vy * 0.35f, -0.07f, 0.09f) * k;
			rx += MathHelper.clamp(vy * 55.0f, -22.0f, 22.0f) * k;
			rz += -4.0f * k * side;
		}

		// ---------- Camera inertia (look lag) ----------
		{
			float k = cfg.look;
			tx += -yawLag * 0.0035f * k;
			ty += pitchLag * 0.0035f * k;
			ry += yawLag * 0.35f * k;
			rx += -pitchLag * 0.30f * k;
			rz += yawLag * 0.20f * k;
		}

		// ---------- Climb ----------
		{
			float k = cfg.climb * climb;
			float s = MathHelper.sin(climbPhase + off);
			float c = MathHelper.cos(climbPhase + off);
			tz += -0.12f * k;
			ty += (0.10f + s * 0.12f) * k;
			tx += -side * 0.08f * k;
			rx += (-35.0f + c * 14.0f) * k;
			rz += side * 6.0f * k;
		}

		// ---------- Swim ----------
		{
			float k = cfg.swim * swim;
			float s = MathHelper.sin(swimPhase + off);
			float c = MathHelper.cos(swimPhase + off);
			float pull = 0.5f + 0.5f * s;
			tz += -0.22f * pull * k;
			tx += side * (0.10f * c) * k;
			ty += -0.08f * (1.0f - pull) * k;
			rx += -42.0f * s * k;
			ry += side * -18.0f * c * k;
			rz += side * 10.0f * pull * k;
		}

		// ---------- Equip ----------
		{
			float k = cfg.equip * equipProgress;
			tx += -side * 0.12f * k;
			ty += -0.08f * k;
			rx += 28.0f * k;
			rz += side * -14.0f * k;
			ry += side * 8.0f * k;
		}

		// ---------- Attack / mining punch ----------
		if (hand == Hand.MAIN_HAND) {
			float p = player.getHandSwingProgress(td);
			if (p > 0.0f) {
				float k = cfg.attack;
				// fast wind-up, snappy jab, soft recovery
				float jab = MathHelper.sin(MathHelper.sqrt(p) * (float) Math.PI);
				float recoil = MathHelper.sin(p * p * (float) Math.PI);
				float windUp = p < 0.18f ? (p / 0.18f) : 0.0f;

				tz += (-0.38f * jab + 0.05f * windUp) * k;
				ty += (0.06f * jab - 0.02f * windUp) * k;
				tx += -side * (0.10f * jab) * k;
				rx += (-22.0f * jab + 6.0f * recoil + 8.0f * windUp) * k;
				ry += side * -14.0f * jab * k;
				rz += side * 9.0f * jab * k;
			}
		}

		// Scale everything by the global intensity
		tx *= g; ty *= g; tz *= g;
		rx *= g; ry *= g; rz *= g;

		// Rotate around the shoulder, then translate
		matrices.translate(tx, ty, tz);
		double px = SHOULDER_X * side;
		matrices.translate(px, SHOULDER_Y, SHOULDER_Z);
		matrices.multiply(Vector3f.POSITIVE_Y.getDegreesQuaternion(ry));
		matrices.multiply(Vector3f.POSITIVE_X.getDegreesQuaternion(rx));
		matrices.multiply(Vector3f.POSITIVE_Z.getDegreesQuaternion(rz));
		matrices.translate(-px, -SHOULDER_Y, -SHOULDER_Z);
	}
}
