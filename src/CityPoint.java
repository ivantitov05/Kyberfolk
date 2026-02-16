import java.awt.*;
import java.util.*;
import java.util.List;

public class CityPoint {
    private double economicShock = 0.0;
    private double politicalShock = 0.0;
    private static final double SHOCK_DECAY_RATE = 0.0005; // Медленное восстановление
    // Географические координаты
    public final int x;
    public final int y;

    // Название города
    public final String name;

    // Размер города (определяет визуальный размер точки)
    public final PointSize size;
    public int[] getGroupCounts() {
        return groupCounts.clone(); // возвращаем копию массива
    }

    public void applyEconomicShock(double intensity) {
        economicShock = Math.min(1.0, economicShock + intensity);
        System.out.printf("[ГОРОД %s] Экономический шок +%.1f%% (текущий: %.1f%%)%n",
                name, intensity * 100, economicShock * 100);
    }

    public void applyPoliticalShock(double intensity) {
        politicalShock = Math.min(1.0, politicalShock + intensity);
        System.out.printf("[ГОРОД %s] Политический шок +%.1f%%%n",
                name, intensity * 100);
    }

    public void updateShocks() {
        // Очень медленное восстановление
        economicShock = Math.max(0.0, economicShock - SHOCK_DECAY_RATE);
        politicalShock = Math.max(0.0, politicalShock - SHOCK_DECAY_RATE);
    }

    public double getEconomicMultiplier() {
        return 1.0 - economicShock * 0.7;
    }

    public double getPoliticalMultiplier() {
        return 1.0 - politicalShock * 0.5;
    }
    // Общее население
    public int totalPopulation;

    // Уровень удовлетворенности (0.0 - 1.0)
    public double satisfaction;

    // Изменение удовлетворенности (для определения цвета)
    private double satisfactionChange = 0.0;

    // Состав населения по социальным группам
    // [Армия, Флот, Гремиалисты, Рабочие, Кибернетисты]
    public  int[] groupCounts;

    // Удовлетворенность по группам [Армия, Флот, Гремиалисты, Рабочие, Кибернетисты]
    public double[] groupSatisfaction;

    // Процентное распределение групп (для информации)
    public double[] groupDistribution;

    private List<Double> satisfactionHistory;
    private static  int SATISFACTION_HISTORY_SIZE = 5;

    // Агенты города
    public List<Agent> agents;

    // Конструктор для исторических городов
    public CityPoint(int x, int y, String name, PointSize size, int totalPopulation, double[] groupDistribution) {
        this.x = x;
        this.y = y;
        this.name = name;
        this.size = size;
        this.totalPopulation = totalPopulation;
        this.satisfaction = 0.5; // Начальное значение
        this.satisfactionChange = 0.0; // Начальное изменение = 0
        this.groupDistribution = groupDistribution.clone();
        this.groupCounts = calculateGroupCounts(totalPopulation, groupDistribution);
        this.groupSatisfaction = new double[5];
        this.agents = new ArrayList<>();
        this.satisfactionHistory = new ArrayList<>();
        this.satisfactionHistory.add(satisfaction); // Начальное значение

        initializeGroupSatisfaction();
        applyRegionalModifiers();
        initializeAgents();
    }


    private int[] calculateGroupCounts(int population, double[] distribution) {
        int[] counts = new int[distribution.length];
        int remaining = population;

        for (int i = 0; i < distribution.length - 1; i++) {
            counts[i] = (int)(population * distribution[i] / 100.0);
            remaining -= counts[i];
        }
        // Последняя группа получает остаток (из-за округления)
        counts[counts.length - 1] = remaining;

        return counts;
    }

    private static double[] getDefaultDistribution() {
        return new double[]{5, 5, 15, 65, 10}; // Стандартное распределение
    }

    private void initializeGroupSatisfaction() {
        // Начальная удовлетворенность по группам (0.0-1.0)
        groupSatisfaction[0] = 0.3; // Армия - недовольна реформами Альенде
        groupSatisfaction[1] = 0.2; // Флот - сильно недоволен
        groupSatisfaction[2] = 0.4; // Гремиалисты - умеренно недовольны
        groupSatisfaction[3] = 0.7; // Рабочие - в основном довольны
        groupSatisfaction[4] = 0.8; // Кибернетисты - поддерживают прогресс

        updateOverallSatisfaction();
    }


    // Региональные модификаторы удовлетворенности
    private void applyRegionalModifiers() {

        if (this.y < 200) {
            groupSatisfaction[3] += 0.2; // Рабочие довольны национализацией шахт
        }

        else if (this.y > 400) {
            groupSatisfaction[3] -= 0.1; // Рабочие недовольны аграрной реформой
            groupSatisfaction[2] -= 0.1; // Гремиалисты недовольны
        }

        if ("Сантьяго".equals(this.name)) {
            groupSatisfaction[4] = 0.9; // Кибернетисты очень довольны
            groupSatisfaction[2] = 0.3; // Гремиалисты недовольны
        }


        if ("Вальпараисо".equals(this.name)) {
            groupSatisfaction[1] = 0.15; // Флот особенно недоволен
        }

        updateOverallSatisfaction();
    }

    void updateOverallSatisfaction() {
        double total = 0;
        double weight = 0;

        for (int i = 0; i < 5; i++) {
            total += groupSatisfaction[i] * groupCounts[i];
            weight += groupCounts[i];
        }

        this.satisfaction = total / weight;
    }

    // Инициализация агентов
    void initializeAgents() {
        Random random = new Random();

        // Создаем агентов согласно распределению по группам
        for (int group = 0; group < 5; group++) {
            int agentsInGroup = getAgentCount(group);
            for (int i = 0; i < agentsInGroup; i++) {
                double opinion = generateInitialOpinion(group, random);
                double confidence = generateConfidence(group, random);
                agents.add(new Agent(opinion, confidence, group, this));
            }
        }
    }

    private double generateInitialOpinion(int group, Random random) {
        // Мнения основаны на удовлетворенности группы + случайный разброс
        double baseOpinion = (groupSatisfaction[group] - 0.5) * 2; // преобразуем в [-1, 1]
        return baseOpinion + (random.nextDouble() - 0.5) * 0.4; // ±0.2 разброс
    }

    private double generateConfidence(int group, Random random) {
        // Разные группы по-разному открыты к влиянию
        switch(group) {
            case 0: return 0.3 + random.nextDouble() * 0.2; // Армия - низкая открытость
            case 1: return 0.4 + random.nextDouble() * 0.2; // Флот - средняя
            case 2: return 0.5 + random.nextDouble() * 0.3; // Гремиалисты - высокая
            case 3: return 0.6 + random.nextDouble() * 0.2; // Рабочие - высокая
            case 4: return 0.5 + random.nextDouble() * 0.3; // Кибернетисты - средняя
            default: return 0.5;
        }
    }

    // Визуальный размер точки на карте
    public int getVisualSize() {
        switch (size) {
            case CAPITAL: return 30;
            case MAJOR_CITY: return 20;
            case MEDIUM_CITY: return 12;
            case SMALL_TOWN: return 6;
            default: return 10;
        }
    }

    // Цвет точки в зависимости от ИЗМЕНЕНИЯ удовлетворенности
    public Color getColor() {
        if (satisfactionChange > 0.00001) {
            return Color.GREEN;    // Удовлетворенность значительно выросла
        } else if (satisfactionChange < -0.00001) {
            return Color.RED;      // Удовлетворенность значительно упала
        } else {
            return Color.YELLOW;   // Удовлетворенность стабильна (изменение небольшое)
        }
    }

    // Получить тренд удовлетворенности
    public double getSatisfactionTrend() {
        if (satisfactionHistory.size() < 2) return 0.0;
        double current = satisfactionHistory.get(satisfactionHistory.size() - 1);
        double previous = satisfactionHistory.get(satisfactionHistory.size() - 2);
        return current - previous;
    }

    public void updateSatisfaction(double newSatisfaction) {
        // Сохраняем предыдущее значение
        double previousSatisfaction = this.satisfaction;

        // Учитываем шоки города
        double shockMultiplier = getEconomicMultiplier() * getPoliticalMultiplier();
        double adjustedSatisfaction = Math.max(0.0, Math.min(1.0,
                newSatisfaction * shockMultiplier));

        // Устанавливаем новое значение
        this.satisfaction = adjustedSatisfaction;

        // Вычисляем изменение (разница между новым и предыдущим значением)
        this.satisfactionChange = adjustedSatisfaction - previousSatisfaction;

        // Добавляем в историю для отслеживания тренда
        satisfactionHistory.add(adjustedSatisfaction);
        if (satisfactionHistory.size() > SATISFACTION_HISTORY_SIZE) {
            satisfactionHistory.remove(0);
        }
    }

    // Метод для явного установления изменения удовлетворенности
    public void setSatisfactionChange(double change) {
        this.satisfactionChange = change;
    }

    // Получить текущее изменение удовлетворенности
    public double getSatisfactionChange() {
        return satisfactionChange;
    }

    // Получить общее количество агентов в городе
    public int getTotalAgents() {
        return totalPopulation / 1000; // Упрощение: 1 агент = 1000 человек
    }

    // Получить количество агентов определенной группы
    public int getAgentCount(int groupIndex) {
        return Math.max(1, groupCounts[groupIndex] / 1000); // Минимум 1 агент
    }

    @Override
    public String toString() {
        return String.format("CityPoint{name='%s', population=%d, satisfaction=%.2f, change=%.2f}",
                name, totalPopulation, satisfaction, satisfactionChange);
    }

    // Проверка расстояния до другой точки (для взаимодействия агентов)
    public double distanceTo(CityPoint other) {
        return Math.sqrt(Math.pow(this.x - other.x, 2) + Math.pow(this.y - other.y, 2));
    }

    // Проверка, является ли город крупным (для алгедонода)
    public boolean isMajorCity() {
        return size == PointSize.CAPITAL || size == PointSize.MAJOR_CITY;
    }

    // Получить удовлетворенность определенной группы
    public double getGroupSatisfaction(int groupIndex) {
        if (groupIndex >= 0 && groupIndex < groupSatisfaction.length) {
            return groupSatisfaction[groupIndex];
        }
        return 0.5;
    }

    // Обновить удовлетворенность группы
    public void updateGroupSatisfaction(int groupIndex, double newSatisfaction) {
        if (groupIndex >= 0 && groupIndex < groupSatisfaction.length) {
            groupSatisfaction[groupIndex] = Math.max(0.0, Math.min(1.0, newSatisfaction));
            updateOverallSatisfaction();
        }
    }
}