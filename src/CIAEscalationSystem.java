import java.util.*;

public class CIAEscalationSystem {
    private CIAEscalationLevel currentLevel;
    private Map<String, Double> groupInfluence;
    private Calendar currentDate;
    private GroupEffectApplier effectApplier;

    // Метрики
    private double governmentSuccessScore = 0.0;
    private double nationalizationProgress = 0.0;
    private double socialistReforms = 0.0;
    private Map<String, Double> militaryLoyalty = new HashMap<>();

    // Отслеживание сработавших событий
    private Set<String> triggeredEventIds = new HashSet<>();
    private boolean isActive = false;

    public CIAEscalationSystem() {
        this.currentLevel = CIAEscalationLevel.LEVEL_1_MONITORING;
        this.groupInfluence = new HashMap<>();
        initializeGroupInfluence();

        System.out.println("[CIA] System initialized");
    }

    private void initializeGroupInfluence() {
        groupInfluence.put("Армия", 0.0);
        groupInfluence.put("Флот", 0.0);
        groupInfluence.put("Гремиалисты", 0.0);
        groupInfluence.put("Рабочие", 0.0);
        groupInfluence.put("Кибернетисты", 0.0);
    }

    public List<EventOutcome> updateAndGetEvents(Calendar date,
                                                 Map<String, Double> groupLoyalty,
                                                 Map<String, Double> groupRadicalism,
                                                 double governmentScore) {
        List<EventOutcome> events = new ArrayList<>();
        this.currentDate = date;
        this.militaryLoyalty = groupLoyalty;
        this.governmentSuccessScore = governmentScore;

        int year = date.get(Calendar.YEAR);
        int month = date.get(Calendar.MONTH) + 1;
        int day = date.get(Calendar.DAY_OF_MONTH);

        // === ДЕТАЛЬНЫЙ ВЫВОД ДЛЯ ОТЛАДКИ ===
        System.out.println("\n=== [CIA DEBUG] ===");
        System.out.println("Дата: " + year + "-" + month + "-" + day);
        System.out.println("Текущий уровень: " + currentLevel.getName() + " (активен: " + isActive + ")");
        System.out.println("Лояльность групп:");
        for (Map.Entry<String, Double> entry : groupLoyalty.entrySet()) {
            System.out.printf("  %s: %.2f%n", entry.getKey(), entry.getValue());
        }
        System.out.println("Радикализм групп:");
        for (Map.Entry<String, Double> entry : groupRadicalism.entrySet()) {
            System.out.printf("  %s: %.2f%n", entry.getKey(), entry.getValue());
        }
        System.out.printf("Оценка правительства: %.2f%n", governmentScore);
        System.out.println("=====================\n");

        // Простой вывод каждый месяц
        if (day == 1) {
            System.out.println("[CIA] " + year + "-" + month + " | Level: " + currentLevel.getName());
        }

        // Простая эскалация по годам
        if (!isActive && year >= 1971) {
            activate();
        }

        if (currentLevel == CIAEscalationLevel.LEVEL_1_MONITORING && year >= 1971) {
            escalateTo(CIAEscalationLevel.LEVEL_2_POLITICAL);
        }

        if (currentLevel == CIAEscalationLevel.LEVEL_2_POLITICAL && year >= 1972) {
            escalateTo(CIAEscalationLevel.LEVEL_3_ECONOMIC);
        }

        if (currentLevel == CIAEscalationLevel.LEVEL_3_ECONOMIC && year >= 1972) {
            escalateTo(CIAEscalationLevel.LEVEL_4_PSYOPS);
        }

        if (currentLevel == CIAEscalationLevel.LEVEL_4_PSYOPS && year >= 1973) {
            escalateTo(CIAEscalationLevel.LEVEL_5_COVERT_OPS);
        }

        if (currentLevel == CIAEscalationLevel.LEVEL_5_COVERT_OPS && year == 1973 && month >= 9) {
            escalateTo(CIAEscalationLevel.LEVEL_6_DIRECT_INTERVENTION);
        }

        // Дополнительный отладочный вывод при смене уровня
        if (day == 1) {
            System.out.println("[CIA DEBUG] Проверка эскалации завершена. Текущий уровень: " + currentLevel.getName());
        }

        return events;
    }

    private void escalateTo(CIAEscalationLevel newLevel) {
        if (newLevel.ordinal() > currentLevel.ordinal()) {
            System.out.println("[CIA DEBUG] Эскалация: " + currentLevel.getName() + " → " + newLevel.getName());
            System.out.println("[CIA] Escalate to: " + newLevel.getName());
            currentLevel = newLevel;
        }
    }

    public void activate() {
        if (!isActive) {
            System.out.println("[CIA DEBUG] Активация системы");
            System.out.println("[CIA] Activated");
            isActive = true;
        }
    }

    // Геттеры
    public CIAEscalationLevel getCurrentLevel() { return currentLevel; }
    public String getCurrentLevelName() { return currentLevel.getName(); }
    public double getGroupInfluence(String groupName) { return groupInfluence.getOrDefault(groupName, 0.0); }
    public boolean isActive() { return isActive; }
}