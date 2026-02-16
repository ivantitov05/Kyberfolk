import javax.swing.*;
import java.awt.*;

class SpeedControlPanel extends JPanel {
    private JButton slowButton;
    private JButton normalButton;
    private JButton fastButton;
    private SpeedChangeListener listener;

    public SpeedControlPanel() {
        setLayout(new FlowLayout());
        setPreferredSize(new Dimension(200, 50));
        setBorder(BorderFactory.createTitledBorder("Скорость симуляции"));

        slowButton = new JButton("Медленно");
        normalButton = new JButton("Нормально");
        fastButton = new JButton("Быстро");

        setupButtons();

        add(slowButton);
        add(normalButton);
        add(fastButton);
    }

    private void setupButtons() {
        slowButton.addActionListener(e -> {
            if (listener != null) listener.onSpeedChanged(1000); // 1 секунда = 1 день
            updateButtonStates(slowButton);
        });

        normalButton.addActionListener(e -> {
            if (listener != null) listener.onSpeedChanged(500); // 0.5 секунды = 1 день
            updateButtonStates(normalButton);
        });

        fastButton.addActionListener(e -> {
            if (listener != null) listener.onSpeedChanged(200); // 0.2 секунды = 1 день
            updateButtonStates(fastButton);
        });

        updateButtonStates(normalButton);
    }

    private void updateButtonStates(JButton selectedButton) {
        slowButton.setBackground(null);
        normalButton.setBackground(null);
        fastButton.setBackground(null);

        selectedButton.setBackground(Color.CYAN);
    }

    public void setSpeedChangeListener(SpeedChangeListener listener) {
        this.listener = listener;
    }

    public interface SpeedChangeListener {
        void onSpeedChanged(int delayMs);
    }
}