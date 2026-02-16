import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Класс социальной волны - распространяет недовольство через сеть агентов
 * с механизмами самоподдержания и перманентных эффектов
 */
public class SocialWave {
    // Идентификатор волны
    private final String id;
    private final String eventKey;
    private final String sourceGroup;
    private final Calendar startDate;

    // Динамические параметры волны
    private double baseIntensity;           // Базовая интенсивность (0.0-1.0)
    private double currentIntensity;        // Текущая интенсивность с самоусилением
    private int duration;                   // Планируемая длительность (дней)
    private int daysActive;                 // Сколько дней уже активна

    // Механизм распространения
    private final Set<Integer> carrierAgents = ConcurrentHashMap.newKeySet();   // Носители волны
    private final Set<Integer> infectedAgents = ConcurrentHashMap.newKeySet();  // Все заражённые
    private final Map<Integer, Double> infectionIntensity = new ConcurrentHashMap<>(); // Интенсивность по агенту

    // Параметры самоусиления
    private double virulence = 0.3;         // Базовая заразность
    private double mutationChance = 0.02;   // Шанс мутации (расширения на новые группы)
    private double selfAmplification = 1.0; // Коэффициент самоусиления

    // Перманентные эффекты
    private double permanentTrauma = 0.0;   // Накопленная перманентная травма
    private final List<String> mutationHistory = new ArrayList<>();

    // Целевые группы (могут расширяться через мутации)
    private final Set<String> targetGroups = new HashSet<>();

    // Системные ссылки
    private transient List<Agent> allAgents; // Ссылка на всех агентов

    /**
     * Конструктор волны
     */
    public SocialWave(String eventKey, String sourceGroup, double intensity, int durationDays,
                      List<Agent> agents) {
        this.id = eventKey + "_" + System.currentTimeMillis();
        this.eventKey = eventKey;
        this.sourceGroup = sourceGroup;
        this.baseIntensity = Math.max(0.1, Math.min(1.0, intensity));
        this.currentIntensity = baseIntensity;
        this.duration = durationDays;
        this.startDate = Calendar.getInstance();
        this.daysActive = 0;
        this.allAgents = agents;

        // Изначально нацелена на свою группу
        this.targetGroups.add(sourceGroup);

        // Инициализация параметров в зависимости от типа события
        initializeWaveParameters(eventKey);

        System.out.printf("[ВОЛНА] Создана волна '%s' для группы %s (интенсивность=%.2f, длительность=%d)%n",
                eventKey, sourceGroup, baseIntensity, durationDays);
    }
    /**
     * Инициализация параметров в зависимости от типа события
     */
    private void initializeWaveParameters(String eventType) {
        if (eventType.contains("эмбарго")) {
            this.virulence = 0.4;           // Высокая заразность
            this.duration = 9999;           // Практически бесконечно
            this.mutationChance = 0.03;     // Часто мутирует
        } else if (eventType.contains("забастовка")) {
            this.virulence = 0.35;          // Средняя заразность
            this.duration = 180;            // 6 месяцев
            this.mutationChance = 0.025;
        } else if (eventType.contains("переворот") || eventType.contains("путч")) {
            this.virulence = 0.5;           // Очень заразно
            this.duration = 365;            // 1 год
            this.mutationChance = 0.04;
        }
    }

    /**
     * Основной метод обновления волны (вызывается каждый день)
     */
    public void updateWave(Calendar currentDate) {
        daysActive++;

        // 1. ОБНОВЛЯЕМ ИНТЕНСИВНОСТЬ (самоусиление)
        updateIntensity();

        // 2. РАСПРОСТРАНЯЕМ ВОЛНУ
        if (daysActive <= duration) {
            spreadWave();

            // 3. ПРОВЕРЯЕМ МУТАЦИИ
            checkMutations();

            // 4. ПРИМЕНЯЕМ ПЕРМАНЕНТНЫЕ ЭФФЕКТЫ
            applyPermanentEffects();

            // 5. ОБНОВЛЯЕМ САМОПОДДЕРЖАНИЕ
            updateSelfAmplification();
        }

        // 6. ОТЛАДОЧНЫЙ ВЫВОД (раз в 30 дней)
        if (daysActive % 30 == 0) {
            printStatus();
        }
    }

    /**
     * Обновление интенсивности волны с самоусилением
     */
    private void updateIntensity() {
        // Базовое затухание со временем
        double timeDecay = Math.exp(-daysActive / 100.0);

        // САМОУСИЛЕНИЕ: чем больше заражённых, тем сильнее волна
        double amplification = 1.0;
        if (infectedAgents.size() > 10) {
            amplification += infectedAgents.size() / 100.0; // +1% за каждые 100 агентов
        }
        if (infectedAgents.size() > 100) {
            amplification *= 1.3; // Пороговое усиление
        }

        // КРИЗИСНОЕ УСИЛЕНИЕ: оценка системы по заражённым агентам
        double systemCrisis = calculateSystemCrisisLevel();
        amplification *= (1.0 + systemCrisis * 0.8);

        this.currentIntensity = baseIntensity * timeDecay * amplification * selfAmplification;
        this.currentIntensity = Math.max(0.1, Math.min(1.0, currentIntensity));
    }

    /**
     * Оценка уровня кризиса в системе по заражённым агентам
     */
    private double calculateSystemCrisisLevel() {
        if (allAgents == null || allAgents.isEmpty()) return 0.5;

        double totalSatisfaction = 0;
        int count = 0;

        // Считаем среднюю удовлетворённость заражённых агентов
        for (Integer agentId : infectedAgents) {
            Agent agent = findAgentById(agentId);
            if (agent != null) {
                totalSatisfaction += agent.satisfaction;
                count++;
            }
        }

        if (count == 0) return 0.5;

        double avgSatisfaction = totalSatisfaction / count;
        return 1.0 - avgSatisfaction; // Чем ниже удовлетворённость, тем выше кризис
    }

    /**
     * Распространение волны по социальным связям
     */
    /**
     * Распространение волны по социальным связям (исправленная версия)
     */
    private void spreadWave() {
        if (allAgents == null || allAgents.isEmpty()) return;

        // ПРОСТОЕ РАСПРОСТРАНЕНИЕ: каждый день заражаем 1% агентов
        int agentsToInfect = (int)(allAgents.size() * 0.01 * currentIntensity);
        if (agentsToInfect < 1) agentsToInfect = 1;

        int infectedToday = 0;
        double totalImpact = 0.0;

        for (int i = 0; i < agentsToInfect; i++) {
            // Выбираем случайного агента из целевых групп
            Agent target = getRandomTargetAgent();
            if (target == null || infectedAgents.contains(target.id)) continue;

            // ЗАРАЖАЕМ - ПРОСТОЕ СНИЖЕНИЕ УДОВЛЕТВОРЁННОСТИ
            double impact = -0.1 * currentIntensity; // -10% при intensity=1.0
            target.satisfaction = Math.max(0.1, target.satisfaction + impact);

            infectedAgents.add(target.id);
            infectedToday++;
            totalImpact += impact;
        }

        if (infectedToday > 0) {
            double avgImpact = totalImpact / infectedToday;
            System.out.printf("  [ВОЛНА] '%s': заразил %d агентов, satisfaction -%.1f%%%n",
                    eventKey, infectedToday, Math.abs(avgImpact) * 100);
        }
    }

    private Agent getRandomTargetAgent() {
        if (allAgents.isEmpty()) return null;

        // Возвращаем случайного агента из целевых групп
        List<Agent> candidates = new ArrayList<>();
        for (Agent agent : allAgents) {
            if (targetGroups.contains(agent.getGroupName())) {
                candidates.add(agent);
            }
        }

        if (candidates.isEmpty()) return null;
        return candidates.get((int)(Math.random() * candidates.size()));
    }

    /**
     * Заражение от одного носителя
     */
    private int infectFromCarrier(Agent carrier) {
        int infectedCount = 0;

        // Ищем кандидатов для заражения
        List<Agent> candidates = findInfectionCandidates(carrier);

        for (Agent target : candidates) {
            if (infectedAgents.contains(target.id)) continue; // Уже заражён

            // РАСЧЁТ ВЕРОЯТНОСТИ ЗАРАЖЕНИЯ
            double infectionChance = calculateInfectionChance(carrier, target);

            if (Math.random() < infectionChance) {
                // ЗАРАЖЕНИЕ ПРОИЗОШЛО
                infectAgent(target, carrier, infectionChance);
                infectedCount++;

                // НОВЫЙ АГЕНТ МОЖЕТ СТАТЬ НОСИТЕЛЕМ
                if (shouldBecomeCarrier(target, infectionChance)) {
                    carrierAgents.add(target.id);
                    System.out.printf("  [ВОЛНА] Новый носитель: агент %d (группа: %s)%n",
                            target.id, target.getGroupName());
                }
            }
        }

        return infectedCount;
    }

    /**
     * Поиск кандидатов для заражения от носителя
     */
    private List<Agent> findInfectionCandidates(Agent carrier) {
        List<Agent> candidates = new ArrayList<>();

        // Стратегии поиска:
        // 1. Агенты в том же городе (высокий приоритет)
        for (Agent neighbor : carrier.city.agents) {
            if (neighbor != carrier && !infectedAgents.contains(neighbor.id)) {
                candidates.add(neighbor);
            }
        }

        // 2. Случайные агенты из целевых групп (если в городе мало кандидатов)
        if (candidates.size() < 3) {
            for (Agent agent : allAgents) {
                if (agent != carrier &&
                        !infectedAgents.contains(agent.id) &&
                        targetGroups.contains(agent.getGroupName()) &&
                        Math.random() < 0.1) {
                    candidates.add(agent);
                }
            }
        }

        // Ограничиваем количество проверок для производительности
        Collections.shuffle(candidates);
        return candidates.subList(0, Math.min(10, candidates.size()));
    }

    /**
     * Расчёт вероятности заражения
     */
    private double calculateInfectionChance(Agent source, Agent target) {
        double baseChance = virulence * currentIntensity;

        // 1. СХОЖЕСТЬ ГРУПП
        double groupAffinity = targetGroups.contains(target.getGroupName()) ? 1.0 : 0.3;

        // 2. ЭМОЦИОНАЛЬНАЯ УЯЗВИМОСТЬ
        double emotionalVulnerability = 1.0 - target.emotionalState;

        // 3. СОЦИАЛЬНАЯ БЛИЗОСТЬ (один город, одна группа)
        double socialProximity = 1.0;
        if (source.city == target.city) socialProximity *= 1.5;
        if (source.getGroupName().equals(target.getGroupName())) socialProximity *= 1.3;

        // 4. КРИЗИСНОЕ СОСТОЯНИЕ ЦЕЛИ
        double crisisFactor = 1.0 + (1.0 - target.satisfaction) * 0.8;

        // 5. СИЛА НОСИТЕЛЯ
        double carrierPower = infectionIntensity.getOrDefault(source.id, 1.0);

        // 6. САМОУСИЛЕНИЕ ВОЛНЫ
        double waveAmplification = selfAmplification;

        double finalChance = baseChance * groupAffinity * emotionalVulnerability
                * socialProximity * crisisFactor * carrierPower * waveAmplification;

        return Math.min(0.95, finalChance);
    }

    /**
     * Процесс заражения агента
     */
    private void infectAgent(Agent target, Agent source, double infectionStrength) {
        infectedAgents.add(target.id);
        infectionIntensity.put(target.id, infectionStrength);

        // НЕПОСРЕДСТВЕННЫЙ ЭФФЕКТ ЗАРАЖЕНИЯ
        double satisfactionImpact = -0.15 * infectionStrength * currentIntensity;
        target.satisfaction = Math.max(0.0, target.satisfaction + satisfactionImpact);

        // ДОБАВЛЯЕМ В ПАМЯТЬ АГЕНТА
        target.addHistoricalMemory(
                eventKey + "_wave_" + id,
                infectionStrength * 0.3,
                30, // Длительность
                0.2, // Персистентность
                0.001 // Скорость затухания
        );

        // УВЕЛИЧИВАЕМ ПЕРМАНЕНТНУЮ ТРАВМУ
        permanentTrauma += infectionStrength * 0.01;

        System.out.printf("  [ЗАРАЖЕНИЕ] Агент %d заражён волной %s (сила=%.2f, satisfaction=%.2f→%.2f)%n",
                target.id, eventKey, infectionStrength,
                target.satisfaction - satisfactionImpact, target.satisfaction);
    }

    /**
     * Определяем, станет ли заражённый носителем
     */
    private boolean shouldBecomeCarrier(Agent agent, double infectionStrength) {
        if (carrierAgents.size() >= 50) return false; // Ограничиваем количество носителей

        double chance = infectionStrength * 0.5;

        // Радикальные агенты чаще становятся носителями
        if (agent.radicalism > 0.6) chance *= 1.4;

        // Недовольные агенты активнее распространяют
        if (agent.satisfaction < 0.4) chance *= 1.3;

        // Уже есть историческая травма → более восприимчивы
        if (agent.getHistoricalTrauma() > 0.3) chance *= 1.2;

        return Math.random() < chance;
    }

    /**
     * Создание новых носителей из уязвимых агентов
     */
    private void createNewCarriers() {
        int needed = 5 - carrierAgents.size();
        if (needed <= 0) return;

        List<Agent> vulnerable = new ArrayList<>();

        // Ищем наиболее уязвимых агентов
        for (Agent agent : allAgents) {
            if (infectedAgents.contains(agent.id) ||
                    !targetGroups.contains(agent.getGroupName())) continue;

            double vulnerabilityScore =
                    (1.0 - agent.satisfaction) * 0.4 +
                            agent.radicalism * 0.3 +
                            (1.0 - agent.emotionalState) * 0.3;

            if (vulnerabilityScore > 0.6) {
                vulnerable.add(agent);
            }
        }

        Collections.shuffle(vulnerable);
        for (int i = 0; i < Math.min(needed, vulnerable.size()); i++) {
            Agent agent = vulnerable.get(i);
            carrierAgents.add(agent.id);
            infectedAgents.add(agent.id);
            infectionIntensity.put(agent.id, 0.5);

            // Инициируем заражение
            double initialImpact = -0.2;
            agent.satisfaction = Math.max(0.0, agent.satisfaction + initialImpact);

            System.out.printf("  [НОВЫЙ НОСИТЕЛЬ] Создан из уязвимого агента %d (группа: %s)%n",
                    agent.id, agent.getGroupName());
        }
    }

    /**
     * Апгрейд носителя до супер-распространителя
     */
    private void upgradeToSuperCarrier(Agent carrier) {
        double superPower = 1.8; // Усиление силы заражения
        infectionIntensity.put(carrier.id,
                infectionIntensity.getOrDefault(carrier.id, 1.0) * superPower);

        // Супер-распространитель получает особые эффекты
        carrier.radicalism = Math.min(0.9, carrier.radicalism + 0.1);

        System.out.printf("  [СУПЕР-НОСИТЕЛЬ] Агент %d повышен до супер-распространителя%n",
                carrier.id);
    }

    /**
     * Проверка мутаций волны
     */
    private void checkMutations() {
        if (Math.random() < mutationChance * currentIntensity) {
            // МУТАЦИЯ ПРОИЗОШЛА
            String newGroup = getRandomNonTargetGroup();
            if (newGroup != null) {
                targetGroups.add(newGroup);
                mutationHistory.add(String.format("День %d: мутация → группа %s",
                        daysActive, newGroup));

                System.out.printf("[МУТАЦИЯ] Волна '%s' мутировала и теперь поражает группу %s%n",
                        eventKey, newGroup);

                // Мутация усиливает волну
                currentIntensity *= 1.1;
            }
        }
    }

    /**
     * Применение перманентных эффектов
     */
    private void applyPermanentEffects() {
        if (permanentTrauma < 0.001) return;

        // Каждые 30 дней применяем перманентную травму
        if (daysActive % 30 == 0) {
            for (Integer agentId : infectedAgents) {
                Agent agent = findAgentById(agentId);
                if (agent == null) continue;

                // ПЕРМАНЕНТНОЕ СНИЖЕНИЕ БАЗОВОГО УРОВНЯ
                double reduction = permanentTrauma * 0.02; // 2% от накопленной травмы
                agent.applySatisfactionShock(-reduction);

                // УВЕЛИЧЕНИЕ ВОСПРИИМЧИВОСТИ К БУДУЩИМ ВОЛНАМ
                if (agent.mediaSusceptibility < 0.9) {
                    agent.mediaSusceptibility += reduction * 0.3;
                }
            }

            System.out.printf("[ПЕРМАНЕНТНО] Применена травма %.3f к %d агентам%n",
                    permanentTrauma, infectedAgents.size());
        }
    }

    /**
     * Обновление самоусиления волны
     */
    private void updateSelfAmplification() {
        // КРИТИЧЕСКИЕ ПОРОГИ САМОУСИЛЕНИЯ
        if (infectedAgents.size() > 50 && selfAmplification < 1.5) {
            selfAmplification = 1.5; // +50%
            System.out.println("[САМОУСИЛЕНИЕ] Достигнут порог 50 агентов → +50% к силе");
        }

        if (infectedAgents.size() > 100 && selfAmplification < 2.0) {
            selfAmplification = 2.0; // +100%
            System.out.println("[САМОУСИЛЕНИЕ] Достигнут порог 100 агентов → +100% к силе");
        }

        if (infectedAgents.size() > 200) {
            // АКТИВАЦИЯ РЕЖИМА "СИСТЕМНЫЙ КРИЗИС"
            activateSystemCrisisMode();
        }
    }

    /**
     * Активация режима системного кризиса
     */
    private void activateSystemCrisisMode() {
        System.out.println("[СИСТЕМНЫЙ КРИЗИС] Волна достигла критической массы!");

        // 1. ПЕРМАНЕНТНОЕ СНИЖЕНИЕ ВОССТАНОВЛЕНИЯ ВСЕХ АГЕНТОВ
        if (allAgents != null) {
            for (Agent agent : allAgents) {
                // НАВСЕГДА уменьшаем скорость восстановления через память
                agent.addHistoricalMemory(
                        "system_crisis_permanent",
                        0.3, // Интенсивность
                        9999, // Практически навсегда
                        0.8, // Высокая персистентность
                        0.00001 // Очень медленное затухание
                );
            }
        }
    }

    /**
     * Поиск случайной группы, которую волна ещё не поражает
     */
    private String getRandomNonTargetGroup() {
        String[] allGroups = {"Армия", "Флот", "Гремиалисты", "Рабочие", "Кибернетисты"};
        List<String> nonTarget = new ArrayList<>();

        for (String group : allGroups) {
            if (!targetGroups.contains(group)) {
                nonTarget.add(group);
            }
        }

        return nonTarget.isEmpty() ? null :
                nonTarget.get((int)(Math.random() * nonTarget.size()));
    }

    /**
     * Поиск агента по ID
     */
    private Agent findAgentById(int id) {
        if (allAgents == null) return null;

        for (Agent agent : allAgents) {
            if (agent.id == id) {
                return agent;
            }
        }
        return null;
    }

    /**
     * Проверка активности волны
     */
    public boolean isActive() {
        boolean hasActiveCarriers = carrierAgents.size() > 0;
        boolean withinDuration = daysActive <= duration;
        boolean hasEnoughInfected = infectedAgents.size() > 0;

        return hasActiveCarriers && withinDuration && hasEnoughInfected;
    }

    /**
     * Получение статистики волны
     */
    public void printStatus() {
        System.out.printf("\n=== СТАТУС ВОЛНЫ '%s' (день %d) ===%n", eventKey, daysActive);
        System.out.printf("Интенсивность: %.2f (база: %.2f, усиление: x%.1f)%n",
                currentIntensity, baseIntensity, selfAmplification);
        System.out.printf("Заражено агентов: %d (носителей: %d)%n",
                infectedAgents.size(), carrierAgents.size());
        System.out.printf("Целевые группы: %s%n", targetGroups);
        System.out.printf("Перманентная травма: %.3f%n", permanentTrauma);

        if (!mutationHistory.isEmpty()) {
            System.out.println("Мутации: " + mutationHistory.get(mutationHistory.size() - 1));
        }
        System.out.println("====================================\n");
    }

    /**
     * Установка ссылки на всех агентов (для десериализации)
     */
    public void setAllAgents(List<Agent> agents) {
        this.allAgents = agents;
    }

    // Геттеры для статистики
    public String getId() { return id; }
    public String getEventKey() { return eventKey; }
    public int getInfectedCount() { return infectedAgents.size(); }
    public int getCarrierCount() { return carrierAgents.size(); }
    public double getCurrentIntensity() { return currentIntensity; }
    public int getDaysActive() { return daysActive; }
    public Set<String> getTargetGroups() { return new HashSet<>(targetGroups); }
}