import java.util.Objects;

/**
 * Абстрактный базовый растеризатор отрезков (паттерн «Шаблонный метод»).
 * Проверяет аргументы и обрабатывает вырожденный отрезок (точку),
 * делегируя основной алгоритм растеризации конкретным подклассам.
 */
public abstract class AbstractLineRasterizer implements LineRasterizer {

    protected static final float EPS = 1e-5f;

    @Override
    public final void drawLine(PixelSurface surface, ColoredVertex start, ColoredVertex end) {
        Objects.requireNonNull(surface, "PixelSurface cannot be null");
        Objects.requireNonNull(start, "Start vertex cannot be null");
        Objects.requireNonNull(end, "End vertex cannot be null");

        if (isDegenerate(start, end)) {
            surface.blendPixel(Math.round(start.getX()), Math.round(start.getY()), start.getColor(), 1.0f);
            return;
        }

        rasterizeSegment(surface, start, end);
    }

    protected boolean isDegenerate(ColoredVertex start, ColoredVertex end) {
        return Math.abs(start.getX() - end.getX()) < EPS
                && Math.abs(start.getY() - end.getY()) < EPS;
    }

    protected void plot(PixelSurface surface, boolean steep, int x, int y, ColorRGB color, float alpha) {
        if (steep) {
            surface.blendPixel(y, x, color, alpha);
        } else {
            surface.blendPixel(x, y, color, alpha);
        }
    }

    protected abstract void rasterizeSegment(PixelSurface surface, ColoredVertex start, ColoredVertex end);
}
