/**
 * Альтернативная полиморфная реализация {@link LineRasterizer}:
 * целочисленный алгоритм Брезенхэма без антиалиасинга, с цветовой интерполяцией.
 */
public class BresenhamLineRasterizer extends AbstractLineRasterizer {

    @Override
    protected void rasterizeSegment(PixelSurface surface, ColoredVertex start, ColoredVertex end) {
        int x0 = Math.round(start.getX());
        int y0 = Math.round(start.getY());
        int x1 = Math.round(end.getX());
        int y1 = Math.round(end.getY());

        int dx = Math.abs(x1 - x0);
        int dy = Math.abs(y1 - y0);
        int sx = x0 < x1 ? 1 : -1;
        int sy = y0 < y1 ? 1 : -1;
        int err = dx - dy;

        int totalSteps = Math.max(dx, dy);
        int step = 0;

        while (true) {
            float t = totalSteps == 0 ? 0.0f : (float) step / totalSteps;
            ColorRGB color = ColorRGB.lerp(start.getColor(), end.getColor(), t);
            surface.blendPixel(x0, y0, color, 1.0f);

            if (x0 == x1 && y0 == y1) {
                break;
            }
            int e2 = 2 * err;
            if (e2 > -dy) {
                err -= dy;
                x0 += sx;
            }
            if (e2 < dx) {
                err += dx;
                y0 += sy;
            }
            step++;
        }
    }
}
