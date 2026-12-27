/**
 * Составной примитив: веер лучей по всем 8 октантам с градиентом от центра к краям.
 */
public class RadialStarPrimitive implements RasterPrimitive {

    private final float centerX;
    private final float centerY;
    private final float radius;
    private final int rayCount;
    private final ColorRGB centerColor;

    public RadialStarPrimitive(float centerX, float centerY, float radius, int rayCount, ColorRGB centerColor) {
        this.centerX = centerX;
        this.centerY = centerY;
        this.radius = radius;
        this.rayCount = rayCount;
        this.centerColor = centerColor;
    }

    @Override
    public void render(PixelSurface surface, LineRasterizer rasterizer) {
        ColoredVertex center = new ColoredVertex(centerX, centerY, centerColor);
        for (int i = 0; i < rayCount; i++) {
            double angle = i * (2.0 * Math.PI / rayCount);
            float x1 = (float) (centerX + radius * Math.cos(angle));
            float y1 = (float) (centerY + radius * Math.sin(angle));

            ColorRGB rayColor = new ColorRGB(
                    (float) (0.5 + 0.5 * Math.sin(angle)),
                    (float) (0.5 + 0.5 * Math.sin(angle + 2.0)),
                    (float) (0.5 + 0.5 * Math.sin(angle + 4.0))
            );
            ColoredVertex outer = new ColoredVertex(x1, y1, rayColor);

            // Чередуем направление от центра / к центру для проверки симметрии алгоритма
            if (i % 2 == 0) {
                rasterizer.drawLine(surface, center, outer);
            } else {
                rasterizer.drawLine(surface, outer, center);
            }
        }
    }
}
