import java.awt.image.BufferedImage;
import java.util.Objects;

/**
 * Реализация {@link PixelSurface} поверх {@link BufferedImage}
 * с подключаемой полиморфной стратегией смешивания цветов {@link ColorBlender}.
 */
public class BufferedImageCanvas implements PixelSurface {

    private final int width;
    private final int height;
    private final BufferedImage image;
    private final ColorBlender blender;

    public BufferedImageCanvas(int width, int height, ColorRGB bg) {
        this(width, height, bg, new AlphaColorBlender());
    }

    public BufferedImageCanvas(int width, int height, ColorRGB bg, ColorBlender blender) {
        this.width = width;
        this.height = height;
        this.blender = Objects.requireNonNull(blender, "ColorBlender cannot be null");
        this.image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        int bgRgb = bg.toARGB();
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                image.setRGB(x, y, bgRgb);
            }
        }
    }

    @Override
    public int getWidth() {
        return width;
    }

    @Override
    public int getHeight() {
        return height;
    }

    public BufferedImage getImage() {
        return image;
    }

    public ColorBlender getBlender() {
        return blender;
    }

    @Override
    public void setPixel(int x, int y, ColorRGB color) {
        if (isInside(x, y)) {
            image.setRGB(x, y, color.toARGB());
        }
    }

    @Override
    public ColorRGB getPixel(int x, int y) {
        if (!isInside(x, y)) {
            return new ColorRGB(0, 0, 0);
        }
        return ColorRGB.fromARGB(image.getRGB(x, y));
    }

    @Override
    public void blendPixel(int x, int y, ColorRGB color, float alpha) {
        if (!isInside(x, y) || alpha <= 0.0f) {
            return;
        }
        ColorRGB bg = getPixel(x, y);
        ColorRGB blended = blender.blend(color, bg, alpha);
        setPixel(x, y, blended);
    }

    private boolean isInside(int x, int y) {
        return x >= 0 && x < width && y >= 0 && y < height;
    }
}
