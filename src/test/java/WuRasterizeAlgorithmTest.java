import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class WuRasterizeAlgorithmTest {

    // Погрешность для сравнения float после упаковки в 8-битный канал (1 / 255 ≈ 0.00392)
    private static final float EPS = 0.005f;

    @Nested
    @DisplayName("Тесты модели цвета ColorRGB")
    class ColorRGBTests {

        @Test
        @DisplayName("Конвертация в ARGB и обратно сохраняет значения")
        void testToAndFromARGB() {
            ColorRGB original = new ColorRGB(1.0f, 0.5f, 0.0f);
            int argb = original.toARGB();
            ColorRGB restored = ColorRGB.fromARGB(argb);

            assertEquals(1.0f, restored.getR(), EPS);
            assertEquals(0.5f, restored.getG(), EPS);
            assertEquals(0.0f, restored.getB(), EPS);
        }

        @Test
        @DisplayName("toARGB корректно обрезает значения за пределами [0.0, 1.0]")
        void testClampingInToARGB() {
            ColorRGB outOfBounds = new ColorRGB(-0.5f, 1.8f, 0.5f);
            int argb = outOfBounds.toARGB();
            assertEquals(0xFF00FF80, argb);
        }

        @Test
        @DisplayName("Линейная интерполяция (lerp) работает корректно на концах и в середине")
        void testLerp() {
            ColorRGB black = new ColorRGB(0f, 0f, 0f);
            ColorRGB white = new ColorRGB(1f, 1f, 1f);

            ColorRGB mid = ColorRGB.lerp(black, white, 0.5f);
            assertEquals(0.5f, mid.getR(), 1e-5f);
            assertEquals(0.5f, mid.getG(), 1e-5f);
            assertEquals(0.5f, mid.getB(), 1e-5f);

            ColorRGB clampedLow = ColorRGB.lerp(black, white, -2.0f);
            assertEquals(0.0f, clampedLow.getR(), 1e-5f);

            ColorRGB clampedHigh = ColorRGB.lerp(black, white, 3.0f);
            assertEquals(1.0f, clampedHigh.getR(), 1e-5f);
        }
    }

    @Nested
    @DisplayName("Тесты буфера кадра BufferedImageCanvas и стратегий ColorBlender")
    class CanvasAndBlenderTests {

        @Test
        @DisplayName("Холст заполняется фоновым цветом при создании")
        void testBackgroundInitialization() {
            ColorRGB bg = new ColorRGB(0.2f, 0.4f, 0.6f);
            PixelSurface canvas = new BufferedImageCanvas(10, 10, bg);

            for (int y = 0; y < 10; y++) {
                for (int x = 0; x < 10; x++) {
                    ColorRGB px = canvas.getPixel(x, y);
                    assertEquals(0.2f, px.getR(), EPS);
                    assertEquals(0.4f, px.getG(), EPS);
                    assertEquals(0.6f, px.getB(), EPS);
                }
            }
        }

        @Test
        @DisplayName("Обращение за пределы границ холста не вызывает исключений")
        void testOutOfBoundsSafety() {
            PixelSurface canvas = new BufferedImageCanvas(10, 10, new ColorRGB(0, 0, 0));
            ColorRGB red = new ColorRGB(1, 0, 0);

            assertDoesNotThrow(() -> {
                canvas.setPixel(-1, 5, red);
                canvas.setPixel(10, 5, red);
                canvas.blendPixel(5, -1, red, 0.5f);
                canvas.blendPixel(5, 10, red, 0.5f);
            });

            ColorRGB outPx = canvas.getPixel(-5, 20);
            assertEquals(0f, outPx.getR(), 1e-5f);
            assertEquals(0f, outPx.getG(), 1e-5f);
            assertEquals(0f, outPx.getB(), 1e-5f);
        }

        @Test
        @DisplayName("Полиморфная подмена ColorBlender меняет поведение смешивания пикселей")
        void testPolymorphicColorBlenders() {
            ColorRGB bg = new ColorRGB(0.4f, 0.0f, 0.0f);
            ColorRGB fg = new ColorRGB(0.4f, 0.6f, 0.0f);

            PixelSurface alphaCanvas = new BufferedImageCanvas(5, 5, bg, new AlphaColorBlender());
            alphaCanvas.blendPixel(2, 2, fg, 0.5f);
            ColorRGB alphaRes = alphaCanvas.getPixel(2, 2);
            assertEquals(0.4f, alphaRes.getR(), EPS);
            assertEquals(0.3f, alphaRes.getG(), EPS);

            PixelSurface additiveCanvas = new BufferedImageCanvas(5, 5, bg, new AdditiveColorBlender());
            additiveCanvas.blendPixel(2, 2, fg, 0.5f);
            ColorRGB addRes = additiveCanvas.getPixel(2, 2);
            assertEquals(0.6f, addRes.getR(), EPS);
            assertEquals(0.3f, addRes.getG(), EPS);
        }
    }

    @Nested
    @DisplayName("Тесты растеризации по алгоритму Ву (WuLineRasterizer)")
    class DrawLineWuTests {

        private final ColorRGB BLACK = new ColorRGB(0, 0, 0);
        private final ColorRGB WHITE = new ColorRGB(1, 1, 1);
        private final ColorRGB RED = new ColorRGB(1, 0, 0);
        private final ColorRGB BLUE = new ColorRGB(0, 0, 1);
        private final LineRasterizer wuRasterizer = new WuLineRasterizer();

        @Test
        @DisplayName("Вырожденный отрезок (точка) закрашивает ровно один пиксель")
        void testZeroLengthSegment() {
            PixelSurface canvas = new BufferedImageCanvas(10, 10, BLACK);
            wuRasterizer.drawLine(canvas, 4.2f, 5.8f, RED, 4.2f, 5.8f, BLUE);

            ColorRGB center = canvas.getPixel(4, 6);
            assertEquals(1.0f, center.getR(), EPS);
            assertEquals(0.0f, center.getB(), EPS);

            assertEquals(0.0f, canvas.getPixel(3, 6).getR(), EPS);
            assertEquals(0.0f, canvas.getPixel(5, 6).getR(), EPS);
            assertEquals(0.0f, canvas.getPixel(4, 5).getR(), EPS);
            assertEquals(0.0f, canvas.getPixel(4, 7).getR(), EPS);
        }

        @Test
        @DisplayName("Горизонтальная линия по целым координатам не размывается по вертикали")
        void testIntegerHorizontalLine() {
            PixelSurface canvas = new BufferedImageCanvas(20, 10, BLACK);
            wuRasterizer.drawLine(canvas, 2, 5, WHITE, 15, 5, WHITE);

            for (int x = 3; x <= 14; x++) {
                assertEquals(1.0f, canvas.getPixel(x, 5).getR(), EPS);
                assertEquals(0.0f, canvas.getPixel(x, 4).getR(), EPS);
                assertEquals(0.0f, canvas.getPixel(x, 6).getR(), EPS);
            }
        }

        @Test
        @DisplayName("Вертикальная линия (steep = true) рисуется корректно")
        void testIntegerVerticalLine() {
            PixelSurface canvas = new BufferedImageCanvas(10, 20, BLACK);
            wuRasterizer.drawLine(canvas, 5, 2, WHITE, 5, 15, WHITE);

            for (int y = 3; y <= 14; y++) {
                assertEquals(1.0f, canvas.getPixel(5, y).getR(), EPS);
                assertEquals(0.0f, canvas.getPixel(4, y).getR(), EPS);
                assertEquals(0.0f, canvas.getPixel(6, y).getR(), EPS);
            }
        }

        @Test
        @DisplayName("Наклонная линия генерирует сглаженные пиксели в Wu и не генерирует в Bresenham")
        void testAntialiasingPolymorphismBetweenWuAndBresenham() {
            PixelSurface wuCanvas = new BufferedImageCanvas(20, 20, BLACK);
            PixelSurface bresenhamCanvas = new BufferedImageCanvas(20, 20, BLACK);

            LineRasterizer wu = new WuLineRasterizer();
            LineRasterizer bresenham = new BresenhamLineRasterizer();

            wu.drawLine(wuCanvas, 2, 2, WHITE, 17, 7, WHITE);
            bresenham.drawLine(bresenhamCanvas, 2, 2, WHITE, 17, 7, WHITE);

            assertTrue(hasSemiTransparentPixels(wuCanvas),
                    "WuLineRasterizer должен создавать сглаживающие полутоновые пиксели");
            assertFalse(hasSemiTransparentPixels(bresenhamCanvas),
                    "BresenhamLineRasterizer не должен создавать полутоновые пиксели");
        }

        @Test
        @DisplayName("Цветовой градиент плавно меняется от начала к концу отрезка")
        void testColorGradient() {
            PixelSurface canvas = new BufferedImageCanvas(22, 10, BLACK);
            wuRasterizer.drawLine(canvas, 1, 5, RED, 20, 5, BLUE);

            ColorRGB start = canvas.getPixel(2, 5);
            ColorRGB mid = canvas.getPixel(10, 5);
            ColorRGB end = canvas.getPixel(19, 5);

            assertTrue(start.getR() > start.getB());
            assertEquals(mid.getR(), mid.getB(), 0.1f);
            assertTrue(end.getB() > end.getR());
        }

        @Test
        @DisplayName("Симметрия: отрисовка от A к B идентична отрисовке от B к A (включая цвета)")
        void testDirectionSymmetry() {
            PixelSurface c1 = new BufferedImageCanvas(30, 30, BLACK);
            PixelSurface c2 = new BufferedImageCanvas(30, 30, BLACK);

            wuRasterizer.drawLine(c1, 3.3f, 4.7f, RED, 25.8f, 12.2f, BLUE);
            wuRasterizer.drawLine(c2, 25.8f, 12.2f, BLUE, 3.3f, 4.7f, RED);
            assertSurfacesEqual(c1, c2, 0.02f);

            PixelSurface c3 = new BufferedImageCanvas(30, 30, BLACK);
            PixelSurface c4 = new BufferedImageCanvas(30, 30, BLACK);

            wuRasterizer.drawLine(c3, 6.1f, 2.4f, RED, 11.9f, 27.6f, BLUE);
            wuRasterizer.drawLine(c4, 11.9f, 27.6f, BLUE, 6.1f, 2.4f, RED);
            assertSurfacesEqual(c3, c4, 0.02f);
        }

        @Test
        @DisplayName("Отрисовка отрезков с отрицательными координатами работает корректно")
        void testNegativeCoordinatesAndClipping() {
            PixelSurface canvas = new BufferedImageCanvas(20, 20, BLACK);

            assertDoesNotThrow(() ->
                    WuRasterizeAlgorithm.drawLineWu(canvas, -10.5f, -5.5f, RED, 15.5f, 15.5f, WHITE)
            );

            boolean hasDrawnPixels = false;
            for (int y = 0; y < 20; y++) {
                for (int x = 0; x < 20; x++) {
                    if (canvas.getPixel(x, y).getR() > 0.1f) {
                        hasDrawnPixels = true;
                        break;
                    }
                }
            }
            assertTrue(hasDrawnPixels);
        }

        @Test
        @DisplayName("RasterScene полиморфно рендерит разные RasterPrimitive на произвольную PixelSurface")
        void testRasterSceneAndCustomPixelSurfacePolymorphism() {
            Map<String, ColorRGB> writtenPixels = new HashMap<>();
            PixelSurface inMemorySurface = new PixelSurface() {
                @Override
                public int getWidth() {
                    return 100;
                }

                @Override
                public int getHeight() {
                    return 100;
                }

                @Override
                public void setPixel(int x, int y, ColorRGB color) {
                    writtenPixels.put(x + "," + y, color);
                }

                @Override
                public ColorRGB getPixel(int x, int y) {
                    return writtenPixels.getOrDefault(x + "," + y, BLACK);
                }

                @Override
                public void blendPixel(int x, int y, ColorRGB color, float alpha) {
                    if (alpha > 0.0f) {
                        writtenPixels.put(x + "," + y, color);
                    }
                }
            };

            RasterScene scene = new RasterScene();
            scene.addPrimitive(new PointPrimitive(10, 10, RED));
            scene.addPrimitive(new LineSegmentPrimitive(20, 20, RED, 40, 25, BLUE));
            scene.addPrimitive(new RadialStarPrimitive(50, 50, 15, 8, WHITE));

            scene.render(inMemorySurface, new WuLineRasterizer());
            assertFalse(writtenPixels.isEmpty(), "Сцена должна отрендериться в пользовательскую PixelSurface");
            assertEquals(RED, writtenPixels.get("10,10"));
        }

        private boolean hasSemiTransparentPixels(PixelSurface canvas) {
            for (int y = 0; y < canvas.getHeight(); y++) {
                for (int x = 0; x < canvas.getWidth(); x++) {
                    float brightness = canvas.getPixel(x, y).getR();
                    if (brightness > 0.05f && brightness < 0.95f) {
                        return true;
                    }
                }
            }
            return false;
        }

        private void assertSurfacesEqual(PixelSurface expected, PixelSurface actual, float delta) {
            assertEquals(expected.getWidth(), actual.getWidth());
            assertEquals(expected.getHeight(), actual.getHeight());

            for (int y = 0; y < expected.getHeight(); y++) {
                for (int x = 0; x < expected.getWidth(); x++) {
                    ColorRGB p1 = expected.getPixel(x, y);
                    ColorRGB p2 = actual.getPixel(x, y);
                    assertEquals(p1.getR(), p2.getR(), delta, String.format("Несовпадение R в (%d, %d)", x, y));
                    assertEquals(p1.getG(), p2.getG(), delta, String.format("Несовпадение G в (%d, %d)", x, y));
                    assertEquals(p1.getB(), p2.getB(), delta, String.format("Несовпадение B в (%d, %d)", x, y));
                }
            }
        }
    }
}
