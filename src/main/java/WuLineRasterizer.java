/**
 * Растеризация отрезков по алгоритму Сяолиня Ву со сглаживанием (антиалиасингом)
 * и покомпонентной интерполяцией цвета вдоль отрезка.
 */
public class WuLineRasterizer extends AbstractLineRasterizer {

    private static float ipart(float x) {
        return (float) Math.floor(x);
    }

    private static float fpart(float x) {
        return x - (float) Math.floor(x);
    }

    private static float rfpart(float x) {
        return 1.0f - fpart(x);
    }

    @Override
    protected void rasterizeSegment(PixelSurface surface, ColoredVertex start, ColoredVertex end) {
        float x0 = start.getX();
        float y0 = start.getY();
        ColorRGB c0 = start.getColor();
        float x1 = end.getX();
        float y1 = end.getY();
        ColorRGB c1 = end.getColor();

        boolean steep = Math.abs(y1 - y0) > Math.abs(x1 - x0);

        if (steep) {
            float tmp = x0;
            x0 = y0;
            y0 = tmp;
            tmp = x1;
            x1 = y1;
            y1 = tmp;
        }

        if (x0 > x1) {
            float tmp = x0;
            x0 = x1;
            x1 = tmp;
            tmp = y0;
            y0 = y1;
            y1 = tmp;
            ColorRGB cTmp = c0;
            c0 = c1;
            c1 = cTmp;
        }

        float dx = x1 - x0;
        float dy = y1 - y0;
        float gradient = (dx == 0.0f) ? 1.0f : (dy / dx);

        // Первая конечная точка
        float xend = Math.round(x0);
        float yend = y0 + gradient * (xend - x0);
        float xgap = rfpart(x0 + 0.5f);
        int xpxl1 = (int) xend;
        int ypxl1 = (int) ipart(yend);

        float t1 = (xpxl1 - x0) / dx;
        ColorRGB col1 = ColorRGB.lerp(c0, c1, t1);
        plot(surface, steep, xpxl1, ypxl1, col1, rfpart(yend) * xgap);
        plot(surface, steep, xpxl1, ypxl1 + 1, col1, fpart(yend) * xgap);

        float intery = yend + gradient;

        // Вторая конечная точка
        xend = Math.round(x1);
        yend = y1 + gradient * (xend - x1);
        xgap = fpart(x1 + 0.5f);
        int xpxl2 = (int) xend;
        int ypxl2 = (int) ipart(yend);

        float t2 = (xpxl2 - x0) / dx;
        ColorRGB col2 = ColorRGB.lerp(c0, c1, t2);
        plot(surface, steep, xpxl2, ypxl2, col2, rfpart(yend) * xgap);
        plot(surface, steep, xpxl2, ypxl2 + 1, col2, fpart(yend) * xgap);

        // Основной цикл растеризации вдоль ведущей оси
        for (int x = xpxl1 + 1; x <= xpxl2 - 1; x++) {
            float t = (x - x0) / dx;
            ColorRGB col = ColorRGB.lerp(c0, c1, t);
            int iy = (int) ipart(intery);

            plot(surface, steep, x, iy, col, rfpart(intery));
            plot(surface, steep, x, iy + 1, col, fpart(intery));

            intery += gradient;
        }
    }
}
