/**
 * Примитив — одиночная цветная точка (вырожденный отрезок).
 */
public class PointPrimitive implements RasterPrimitive {

    private final ColoredVertex vertex;

    public PointPrimitive(float x, float y, ColorRGB color) {
        this.vertex = new ColoredVertex(x, y, color);
    }

    @Override
    public void render(PixelSurface surface, LineRasterizer rasterizer) {
        rasterizer.drawLine(surface, vertex, vertex);
    }
}
