import javax.swing.*;
import java.awt.*;
import java.util.*;
import java.util.List;

public class SimpleAlghedonodePanel extends JPanel {
    private double satisfaction;
    private JLabel actionLabel;
    private List<Double> satisfactionHistory;
    private static final int HISTORY_SIZE = 100;

    private CombinedVisualizationPanel combinedPanel;
    private JLabel mediaLabel;

    public SimpleAlghedonodePanel() {
        this.satisfaction = 0.5;
        this.satisfactionHistory = new ArrayList<>();

        setLayout(new BorderLayout());
        setPreferredSize(new Dimension(400, 200));
        setBorder(BorderFactory.createTitledBorder("АЛГЕДОНОД"));

        combinedPanel = new CombinedVisualizationPanel();

        JPanel bottomPanel = new JPanel(new BorderLayout());
        actionLabel = new JLabel("Киберсин: Мониторинг", SwingConstants.CENTER);
        actionLabel.setFont(new Font("SansSerif", Font.ITALIC, 12));
        mediaLabel = new JLabel("Медиа: ожидание данных...", SwingConstants.CENTER);
        mediaLabel.setFont(new Font("SansSerif", Font.PLAIN, 11));
        mediaLabel.setForeground(Color.DARK_GRAY);

        bottomPanel.add(actionLabel, BorderLayout.NORTH);
        bottomPanel.add(mediaLabel, BorderLayout.SOUTH);

        // Компоновка
        add(combinedPanel, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    public void updateSatisfaction(double satisfaction, List<CityPoint> cities, String cyberstrideAction, String mediaInfo) {
        this.satisfaction = satisfaction;
        satisfactionHistory.add(satisfaction);

        if (satisfactionHistory.size() > HISTORY_SIZE) {
            satisfactionHistory.remove(0);
        }

        actionLabel.setText("Киберсин: " + cyberstrideAction);
        actionLabel.setForeground(getActionColor(cyberstrideAction));
        mediaLabel.setText(mediaInfo);
        mediaLabel.setForeground(getMediaColor(mediaInfo));

        combinedPanel.repaint();
    }

    private Color getMediaColor(String mediaInfo) {
        if (mediaInfo.contains("✅ Поддержка")) {
            if (mediaInfo.contains("вся страна")) return new Color(0, 180, 0);
            if (mediaInfo.contains("регион")) return new Color(100, 200, 100);
            return new Color(150, 220, 150);
        } else if (mediaInfo.contains("⚠️ Критика")) {
            if (mediaInfo.contains("вся страна")) return new Color(220, 0, 0);
            if (mediaInfo.contains("регион")) return new Color(220, 100, 100);
            return new Color(220, 150, 150);
        }
        return Color.DARK_GRAY;
    }

    private Color getActionColor(String action) {
        if (action == null) return Color.GRAY;
        switch (action) {
            case "CRISIS_INTERVENTION": return new Color(220, 0, 0);
            case "ECONOMIC_STIMULUS": return new Color(255, 140, 0);
            case "SOCIAL_SUPPORT": return new Color(0, 100, 200);
            case "INVEST_IN_SUCCESS": return new Color(0, 180, 0);
            case "EXPAND_SUCCESS": return new Color(100, 220, 100);
            case "MAINTAIN_POLICIES": return new Color(150, 220, 150);
            case "INFRASTRUCTURE_PROJECT": return new Color(160, 100, 220);
            case "EDUCATION_INITIATIVE": return new Color(255, 200, 0);
            case "TECHNOLOGY_INVESTMENT": return new Color(70, 130, 180);
            case "MONITOR_ONLY": return Color.DARK_GRAY;
            default: return Color.GRAY;
        }
    }

    // Комбинированная панель со всем содержимым
    private class CombinedVisualizationPanel extends JPanel {
        private static final int MARGIN = 5;
        private static final int CELL_SIZE = 5;
        private static final int CELL_SPACING = 1;
        private static final int CELLS_PER_ROW = 20;

        public CombinedVisualizationPanel() {
            setPreferredSize(new Dimension(380, 80));
            setBackground(Color.WHITE);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (satisfactionHistory.isEmpty()) return;

            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int width = getWidth();
            int height = getHeight();

            // Разделяем на две части: индикатор+тепловая карта + график
            int leftColumnWidth = 180;
            int graphWidth = width - leftColumnWidth - 2 * MARGIN;

            // Рисуем левый столбец (индикатор сверху + тепловая карта снизу)
            drawLeftColumn(g2d, MARGIN, MARGIN, leftColumnWidth, height - 2 * MARGIN);

            // Рисуем график справа с вертикальной осью
            drawMiniGraph(g2d, MARGIN + leftColumnWidth, MARGIN, graphWidth, height - 2 * MARGIN);
        }

        private void drawLeftColumn(Graphics2D g2d, int x, int y, int width, int height) {
            int indicatorHeight = 35;
            int heatMapHeight = height - indicatorHeight - 5;

            // Рисуем индикатор сверху
            drawMainIndicator(g2d, x, y, width, indicatorHeight);

            // Рисуем тепловую карту снизу
            drawHeatMap(g2d, x, y + indicatorHeight, width, heatMapHeight);
        }

        private void drawMainIndicator(Graphics2D g2d, int x, int y, int width, int height) {
            // Определяем цвет и текст индикатора
            Color color;
            String statusText;
            String percentText = String.format("%.1f%%", satisfaction * 100);

            if (satisfaction < 0.3) {
                color = Color.RED;
                statusText = "НИЗКАЯ";
            } else if (satisfaction < 0.7) {
                color = Color.YELLOW;
                statusText = "СРЕДНЯЯ";
            } else {
                color = Color.GREEN;
                statusText = "ВЫСОКАЯ";
            }

            // Заголовок
            g2d.setColor(Color.BLACK);
            g2d.setFont(new Font("SansSerif", Font.BOLD, 11));
            g2d.drawString("Удовлетворённость", x + 5, y + 12);

            // Большой индикатор
            g2d.setColor(color);
            g2d.setFont(new Font("SansSerif", Font.BOLD, 20));
            g2d.drawString("●", x + 15, y + 30);

            // Текст статуса и процентов
            g2d.setColor(Color.BLACK);
            g2d.setFont(new Font("SansSerif", Font.BOLD, 10));
            g2d.drawString(statusText, x + 40, y + 22);
            g2d.drawString(percentText, x + 40, y + 32);
        }

        private void drawHeatMap(Graphics2D g2d, int x, int y, int width, int height) {
            // Заголовок тепловой карты
            g2d.setColor(Color.BLACK);
            g2d.setFont(new Font("SansSerif", Font.PLAIN, 9));
            g2d.drawString("100 дней", x + 5, y + 10);

            int rows = 4; // 4 строки по 20 ячеек = 80 дней (компактнее)
            int startY = y + 15;

            for (int i = 0; i < Math.min(80, satisfactionHistory.size()); i++) {
                double satisfaction = satisfactionHistory.get(i);
                int row = i / CELLS_PER_ROW;
                int col = i % CELLS_PER_ROW;

                int cellX = x + 5 + col * (CELL_SIZE + CELL_SPACING);
                int cellY = startY + row * (CELL_SIZE + CELL_SPACING);

                Color cellColor = getHeatMapColor(satisfaction);
                g2d.setColor(cellColor);
                g2d.fillRect(cellX, cellY, CELL_SIZE, CELL_SIZE);

                // Подсветка последнего дня
                if (i == satisfactionHistory.size() - 1) {
                    g2d.setColor(Color.BLACK);
                    g2d.drawRect(cellX, cellY, CELL_SIZE, CELL_SIZE);
                }
            }

            // Легенда тепловой карты
            drawHeatMapLegend(g2d, x + 5, y + height - 8, width - 10);
        }

        private void drawHeatMapLegend(Graphics2D g2d, int x, int y, int width) {
            int legendWidth = Math.min(80, width);
            int legendHeight = 6;

            for (int i = 0; i < legendWidth; i++) {
                double value = (double) i / legendWidth;
                g2d.setColor(getHeatMapColor(value));
                g2d.drawLine(x + i, y, x + i, y + legendHeight);
            }

            g2d.setColor(Color.BLACK);
            g2d.drawRect(x, y, legendWidth, legendHeight);
            g2d.setFont(new Font("SansSerif", Font.PLAIN, 7));
            g2d.drawString("0%", x - 6, y + 5);
            g2d.drawString("100%", x + legendWidth - 10, y + 5);
        }

        private void drawMiniGraph(Graphics2D g2d, int x, int y, int width, int height) {
            if (satisfactionHistory.size() < 2) return;

            // Заголовок
            g2d.setColor(Color.BLACK);
            g2d.setFont(new Font("SansSerif", Font.BOLD, 11));
            g2d.drawString("Тренд 30 дней", x, y + 12);

            int graphHeight = height - 20;
            int graphY = y + 15;

            // Вертикальная ось с подписями
            g2d.setColor(Color.GRAY);
            g2d.setFont(new Font("SansSerif", Font.PLAIN, 8));

            // Линии и подписи на оси Y
            for (int i = 0; i <= 4; i++) {
                int lineY = graphY + (graphHeight * i) / 4;
                g2d.setColor(Color.LIGHT_GRAY);
                g2d.drawLine(x, lineY, x + width, lineY);

                g2d.setColor(Color.BLACK);
                String label = String.format("%d%%", 100 - i * 25);
                g2d.drawString(label, x + 2, lineY + 3);
            }

            // Линия тренда
            g2d.setColor(Color.BLUE);
            g2d.setStroke(new BasicStroke(1.5f));

            int pointCount = Math.min(30, satisfactionHistory.size());
            int[] xPoints = new int[pointCount];
            int[] yPoints = new int[pointCount];

            for (int i = 0; i < pointCount; i++) {
                double satisfaction = satisfactionHistory.get(satisfactionHistory.size() - pointCount + i);
                xPoints[i] = x + 20 + ((width - 25) * i) / Math.max(1, pointCount - 1);
                yPoints[i] = graphY + graphHeight - (int)(satisfaction * graphHeight);
            }

            if (pointCount > 1) {
                g2d.drawPolyline(xPoints, yPoints, pointCount);
            }

            // Текущая точка
            if (pointCount > 0) {
                g2d.setColor(Color.RED);
                g2d.fillOval(xPoints[pointCount-1] - 2, yPoints[pointCount-1] - 2, 4, 4);
            }

            // Информация о тренде
            double trend = getSatisfactionTrend();
            Color trendColor = trend >= 0 ? new Color(0, 150, 0) : new Color(200, 0, 0);

            g2d.setColor(Color.BLACK);
            g2d.setFont(new Font("SansSerif", Font.PLAIN, 9));
            g2d.drawString("Изменение:", x + width - 45, graphY + 15);
            g2d.setColor(trendColor);
            g2d.setFont(new Font("SansSerif", Font.BOLD, 10));
            g2d.drawString(String.format("%+.1f%%", trend * 100), x + width - 45, graphY + 28);
        }

        private Color getHeatMapColor(double satisfaction) {
            if (satisfaction < 0.2) return new Color(220, 0, 0);
            if (satisfaction < 0.4) return new Color(255, 100, 100);
            if (satisfaction < 0.5) return new Color(255, 150, 150);
            if (satisfaction < 0.6) return new Color(255, 200, 100);
            if (satisfaction < 0.7) return new Color(255, 220, 100);
            if (satisfaction < 0.8) return new Color(200, 255, 100);
            if (satisfaction < 0.9) return new Color(100, 255, 100);
            return new Color(0, 200, 0);
        }
    }

    public double getSatisfactionTrend() {
        if (satisfactionHistory.size() < 5) return 0.0;

        int recentCount = Math.min(10, satisfactionHistory.size());
        double sumX = 0, sumY = 0, sumXY = 0, sumXX = 0;

        for (int i = 0; i < recentCount; i++) {
            double x = i;
            double y = satisfactionHistory.get(satisfactionHistory.size() - recentCount + i);
            sumX += x;
            sumY += y;
            sumXY += x * y;
            sumXX += x * x;
        }

        double n = recentCount;
        return (n * sumXY - sumX * sumY) / (n * sumXX - sumX * sumX);
    }

    public List<Double> getSatisfactionHistory() {
        return new ArrayList<>(satisfactionHistory);
    }

    public void resetHistory() {
        satisfactionHistory.clear();
        repaint();
    }
}