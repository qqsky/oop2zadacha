/**
 * Абстракция пиксельной поверхности рисования (буфера кадра).
 * Позволяет алгоритмам растеризации работать с любым бэкендом (BufferedImage, массив, мок в тестах).
 */
public interface PixelSurface {
    int getWidth();

    int getHeight();

    void setPixel(int x, int y, ColorRGB color);

    ColorRGB getPixel(int x, int y);

    void blendPixel(int x, int y, ColorRGB color, float alpha);
}
