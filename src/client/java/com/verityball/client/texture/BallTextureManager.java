package com.verityball.client.texture;

import com.mojang.blaze3d.platform.NativeImage;
import com.verityball.VerityBallMod;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * 从 Minecraft 配置目录读取球灵的外部 PNG，并注册成可供实体渲染的动态纹理。
 */
public final class BallTextureManager {
	public static final String DEFAULT_CHARACTER_ID = "default";
	public static final Path DEFAULT_TEXTURE_PATH = FabricLoader.getInstance()
			.getConfigDir()
			.resolve("verity_ball")
			.resolve("characters")
			.resolve(DEFAULT_CHARACTER_ID)
			.resolve("texture.png");

	private static final ResourceLocation FALLBACK_TEXTURE =
			VerityBallMod.id("textures/entity/ball_spirit.png");
	private static final ResourceLocation DYNAMIC_TEXTURE =
			VerityBallMod.id("character/default");

	private static ResourceLocation activeTexture = FALLBACK_TEXTURE;
	private static long loadedModifiedTime = -1L;
	private static int ticksUntilFileCheck;

	private BallTextureManager() {
	}

	public static void loadDefaultTexture(Minecraft client) {
		try {
			Files.createDirectories(DEFAULT_TEXTURE_PATH.getParent());

			if (!Files.isRegularFile(DEFAULT_TEXTURE_PATH)) {
				VerityBallMod.LOGGER.warn(
						"尚未找到外部球灵纹理：{}；将显示内置默认球灵",
						DEFAULT_TEXTURE_PATH
				);
				activeTexture = FALLBACK_TEXTURE;
				loadedModifiedTime = -1L;
				return;
			}

			try (InputStream input = Files.newInputStream(DEFAULT_TEXTURE_PATH)) {
				NativeImage image = NativeImage.read(input);
				validateImage(image);

				client.getTextureManager().release(DYNAMIC_TEXTURE);
				client.getTextureManager().register(DYNAMIC_TEXTURE, new DynamicTexture(image));
				activeTexture = DYNAMIC_TEXTURE;
				loadedModifiedTime = Files.getLastModifiedTime(DEFAULT_TEXTURE_PATH).toMillis();

				VerityBallMod.LOGGER.info(
						"外部球灵纹理加载成功：{}（{} × {}）",
						DEFAULT_TEXTURE_PATH,
						image.getWidth(),
						image.getHeight()
				);
			}
		} catch (IOException | IllegalArgumentException error) {
			activeTexture = FALLBACK_TEXTURE;
			VerityBallMod.LOGGER.error("外部球灵纹理加载失败，将使用内置默认外观", error);
		}
	}

	public static void tick(Minecraft client) {
		if (--ticksUntilFileCheck > 0) {
			return;
		}
		ticksUntilFileCheck = 20;

		try {
			long currentModifiedTime = Files.isRegularFile(DEFAULT_TEXTURE_PATH)
					? Files.getLastModifiedTime(DEFAULT_TEXTURE_PATH).toMillis()
					: -1L;
			if (currentModifiedTime != loadedModifiedTime) {
				loadDefaultTexture(client);
			}
		} catch (IOException error) {
			VerityBallMod.LOGGER.warn("检查球灵纹理更新时失败", error);
		}
	}

	public static ResourceLocation getActiveTexture() {
		return activeTexture;
	}

	private static void validateImage(NativeImage image) {
		if (image.getWidth() <= 0 || image.getHeight() <= 0) {
			image.close();
			throw new IllegalArgumentException("图片尺寸无效");
		}
		if (image.getWidth() > 2048 || image.getHeight() > 2048) {
			image.close();
			throw new IllegalArgumentException("图片最大不能超过 2048 × 2048");
		}
		if (image.getWidth() != image.getHeight() * 2) {
			VerityBallMod.LOGGER.warn(
					"球面纹理推荐使用 2:1 比例，当前为 {} × {}",
					image.getWidth(),
					image.getHeight()
			);
		}
	}
}
