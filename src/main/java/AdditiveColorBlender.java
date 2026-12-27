/**
 * Аддитивное смешивание цветов (свечение): {@code clamp(bg + fg * alpha)}.
 * Альтернативная полиморфная реализация {@link ColorBlender}.
 */
public class AdditiveColorBlender implements ColorBlender {

    @Override
    public ColorRGB blend(ColorRGB foreground, ColorRGB background, float alpha) {
        float clamped = Math.max(0.0f, Math.min(1.0f, alpha));
        return new ColorRGB(
                Math.min(1.0f, background.getR() + foreground.getR() * clamped),
                Math.min(1.0f, background.getG() + foreground.getG() * clamped),
                Math.min(1.0f, background.getB() + foreground.getB() * clamped)
        );
    }
}
