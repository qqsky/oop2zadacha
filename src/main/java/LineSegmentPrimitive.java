/**
 * Примитив — отрезок между двумя цветными вершинами.
 */
public class LineSegmentPrimitive implements RasterPrimitive {

    private final ColoredVertex start;
    private final ColoredVertex end;

    public LineSegmentPrimitive(ColoredVertex start, ColoredVertex end) {
        this.start = start;
        this.end = end;
    }

    public LineSegmentPrimitive(float x0, float y0, ColorRGB c0, float x1, float y1, ColorRGB c1) {
        this(new ColoredVertex(x0, y0, c0), new ColoredVertex(x1, y1, c1));
    }

    @Override
    public void render(PixelSurface surface, LineRasterizer rasterizer) {
        rasterizer.drawLine(surface, start, end);
    }
}
