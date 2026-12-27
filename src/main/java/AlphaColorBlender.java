/**
 * Стандартный альфа-блендинг (SRC_OVER): {@code fg * alpha + bg * (1 - alpha)}.
 */
public class AlphaColorBlender implements ColorBlender {

    @Override
    public ColorRGB blend(ColorRGB foreground, ColorRGB background, float alpha) {
        float clamped = Math.max(0.0f, Math.min(1.0f, alpha));
        return new ColorRGB(
                foreground.getR() * clamped + background.getR() * (1.0f - clamped),
                foreground.getG() * clamped + background.getG() * (1.0f - clamped),
                foreground.getB() * clamped + background.getB() * (1.0f - clamped)
        );
    }
}
