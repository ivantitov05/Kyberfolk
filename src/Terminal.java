import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.Calendar;
import java.util.Date;
import java.util.Random;
import java.util.concurrent.atomic.AtomicBoolean;
import javax.sound.sampled.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.Document;

public class Terminal extends JFrame {
    private JTextPane terminal;
    private JPanel terminalPanel;
    private final AtomicBoolean isTyping = new AtomicBoolean(false);
    private TerminalSound sound;
    private Timer borderTimer, glitchTimer, shakeTimer;
    private boolean isSoundActive = false; // Флаг активности звука
    private Calendar currentSimulationDate;
    private JButton pinButton;
    private boolean isPinned = false;

    // Конструктор
    public Terminal() {
        createAndShowGUI(); // Сначала создаем GUI
        sound = new TerminalSound(); // Потом инициализируем звук
    }

    private void togglePin() {
        isPinned = !isPinned;
        setAlwaysOnTop(isPinned);

        if (isPinned) {
            pinButton.setText("📌");
            pinButton.setToolTipText("Открепить окно (Alt+P)");
            pinButton.setBackground(new Color(0, 100, 0)); // Зеленый для активного состояния
        } else {
            pinButton.setText("📌");
            pinButton.setToolTipText("Закрепить окно поверх всех (Alt+P)");
            pinButton.setBackground(new Color(60, 60, 60)); // Серый для неактивного
        }
    }

    public void setSimulationDate(Calendar date) {
        this.currentSimulationDate = date;
    }

    // Основной метод для отображения исторических событий
    public void showHistoricalEvent(String eventTitle, String eventDescription, int urgencyLevel) {
        if (isTyping.get()) {
            // Если уже печатается, ставим в очередь
            Timer retryTimer = new Timer(1000, e -> {
                showHistoricalEvent(eventTitle, eventDescription, urgencyLevel);
            });
            retryTimer.setRepeats(false);
            retryTimer.start();
            return;
        }

        startEventSequence(eventTitle, eventDescription, urgencyLevel);
    }

    public void showQuickAlert(String message) {
        String timestamp;
        if (currentSimulationDate != null) {
            timestamp = String.format("%d-%02d-%02d %02d:%02d:%02d",
                    currentSimulationDate.get(Calendar.YEAR),
                    currentSimulationDate.get(Calendar.MONTH) + 1,
                    currentSimulationDate.get(Calendar.DAY_OF_MONTH),
                    currentSimulationDate.get(Calendar.HOUR_OF_DAY),
                    currentSimulationDate.get(Calendar.MINUTE),
                    currentSimulationDate.get(Calendar.SECOND));
        } else {
            timestamp = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
        }
        appendText("[" + timestamp + "] 🔴 ALERT: " + message + "\n", new Color(255, 150, 150));
        sound.playWarningSignal();
    }

    public void showSystemMessage(String message) {
        String timestamp;
        if (currentSimulationDate != null) {
            timestamp = String.format("%d-%02d-%02d %02d:%02d:%02d",
                    currentSimulationDate.get(Calendar.YEAR),
                    currentSimulationDate.get(Calendar.MONTH) + 1,
                    currentSimulationDate.get(Calendar.DAY_OF_MONTH),
                    currentSimulationDate.get(Calendar.HOUR_OF_DAY),
                    currentSimulationDate.get(Calendar.MINUTE),
                    currentSimulationDate.get(Calendar.SECOND));
        } else {
            timestamp = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
        }
        appendText("[" + timestamp + "] 💻 SYSTEM: " + message + "\n", new Color(150, 200, 255));
        sound.playKeyClick();
    }

    // ВНУТРЕННИЙ КЛАСС ДЛЯ ЗВУКОВЫХ ЭФФЕКТОВ
    private class TerminalSound {
        private boolean soundEnabled = true;

        public TerminalSound() {
            try {
                AudioSystem.getSourceDataLine(new AudioFormat(44100, 8, 1, true, false));
            } catch (Exception e) {
                soundEnabled = false;
                System.out.println("Audio system not available - continuing without sound");
            }
        }

        public void playKeyClick() {
            if (!soundEnabled) return;

            new Thread(() -> {
                try {
                    byte[] buffer = new byte[600];
                    for (int i = 0; i < buffer.length; i++) {
                        double env = Math.exp(-i * 0.015);
                        double wave = Math.sin(i * 0.3) * Math.sin(i * 0.1);
                        buffer[i] = (byte)(wave * 25 * env);
                    }
                    playRawSound(buffer);
                } catch (Exception e) {}
            }).start();
        }

        public void playCarriageReturn() {
            if (!soundEnabled) return;

            new Thread(() -> {
                try {
                    byte[] buffer = new byte[6000];
                    for (int i = 0; i < buffer.length; i++) {
                        double attack = (i < 1500) ? Math.pow(i/1500.0, 0.3) : 1.0;
                        double release = (i > 4000) ? Math.exp(-(i-4000) * 0.003) : 1.0;
                        double env = attack * release;

                        double fundamental = Math.sin(i * 0.03) * 0.4;
                        double resonance1 = Math.sin(i * 0.09) * 0.3 * Math.sin(i * 0.001);
                        double resonance2 = Math.sin(i * 0.27) * 0.2 * Math.sin(i * 0.002);
                        double spike = (i > 1200 && i < 1300) ? Math.sin(i * 0.8) * 0.4 : 0;

                        buffer[i] = (byte)((fundamental + resonance1 + resonance2 + spike) * 55 * env);
                    }
                    playRawSound(buffer);
                } catch (Exception e) {}
            }).start();
        }

        public void startCRTNoise() {
            new Thread(() -> {
                try {
                    AudioFormat format = new AudioFormat(44100, 8, 1, true, false);
                    SourceDataLine line = AudioSystem.getSourceDataLine(format);
                    line.open(format);
                    line.start();

                    byte[] buffer = new byte[512];
                    long phase = 0;
                    Random random = new Random();
                    int whisperState = 0;

                    while (soundEnabled) {
                        for (int i = 0; i < buffer.length; i++) {
                            double whisperNoise = (Math.random() - 0.5) * 0.3;
                            double formant1 = Math.sin(phase * 0.15) * 0.1 * Math.sin(phase * 0.001);
                            double formant2 = Math.sin(phase * 0.23) * 0.08 * Math.sin(phase * 0.0007);
                            double formant3 = Math.sin(phase * 0.31) * 0.06 * Math.sin(phase * 0.0005);

                            if (random.nextDouble() > 0.998) {
                                whisperState = 1000 + random.nextInt(2000);
                            }

                            double wordBurst = (whisperState-- > 0) ?
                                    Math.sin(phase * 0.4) * 0.2 : 0;

                            double combined = (whisperNoise + formant1 + formant2 + formant3 + wordBurst) * 0.6;
                            buffer[i] = (byte)(combined * 45);
                            phase++;
                        }
                        line.write(buffer, 0, buffer.length);
                    }
                    line.drain();
                    line.close();
                } catch (Exception e) {}
            }).start();
        }

        public void stopCRTNoise() {
            soundEnabled = false;
        }

        public void playWarningSignal() {
            if (!soundEnabled) return;

            new Thread(() -> {
                try {
                    // Фаза 1: Низкочастотный гудок опасности
                    byte[] phase1 = new byte[3000];
                    for (int i = 0; i < phase1.length; i++) {
                        double alarm = Math.sin(i * 0.06) * 0.5;
                        double urgency = Math.sin(i * 0.005) * 0.3;
                        phase1[i] = (byte)((alarm + urgency) * 60);
                    }
                    playRawSound(phase1);

                    Thread.sleep(100);

                    // Фаза 2: Быстрая пульсирующая сирена
                    byte[] phase2 = new byte[2000];
                    for (int i = 0; i < phase2.length; i++) {
                        double pulse = (i % 200 < 100) ? 1.0 : 0.3;
                        double siren = Math.sin(i * 0.2) * 0.6 * pulse;
                        double distortion = Math.sin(i * 0.01) * 0.2;
                        phase2[i] = (byte)((siren + distortion) * 75);
                    }
                    playRawSound(phase2);

                    Thread.sleep(50);

                    // Фаза 3: Какофония хаоса
                    byte[] phase3 = new byte[5000];
                    Random random = new Random();
                    for (int i = 0; i < phase3.length; i++) {
                        double chaos1 = Math.sin(i * 0.15) * 0.3;
                        double chaos2 = Math.sin(i * 0.23) * 0.25;
                        double chaos3 = Math.sin(i * 0.31) * 0.2;
                        double chaos4 = Math.sin(i * 0.47) * 0.15;
                        double spikes = (random.nextDouble() > 0.98) ?
                                Math.sin(i * 1.5) * 0.4 : 0;
                        double rumble = Math.sin(i * 0.02) * 0.3;

                        double combined = (chaos1 + chaos2 + chaos3 + chaos4 + spikes + rumble) * 0.6;
                        phase3[i] = (byte)(combined * 85);
                    }
                    playRawSound(phase3);

                } catch (Exception e) {}
            }).start();
        }

        private void playRawSound(byte[] buffer) {
            try {
                AudioFormat format = new AudioFormat(44100, 8, 1, true, false);
                SourceDataLine line = AudioSystem.getSourceDataLine(format);
                line.open(format);
                line.start();
                line.write(buffer, 0, buffer.length);
                line.drain();
                line.close();
            } catch (Exception e) {}
        }
    }


    public void enableSound() {
        startSound();
    }

    public void disableSound() {
        stopSound();
    }

    public boolean isSoundEnabled() {
        return isSoundActive;
    }

    private void createAndShowGUI() {
        setTitle("CYBERSYN HISTORICAL TERMINAL");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setAlwaysOnTop(true); // По умолчанию всегда поверх всех

        // УПРОЩЕННЫЙ WindowListener - только для закрытия
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent windowEvent) {
                stopSound();
            }

            @Override
            public void windowClosed(java.awt.event.WindowEvent windowEvent) {
                stopSound();
            }
        });

        terminalPanel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;

                g2d.setColor(new Color(0, 60, 0));
                g2d.fillRect(0, 0, getWidth(), getHeight());

                g2d.setColor(Color.BLACK);
                g2d.fillRect(4, 4, getWidth()-8, getHeight()-8);

                g2d.setColor(new Color(100, 100, 100));
                g2d.setStroke(new BasicStroke(2));
                g2d.drawRect(2, 2, getWidth()-4, getHeight()-4);

                g2d.setColor(new Color(150, 150, 150));
                g2d.fillRect(5, 5, 6, 6);
                g2d.fillRect(getWidth()-11, 5, 6, 6);
                g2d.fillRect(5, getHeight()-11, 6, 6);
                g2d.fillRect(getWidth()-11, getHeight()-11, 6, 6);
            }
        };

        // Создаем панель заголовка с кнопкой-гвоздиком
        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setBackground(new Color(0, 40, 0));
        titlePanel.setBorder(BorderFactory.createEmptyBorder(3, 10, 3, 10));

        JLabel titleLabel = new JLabel("CYBERSYN HISTORICAL TERMINAL");
        titleLabel.setForeground(new Color(180, 255, 180));
        titleLabel.setFont(new Font("Courier New", Font.BOLD, 14));
        titlePanel.add(titleLabel, BorderLayout.WEST);

        // СОЗДАЕМ кнопку-гвоздик ПРЯМО ЗДЕСЬ
        pinButton = new JButton("📌");
        pinButton.setToolTipText("Закрепить окно поверх всех (Alt+P)");
        pinButton.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 12));
        pinButton.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        pinButton.setBackground(new Color(60, 60, 60));
        pinButton.setForeground(Color.WHITE);
        pinButton.setFocusPainted(false);
        pinButton.setContentAreaFilled(false);
        pinButton.setOpaque(true);
        pinButton.addActionListener(e -> togglePin());

        // Добавляем кнопку-гвоздик в правую часть
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        buttonPanel.setBackground(new Color(0, 40, 0));
        buttonPanel.add(pinButton);
        titlePanel.add(buttonPanel, BorderLayout.EAST);

        // Настраиваем горячую клавишу Alt+P
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke("alt P"), "togglePin");
        getRootPane().getActionMap().put("togglePin", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                togglePin();
            }
        });

        // Инициализация terminal
        terminal = new JTextPane() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                GradientPaint vignette = new GradientPaint(
                        0, 0, new Color(0, 0, 0, 80),
                        getWidth(), getHeight(), new Color(0, 0, 0, 0)
                );
                g2d.setPaint(vignette);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };

        terminal.setEditable(false);
        terminal.setBackground(new Color(0, 25, 0));
        terminal.setForeground(new Color(180, 255, 180));
        terminal.setFont(new Font("Courier New", Font.PLAIN, 14));
        terminal.setCaretColor(new Color(0, 255, 0));
        terminal.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JScrollPane scrollPane = new JScrollPane(terminal) {
            @Override
            public boolean isWheelScrollingEnabled() {
                return false;
            }
        };

        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_NEVER);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(new Color(0, 25, 0));
        scrollPane.getVerticalScrollBar().setEnabled(false);
        scrollPane.getHorizontalScrollBar().setEnabled(false);

        // Автопрокрутка вниз при добавлении текста
        terminal.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) {
                SwingUtilities.invokeLater(() -> {
                    terminal.setCaretPosition(terminal.getDocument().getLength());
                });
            }
            public void removeUpdate(DocumentEvent e) {}
            public void changedUpdate(DocumentEvent e) {}
        });

        // Эффект мерцания ЭЛТ
        Timer crtTimer = new Timer(200, e -> {
            float flicker = (float) (0.95f + 0.05f * Math.random());
            terminal.setBackground(new Color(0, (int)(25 * flicker), 0));
        });
        crtTimer.start();

        terminalPanel.add(titlePanel, BorderLayout.NORTH);
        terminalPanel.add(scrollPane, BorderLayout.CENTER);
        getContentPane().add(terminalPanel, BorderLayout.CENTER);

        setSize(850, 600);
        setLocationRelativeTo(null);
    }

    // ПЕРЕОПРЕДЕЛЯЕМ setVisible для правильного управления звуком
    @Override
    public void setVisible(boolean visible) {
        boolean wasVisible = isVisible();
        super.setVisible(visible);

        if (visible && !wasVisible) {
            // Окно становится видимым (открывается) - запускаем звук
            startSound();
        } else if (!visible && wasVisible) {
            // Окно становится невидимым (закрывается) - останавливаем звук
            stopSound();
        }
    }

    private void startSound() {
        if (!isSoundActive) {
            // Всегда создаем новый объект звука
            if (sound != null) {
                sound.stopCRTNoise();
            }
            sound = new TerminalSound();
            sound.startCRTNoise();
            isSoundActive = true;
            System.out.println("🔊 Звук терминала активирован");
        }
    }

    // Метод для остановки звука (при скрытии окна)
    private void stopSound() {
        if (isSoundActive && sound != null) {
            sound.stopCRTNoise();
            isSoundActive = false;
            System.out.println("🔇 Звук терминала отключен");
        }
    }


    private void startEventSequence(String title, String description, int urgency) {
        isTyping.set(true);

        new Thread(() -> {
            try {
                // Используем дату симуляции вместо реального времени
                String timestamp;
                if (currentSimulationDate != null) {
                    timestamp = String.format("%d-%02d-%02d %02d:%02d:%02d",
                            currentSimulationDate.get(Calendar.YEAR),
                            currentSimulationDate.get(Calendar.MONTH) + 1,
                            currentSimulationDate.get(Calendar.DAY_OF_MONTH),
                            currentSimulationDate.get(Calendar.HOUR_OF_DAY),
                            currentSimulationDate.get(Calendar.MINUTE),
                            currentSimulationDate.get(Calendar.SECOND));
                } else {
                    // Fallback на реальное время, если дата симуляции не установлена
                    timestamp = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
                }

                Color titleColor = getUrgencyColor(urgency);

                // Заголовок события - ОЧЕНЬ МЕДЛЕННО
                typeTextWithSound("[" + timestamp + "] ИСТОРИЧЕСКОЕ СОБЫТИЕ: " + title + "\n", titleColor, 120);

                Thread.sleep(1200); // Увеличим паузу после заголовка

                // Описание события (если есть) - ОЧЕНЬ МЕДЛЕННО
                if (description != null && !description.trim().isEmpty()) {
                    typeTextWithSound(description + "\n", new Color(180, 255, 180), 150);
                    Thread.sleep(2000); // Увеличим паузу после описания
                }

                // Разделитель между событиями - МЕДЛЕННО
                typeTextWithSound("─".repeat(60) + "\n\n", new Color(100, 100, 100), 60);

                // Триггерим спецэффекты в зависимости от важности
                triggerEventEffects(urgency);

            } catch (InterruptedException e) {
                e.printStackTrace();
            } finally {
                isTyping.set(false);
            }
        }).start();
    }

    // ПОСИМВОЛЬНЫЙ ВЫВОД ТЕКСТА СО ЗВУКОМ - ЗНАЧИТЕЛЬНО МЕДЛЕННЕЕ
    private void typeTextWithSound(String text, Color color, int baseDelay) {
        try {
            for (char c : text.toCharArray()) {
                final String charStr = String.valueOf(c);

                // Воспроизводим звук в зависимости от символа
                if (c == '\n') {
                    sound.playCarriageReturn();
                } else if (c != ' ') {
                    sound.playKeyClick();
                }

                // ЗНАЧИТЕЛЬНО УВЕЛИЧЕННЫЕ ЗАДЕРЖКИ для очень медленного вывода
                int delay;
                if (c == '-' || c == '=' || c == '║' || c == '╔' || c == '╚') {
                    delay = 10; // Быстро для разделителей, но не мгновенно
                } else if (c == ' ' || c == '.' || c == ',' || c == ':' || c == ';') {
                    delay = baseDelay / 3; // Быстрее для пробелов и знаков препинания
                } else if (c == '\n') {
                    delay = baseDelay * 2; // Дольше для переносов строк
                } else {
                    delay = baseDelay; // Нормальная скорость для обычных символов
                }

                // ДОБАВИМ БОЛЬШЕ СЛУЧАЙНОЙ ВАРИАТИВНОСТИ для более естественного звука
                delay = (int)(delay * (0.7 + 0.6 * Math.random()));

                // ИНТЕЛЛЕКТУАЛЬНЫЕ ПАУЗЫ для пунктуации
                if (c == '.' || c == '!' || c == '?') {
                    delay += 150 + (int)(Math.random() * 100); // Долгая пауза после предложений
                } else if (c == ',' || c == ':' || c == ';') {
                    delay += 80 + (int)(Math.random() * 50); // Средняя пауза
                }

                // Вывод символа
                SwingUtilities.invokeLater(() -> {
                    try {
                        javax.swing.text.StyleContext styleContext = javax.swing.text.StyleContext.getDefaultStyleContext();
                        javax.swing.text.AttributeSet attributeSet = styleContext.addAttribute(
                                styleContext.getEmptySet(),
                                javax.swing.text.StyleConstants.Foreground, color
                        );

                        int length = terminal.getDocument().getLength();
                        terminal.getDocument().insertString(length, charStr, attributeSet);
                        terminal.setCaretPosition(terminal.getDocument().getLength());
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                });

                Thread.sleep(delay);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ДОБАВЛЕНИЕ ТЕКСТА БЕЗ АНИМАЦИИ
    private void appendText(String text, Color color) {
        SwingUtilities.invokeLater(() -> {
            try {
                javax.swing.text.StyleContext styleContext = javax.swing.text.StyleContext.getDefaultStyleContext();
                javax.swing.text.AttributeSet attributeSet = styleContext.addAttribute(
                        styleContext.getEmptySet(),
                        javax.swing.text.StyleConstants.Foreground, color
                );

                int length = terminal.getDocument().getLength();
                terminal.getDocument().insertString(length, text, attributeSet);
                terminal.setCaretPosition(terminal.getDocument().getLength());
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    // ВСПОМОГАТЕЛЬНЫЕ МЕТОДЫ
    private Color getUrgencyColor(int level) {
        switch (level) {
            case 1: return new Color(255, 255, 150); // Низкая важность
            case 2: return new Color(255, 200, 100); // Средняя важность  
            case 3: return new Color(255, 150, 100); // Высокая важность
            case 4: return new Color(255, 100, 100); // Критическая важность
            default: return new Color(180, 255, 180);
        }
    }

    private String getUrgencyText(int level) {
        switch (level) {
            case 1: return "НИЗКИЙ";
            case 2: return "СРЕДНИЙ";
            case 3: return "ВЫСОКИЙ";
            case 4: return "КРИТИЧЕСКИЙ";
            default: return "СТАНДАРТНЫЙ";
        }
    }

    private void triggerEventEffects(int urgency) {
        if (urgency >= 3) {
            sound.playWarningSignal();

            if (urgency == 4) {
                // Критическое событие - запускаем тревожные эффекты
                startAnxiousBorder();
                startTerminalShake();
            }
        }
    }

    // ТРЕВОЖНЫЕ ЭФФЕКТЫ ДЛЯ КРИТИЧЕСКИХ СОБЫТИЙ
    private void startAnxiousBorder() {
        if (borderTimer != null) borderTimer.stop();

        borderTimer = new Timer(100, e -> {
            float pulse = (float) (0.3f + 0.7f * Math.abs(Math.sin(System.currentTimeMillis() * 0.003)));
            terminalPanel.setBorder(BorderFactory.createLineBorder(
                    new Color((int)(pulse * 255), 0, 0), 3));
        });
        borderTimer.start();

        // Автоостановка через 10 секунд
        Timer stopTimer = new Timer(10000, e -> {
            borderTimer.stop();
            terminalPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        });
        stopTimer.setRepeats(false);
        stopTimer.start();
    }

    private void startTerminalShake() {
        if (shakeTimer != null) shakeTimer.stop();

        final Point originalLocation = getLocation();
        shakeTimer = new Timer(80, e -> {
            Point location = getLocation();
            int shakeX = (int)((Math.random() - 0.5) * 3);
            int shakeY = (int)((Math.random() - 0.5) * 3);
            setLocation(originalLocation.x + shakeX, originalLocation.y + shakeY);
        });
        shakeTimer.start();

        // Автоостановка через 5 секунд
        Timer stopTimer = new Timer(5000, e -> {
            shakeTimer.stop();
            setLocation(originalLocation);
        });
        stopTimer.setRepeats(false);
        stopTimer.start();
    }

    // МЕТОД ДЛЯ ОЧИСТКИ ТЕРМИНАЛА
    public void clearTerminal() {
        SwingUtilities.invokeLater(() -> {
            terminal.setText("");
        });
    }

    // МЕТОД ДЛЯ ЗАКРЫТИЯ ТЕРМИНАЛА
    @Override
    public void dispose() {
        stopSound(); // Гарантированно останавливаем звук
        if (borderTimer != null) borderTimer.stop();
        if (shakeTimer != null) shakeTimer.stop();
        if (glitchTimer != null) glitchTimer.stop();
        super.dispose();
    }

    // ТЕСТОВЫЙ МЕТОД
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Terminal terminal = new Terminal();
            terminal.setVisible(true);

            // Тестовое событие
            Timer testTimer = new Timer(2000, e -> {
                terminal.showHistoricalEvent(
                        "ПРОЕКТ CYBERSYN ЗАПУЩЕН",
                        "Стаффорд Бир прибывает в Сантьяго для разработки\n" +
                                "кибернетической системы управления экономикой.\n" +
                                "Начало реализации социалистического проекта\n" +
                                "кибернетического управления.",
                        2
                );
            });
            testTimer.setRepeats(false);
            testTimer.start();
        });
    }
}