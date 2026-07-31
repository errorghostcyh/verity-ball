package com.verityball.client;

import com.verityball.VerityBallMod;
import com.verityball.client.renderer.BallEntityRenderer;
import com.verityball.client.texture.BallTextureManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;

/**
 * 只在玩家客户端执行的入口。模型和动画稍后会在这里注册。
 */
public class VerityBallClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		EntityRendererRegistry.register(VerityBallMod.BALL_ENTITY, BallEntityRenderer::new);
		ClientLifecycleEvents.CLIENT_STARTED.register(BallTextureManager::loadDefaultTexture);
		ClientTickEvents.END_CLIENT_TICK.register(BallTextureManager::tick);
	}
}
