import javax.swing.*;
import java.awt.*;
import java.util.HashMap;
import java.util.Map;

public class SimpleGroupPanel extends JPanel {
    private Map<String, GroupWidget> groupWidgets;


    public SimpleGroupPanel() {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setPreferredSize(new Dimension(200, 600));
        setBorder(BorderFactory.createTitledBorder("Социальные группы"));

        // Инициализируем коллекцию
        groupWidgets = new HashMap<>();

        // ВЫЗЫВАЕМ создание UI компонентов
        initializeGroups(); // ← ЗДЕСЬ!

        // УДАЛИТЬ старый вызов: initializeGroupData() - больше не нужен!
    }



    private void initializeGroups() {
        String[] groups = {"Армия", "Флот", "Гремиалисты", "Рабочие", "Кибернетисты"};

        for (String group : groups) {
            GroupWidget widget = createGroupWidget(group); // ТОЛЬКО создает UI
            groupWidgets.put(group, widget);
            add(widget);
            add(Box.createRigidArea(new Dimension(0, 10)));
        }
    }

    private GroupWidget createGroupWidget(String groupName) {
        // ТОЛЬКО создаем виджет с начальными/пустыми значениями
        // Реальные данные придут позже через updateData()
        return new GroupWidget(groupName);
    }

    // Обновление данных группы
    public void updateGroupData(String groupName, double satisfaction, double loyalty, double radicalism, int population) {
        if (groupWidgets.containsKey(groupName)) {
            groupWidgets.get(groupName).updateData(satisfaction, loyalty, radicalism, population);
            // УБРАТЬ сохранение во внутренние Map!
        }
    }

    // Обновление всех групп
    public void updateAllGroups(Map<String, Double> satisfactionMap,
                                Map<String, Double> loyaltyMap,
                                Map<String, Double> radicalismMap,  // ДОБАВИТЬ параметр
                                Map<String, Integer> populationMap) {
        for (String group : groupWidgets.keySet()) {
            if (satisfactionMap.containsKey(group) &&
                    loyaltyMap.containsKey(group) &&
                    radicalismMap.containsKey(group) &&      // ДОБАВИТЬ проверку
                    populationMap.containsKey(group)) {

                updateGroupData(group,
                        satisfactionMap.get(group),
                        loyaltyMap.get(group),
                        radicalismMap.get(group),     // ДОБАВИТЬ параметр
                        populationMap.get(group)
                );
            }
        }
    }

    private class GroupWidget extends JPanel {
        private String groupName;
        private JLabel satisfactionLabel;
        private JLabel loyaltyLabel;
        private JLabel radicalismLabel; // НОВОЕ: метка радикальности
        private JLabel populationLabel;
        private JLabel indicator;

        public GroupWidget(String groupName) {
            this.groupName = groupName;
            initializeUI(); // создаем компоненты UI
            updateData(0, 0, 0, 0); // показываем нули до получения реальных данных
        }

        // НОВЫЙ МЕТОД - только создание UI компонентов
        private void initializeUI() {
            setLayout(new BorderLayout());
            setBorder(BorderFactory.createLineBorder(Color.GRAY));
            setPreferredSize(new Dimension(180, 90));

            // Панель с названием группы
            JLabel nameLabel = new JLabel(groupName, SwingConstants.CENTER);
            nameLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
            add(nameLabel, BorderLayout.NORTH);

            // Центральная панель с индикатором
            JPanel centerPanel = new JPanel(new BorderLayout());

            // Индикатор удовлетворенности
            indicator = new JLabel("●");
            indicator.setFont(new Font("SansSerif", Font.BOLD, 24));
            indicator.setHorizontalAlignment(SwingConstants.CENTER);
            centerPanel.add(indicator, BorderLayout.CENTER);

            // Панель с показателями
            JPanel statsPanel = new JPanel();
            statsPanel.setLayout(new BoxLayout(statsPanel, BoxLayout.Y_AXIS));
            statsPanel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

            satisfactionLabel = new JLabel();
            loyaltyLabel = new JLabel();
            radicalismLabel = new JLabel();
            populationLabel = new JLabel();

            // Устанавливаем шрифты
            Font statsFont = new Font("SansSerif", Font.PLAIN, 10);
            satisfactionLabel.setFont(statsFont);
            loyaltyLabel.setFont(statsFont);
            radicalismLabel.setFont(statsFont);
            populationLabel.setFont(statsFont);

            statsPanel.add(satisfactionLabel);
            statsPanel.add(loyaltyLabel);
            statsPanel.add(radicalismLabel);
            statsPanel.add(populationLabel);

            centerPanel.add(statsPanel, BorderLayout.EAST);
            add(centerPanel, BorderLayout.CENTER);
        }

        public void updateData(double satisfaction, double loyalty, double radicalism, int population) {
            // Обновляем индикатор удовлетворенности
            updateSatisfactionIndicator(satisfaction);

            // Обновляем текстовые метки
            satisfactionLabel.setText(String.format("Удовл.: %.1f%%", satisfaction * 100));
            loyaltyLabel.setText(String.format("Лояльн.: %.1f%%", loyalty * 100));
            radicalismLabel.setText(String.format("Радик.: %.1f%%", radicalism * 100)); // НОВАЯ метка
            populationLabel.setText(String.format("Агентов: %,d", population));

            // Устанавливаем цвета текста в зависимости от значений
            satisfactionLabel.setForeground(getSatisfactionColor(satisfaction));
            loyaltyLabel.setForeground(getLoyaltyColor(loyalty));
            radicalismLabel.setForeground(getRadicalismColor(radicalism)); // Цвет для радикальности
            populationLabel.setForeground(Color.BLACK);
        }

        private void updateSatisfactionIndicator(double satisfaction) {
            if (satisfaction < 0.3) {
                indicator.setForeground(Color.RED);
                indicator.setToolTipText("Критически низкая удовлетворенность");
            } else if (satisfaction < 0.5) {
                indicator.setForeground(Color.ORANGE);
                indicator.setToolTipText("Низкая удовлетворенность");
            } else if (satisfaction < 0.7) {
                indicator.setForeground(Color.YELLOW);
                indicator.setToolTipText("Средняя удовлетворенность");
            } else if (satisfaction < 0.9) {
                indicator.setForeground(new Color(144, 238, 144)); // Светло-зеленый
                indicator.setToolTipText("Высокая удовлетворенность");
            } else {
                indicator.setForeground(Color.GREEN);
                indicator.setToolTipText("Очень высокая удовлетворенность");
            }
        }

        private Color getSatisfactionColor(double satisfaction) {
            if (satisfaction < 0.3) return Color.RED;
            if (satisfaction < 0.5) return Color.ORANGE;
            if (satisfaction < 0.7) return Color.BLACK;
            if (satisfaction < 0.9) return new Color(0, 128, 0); // Темно-зеленый
            return new Color(0, 100, 0); // Очень темно-зеленый
        }

        private Color getLoyaltyColor(double loyalty) {
            if (loyalty < 0.3) return Color.RED;
            if (loyalty < 0.5) return Color.ORANGE;
            if (loyalty < 0.7) return Color.BLACK;
            if (loyalty < 0.9) return new Color(0, 128, 0);
            return new Color(0, 100, 0);
        }

        // НОВЫЙ МЕТОД: цвет для радикальности
        private Color getRadicalismColor(double radicalism) {
            if (radicalism < 0.2) return new Color(0, 100, 0); // Низкая - зеленый
            if (radicalism < 0.4) return Color.BLACK; // Умеренная - черный
            if (radicalism < 0.6) return Color.ORANGE; // Высокая - оранжевый
            return Color.RED; // Очень высокая - красный
        }
    }
}