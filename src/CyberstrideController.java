import java.util.*;
import java.util.stream.Collectors;

public class CyberstrideController {
    private double interventionThreshold = 0.1;
    private List<String> actionLog = new ArrayList<>();
    private MediaController mediaController;
    private Random random = new Random();
    private List<String> activeMeasures = new ArrayList<>();
    private String currentAction = "MONITOR_ONLY";

    public CyberstrideController() {
        this.mediaController = new MediaController();
    }

    public String getCurrentAction() {
        return currentAction;
    }

    public void analyzeAndRespond(double currentSatisfaction, List<CityPoint> cities) {
        System.out.println("\n=== КИБЕРСИН АНАЛИЗ ===");

        double trend = calculateTrend(cities);
        int crisisCities = filterCitiesByCrisis(cities).size();
        int successfulCities = filterCitiesBySuccess(cities).size();

        printSituationAnalysis(currentSatisfaction, trend, cities.size(), crisisCities, successfulCities, cities);

        updateMediaStrategy(currentSatisfaction, trend, cities);
        evaluateAndCancelMeasures(currentSatisfaction, trend, cities);

        String determinedAction = determineAction(currentSatisfaction, trend);

        if (Math.abs(trend) > interventionThreshold || currentSatisfaction < 0.3) {
            // Активное действие - применяем и добавляем в лог
            applyAction(determinedAction, cities);
            actionLog.add(determinedAction);
            currentAction = determinedAction;
            System.out.println("🤖 КИБЕРСИН-РЕШЕНИЕ: " + getActionDescription(determinedAction));
        } else {
            // Пассивный мониторинг - только обновляем текущее состояние
            currentAction = "MONITOR_ONLY";
            System.out.println("🤖 КИБЕРСИН-РЕШЕНИЕ: Мониторинг (нет критических условий)");
        }
    }

    private void printSituationAnalysis(double satisfaction, double trend, int totalCities, int crisisCities, int successfulCities, List<CityPoint> cities) {
        String satisfactionLevel = getSatisfactionLevel(satisfaction);
        String trendLevel = getTrendLevel(trend);
        boolean hasConflict = hasStrongGroupConflict(cities);

        System.out.println("🔍 КИБЕРСИН-АНАЛИЗ:");
        System.out.printf("   ▷ Общая удовлетворенность: %.2f (%s)%n", satisfaction, satisfactionLevel);
        System.out.printf("   ▷ Общий тренд: %.3f (%s)%n", trend, trendLevel);
        System.out.printf("   ▷ Кризисные города: %d из %d%n", crisisCities, totalCities);
        System.out.printf("   ▷ Успешные города: %d из %d%n", successfulCities, totalCities);
        System.out.printf("   ▷ Конфликт групп: %s%n", hasConflict ? "ДА" : "НЕТ");
        System.out.printf("   ▷ Активные меры: %d%n", activeMeasures.size());
    }

    private void evaluateAndCancelMeasures(double currentSatisfaction, double trend, List<CityPoint> cities) {
        if (activeMeasures.isEmpty()) return;

        List<String> measuresToCancel = new ArrayList<>();
        System.out.println("\n📋 ОЦЕНКА АКТИВНЫХ МЕР:");

        for (String measure : activeMeasures) {
            if (shouldCancelMeasure(measure, currentSatisfaction, trend, cities)) {
                measuresToCancel.add(measure);
                System.out.printf("   ▷ %s: ОТМЕНА%n", measure);
            } else {
                System.out.printf("   ▷ %s: СОХРАНИТЬ%n", measure);
            }
        }

        activeMeasures.removeAll(measuresToCancel);
    }

    // КОГДА ОТМЕНЯТЬ МЕРЫ
    private boolean shouldCancelMeasure(String measure, double satisfaction, double trend, List<CityPoint> cities) {
        switch (measure) {
            case "CRISIS_INTERVENTION":
                // Отменяем когда тренд стабилизировался и удовлетворенность выше 0.4
                return trend >= -0.02 && satisfaction > 0.4;

            case "ECONOMIC_STIMULUS":
                // Отменяем когда экономика восстановилась
                return satisfaction > 0.5 && trend > 0;

            case "SOCIAL_SUPPORT":
                // Отменяем когда нет острой нужды
                return satisfaction > 0.35;

            case "INFRASTRUCTURE_PROJECT":
            case "EDUCATION_INITIATIVE":
            case "TECHNOLOGY_INVESTMENT":
                // Проекты имеют естественное окончание - отменяем через случайное время
                return random.nextDouble() < 0.3; // 30% шанс отмены

            case "INVEST_IN_SUCCESS":
            case "EXPAND_SUCCESS":
                // Успешные меры отменяем когда достигли цели
                return satisfaction > 0.7;

            default:
                return false;
        }
    }

    private void updateMediaStrategy(double currentSatisfaction, double trend, List<CityPoint> cities) {
        boolean shouldBeProGovernment = true;
        double mediaStrength = 0.5;
        double randomFactor = random.nextDouble();

        System.out.println("\n🎯 ОБОСНОВАНИЕ МЕДИА-СТРАТЕГИИ:");
        System.out.printf("   ▷ Удовлетворенность: %.2f (%s)%n", currentSatisfaction, getSatisfactionLevel(currentSatisfaction));
        System.out.printf("   ▷ Тренд: %.3f (%s)%n", trend, getTrendLevel(trend));
        System.out.printf("   ▷ Конфликт групп: %s%n", hasStrongGroupConflict(cities) ? "ДА" : "НЕТ");
        System.out.printf("   ▷ Случайный фактор: %.2f%n", randomFactor);

        // КРИЗИСНЫЙ СЦЕНАРИЙ
        if (currentSatisfaction < 0.4 && trend < -0.05) {
            System.out.println("   ▷ РЕЖИМ: КРИЗИСНЫЙ - требуется срочная стабилизация");
            shouldBeProGovernment = randomFactor > 0.3;
            mediaStrength = 0.7;

            if (randomFactor < 0.4) {
                int targetGroup = findMostDissatisfiedGroup(cities);
                mediaController.setTargetGroups(new int[]{targetGroup});
                System.out.printf("   ▷ ФОКУС: ГРУППОВОЙ (%s) - работа с самой недовольной группой%n", getGroupName(targetGroup));
            } else if (randomFactor < 0.7) {
                String problemRegion = findProblemRegion(cities);
                mediaController.setTargetRegion(problemRegion);
                System.out.printf("   ▷ ФОКУС: РЕГИОНАЛЬНЫЙ (%s) - антикризисные меры в проблемном регионе%n", problemRegion);
            } else {
                mediaController.setNationalFocus();
                System.out.println("   ▷ ФОКУС: ОБЩЕНАЦИОНАЛЬНЫЙ - масштабная антикризисная кампания");
            }

            // ОБОСНОВАНИЕ ВКЛЮЧЕНИЯ/ОТКЛЮЧЕНИЯ ОППОЗИЦИИ
            if (shouldBeProGovernment) {
                System.out.println("   ▷ ОППОЗИЦИЯ: ОТКЛЮЧЕНА - кризис требует единства и консолидации");
            } else {
                System.out.println("   ▷ ОППОЗИЦИЯ: ВКЛЮЧЕНА - управляемая критика для сброса социального напряжения");
            }

        }
        // КОНФЛИКТНЫЙ СЦЕНАРИЙ
        else if (hasStrongGroupConflict(cities)) {
            System.out.println("   ▷ РЕЖИМ: КОНФЛИКТНЫЙ - урегулирование межгрупповых противоречий");
            shouldBeProGovernment = true; // Всегда проправительственные при конфликте
            mediaStrength = 0.6;

            if (randomFactor < 0.6) {
                int[] conflictingGroups = findConflictingGroups(cities);
                mediaController.setTargetGroups(conflictingGroups);
                System.out.printf("   ▷ ФОКУС: КОНФЛИКТУЮЩИЕ ГРУППЫ (%s vs %s) - медиация противоречий%n",
                        getGroupName(conflictingGroups[0]), getGroupName(conflictingGroups[1]));
            } else {
                mediaController.setNationalFocus();
                System.out.println("   ▷ ФОКУС: ОБЩЕНАЦИОНАЛЬНЫЙ - призыв к национальному единству");
            }

            System.out.println("   ▷ ОППОЗИЦИЯ: ОТКЛЮЧЕНА - конфликт групп требует деэскалации, а не поляризации");

        }
        // СТАБИЛЬНЫЙ СЦЕНАРИЙ
        else {
            System.out.println("   ▷ РЕЖИМ: СТАБИЛЬНЫЙ - плановая медиа-работа");
            shouldBeProGovernment = randomFactor > 0.2;
            mediaStrength = 0.4 + random.nextDouble() * 0.3;

            double focusChoice = random.nextDouble();
            if (focusChoice < 0.4) {
                int randomGroup = random.nextInt(5);
                mediaController.setTargetGroups(new int[]{randomGroup});
                System.out.printf("   ▷ ФОКУС: ГРУППОВОЙ (%s) - плановая работа с социальной группой%n", getGroupName(randomGroup));
            } else if (focusChoice < 0.8) {
                String[] regions = {"Север", "Центр", "Юг"};
                String targetRegion = regions[random.nextInt(regions.length)];
                mediaController.setTargetRegion(targetRegion);
                System.out.printf("   ▷ ФОКУС: РЕГИОНАЛЬНЫЙ (%s) - развитие территорий%n", targetRegion);
            } else {
                mediaController.setNationalFocus();
                System.out.println("   ▷ ФОКУС: ОБЩЕНАЦИОНАЛЬНЫЙ - поддержание общенационального диалога");
            }

            // ОБОСНОВАНИЕ ДЛЯ СТАБИЛЬНОГО РЕЖИМА
            if (shouldBeProGovernment) {
                if (currentSatisfaction > 0.6) {
                    System.out.println("   ▷ ОППОЗИЦИЯ: ОТКЛЮЧЕНА - высокая удовлетворенность, поддерживаем успех");
                } else {
                    System.out.println("   ▷ ОППОЗИЦИЯ: ОТКЛЮЧЕНА - стабильность, сохраняем статус-кво");
                }
            } else {
                System.out.println("   ▷ ОППОЗИЦИЯ: ВКЛЮЧЕНА - плановый плюрализм для демократического дискурса");
            }
        }

        // ФИНАЛЬНЫЕ НАСТРОЙКИ И СВОДКА
        mediaController.setProGovernment(shouldBeProGovernment);
        mediaController.setMediaStrength(mediaStrength);

        System.out.println("📋 ИТОГОВАЯ МЕДИА-СТРАТЕГИЯ:");
        System.out.printf("   ▷ Направление: %s%n", shouldBeProGovernment ? "ПОДДЕРЖКА РЕЖИМА" : "КРИТИКА/ОППОЗИЦИЯ");
        System.out.printf("   ▷ Сила воздействия: %.1f%n", mediaStrength);
        System.out.printf("   ▷ Фокус: %s%n", getCurrentFocusDescription());
    }

    // ВСПОМОГАТЕЛЬНЫЙ МЕТОД ДЛЯ ОПИСАНИЯ ФОКУСА
    private String getCurrentFocusDescription() {
        if (mediaController.getTargetGroups() != null) {
            return "Целевые группы: " + Arrays.stream(mediaController.getTargetGroups())
                    .mapToObj(this::getGroupName)
                    .collect(Collectors.joining(", "));
        } else if (mediaController.getTargetRegion() != null) {
            return "Регион: " + mediaController.getTargetRegion();
        } else {
            return "Общенациональный охват";
        }
    }

    // ВСПОМОГАТЕЛЬНЫЙ МЕТОД ДЛЯ УРОВНЯ УДОВЛЕТВОРЕННОСТИ
    private String getSatisfactionLevel(double satisfaction) {
        if (satisfaction < 0.3) return "КРИТИЧЕСКАЯ";
        if (satisfaction < 0.5) return "НИЗКАЯ";
        if (satisfaction < 0.7) return "СРЕДНЯЯ";
        return "ВЫСОКАЯ";
    }

    // ВСПОМОГАТЕЛЬНЫЙ МЕТОД ДЛЯ УРОВНЯ ТРЕНДА
    private String getTrendLevel(double trend) {
        if (trend < -0.05) return "НИСХОДЯЩИЙ";
        if (trend < -0.02) return "СЛАБО НИСХОДЯЩИЙ";
        if (trend <= 0.02) return "СТАБИЛЬНЫЙ";
        if (trend <= 0.05) return "СЛАБО ВОСХОДЯЩИЙ";
        return "ВОСХОДЯЩИЙ";
    }

    private int[] findConflictingGroups(List<CityPoint> cities) {
        double maxDiff = 0;
        int group1 = -1;
        int group2 = -1;

        // Собираем статистику по группам
        double[] groupSatisfaction = new double[5];
        int[] groupCount = new int[5];

        for (CityPoint city : cities) {
            for (int group = 0; group < 5; group++) {
                groupSatisfaction[group] += city.getGroupSatisfaction(group);
                groupCount[group]++;
            }
        }

        // Вычисляем среднюю удовлетворенность по группам
        double[] avgSatisfaction = new double[5];
        for (int i = 0; i < 5; i++) {
            avgSatisfaction[i] = groupCount[i] > 0 ? groupSatisfaction[i] / groupCount[i] : 0.5;
        }

        // Ищем максимальную разницу, но ИСКЛЮЧАЕМ постоянные пары
        for (int i = 0; i < 5; i++) {
            for (int j = i + 1; j < 5; j++) {
                double diff = Math.abs(avgSatisfaction[i] - avgSatisfaction[j]);

                // ДОБАВЛЯЕМ УСЛОВИЕ: избегаем постоянного выбора одних и тех же пар
                boolean isCommonPair = (i == 1 && j == 4) || (i == 0 && j == 3); // Флот-Кибернетисты, Армия-Рабочие
                double adjustedDiff = isCommonPair ? diff * 0.7 : diff; // Штрафуем частые пары

                if (adjustedDiff > maxDiff) {
                    maxDiff = adjustedDiff;
                    group1 = i;
                    group2 = j;
                }
            }
        }

        System.out.printf("   ▷ КОНФЛИКТ: %s (%.2f) vs %s (%.2f) - разница: %.3f%n",
                getGroupName(group1), avgSatisfaction[group1],
                getGroupName(group2), avgSatisfaction[group2],
                Math.abs(avgSatisfaction[group1] - avgSatisfaction[group2]));

        return new int[]{group1, group2};
    }

    private double getAverageGroupSatisfaction(List<CityPoint> cities, int group) {
        double total = 0;
        int count = 0;
        for (CityPoint city : cities) {
            total += city.getGroupSatisfaction(group);
            count++;
        }
        return count > 0 ? total / count : 0.5;
    }

    private int findMostDissatisfiedGroup(List<CityPoint> cities) {
        double[] groupSatisfaction = new double[5];
        int[] groupCount = new int[5];

        for (CityPoint city : cities) {
            for (int group = 0; group < 5; group++) {
                groupSatisfaction[group] += city.getGroupSatisfaction(group);
                groupCount[group]++;
            }
        }

        int mostDissatisfied = 0;
        double minSatisfaction = 1.0;
        for (int group = 0; group < 5; group++) {
            double avg = groupSatisfaction[group] / groupCount[group];
            if (avg < minSatisfaction) {
                minSatisfaction = avg;
                mostDissatisfied = group;
            }
        }
        return mostDissatisfied;
    }


    private boolean hasStrongGroupConflict(List<CityPoint> cities) {
        // Конфликт когда разница между группами > 0.5
        for (CityPoint city : cities) {
            double min = 1.0, max = 0.0;
            for (int group = 0; group < 5; group++) {
                double sat = city.getGroupSatisfaction(group);
                min = Math.min(min, sat);
                max = Math.max(max, sat);
            }
            if (max - min > 0.5) return true;
        }
        return false;
    }

    private double calculateVariance(List<Double> values) {
        double mean = values.stream().mapToDouble(Double::doubleValue).average().orElse(0.5);
        double variance = values.stream().mapToDouble(v -> Math.pow(v - mean, 2)).average().orElse(0.0);
        return variance;
    }

    private String getGroupName(int group) {
        String[] groupNames = {"Армия", "Флот", "Гремиалисты", "Рабочие", "Кибернетисты"};
        return groupNames[group];
    }

    private String findProblemRegion(List<CityPoint> cities) {
        // Находим регион с самой низкой удовлетворенностью
        Map<String, Double> regionSatisfaction = new HashMap<>();
        Map<String, Integer> regionCount = new HashMap<>();

        for (CityPoint city : cities) {
            String region = getCityRegion(city);
            regionSatisfaction.put(region, regionSatisfaction.getOrDefault(region, 0.0) + city.satisfaction);
            regionCount.put(region, regionCount.getOrDefault(region, 0) + 1);
        }

        String worstRegion = "Центр"; // по умолчанию
        double minSatisfaction = 1.0;

        for (String region : regionSatisfaction.keySet()) {
            double avgSatisfaction = regionSatisfaction.get(region) / regionCount.get(region);
            if (avgSatisfaction < minSatisfaction) {
                minSatisfaction = avgSatisfaction;
                worstRegion = region;
            }
        }

        return worstRegion;
    }

    private String getCityRegion(CityPoint city) {
        if (city.y < 200) return "Север";
        if (city.y < 400) return "Центр";
        return "Юг";
    }


    public void applyMediaInfluence(List<Agent> allAgents) {
        boolean isProGovernment = mediaController.isProGovernment();
        double mediaStrength = mediaController.getMediaStrength();
        String mediaType = getStrategicMediaType();

        int totalTargeted = 0;
        int totalInfluenced = 0;

        for (Agent agent : allAgents) {
            // ✅ УМНЫЙ ВЫБОР ЦЕЛЕЙ: только целевые агенты получают влияние
            if (mediaController.isTarget(agent)) {
                totalTargeted++;

                // УСИЛЕННОЕ влияние на целевых агентов
                double effectiveStrength = mediaStrength * 1.3;
                agent.influenceByMedia(effectiveStrength, isProGovernment, mediaType);
                totalInfluenced++;
            }
        }

        System.out.printf("КИБЕРСИН-МЕДИА: %s, сила: %.2f, цели: %d/%d агентов%n",
                mediaController.getStrategyInfo(),
                mediaStrength, totalInfluenced, totalTargeted);
    }


    private String getStrategicMediaType() {
        // Простая логика выбора типа медиа
        String[] mediaTypes = {"TELEVISION", "RADIO", "NEWSPAPER", "RUMOR"};
        return mediaTypes[random.nextInt(mediaTypes.length)];
    }

    private double calculateTrend(List<CityPoint> cities) {
        if (cities.isEmpty()) return 0.0;

        double totalTrend = 0;
        for (CityPoint city : cities) {
            totalTrend += city.getSatisfactionChange();
        }
        return totalTrend / cities.size();
    }


    private List<CityPoint> filterCitiesByCrisis(List<CityPoint> cities) {
        List<CityPoint> result = new ArrayList<>();
        for (CityPoint city : cities) {
            if (city.getSatisfactionChange() < -0.05) {
                result.add(city);
            }
        }
        return result;
    }

    private List<CityPoint> filterCitiesBySatisfaction(List<CityPoint> cities, double min, double max) {
        List<CityPoint> result = new ArrayList<>();
        for (CityPoint city : cities) {
            if (city.satisfaction >= min && city.satisfaction <= max) {
                result.add(city);
            }
        }
        return result;
    }

    private List<CityPoint> filterCitiesBySuccess(List<CityPoint> cities) {
        List<CityPoint> result = new ArrayList<>();
        for (CityPoint city : cities) {
            if (city.satisfaction > 0.6 && city.getSatisfactionChange() > 0) {
                result.add(city);
            }
        }
        return result;
    }

    private CityPoint findMostSuccessfulCity(List<CityPoint> cities) {
        return cities.stream()
                .max(Comparator.comparingDouble(c -> c.satisfaction))
                .orElse(cities.get(0));
    }

    private List<CityPoint> filterCitiesBelowThreshold(List<CityPoint> cities, double threshold) {
        List<CityPoint> result = new ArrayList<>();
        for (CityPoint city : cities) {
            if (city.satisfaction < threshold) {
                result.add(city);
            }
        }
        return result;
    }

    private List<CityPoint> filterCitiesByRegion(List<CityPoint> cities, String region) {
        List<CityPoint> result = new ArrayList<>();
        for (CityPoint city : cities) {
            if (getCityRegion(city).equals(region)) {
                result.add(city);
            }
        }
        return result;
    }

    private List<CityPoint> filterCitiesForEducation(List<CityPoint> cities) {
        List<CityPoint> result = new ArrayList<>();
        for (CityPoint city : cities) {
            if (city.isMajorCity() || city.getGroupSatisfaction(4) > 0.4) {
                result.add(city);
            }
        }
        return result;
    }

    private List<CityPoint> filterMajorCities(List<CityPoint> cities) {
        List<CityPoint> result = new ArrayList<>();
        for (CityPoint city : cities) {
            if (city.isMajorCity()) {
                result.add(city);
            }
        }
        return result;
    }

    private String getRandomRegion() {
        String[] regions = {"Север", "Центр", "Юг"};
        return regions[random.nextInt(regions.length)];
    }


    private String determineAction(double satisfaction, double trend) {
        // 1. Критический кризис
        if (satisfaction < 0.25 && trend < -0.1) {
            return "CRISIS_INTERVENTION";
        }

        // 2. Сильный отрицательный тренд
        if (trend < -0.08) {
            return "ECONOMIC_STIMULUS";
        }

        // 3. Низкая удовлетворенность
        if (satisfaction < 0.35) {
            return "SOCIAL_SUPPORT";
        }

        // 4. Положительные сценарии
        if (trend > 0.05 && satisfaction > 0.6) {
            return "INVEST_IN_SUCCESS";
        }

        if (satisfaction > 0.7) {
            return "EXPAND_SUCCESS";
        }

        // 5. Случайные проекты
        if (Math.random() < 0.4) {
            String[] projects = {"INFRASTRUCTURE_PROJECT", "EDUCATION_INITIATIVE", "TECHNOLOGY_INVESTMENT", "MAINTAIN_POLICIES"};
            return projects[(int)(Math.random() * projects.length)];
        }

        return "MONITOR_ONLY";
    }

    private String getActionDescription(String action) {
        switch (action) {
            case "CRISIS_INTERVENTION": return "Кризисное вмешательство";
            case "ECONOMIC_STIMULUS": return "Экономический стимул";
            case "SOCIAL_SUPPORT": return "Социальная поддержка";
            case "INVEST_IN_SUCCESS": return "Инвестиции в успех";
            case "EXPAND_SUCCESS": return "Расширение успеха";
            case "INFRASTRUCTURE_PROJECT": return "Инфраструктурный проект";
            case "EDUCATION_INITIATIVE": return "Образовательная инициатива";
            case "TECHNOLOGY_INVESTMENT": return "Технологические инвестиции";
            case "MAINTAIN_POLICIES": return "Поддержка текущей политики";
            case "MONITOR_ONLY": return "Мониторинг";
            default: return action;
        }
    }

    private void applyAction(String action, List<CityPoint> allCities) {
        switch (action) {
            case "CRISIS_INTERVENTION":
                applyCrisisMeasures(filterCitiesByCrisis(allCities));
                break;
            case "ECONOMIC_STIMULUS":
                applyEconomicStimulus(filterCitiesBySatisfaction(allCities, 0.0, 0.5));
                break;
            case "SOCIAL_SUPPORT":
                applySocialSupport(filterCitiesBySatisfaction(allCities, 0.0, 0.3));
                break;
            case "INVEST_IN_SUCCESS":
                applySuccessInvestment(filterCitiesBySuccess(allCities));
                break;
            case "EXPAND_SUCCESS":
                CityPoint mostSuccessful = findMostSuccessfulCity(allCities);
                applySuccessExpansion(filterCitiesBelowThreshold(allCities, mostSuccessful.satisfaction - 0.1), mostSuccessful);
                break;
            case "INFRASTRUCTURE_PROJECT":
                String targetRegion = getRandomRegion();
                applyInfrastructureProject(filterCitiesByRegion(allCities, targetRegion), targetRegion);
                break;
            case "EDUCATION_INITIATIVE":
                applyEducationInitiative(filterCitiesForEducation(allCities));
                break;
            case "TECHNOLOGY_INVESTMENT":
                applyTechnologyInvestment(filterMajorCities(allCities));
                break;
            case "MAINTAIN_POLICIES":
                System.out.println("КИБЕРСИН: Поддерживаем текущую политику");
                break;
            case "MONITOR_ONLY":
                System.out.println("КИБЕРСИН: Мониторинг ситуации");
                break;
        }
    }

    private void applyCrisisMeasures(List<CityPoint> crisisCities) {
        System.out.println("КИБЕРСИН: Кризисные меры в " + crisisCities.size() + " городах");
        for (CityPoint city : crisisCities) {
            if (city.getSatisfactionChange() < -0.05) {
                double improvement = 0.1 + (Math.random() * 0.1);
                city.updateSatisfaction(city.satisfaction + improvement);
            }
        }
    }

    private void applyEconomicStimulus(List<CityPoint> targetCities) {
        System.out.println("КИБЕРСИН: Экономический стимул в " + targetCities.size() + " городах");
        for (CityPoint city : targetCities) {
            if (city.satisfaction < 0.5) {
                double improvement = 0.05 + (Math.random() * 0.05);
                city.updateSatisfaction(city.satisfaction + improvement);
            }
        }
    }

    private void applySocialSupport(List<CityPoint> needyCities) {
        System.out.println("КИБЕРСИН: Социальная поддержка в " + needyCities.size() + " городах");
        for (CityPoint city : needyCities) {
            if (city.satisfaction < 0.3) {
                double improvement = 0.08 + (Math.random() * 0.07);
                city.updateSatisfaction(city.satisfaction + improvement);
            }
        }
    }

    private void applySuccessInvestment(List<CityPoint> successfulCities) {
        System.out.println("КИБЕРСИН: Инвестиции в " + successfulCities.size() + " успешных городов");
        for (CityPoint city : successfulCities) {
            if (city.satisfaction > 0.6 && city.getSatisfactionChange() > 0) {
                double boost = 0.06 + (Math.random() * 0.04);
                city.updateSatisfaction(city.satisfaction + boost);
            }
        }
    }

    private void applySuccessExpansion(List<CityPoint> recipientCities, CityPoint successModel) {
        System.out.printf("КИБЕРСИН: Распространение успеха из %s на %d городов%n",
                successModel.name, recipientCities.size());
        for (CityPoint city : recipientCities) {
            if (city.satisfaction < successModel.satisfaction - 0.1) {
                double transfer = 0.04 + (Math.random() * 0.03);
                city.updateSatisfaction(city.satisfaction + transfer);
            }
        }
    }

    private void applyInfrastructureProject(List<CityPoint> projectCities, String region) {
        System.out.printf("КИБЕРСИН: Инфраструктурный проект в регионе %s (%d городов)%n",
                region, projectCities.size());
        for (CityPoint city : projectCities) {
            double improvement = 0.03 + (Math.random() * 0.04);
            city.updateSatisfaction(city.satisfaction + improvement);
        }
    }

    private void applyEducationInitiative(List<CityPoint> educationCities) {
        System.out.println("КИБЕРСИН: Образовательная инициатива в " + educationCities.size() + " городах");
        for (CityPoint city : educationCities) {
            double improvement = 0.02 + (Math.random() * 0.03);
            city.updateSatisfaction(city.satisfaction + improvement);
            if (city.getGroupSatisfaction(4) > 0.5) {
                city.updateGroupSatisfaction(4, city.getGroupSatisfaction(4) + 0.05);
            }
        }
    }

    private void applyTechnologyInvestment(List<CityPoint> techCities) {
        System.out.println("КИБЕРСИН: Технологические инвестиции в " + techCities.size() + " городах");
        for (CityPoint city : techCities) {
            if (city.isMajorCity()) {
                double improvement = 0.04 + (Math.random() * 0.03);
                city.updateSatisfaction(city.satisfaction + improvement);
                city.updateGroupSatisfaction(4, city.getGroupSatisfaction(4) + 0.08);
            }
        }
    }

    public MediaController getMediaController() {
        return mediaController;
    }

    public String getMediaStrategyInfo() {
        String direction = mediaController.isProGovernment() ? "✅ Поддержка" : "⚠️ Критика";
        return String.format("Медиа: %s (сила: %.1f)",
                direction, mediaController.getMediaStrength());
    }

    public String getLastAction() {
        return actionLog.isEmpty() ? "MONITOR_ONLY" : actionLog.get(actionLog.size() - 1);
    }

    public List<String> getActionLog() {
        return new ArrayList<>(actionLog);
    }
}