package com.verityball.client.renderer;

import com.verityball.entity.BallEntity;
import com.verityball.client.texture.BallTextureManager;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

/**
 * 直接生成 UV 球面的自定义渲染器。
 *
 * <p>24 × 16 个小面足以让单个伙伴看起来圆润，同时给后续图片纹理保留
 * 标准的经纬度 UV 坐标。</p>
 */
public class BallEntityRenderer extends EntityRenderer<BallEntity> {
	private static final int LONGITUDE_SEGMENTS = 24;
	private static final int LATITUDE_SEGMENTS = 16;
	private static final float RADIUS = 0.48F;

	public BallEntityRenderer(EntityRendererProvider.Context context) {
		super(context);
		shadowRadius = 0.48F;
		shadowStrength = 0.7F;
	}

	@Override
	public void render(
			BallEntity entity,
			float entityYaw,
			float partialTick,
			PoseStack poseStack,
			MultiBufferSource bufferSource,
			int packedLight
	) {
		poseStack.pushPose();

		// Entity 坐标位于脚底，因此先把球心抬高一个半径。
		poseStack.translate(0.0F, RADIUS, 0.0F);

		// 先朝向移动方向，再围绕本地 X 轴滚动。
		poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - entityYaw));
		poseStack.mulPose(Axis.XP.rotation(entity.getRollAngle(partialTick)));
		poseStack.scale(RADIUS, RADIUS, RADIUS);

		ResourceLocation texture = BallTextureManager.getActiveTexture();
		VertexConsumer consumer = bufferSource.getBuffer(RenderType.entityCutoutNoCull(texture));
		PoseStack.Pose pose = poseStack.last();

		for (int latitude = 0; latitude < LATITUDE_SEGMENTS; latitude++) {
			float v0 = (float) latitude / LATITUDE_SEGMENTS;
			float v1 = (float) (latitude + 1) / LATITUDE_SEGMENTS;
			float theta0 = (float) (-Math.PI / 2.0D + Math.PI * v0);
			float theta1 = (float) (-Math.PI / 2.0D + Math.PI * v1);

			for (int longitude = 0; longitude < LONGITUDE_SEGMENTS; longitude++) {
				float u0 = (float) longitude / LONGITUDE_SEGMENTS;
				float u1 = (float) (longitude + 1) / LONGITUDE_SEGMENTS;
				float phi0 = (float) (Math.PI * 2.0D * u0);
				float phi1 = (float) (Math.PI * 2.0D * u1);

				addSphereVertex(consumer, pose, theta0, phi0, u0, 1.0F - v0, packedLight);
				addSphereVertex(consumer, pose, theta0, phi1, u1, 1.0F - v0, packedLight);
				addSphereVertex(consumer, pose, theta1, phi1, u1, 1.0F - v1, packedLight);
				addSphereVertex(consumer, pose, theta1, phi0, u0, 1.0F - v1, packedLight);
			}
		}

		poseStack.popPose();
		super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
	}

	private static void addSphereVertex(
			VertexConsumer consumer,
			PoseStack.Pose pose,
			float theta,
			float phi,
			float u,
			float v,
			int packedLight
	) {
		float cosTheta = (float) Math.cos(theta);
		float x = cosTheta * (float) Math.cos(phi);
		float y = (float) Math.sin(theta);
		float z = cosTheta * (float) Math.sin(phi);

		consumer.addVertex(pose, x, y, z)
				// 纯白顶点色会保留上传图片的原始颜色。
				.setColor(255, 255, 255, 255)
				.setUv(u, v)
				.setOverlay(OverlayTexture.NO_OVERLAY)
				.setLight(packedLight)
				.setNormal(pose, x, y, z);
	}

	@Override
	public ResourceLocation getTextureLocation(BallEntity entity) {
		return BallTextureManager.getActiveTexture();
	}
}
