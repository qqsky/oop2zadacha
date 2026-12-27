/**
 * Полиморфная стратегия растеризации отрезков с цветовой интерполяцией (паттерн «Стратегия»).
 */
public interface LineRasterizer {
    void drawLine(PixelSurface surface, ColoredVertex start, ColoredVertex end);

    default void drawLine(PixelSurface surface,
                          float x0, float y0, ColorRGB c0,
                          float x1, float y1, ColorRGB c1) {
        drawLine(surface, new ColoredVertex(x0, y0, c0), new ColoredVertex(x1, y1, c1));
    }
}
