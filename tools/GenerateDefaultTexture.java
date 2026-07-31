import javax.imageio.ImageIO;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * 生成一张 2:1 的开发用球面纹理，便于验证 UV 方向、接缝和滚动。
 */
public final class GenerateDefaultTexture {
	public static void main(String[] args) throws Exception {
		if (args.length < 1 || args.length > 2) {
			throw new IllegalArgumentException("请提供纹理输出路径，可选提供图标输出路径");
		}

		Path output = Path.of(args[0]);
		Files.createDirectories(output.getParent());

		BufferedImage image = new BufferedImage(1024, 512, BufferedImage.TYPE_INT_ARGB);
		Graphics2D graphics = image.createGraphics();
		graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

		graphics.setPaint(new GradientPaint(0, 0, new Color(143, 243, 220), 0, 512, new Color(20, 124, 120)));
		graphics.fillRect(0, 0, 1024, 512);

		graphics.setColor(new Color(16, 107, 112, 100));
		graphics.fillRect(0, 250, 1024, 12);

		drawEye(graphics, 420, 220);
		drawEye(graphics, 604, 220);

		graphics.setColor(new Color(255, 145, 155, 90));
		graphics.fillOval(300, 280, 100, 70);
		graphics.fillOval(624, 280, 100, 70);

		graphics.setColor(new Color(16, 47, 60));
		graphics.setStroke(new BasicStroke(18, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		graphics.drawArc(450, 270, 124, 95, 200, 140);

		graphics.setColor(new Color(255, 209, 102));
		int[] starX = {512, 523, 558, 530, 540, 512, 484, 494, 466, 501};
		int[] starY = {56, 90, 90, 111, 146, 127, 146, 111, 90, 90};
		graphics.fillPolygon(starX, starY, starX.length);

		// 左右边缘使用完全相同的标记，进入球体后应无明显接缝。
		graphics.setColor(new Color(232, 255, 249, 75));
		graphics.fillOval(70, 330, 28, 28);
		graphics.fillOval(926, 330, 28, 28);

		graphics.dispose();
		ImageIO.write(image, "png", output.toFile());

		if (args.length == 2) {
			generateIcon(Path.of(args[1]));
		}
	}

	private static void generateIcon(Path output) throws Exception {
		Files.createDirectories(output.getParent());
		BufferedImage icon = new BufferedImage(512, 512, BufferedImage.TYPE_INT_ARGB);
		Graphics2D graphics = icon.createGraphics();
		graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

		graphics.setPaint(new GradientPaint(0, 0, new Color(7, 23, 24), 512, 512, new Color(16, 70, 65)));
		graphics.fillRect(0, 0, 512, 512);
		graphics.setColor(new Color(103, 242, 194, 28));
		for (int line = 32; line < 512; line += 48) {
			graphics.drawLine(line, 0, line, 512);
			graphics.drawLine(0, line, 512, line);
		}

		graphics.setColor(new Color(0, 0, 0, 70));
		graphics.fillOval(92, 390, 328, 50);
		graphics.setPaint(new GradientPaint(130, 105, new Color(143, 243, 220), 360, 410, new Color(25, 145, 132)));
		graphics.fillOval(96, 70, 320, 320);

		graphics.setColor(new Color(16, 47, 60));
		graphics.fillOval(175, 178, 58, 82);
		graphics.fillOval(279, 178, 58, 82);
		graphics.setColor(Color.WHITE);
		graphics.fillOval(189, 190, 18, 25);
		graphics.fillOval(293, 190, 18, 25);
		graphics.setColor(new Color(16, 47, 60));
		graphics.setStroke(new BasicStroke(14, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		graphics.drawArc(205, 250, 102, 74, 200, 140);

		graphics.setColor(new Color(255, 209, 102));
		int[] starX = {256, 265, 293, 271, 279, 256, 233, 241, 219, 247};
		int[] starY = {105, 132, 132, 149, 177, 161, 177, 149, 132, 132};
		graphics.fillPolygon(starX, starY, starX.length);

		graphics.dispose();
		ImageIO.write(icon, "png", output.toFile());
	}

	private static void drawEye(Graphics2D graphics, int centerX, int centerY) {
		graphics.setColor(new Color(16, 47, 60));
		graphics.fillOval(centerX - 38, centerY - 52, 76, 104);
		graphics.setColor(Color.WHITE);
		graphics.fillOval(centerX - 24, centerY - 36, 23, 32);
	}
}
