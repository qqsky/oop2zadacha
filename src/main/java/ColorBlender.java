/**
 * Полиморфная стратегия смешивания цветов пикселей (паттерн «Стратегия»).
 */
public interface ColorBlender {
    ColorRGB blend(ColorRGB foreground, ColorRGB background, float alpha);
}
