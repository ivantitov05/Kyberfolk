// GroupMetricsChart.java - С НАЗВАНИЯМИ ОСЕЙ
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.text.SimpleDateFormat;
import java.util.*;
import java.io.File;
import javax.imageio.ImageIO;
import javax.swing.filechooser.FileNameExtensionFilter;

public class GroupMetricsChart extends JFrame {
    private JPanel satisfactionPanel;    // НОВЫЙ: Панель для глобальной удовлетворённости
    private JPanel loyaltyPanel;
    private JPanel radicalismPanel;
    private Map<String, java.util.List<Double>> loyaltyHistory;
    private Map<String, java.util.List<Double>> radicalismHistory;
    private java.util.List<Double> satisfactionHistory;  // НОВОЕ: История глобальной удовлетворённости
    private java.util.List<Long> timestamps;

    private static final String[] GROUP_NAMES = {"Армия", "Флот", "Гремиалисты", "Рабочие", "Кибернетисты"};
    private static final Color[] GROUP_COLORS = {
            Color.BLUE,          // Армия
            Color.GREEN,         // Флот
            Color.ORANGE,        // Гремиалисты
            Color.RED,           // Рабочие
            Color.MAGENTA        // Кибернетисты
    };

    // Цвета для графика удовлетворённости
    private static final Color SATISFACTION_COLOR = new Color(0, 100, 200); // Синий
    private static final Color SATISFACTION_GOOD = new Color(0, 180, 0);    // Зеленый
    private static final Color SATISFACTION_WARNING = new Color(255, 140, 0); // Оранжевый
    private static final Color SATISFACTION_CRITICAL = new Color(220, 0, 0);  // Красный

    // Диапазоны 0-100% для всех графиков
    private static final double MIN_VALUE = 0.0;
    private static final double MAX_VALUE = 1.0;

    public GroupMetricsChart() {
        setTitle("Динамика групп и глобальной удовлетворённости");
        setDefaultCloseOperation(JFrame.HIDE_ON_CLOSE);

        // Инициализация данных
        loyaltyHistory = new HashMap<>();
        radicalismHistory = new HashMap<>();
        satisfactionHistory = new ArrayList<>();  // НОВОЕ: Инициализация
        timestamps = new ArrayList<>();

        for (String group : GROUP_NAMES) {
            loyaltyHistory.put(group, new ArrayList<>());
            radicalismHistory.put(group, new ArrayList<>());
        }

        // Создаем панели для графиков
        satisfactionPanel = new JPanel() {  // НОВЫЙ: Панель удовлетворённости
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                drawSatisfactionChart(g);
            }
        };

        loyaltyPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                drawChart(g, "Лояльность групп", loyaltyHistory, "Дни симуляции", "Лояльность (%)");
            }
        };

        radicalismPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                drawChart(g, "Радикализм групп", radicalismHistory, "Дни симуляции", "Радикализм (%)");
            }
        };

        satisfactionPanel.setBackground(Color.WHITE);
        loyaltyPanel.setBackground(Color.WHITE);
        radicalismPanel.setBackground(Color.WHITE);

        // Панель управления
        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));

        JButton clearButton = new JButton("Очистить");
        clearButton.addActionListener(e -> {
            clearHistory();
            repaint();
        });

        JButton exportButton = new JButton("Экспорт PNG");
        exportButton.addActionListener(e -> exportToPNG());

        // НОВАЯ кнопка для показа статистики
        JButton statsButton = new JButton("Статистика");
        statsButton.addActionListener(e -> showStatistics());

        controlPanel.add(clearButton);
        controlPanel.add(exportButton);
        controlPanel.add(statsButton);

        // Легенда
        JPanel legendPanel = createLegendPanel();

        // Контейнер для ТРЕХ графиков в одну строку
        JPanel chartsContainer = new JPanel(new GridLayout(1, 3, 10, 0)); // Было 1,2 - стало 1,3
        chartsContainer.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Добавляем графики в порядке: удовлетворённость, лояльность, радикализм
        chartsContainer.add(satisfactionPanel);
        chartsContainer.add(loyaltyPanel);
        chartsContainer.add(radicalismPanel);

        // Панель с графиками и легендой
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.add(chartsContainer, BorderLayout.CENTER);
        centerPanel.add(legendPanel, BorderLayout.EAST);

        // Основная компоновка
        setLayout(new BorderLayout());
        add(controlPanel, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);

        // Увеличиваем размер для трёх графиков
        setSize(1300, 500); // Было 1000x500
    }

    // НОВЫЙ МЕТОД: Рисование графика удовлетворённости
    private void drawSatisfactionChart(Graphics g) {
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int width = satisfactionPanel.getWidth();
        int height = satisfactionPanel.getHeight();
        int paddingLeft = 60;  // Увеличили для оси Y
        int paddingRight = 20;
        int paddingTop = 50;   // Увеличили для оси X
        int paddingBottom = 60; // Увеличили для названия оси X

        if (satisfactionHistory.isEmpty()) {
            g2d.setColor(Color.GRAY);
            g2d.drawString("Нет данных", width/2 - 30, height/2);
            return;
        }

        int chartWidth = width - paddingLeft - paddingRight;
        int chartHeight = height - paddingTop - paddingBottom;

        // Заголовок
        g2d.setColor(Color.BLACK);
        g2d.setFont(new Font("Arial", Font.BOLD, 14));
        g2d.drawString("Глобальная удовлетворённость", width/2 - 70, paddingTop - 15);

        // Подзаголовок с текущим значением
        double currentValue = satisfactionHistory.get(satisfactionHistory.size() - 1);
        Color statusColor = getSatisfactionStatusColor(currentValue);
        String statusText = getSatisfactionStatus(currentValue);

        g2d.setColor(statusColor);
        g2d.setFont(new Font("Arial", Font.BOLD, 12));
        g2d.drawString(String.format("Текущая: %.1f%% (%s)", currentValue * 100, statusText),
                width/2 - 70, paddingTop - 15 + 20);

        // Рисуем рамку графика
        g2d.setColor(Color.LIGHT_GRAY);
        g2d.drawRect(paddingLeft, paddingTop, chartWidth, chartHeight);

        // Рисуем зоны удовлетворённости
        drawSatisfactionZones(g2d, paddingLeft, paddingTop, chartWidth, chartHeight);

        // Рисуем сетку Y (0-100%)
        g2d.setColor(new Color(220, 220, 220));
        g2d.setFont(new Font("Arial", Font.PLAIN, 9));

        // Линии сетки и подписи
        for (int i = 0; i <= 4; i++) {
            double value = i * 0.25; // 0%, 25%, 50%, 75%, 100%
            int y = paddingTop + chartHeight - (int)(value * chartHeight);

            g2d.setColor(new Color(220, 220, 220));
            g2d.drawLine(paddingLeft, y, paddingLeft + chartWidth, y);

            // Подпись значения
            g2d.setColor(Color.BLACK);
            g2d.drawString(String.format("%.0f%%", value * 100), paddingLeft - 30, y + 4);
        }

        // Рисуем ось Y (вертикальная)
        g2d.setColor(Color.BLACK);
        g2d.setFont(new Font("Arial", Font.BOLD, 10));
        g2d.drawString("Удовлетворённость (%)", paddingLeft - 55, paddingTop - 10);

        // Вертикальные линии для оси Y
        g2d.drawLine(paddingLeft - 5, paddingTop, paddingLeft, paddingTop);
        g2d.drawLine(paddingLeft - 5, paddingTop + chartHeight, paddingLeft, paddingTop + chartHeight);

        // Рисуем ось X (горизонтальная)
        g2d.setColor(Color.BLACK);
        g2d.setFont(new Font("Arial", Font.BOLD, 10));
        g2d.drawString("Дни симуляции", width/2 - 40, height - 10);

        // Горизонтальные линии для оси X
        g2d.drawLine(paddingLeft, paddingTop + chartHeight, paddingLeft, paddingTop + chartHeight + 5);
        g2d.drawLine(paddingLeft + chartWidth, paddingTop + chartHeight,
                paddingLeft + chartWidth, paddingTop + chartHeight + 5);

        // Рисуем линию удовлетворённости
        drawSatisfactionLine(g2d, width, height, paddingLeft, paddingTop,
                paddingRight, paddingBottom, satisfactionHistory);
    }

    // НОВЫЙ МЕТОД: Рисование зон удовлетворённости
    private void drawSatisfactionZones(Graphics2D g2d, int x, int y, int width, int height) {
        // Критическая зона (0-30%)
        g2d.setColor(new Color(255, 200, 200, 80));
        int criticalY = y + height - (int)(0.3 * height);
        g2d.fillRect(x, criticalY, width, (int)(0.3 * height));

        // Предупреждающая зона (30-50%)
        g2d.setColor(new Color(255, 220, 180, 80));
        int warningY = y + height - (int)(0.5 * height);
        g2d.fillRect(x, warningY, width, (int)(0.2 * height));

        // Нормальная зона (50-70%)
        g2d.setColor(new Color(200, 255, 200, 80));
        int normalY = y + height - (int)(0.7 * height);
        g2d.fillRect(x, normalY, width, (int)(0.2 * height));

        // Хорошая зона (70-100%)
        g2d.setColor(new Color(180, 255, 180, 80));
        g2d.fillRect(x, y, width, (int)(0.3 * height));

        // Подписи зон
        g2d.setColor(Color.BLACK);
        g2d.setFont(new Font("Arial", Font.PLAIN, 8));

        g2d.drawString("Критическая", x + 5, y + height - (int)(0.15 * height));
        g2d.drawString("Низкая", x + 5, y + height - (int)(0.4 * height));
        g2d.drawString("Нормальная", x + 5, y + height - (int)(0.6 * height));
        g2d.drawString("Хорошая", x + 5, y + height - (int)(0.85 * height));
    }

    // НОВЫЙ МЕТОД: Рисование линии удовлетворённости
    private void drawSatisfactionLine(Graphics2D g2d, int width, int height,
                                      int paddingLeft, int paddingTop,
                                      int paddingRight, int paddingBottom,
                                      java.util.List<Double> values) {
        if (values.isEmpty()) return;

        int chartWidth = width - paddingLeft - paddingRight;
        int chartHeight = height - paddingTop - paddingBottom;

        // Рисуем основную линию
        Stroke stroke = new BasicStroke(2.5f);
        g2d.setStroke(stroke);
        g2d.setColor(SATISFACTION_COLOR);

        // Рисуем линию по точкам
        for (int i = 1; i < values.size(); i++) {
            int x1 = paddingLeft + (int)((i-1) * (double)chartWidth / (values.size()-1));
            int x2 = paddingLeft + (int)(i * (double)chartWidth / (values.size()-1));

            double val1 = values.get(i-1);
            double val2 = values.get(i);

            int y1 = paddingTop + chartHeight - (int)(val1 * chartHeight);
            int y2 = paddingTop + chartHeight - (int)(val2 * chartHeight);

            g2d.drawLine(x1, y1, x2, y2);
        }

        // Рисуем точки на важных отметках (каждые 10% изменения)
        g2d.setColor(Color.BLACK);
        g2d.setStroke(new BasicStroke(1.0f));

        for (int i = 0; i < values.size(); i++) {
            if (i % (values.size() / 10) == 0) { // Примерно каждые 10% точек
                int x = paddingLeft + (int)(i * (double)chartWidth / (values.size()-1));
                double value = values.get(i);
                int y = paddingTop + chartHeight - (int)(value * chartHeight);

                g2d.fillOval(x-2, y-2, 4, 4);
            }
        }

        // Текущая точка (последняя)
        if (!values.isEmpty()) {
            int lastIdx = values.size() - 1;
            double lastValue = values.get(lastIdx);
            Color pointColor = getSatisfactionStatusColor(lastValue);

            int x = paddingLeft + (int)(lastIdx * (double)chartWidth / (values.size()-1));
            int y = paddingTop + chartHeight - (int)(lastValue * chartHeight);

            // Большая цветная точка
            g2d.setColor(pointColor);
            g2d.fillOval(x-4, y-4, 8, 8);
            g2d.setColor(Color.BLACK);
            g2d.drawOval(x-4, y-4, 8, 8);

            // Подпись текущего значения
            g2d.setFont(new Font("Arial", Font.BOLD, 10));
            String valueText = String.format("%.1f%%", lastValue * 100);
            g2d.drawString(valueText, x + 8, y - 8);
        }

        // Рисуем линию тренда
        if (values.size() > 5) {
            drawTrendLine(g2d, values, paddingLeft, paddingTop, paddingRight, paddingBottom, width, height);
        }
    }

    // НОВЫЙ МЕТОД: Рисование линии тренда
    private void drawTrendLine(Graphics2D g2d, java.util.List<Double> values,
                               int paddingLeft, int paddingTop,
                               int paddingRight, int paddingBottom,
                               int width, int height) {
        int chartWidth = width - paddingLeft - paddingRight;
        int chartHeight = height - paddingTop - paddingBottom;

        // Вычисляем тренд линейной регрессией
        int points = Math.min(20, values.size()); // Последние 20 точек
        double sumX = 0, sumY = 0, sumXY = 0, sumXX = 0;

        int startIdx = values.size() - points;
        for (int i = 0; i < points; i++) {
            double x = i;
            double y = values.get(startIdx + i);
            sumX += x;
            sumY += y;
            sumXY += x * y;
            sumXX += x * x;
        }

        double n = points;
        double slope = (n * sumXY - sumX * sumY) / (n * sumXX - sumX * sumX);
        double intercept = (sumY - slope * sumX) / n;

        // Рисуем линию тренда (пунктирную)
        Stroke dashed = new BasicStroke(1.0f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL,
                0, new float[]{5}, 0);
        g2d.setStroke(dashed);
        g2d.setColor(Color.DARK_GRAY);

        int x1 = paddingLeft;
        int x2 = paddingLeft + chartWidth;

        double y1 = intercept;
        double y2 = intercept + slope * (points - 1);

        int screenY1 = paddingTop + chartHeight - (int)(y1 * chartHeight);
        int screenY2 = paddingTop + chartHeight - (int)(y2 * chartHeight);

        g2d.drawLine(x1, screenY1, x2, screenY2);

        // Подпись тренда
        g2d.setColor(slope >= 0 ? new Color(0, 150, 0) : new Color(200, 0, 0));
        g2d.setFont(new Font("Arial", Font.PLAIN, 9));
        String trendText = String.format("Тренд: %+.1f%%/день", slope * 100);
        g2d.drawString(trendText, width - paddingRight - 80, paddingTop + 20);
    }

    // НОВЫЕ МЕТОДЫ: Вспомогательные методы для статуса удовлетворённости
    private Color getSatisfactionStatusColor(double value) {
        if (value >= 0.7) return SATISFACTION_GOOD;
        if (value >= 0.5) return SATISFACTION_WARNING;
        return SATISFACTION_CRITICAL;
    }

    private String getSatisfactionStatus(double value) {
        if (value >= 0.7) return "Высокая";
        if (value >= 0.5) return "Средняя";
        if (value >= 0.3) return "Низкая";
        return "Критическая";
    }

    // МОДИФИЦИРОВАННЫЙ МЕТОД: Теперь принимает глобальную удовлетворённость
    public void updateMetrics(Calendar currentDate,
                              Map<String, Double> loyaltyMetrics,
                              Map<String, Double> radicalismMetrics,
                              double globalSatisfaction) { // НОВЫЙ параметр
        // Добавляем время
        timestamps.add(currentDate.getTimeInMillis());

        // Добавляем глобальную удовлетворённость (НОВОЕ)
        satisfactionHistory.add(globalSatisfaction);

        // Добавляем данные для всех групп
        for (String group : GROUP_NAMES) {
            double loyalty = loyaltyMetrics.getOrDefault(group, 0.5);
            double radicalism = radicalismMetrics.getOrDefault(group, 0.3);

            loyaltyHistory.get(group).add(loyalty);
            radicalismHistory.get(group).add(radicalism);
        }

        // Перерисовываем ВСЕ панели
        satisfactionPanel.repaint(); // НОВОЕ
        loyaltyPanel.repaint();
        radicalismPanel.repaint();
    }

    // ИЗМЕНЕННЫЙ МЕТОД: Теперь принимает названия осей
    private void drawChart(Graphics g, String title, Map<String, java.util.List<Double>> data,
                           String xAxisLabel, String yAxisLabel) {
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int width = loyaltyPanel.getWidth();
        int height = loyaltyPanel.getHeight();
        int paddingLeft = 60;   // Увеличили для оси Y
        int paddingRight = 20;
        int paddingTop = 50;    // Увеличили для заголовка
        int paddingBottom = 60; // Увеличили для названия оси X

        if (timestamps.isEmpty()) {
            g2d.setColor(Color.GRAY);
            g2d.drawString("Нет данных", width/2 - 30, height/2);
            return;
        }

        int chartWidth = width - paddingLeft - paddingRight;
        int chartHeight = height - paddingTop - paddingBottom;

        // Заголовок
        g2d.setColor(Color.BLACK);
        g2d.setFont(new Font("Arial", Font.BOLD, 14));
        g2d.drawString(title, width/2 - 40, paddingTop - 15);

        // Рисуем рамку графика
        g2d.setColor(Color.LIGHT_GRAY);
        g2d.drawRect(paddingLeft, paddingTop, chartWidth, chartHeight);

        // Рисуем сетку Y (0-100%)
        g2d.setColor(new Color(220, 220, 220));
        g2d.setFont(new Font("Arial", Font.PLAIN, 9));

        // Линии сетки
        for (int i = 0; i <= 4; i++) {
            double value = i * 0.25; // 0%, 25%, 50%, 75%, 100%
            int y = paddingTop + chartHeight - (int)(value * chartHeight);

            g2d.drawLine(paddingLeft, y, paddingLeft + chartWidth, y);

            // Подпись значения
            g2d.setColor(Color.BLACK);
            g2d.drawString(String.format("%.0f%%", value * 100), paddingLeft - 30, y + 4);
            g2d.setColor(new Color(220, 220, 220));
        }

        // Рисуем ось Y (вертикальная)
        g2d.setColor(Color.BLACK);
        g2d.setFont(new Font("Arial", Font.BOLD, 10));

        // Рисуем вертикальную ось
        g2d.drawString(yAxisLabel, paddingLeft - 55, paddingTop - 10);

        // Вертикальные линии для оси Y
        g2d.drawLine(paddingLeft - 5, paddingTop, paddingLeft, paddingTop);
        g2d.drawLine(paddingLeft - 5, paddingTop + chartHeight, paddingLeft, paddingTop + chartHeight);

        // Рисуем ось X (горизонтальная)
        g2d.setColor(Color.BLACK);
        g2d.setFont(new Font("Arial", Font.BOLD, 10));
        g2d.drawString(xAxisLabel, width/2 - 40, height - 10);

        // Горизонтальные линии для оси X
        g2d.drawLine(paddingLeft, paddingTop + chartHeight, paddingLeft, paddingTop + chartHeight + 5);
        g2d.drawLine(paddingLeft + chartWidth, paddingTop + chartHeight,
                paddingLeft + chartWidth, paddingTop + chartHeight + 5);

        // Рисуем линии для каждой группы
        Map<String, Double> lastValues = new HashMap<>();

        for (int groupIdx = 0; groupIdx < GROUP_NAMES.length; groupIdx++) {
            String group = GROUP_NAMES[groupIdx];
            Color color = GROUP_COLORS[groupIdx];
            java.util.List<Double> values = data.get(group);

            drawGroupLine(g2d, width, height, paddingLeft, paddingTop,
                    paddingRight, paddingBottom, values, color, group);

            // Сохраняем последнее значение для легенды
            if (!values.isEmpty()) {
                lastValues.put(group, values.get(values.size() - 1));
            }
        }
    }

    private void drawGroupLine(Graphics2D g2d, int width, int height,
                               int paddingLeft, int paddingTop,
                               int paddingRight, int paddingBottom,
                               java.util.List<Double> values, Color color,
                               String groupName) {
        if (values.isEmpty()) return;

        Stroke stroke = new BasicStroke(2.0f);
        g2d.setStroke(stroke);
        g2d.setColor(color);

        int chartWidth = width - paddingLeft - paddingRight;
        int chartHeight = height - paddingTop - paddingBottom;

        // Рисуем линию
        for (int i = 1; i < values.size(); i++) {
            int x1 = paddingLeft + (int)((i-1) * (double)chartWidth / (values.size()-1));
            int x2 = paddingLeft + (int)(i * (double)chartWidth / (values.size()-1));

            double val1 = values.get(i-1);
            double val2 = values.get(i);

            int y1 = paddingTop + chartHeight - (int)(val1 * chartHeight);
            int y2 = paddingTop + chartHeight - (int)(val2 * chartHeight);

            g2d.drawLine(x1, y1, x2, y2);
        }

        // Показываем текущее значение (последняя точка)
        if (!values.isEmpty()) {
            int lastIdx = values.size() - 1;
            double lastValue = values.get(lastIdx);

            int x = paddingLeft + (int)(lastIdx * (double)chartWidth / (values.size()-1));
            int y = paddingTop + chartHeight - (int)(lastValue * chartHeight);

            // Точка
            g2d.fillOval(x-3, y-3, 6, 6);
            g2d.setColor(Color.BLACK);
            g2d.drawOval(x-3, y-3, 6, 6);

            // Подпись текущего значения
            g2d.setFont(new Font("Arial", Font.PLAIN, 9));
            String valueText = String.format("%.1f%%", lastValue * 100);

            // Позиционируем текст рядом с точкой
            int textX = x + 5;
            int textY = y - 5;

            // Проверяем границы
            if (textX > width - 50) textX = x - 30;
            if (textY < paddingTop + 10) textY = y + 15;

            g2d.drawString(valueText, textX, textY);

            // Название группы у точки (только если место есть)
            if (lastIdx == values.size() - 1) { // Только для последней точки
                g2d.drawString(groupName, textX, textY + 12);
            }
        }
    }

    private JPanel createLegendPanel() {
        JPanel legendPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                drawLegend(g);
            }
        };

        legendPanel.setPreferredSize(new Dimension(200, 400));
        legendPanel.setBackground(new Color(245, 245, 245));
        return legendPanel;
    }

    private void drawLegend(Graphics g) {
        Graphics2D g2d = (Graphics2D) g;
        int x = 20;
        int y = 30;

        // Заголовок
        g2d.setColor(Color.BLACK);
        g2d.setFont(new Font("Arial", Font.BOLD, 12));
        g2d.drawString("Группы:", x, y);

        y += 20;
        g2d.setFont(new Font("Arial", Font.PLAIN, 10));

        // Группы
        for (int i = 0; i < GROUP_NAMES.length; i++) {
            Color color = GROUP_COLORS[i];
            String group = GROUP_NAMES[i];

            // Цветной квадрат
            g2d.setColor(color);
            g2d.fillRect(x, y-4, 10, 10);
            g2d.setColor(Color.BLACK);
            g2d.drawRect(x, y-4, 10, 10);

            // Название группы
            g2d.drawString(group, x + 15, y + 4);

            y += 20;
        }

        // Разделитель
        y += 10;
        g2d.setColor(Color.GRAY);
        g2d.drawLine(x, y, x + 150, y);
        y += 20;

        // Информация об удовлетворённости
        g2d.setColor(Color.BLACK);
        g2d.setFont(new Font("Arial", Font.BOLD, 12));
        g2d.drawString("Удовлетворённость:", x, y);

        y += 20;
        g2d.setFont(new Font("Arial", Font.PLAIN, 9));

        if (!satisfactionHistory.isEmpty()) {
            double lastValue = satisfactionHistory.get(satisfactionHistory.size() - 1);
            g2d.setColor(getSatisfactionStatusColor(lastValue));
            g2d.fillOval(x, y-4, 10, 10);
            g2d.setColor(Color.BLACK);
            g2d.drawOval(x, y-4, 10, 10);
            g2d.drawString(String.format("Текущая: %.1f%%", lastValue * 100), x + 15, y + 4);

            // Статистика
            y += 20;
            g2d.setColor(Color.DARK_GRAY);
            if (satisfactionHistory.size() > 1) {
                double firstValue = satisfactionHistory.get(0);
                double change = lastValue - firstValue;
                g2d.drawString(String.format("Изменение: %+.1f%%", change * 100), x, y);

                // Волатильность
                y += 15;
                double volatility = calculateVolatility();
                g2d.drawString(String.format("Волатильность: %.1f%%", volatility * 100), x, y);
            }
        }
    }

    // НОВЫЙ МЕТОД: Расчет волатильности
    private double calculateVolatility() {
        if (satisfactionHistory.size() < 2) return 0.0;

        double mean = satisfactionHistory.stream()
                .mapToDouble(Double::doubleValue)
                .average()
                .orElse(0.5);

        double variance = satisfactionHistory.stream()
                .mapToDouble(v -> Math.pow(v - mean, 2))
                .average()
                .orElse(0.0);

        return Math.sqrt(variance);
    }

    // НОВЫЙ МЕТОД: Показать статистику
    private void showStatistics() {
        if (satisfactionHistory.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Нет данных для отображения статистики",
                    "Статистика",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        double current = satisfactionHistory.get(satisfactionHistory.size() - 1);
        double average = satisfactionHistory.stream()
                .mapToDouble(Double::doubleValue)
                .average()
                .orElse(0.0);
        double max = satisfactionHistory.stream()
                .mapToDouble(Double::doubleValue)
                .max()
                .orElse(0.0);
        double min = satisfactionHistory.stream()
                .mapToDouble(Double::doubleValue)
                .min()
                .orElse(0.0);

        String stats = String.format(
                "Статистика глобальной удовлетворённости:\n\n" +
                        "Текущее значение: %.1f%%\n" +
                        "Среднее значение: %.1f%%\n" +
                        "Максимальное: %.1f%%\n" +
                        "Минимальное: %.1f%%\n" +
                        "Волатильность: %.1f%%\n" +
                        "Количество замеров: %d",
                current * 100, average * 100, max * 100, min * 100,
                calculateVolatility() * 100, satisfactionHistory.size()
        );

        JOptionPane.showMessageDialog(this,
                stats,
                "Статистика удовлетворённости",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void exportToPNG() {
        try {
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setDialogTitle("Сохранить графики как PNG");
            fileChooser.setFileFilter(new FileNameExtensionFilter("PNG изображения", "png"));

            SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd_HHmmss");
            String defaultName = "metrics_" + sdf.format(new Date()) + ".png";
            fileChooser.setSelectedFile(new File(defaultName));

            if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                File file = fileChooser.getSelectedFile();
                if (!file.getName().toLowerCase().endsWith(".png")) {
                    file = new File(file.getAbsolutePath() + ".png");
                }

                BufferedImage image = new BufferedImage(
                        getWidth(), getHeight(), BufferedImage.TYPE_INT_RGB);
                Graphics2D g2d = image.createGraphics();

                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setColor(Color.WHITE);
                g2d.fillRect(0, 0, getWidth(), getHeight());

                paintAll(g2d);
                g2d.dispose();

                ImageIO.write(image, "png", file);

                JOptionPane.showMessageDialog(this,
                        "Экспорт завершен: " + file.getName(),
                        "Успешно",
                        JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Ошибка: " + e.getMessage(),
                    "Ошибка экспорта",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearHistory() {
        satisfactionHistory.clear(); // НОВОЕ: Очищаем историю удовлетворённости
        for (String group : GROUP_NAMES) {
            loyaltyHistory.get(group).clear();
            radicalismHistory.get(group).clear();
        }
        timestamps.clear();
        satisfactionPanel.repaint(); // НОВОЕ: Перерисовываем
        loyaltyPanel.repaint();
        radicalismPanel.repaint();
    }
}