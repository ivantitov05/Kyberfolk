// CIAEscalationTrigger.java
import java.util.Map;

public class CIAEscalationTrigger {

    // Проверка для перехода на Уровень 2: Политическое давление
    public static boolean shouldEscalateToLevel2(int year, double governmentSuccess) {
        return year >= 1970 || governmentSuccess > 0.6;
    }

    // Проверка для перехода на Уровень 3: Экономическая война
    public static boolean shouldEscalateToLevel3(int year, double nationalizationProgress) {
        return year >= 1971 || nationalizationProgress > 0.4;
    }

    // Проверка для перехода на Уровень 4: Психологические операции
    public static boolean shouldEscalateToLevel4(int year, double socialistReforms) {
        return year >= 1972 || socialistReforms > 0.5;
    }

    // Проверка для перехода на Уровень 5: Тайные операции
    public static boolean shouldEscalateToLevel5(int year, Map<String, Double> militaryLoyalty) {
        boolean lowLoyalty = militaryLoyalty.getOrDefault("Армия", 1.0) < 0.55 ||
                militaryLoyalty.getOrDefault("Флот", 1.0) < 0.5;
        return year >= 1973 || lowLoyalty;
    }

    // Проверка для перехода на Уровень 6: Прямое вмешательство
    public static boolean shouldEscalateToLevel6(int year, double coupReadiness) {
        return year >= 1973 && coupReadiness > 0.65;
    }

    // Проверка для исторического события: Забастовка гремиалистов
    public static boolean shouldTriggerGremioStrike(Map<String, Double> groupLoyalty,
                                                    Map<String, Double> groupRadicalism) {
        double gremioLoyalty = groupLoyalty.getOrDefault("Гремиалисты", 1.0);
        double gremioRadicalism = groupRadicalism.getOrDefault("Гремиалисты", 0.0);
        double workersLoyalty = groupLoyalty.getOrDefault("Рабочие", 1.0);

        return (gremioLoyalty < 0.4 && gremioRadicalism > 0.6) || workersLoyalty < 0.5;
    }

    // Проверка для исторического события: Путч Танкетасо
    public static boolean shouldTriggerTanquetaso(Map<String, Double> groupLoyalty,
                                                  Map<String, Double> groupRadicalism) {
        double armyLoyalty = groupLoyalty.getOrDefault("Армия", 1.0);
        double armyRadicalism = groupRadicalism.getOrDefault("Армия", 0.0);
        double navyLoyalty = groupLoyalty.getOrDefault("Флот", 1.0);

        return armyLoyalty < 0.45 && armyRadicalism > 0.55 && navyLoyalty < 0.5;
    }

    // Проверка для исторического события: Полный переворот
    public static boolean shouldTriggerFullCoup(Map<String, Double> groupLoyalty,
                                                Map<String, Double> groupRadicalism) {
        double armyLoyalty = groupLoyalty.getOrDefault("Армия", 1.0);
        double armyRadicalism = groupRadicalism.getOrDefault("Армия", 0.0);
        double navyLoyalty = groupLoyalty.getOrDefault("Флот", 1.0);
        double navyRadicalism = groupRadicalism.getOrDefault("Флот", 0.0);
        double cyberLoyalty = groupLoyalty.getOrDefault("Кибернетисты", 1.0);

        return armyLoyalty < 0.3 && armyRadicalism > 0.7 &&
                navyLoyalty < 0.35 && navyRadicalism > 0.65 &&
                cyberLoyalty < 0.6;
    }

    // Рассчитать готовность к перевороту (0.0-1.0)
    public static double calculateCoupReadiness(Map<String, Double> groupLoyalty,
                                                Map<String, Double> groupRadicalism) {
        double army = 1.0 - groupLoyalty.getOrDefault("Армия", 1.0);
        double navy = 1.0 - groupLoyalty.getOrDefault("Флот", 1.0);
        double armyRad = groupRadicalism.getOrDefault("Армия", 0.0);
        double navyRad = groupRadicalism.getOrDefault("Флот", 0.0);

        return (army * 0.3 + navy * 0.25 + armyRad * 0.25 + navyRad * 0.2);
    }
}