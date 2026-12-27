import javax.swing.*;
import java.awt.*;

/**
 * Точка входа и фасад приложения растеризации по алгоритму Сяолиня Ву.
 * Демонстрирует полиморфный рендеринг сцены {@link RasterScene} с использованием
 * абстракций {@link PixelSurface}, {@link LineRasterizer} и {@link RasterPrimitive}.
 */
public class WuRasterizeAlgorithm {

    private static final LineRasterizer DEFAULT_WU_RASTERIZER = new WuLineRasterizer();

    public static void drawLineWu(PixelSurface surface,
                                  float x0, float y0, ColorRGB c0,
                                  float x1, float y1, ColorRGB c1) {
        DEFAULT_WU_RASTERIZER.drawLine(surface, x0, y0, c0, x1, y1, c1);
    }

    public static RasterScene buildDemoScene(int width, int height) {
        RasterScene scene = new RasterScene();
        float cx = width / 2.0f;
        float cy = height / 2.0f;

        // 1. Все 8 октантов: радиальные лучи
        scene.addPrimitive(new RadialStarPrimitive(cx, cy, 220.0f, 24, new ColorRGB(1.0f, 1.0f, 1.0f)));

        // 2. Вырожденный случай: одиночные точки
        scene.addPrimitive(new PointPrimitive(30, 30, new ColorRGB(1, 0, 0)));
        scene.addPrimitive(new PointPrimitive(35, 30, new ColorRGB(0, 1, 0)));

        // 3. Горизонтальный и вертикальный отрезки с градиентом
        scene.addPrimitive(new LineSegmentPrimitive(30, 70, new ColorRGB(1, 0.2f, 0.2f), 180, 70, new ColorRGB(0.2f, 1, 0.2f)));
        scene.addPrimitive(new LineSegmentPrimitive(70, 30, new ColorRGB(0.2f, 0.2f, 1), 70, 180, new ColorRGB(1, 1, 0.2f)));

        return scene;
    }

    public static void main(String[] args) {
        final int width = 600;
        final int height = 600;

        BufferedImageCanvas canvas = new BufferedImageCanvas(
                width, height, new ColorRGB(0.06f, 0.06f, 0.08f), new AlphaColorBlender()
        );
        LineRasterizer rasterizer = new WuLineRasterizer();
        RasterScene scene = buildDemoScene(width, height);
        scene.render(canvas, rasterizer);

        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Растеризация: Алгоритм Ву (ООП + полиморфизм)");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setResizable(false);

            JPanel panel = new JPanel() {
                @Override
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    g.drawImage(canvas.getImage(), 0, 0, null);
                }
            };
            panel.setPreferredSize(new Dimension(width, height));

            frame.add(panel);
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
