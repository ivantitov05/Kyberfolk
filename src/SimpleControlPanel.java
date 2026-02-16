import javax.swing.*;
import java.awt.*;

public class SimpleControlPanel extends JPanel {
    private JButton startButton;
    private JButton pauseButton;
    private JButton resetButton;
    private JButton terminalButton;
    private JButton metricsChartButton; // НОВАЯ КНОПКА ДЛЯ ГРАФИКА
    private SimpleChileVisualization mainFrame;

    public SimpleControlPanel(SimpleChileVisualization mainFrame) {
        this.mainFrame = mainFrame;
        initializeComponents();
        setupLayout();
        setupEventHandlers();
    }

    private void initializeComponents() {
        startButton = new JButton("Старт");
        pauseButton = new JButton("Пауза");
        resetButton = new JButton("Сброс");
        terminalButton = new JButton("Терминал");
        metricsChartButton = new JButton("📊 График"); // НОВАЯ КНОПКА

        setupButtonAppearance();
    }

    private void setupLayout() {
        setLayout(new FlowLayout(FlowLayout.CENTER, 15, 3));
        setPreferredSize(new Dimension(800, 48));
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder("Управление симуляцией"),
                BorderFactory.createEmptyBorder(-3, 0, 0, 0)
        ));

        add(startButton);
        add(pauseButton);
        add(resetButton);
        add(terminalButton);
        add(metricsChartButton); // ДОБАВЛЯЕМ НОВУЮ КНОПКУ

        JLabel infoLabel = new JLabel("Чили 1971-1973 • Киберсин • Демократический социализм");
        infoLabel.setForeground(new Color(100, 100, 100));
        infoLabel.setFont(new Font("SansSerif", Font.ITALIC, 11));
        add(infoLabel);
    }

    private void setupButtonAppearance() {
        Dimension buttonSize = new Dimension(100, 20);
        startButton.setPreferredSize(buttonSize);
        pauseButton.setPreferredSize(buttonSize);
        resetButton.setPreferredSize(buttonSize);
        terminalButton.setPreferredSize(buttonSize);
        metricsChartButton.setPreferredSize(buttonSize); // НОВАЯ КНОПКА ТОГО ЖЕ РАЗМЕРА
    }

    private void setupEventHandlers() {
        startButton.addActionListener(e -> {
            if (mainFrame != null) {
                mainFrame.startSimulation();
            }
        });

        pauseButton.addActionListener(e -> {
            if (mainFrame != null) {
                mainFrame.pauseSimulation();
            }
        });

        resetButton.addActionListener(e -> {
            if (mainFrame != null) {
                mainFrame.resetSimulation();
            }
        });

        // УПРОЩЕННАЯ логика кнопки терминала
        terminalButton.addActionListener(e -> {
            if (mainFrame != null) {
                // Просто показываем/скрываем терминал
                if (mainFrame.isTerminalVisible()) {
                    mainFrame.hideTerminal();
                    terminalButton.setText("Терминал");
                } else {
                    mainFrame.showTerminal();
                    terminalButton.setText("Скрыть Терминал");
                }
            }
        });

        // НОВЫЙ ОБРАБОТЧИК ДЛЯ КНОПКИ ГРАФИКА
        metricsChartButton.addActionListener(e -> {
            if (mainFrame != null) {
                mainFrame.toggleMetricsChart();
                updateMetricsChartButton();
            }
        });
    }

    // УПРОЩЕННЫЙ метод - только включает/выключает кнопки
    public void setSimulationRunning(boolean isRunning) {
        startButton.setEnabled(!isRunning);
        pauseButton.setEnabled(isRunning);
    }

    // УПРОЩЕННЫЙ метод для обновления текста кнопки терминала
    public void updateTerminalButton(boolean isTerminalVisible) {
        if (isTerminalVisible) {
            terminalButton.setText("Скрыть Терминал");
        } else {
            terminalButton.setText("Терминал");
        }
    }

    // НОВЫЙ МЕТОД ДЛЯ ОБНОВЛЕНИЯ КНОПКИ ГРАФИКА
    public void updateMetricsChartButton() {
        if (mainFrame != null && mainFrame.isMetricsChartVisible()) {
            metricsChartButton.setText("📊 График (открыт)");
            metricsChartButton.setForeground(new Color(0, 100, 0)); // Зеленый
        } else {
            metricsChartButton.setText("📊 График");
            metricsChartButton.setForeground(Color.BLACK); // Черный
        }
    }
}