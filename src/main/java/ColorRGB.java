import java.util.Objects;

/**
 * Неизменяемая (immutable) модель цвета RGB в диапазоне float [0.0; 1.0] с инкапсулированными полями.
 */
public final class ColorRGB {
    private final float r;
    private final float g;
    private final float b;

    public ColorRGB(float r, float g, float b) {
        this.r = r;
        this.g = g;
        this.b = b;
    }

    public float getR() {
        return r;
    }

    public float getG() {
        return g;
    }

    public float getB() {
        return b;
    }

    public static ColorRGB lerp(ColorRGB c0, ColorRGB c1, float t) {
        float clampedT = Math.max(0.0f, Math.min(1.0f, t));
        return new ColorRGB(
                c0.r + clampedT * (c1.r - c0.r),
                c0.g + clampedT * (c1.g - c0.g),
                c0.b + clampedT * (c1.b - c0.b)
        );
    }

    public int toARGB() {
        int ir = Math.round(Math.max(0.0f, Math.min(1.0f, r)) * 255.0f);
        int ig = Math.round(Math.max(0.0f, Math.min(1.0f, g)) * 255.0f);
        int ib = Math.round(Math.max(0.0f, Math.min(1.0f, b)) * 255.0f);
        return (0xFF << 24) | (ir << 16) | (ig << 8) | ib;
    }

    public static ColorRGB fromARGB(int argb) {
        float red = ((argb >> 16) & 0xFF) / 255.0f;
        float green = ((argb >> 8) & 0xFF) / 255.0f;
        float blue = (argb & 0xFF) / 255.0f;
        return new ColorRGB(red, green, blue);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ColorRGB other)) {
            return false;
        }
        return Float.compare(r, other.r) == 0
                && Float.compare(g, other.g) == 0
                && Float.compare(b, other.b) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(r, g, b);
    }

    @Override
    public String toString() {
        return "ColorRGB(" + r + ", " + g + ", " + b + ")";
    }
}
