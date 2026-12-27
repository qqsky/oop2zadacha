import java.util.Objects;

/**
 * Неизменяемая 2D-вершина с координатами и цветом.
 */
public final class ColoredVertex {
    private final float x;
    private final float y;
    private final ColorRGB color;

    public ColoredVertex(float x, float y, ColorRGB color) {
        this.x = x;
        this.y = y;
        this.color = Objects.requireNonNull(color, "Vertex color cannot be null");
    }

    public float getX() {
        return x;
    }

    public float getY() {
        return y;
    }

    public ColorRGB getColor() {
        return color;
    }
}
