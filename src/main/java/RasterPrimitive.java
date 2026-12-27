/**
 * Полиморфный графический примитив сцены (точка, отрезок, радиальная звезда и т.д.).
 */
public interface RasterPrimitive {
    void render(PixelSurface surface, LineRasterizer rasterizer);
}
