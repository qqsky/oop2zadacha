import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Векторная сцена, содержащая полиморфную коллекцию {@link RasterPrimitive}.
 * Может быть отрендерена любым {@link LineRasterizer} на любую {@link PixelSurface}.
 */
public class RasterScene {

    private final List<RasterPrimitive> primitives = new ArrayList<>();

    public void addPrimitive(RasterPrimitive primitive) {
        if (primitive != null) {
            primitives.add(primitive);
        }
    }

    public List<RasterPrimitive> getPrimitives() {
        return Collections.unmodifiableList(primitives);
    }

    public void render(PixelSurface surface, LineRasterizer rasterizer) {
        for (RasterPrimitive primitive : primitives) {
            primitive.render(surface, rasterizer);
        }
    }
}
