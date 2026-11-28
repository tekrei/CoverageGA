package cga.utility;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;
import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.imageio.ImageIO;

public class SensorUtility {
	private static final Logger LOGGER = Logger.getLogger(SensorUtility.class.getName());
	private static final int WHITE_PIXEL = Color.WHITE.getRGB();

	public static int calculateArea(final BufferedImage image, String prefix, final boolean saveImage) {
		if (image == null) {
			return 0;
		}
		if (prefix == null) {
			prefix = "";
		}
		int coloredPixels = 0;
		try {
			if (saveImage) {
				ImageIO.write(image, "jpg", new File(prefix + "bas.jpg"));
			}
			if (image.getRaster().getDataBuffer() instanceof DataBufferInt dataBuffer) {
				final int[] pixels = dataBuffer.getData();
				for (final int pixel : pixels) {
					if (pixel != WHITE_PIXEL) {
						coloredPixels++;
					}
				}
				Arrays.fill(pixels, WHITE_PIXEL);
			} else {
				for (int j = 0; j < image.getHeight(); j++) {
					for (int i = 0; i < image.getWidth(); i++) {
						if (image.getRGB(i, j) != WHITE_PIXEL) {
							coloredPixels++;
							image.setRGB(i, j, WHITE_PIXEL);
						}
					}
				}
			}
		} catch (final IOException e) {
			LOGGER.log(Level.WARNING, "Failed to save coverage image", e);
		}
		return coloredPixels;
	}
}
