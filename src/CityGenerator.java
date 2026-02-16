import java.util.*;
import java.awt.Point;
import java.util.stream.Collectors;

class CityGenerator {
    private Random random = new Random(42);
    private int cityIdCounter = 1;
    private static final int TARGET_TOTAL_POPULATION = 4000000;
    private static final int TARGET_ARMY = 240000;      // 6.0%
    private static final int TARGET_NAVY = 78300;       // 2.0% (флот + карабинеры)
    private static final int TARGET_GREMIO = 300000;    // 7.5%
    private static final int TARGET_TECHNOCRATS = 181700; // 4.5% (вместо кибернетистов)

    private Map<RoadType, Double> citiesPer100Pixels = Map.of(
            RoadType.MAIN_HIGHWAY, 15.0,  // 1.5 города на 100 пикселей
            RoadType.SIDE_ROAD, 1.2,      // 1.2 города на 100 пикселей
            RoadType.COASTAL_ROAD, 10.0,   // 1.0 город на 100 пикселей
            RoadType.MOUNTAIN_ROAD, 0.8   // 0.8 города на 100 пикселей
    );

    // Минимальное количество малых городов для каждого типа дорог
    private Map<RoadType, Integer> minCitiesPerRoadType = Map.of(
            RoadType.MAIN_HIGHWAY, 3,
            RoadType.SIDE_ROAD, 2,
            RoadType.COASTAL_ROAD, 2,
            RoadType.MOUNTAIN_ROAD, 2
    );

    private Map<String, Point> majorCities = Map.of(
            "Сантьяго",      new Point(400, 300),
            "Картахена",     new Point(350, 290),
            "Консепсьон",    new Point(420, 400),
            "Антофагаста",   new Point(380, 150),
            "Винья-дель-Мар", new Point(345, 275),
            "Темуко",        new Point(435, 450),
            "Ранкагуа",      new Point(420, 330),
            "Арика",         new Point(360, 80),
            "Икике",         new Point(370, 120),
            "Пунта-Аренас",  new Point(525, 510)
    );

    public List<CityPoint> generateCitiesAlongRoads(List<RoadSegment> roadNetwork) {
        List<CityPoint> cities = new ArrayList<>();

        // 1. Сначала добавляем исторические города
        cities.addAll(createHistoricalCities());

        // 2. Генерируем города с равномерным распределением по длине дорог
        cities.addAll(generateCitiesProportionalToLength(roadNetwork, cities));

        List<CityPoint> uniqueCities = removeDuplicates(cities);

        // 3. Нормализуем население к новым историческим значениям
        normalizeToHistoricalValues(uniqueCities);

        // 4. Валидация результатов
        validateHistoricalAccuracy(uniqueCities);

        return uniqueCities;
    }


    public void normalizeToHistoricalValues(List<CityPoint> cities) {
        // 1. Сначала нормализуем общее население
        normalizeTotalPopulation(cities, TARGET_TOTAL_POPULATION);

        // 2. РАСЧИТЫВАЕМ ЦЕЛЕВОЕ РАСПРЕДЕЛЕНИЕ в процентах
        double targetArmyPercent = (double)TARGET_ARMY / TARGET_TOTAL_POPULATION * 100;
        double targetNavyPercent = (double)TARGET_NAVY / TARGET_TOTAL_POPULATION * 100;
        double targetGremioPercent = (double)TARGET_GREMIO / TARGET_TOTAL_POPULATION * 100;
        double targetTechPercent = (double)TARGET_TECHNOCRATS / TARGET_TOTAL_POPULATION * 100;

        // 3. ПРИМЕНЯЕМ ЦЕЛЕВОЕ РАСПРЕДЕЛЕНИЕ напрямую
        for (CityPoint city : cities) {
            double[] newDistribution = new double[5];
            newDistribution[0] = calculateCityGroupPercent(city, 0, targetArmyPercent);
            newDistribution[1] = calculateCityGroupPercent(city, 1, targetNavyPercent);
            newDistribution[2] = calculateCityGroupPercent(city, 2, targetGremioPercent);
            newDistribution[4] = calculateCityGroupPercent(city, 4, targetTechPercent);

            // Рабочие - остаток
            double otherGroups = newDistribution[0] + newDistribution[1] + newDistribution[2] + newDistribution[4];
            newDistribution[3] = Math.max(20, 100 - otherGroups);

            city.groupDistribution = normalizeDistribution(newDistribution);
        }

        recalculateAllAgents(cities);
    }

    private double calculateCityGroupPercent(CityPoint city, int groupIndex, double targetPercent) {
        double basePercent = targetPercent;

        switch (groupIndex) {
            case 0: // АРМИЯ - УВЕЛИЧИТЬ
                if (isArmyCity(city)) return basePercent * 2.2; // было 1.8
                if (isBorderCity(city)) return basePercent * 1.7; // было 1.4
                break;

            case 1: // ФЛОТ - УВЕЛИЧИТЬ
                if (isCoastalCity(city)) return basePercent * 2.6; // было 2.2
                break;

            case 2: // ГРЕМИАЛИСТЫ - УМЕНЬШИТЬ
                if (isCommercialCity(city)) return basePercent * 1.3; // было 1.6
                break;

            case 4: // ТЕХНОКРАТЫ - УМЕНЬШИТЬ
                if (isMajorCity(city)) return basePercent * 1.5; // было 1.8
                break;
        }

        return basePercent * 0.7;
    }

    private boolean isBorderCity(CityPoint city) {
        // Восточная граница (Анды) или западная граница (прибрежные уже учтены в isCoastalCity)
        return city.x < 200 || city.x > 600; // условные границы карты
    }

    private boolean isMountainCity(CityPoint city) {
        // Южные Анды - высокогорные районы
        return city.y > 450 && city.x > 300;
    }

    private boolean isNorthernCity(CityPoint city) {
        // Северные регионы - горнодобывающие
        return city.y < 200;
    }

    private boolean isCentralValleyCity(CityPoint city) {
        // Центральная долина - сельскохозяйственные
        return city.y > 250 && city.y < 400 && city.x > 300 && city.x < 500;
    }

    private boolean isSouthernCity(CityPoint city) {
        // Южные регионы - леса и озера
        return city.y > 450;
    }

    // ОБНОВЛЕННЫЙ метод для армии с учетом всех факторов
    private boolean isArmyCity(CityPoint city) {
        return isBorderCity(city) ||
                isMountainCity(city) ||
                city.name.contains("Арика") || // северная граница
                city.name.contains("Пунта-Аренас"); // южная граница
    }

    // ОБНОВЛЕННЫЙ метод для флота
    private boolean isCoastalCity(CityPoint city) {
        return city.x < 300 ||
                city.name.contains("Вальпараисо") ||
                city.name.contains("Винья-дель-Мар") ||
                city.name.contains("Картахена") ||
                city.name.contains("Арика") ||
                city.name.contains("Икике");
    }

    // ОБНОВЛЕННЫЙ метод для коммерции
    private boolean isCommercialCity(CityPoint city) {
        return city.size == PointSize.CAPITAL ||
                city.size == PointSize.MAJOR_CITY ||
                city.size == PointSize.MEDIUM_CITY ||
                isCentralValleyCity(city) || // сельскохозяйственные центры
                city.name.contains("Темуко") || // южный торговый узел
                city.name.contains("Ранкагуа"); // центральный узел
    }

    // ОБНОВЛЕННЫЙ метод для технократов
    private boolean isMajorCity(CityPoint city) {
        return city.size == PointSize.CAPITAL ||
                city.size == PointSize.MAJOR_CITY ||
                city.name.contains("Вальпараисо") || // главный порт + университеты
                city.name.contains("Консепсьон"); // промышленный центр
    }

    // НОРМАЛИЗАЦИЯ ТЕХНОКРАТОВ (самая узкая группа)
    private void normalizeTechnocrats(List<CityPoint> cities, int target) {
        List<CityPoint> techCities = getCitiesForTechnocrats(cities);

        double currentTech = calculateGroupPopulation(cities, 4); // индекс 4 - технократы
        System.out.printf("Технократы до: %,d, цель: %,d%n", (int)currentTech, target);

        if (currentTech == 0) return;

        double factor = target / currentTech;

        for (CityPoint city : techCities) {
            double[] newDist = Arrays.copyOf(city.groupDistribution, city.groupDistribution.length);
            newDist[4] = Math.min(25.0, newDist[4] * factor); // макс 25% в одном городе
            city.groupDistribution = normalizeDistribution(newDist);
        }

        double newTech = calculateGroupPopulation(cities, 4);
        System.out.printf("Технократы после: %,d%n", (int)newTech);
    }

    // НОРМАЛИЗАЦИЯ ВОЕННЫХ
    private void normalizeMilitary(List<CityPoint> cities, int targetArmy, int targetNavy) {
        // Армия - в горных и приграничных городах
        List<CityPoint> armyCities = getCitiesForArmy(cities);
        normalizeGroup(armyCities, 0, targetArmy, "Армия");

        // Флот - в прибрежных городах
        List<CityPoint> navyCities = getCitiesForNavy(cities);
        normalizeGroup(navyCities, 1, targetNavy, "Флот");
    }

    // НОРМАЛИЗАЦИЯ ГРЕМИАЛИСТОВ
    private void normalizeGremialistas(List<CityPoint> cities, int target) {
        List<CityPoint> gremialCities = getCitiesForGremialistas(cities);
        normalizeGroup(gremialCities, 2, target, "Гремиалисты");
    }

    // УНИВЕРСАЛЬНЫЙ МЕТОД НОРМАЛИЗАЦИИ ГРУППЫ
    private void normalizeGroup(List<CityPoint> cities, int groupIndex, int target, String groupName) {
        if (cities.isEmpty()) return;

        double currentPop = calculateGroupPopulation(cities, groupIndex);
        System.out.printf("%s до: %,d, цель: %,d%n", groupName, (int)currentPop, target);

        if (currentPop == 0) return;

        double factor = target / currentPop;

        for (CityPoint city : cities) {
            double[] newDist = Arrays.copyOf(city.groupDistribution, city.groupDistribution.length);
            newDist[groupIndex] = Math.min(60.0, newDist[groupIndex] * factor);
            city.groupDistribution = normalizeDistribution(newDist);
        }

        double newPop = calculateGroupPopulation(cities, groupIndex);
        System.out.printf("%s после: %,d%n", groupName, (int)newPop);
    }

    // БАЛАНСИРОВКА РАБОЧИХ
    private void adjustWorkersToBalance(List<CityPoint> cities) {
        for (CityPoint city : cities) {
            double[] newDist = Arrays.copyOf(city.groupDistribution, city.groupDistribution.length);
            double otherGroups = newDist[0] + newDist[1] + newDist[2] + newDist[4];
            newDist[3] = Math.max(20.0, 100.0 - otherGroups); // рабочие минимум 20%
            city.groupDistribution = normalizeDistribution(newDist);
        }

        double workers = calculateGroupPopulation(cities, 3);
        System.out.printf("Рабочие после балансировки: %,d%n", (int)workers);
    }

    // ПЕРЕСЧЕТ АГЕНТОВ (1 агент = 100 человек)
    private void recalculateAllAgents(List<CityPoint> cities) {
        int totalAgents = 0;
        for (CityPoint city : cities) {
            // Пересчитываем абсолютные числа групп
            city.groupCounts = calculateGroupCounts(city.totalPopulation, city.groupDistribution);

            // Пересоздаем агентов (1 агент = 100 человек)
            city.agents.clear();
            city.initializeAgents();
            city.updateOverallSatisfaction();

            totalAgents += city.agents.size();
        }
        System.out.printf("Всего создано агентов: %,d (1 агент = 100 человек)%n", totalAgents);
    }

    // ВСПОМОГАТЕЛЬНЫЕ МЕТОДЫ ДЛЯ КЛАССИФИКАЦИИ ГОРОДОВ
    private List<CityPoint> getCitiesForTechnocrats(List<CityPoint> cities) {
        List<CityPoint> result = new ArrayList<>();
        for (CityPoint city : cities) {
            if (city.size == PointSize.CAPITAL ||
                    city.size == PointSize.MAJOR_CITY ||
                    city.name.contains("Вальпараисо") ||
                    city.name.contains("Консепсьон")) {
                result.add(city);
            }
        }
        return result;
    }

    private List<CityPoint> getCitiesForArmy(List<CityPoint> cities) {
        List<CityPoint> result = new ArrayList<>();
        for (CityPoint city : cities) {
            if (city.y > 400 || city.x < 250 || city.x > 550) {
                result.add(city);
            }
        }
        return result;
    }

    private List<CityPoint> getCitiesForNavy(List<CityPoint> cities) {
        List<CityPoint> result = new ArrayList<>();
        for (CityPoint city : cities) {
            if (city.x < 300 || city.name.contains("Вальпараисо")) {
                result.add(city);
            }
        }
        return result;
    }

    private List<CityPoint> getCitiesForGremialistas(List<CityPoint> cities) {
        List<CityPoint> result = new ArrayList<>();
        for (CityPoint city : cities) {
            if (city.size == PointSize.CAPITAL ||
                    city.size == PointSize.MAJOR_CITY ||
                    city.size == PointSize.MEDIUM_CITY) {
                result.add(city);
            }
        }
        return result;
    }

    // РАСЧЕТ АБСОЛЮТНЫХ ЧИСЕЛ ГРУПП
    private int[] calculateGroupCounts(int population, double[] distribution) {
        int[] counts = new int[distribution.length];
        int total = 0;

        for (int i = 0; i < distribution.length; i++) {
            counts[i] = (int)(population * distribution[i] / 100.0);
            total += counts[i];
        }

        // Корректировка округления
        int diff = population - total;
        if (diff != 0) {
            counts[3] += diff; // добавляем разницу рабочим
        }

        return counts;
    }

    // РАСЧЕТ НАСЕЛЕНИЯ ГРУППЫ
    private double calculateGroupPopulation(List<CityPoint> cities, int groupIndex) {
        double total = 0;
        for (CityPoint city : cities) {
            total += city.totalPopulation * city.groupDistribution[groupIndex] / 100.0;
        }
        return total;
    }

    private List<CityPoint> generateCitiesProportionalToLength(List<RoadSegment> roadNetwork, List<CityPoint> existingCities) {
        List<CityPoint> cities = new ArrayList<>();
        List<CityPoint> allExistingCities = new ArrayList<>(existingCities);

        for (RoadSegment road : roadNetwork) {
            double roadLength = Math.sqrt(Math.pow(road.endX - road.startX, 2) + Math.pow(road.endY - road.startY, 2));
            double citiesPerPixel = citiesPer100Pixels.getOrDefault(road.type, 1.0) / 100.0;
            int targetCityCount = (int)(roadLength * citiesPerPixel);

            // ИСПРАВЛЕНИЕ: используем существующий minCitiesPerRoadType
            int minCities = minCitiesPerRoadType.getOrDefault(road.type, 2);
            targetCityCount = Math.max(minCities, targetCityCount);
            targetCityCount += random.nextInt(3) - 1;
            targetCityCount = Math.max(minCities, targetCityCount);

            for (int i = 0; i < targetCityCount; i++) {
                CityPoint city = generateCityAtUniformPosition(road, i, targetCityCount, allExistingCities);
                if (city != null) {
                    cities.add(city);
                    allExistingCities.add(city);
                }
            }
        }

        return cities;
    }

    private CityPoint generateCityAtUniformPosition(RoadSegment road, int cityIndex, int totalCities, List<CityPoint> allExistingCities) {
        double baseT = (cityIndex + 0.5) / totalCities;
        double randomOffset = (random.nextDouble() - 0.5) * 0.3;
        double t = Math.max(0.1, Math.min(0.9, baseT + randomOffset));

        int baseX = (int)(road.startX + t * (road.endX - road.startX));
        int baseY = (int)(road.startY + t * (road.endY - road.startY));

        int baseOffset = calculateOffset(road);
        int maxAttempts = 20;

        int[] offsetAttempts = {baseOffset, baseOffset * 2, baseOffset * 3};

        for (int offset : offsetAttempts) {
            for (int attempt = 0; attempt < maxAttempts / offsetAttempts.length; attempt++) {
                int offsetX, offsetY;

                if (road.type == RoadType.MOUNTAIN_ROAD) {
                    offsetX = random.nextInt(offset * 2) - offset;
                    offsetY = random.nextInt(offset * 2) - offset;
                } else {
                    offsetX = random.nextInt(offset * 2) - offset;
                    offsetY = random.nextInt(offset * 2) - offset;
                }

                int x = baseX + offsetX;
                int y = baseY + offsetY;

                // Создаем временный город для проверки расстояний
                CityPoint tempCity = createGeneratedCity(x, y, road);

                if (isValidChileLocation(x, y) && !isTooCloseToExistingCity(tempCity, allExistingCities)) {
                    return tempCity;
                }
            }
        }

        return null;
    }

    // Обновленная проверка расстояний с учетом размеров городов
    private boolean isTooCloseToExistingCity(CityPoint newCity, List<CityPoint> allExistingCities) {
        for (CityPoint existingCity : allExistingCities) {
            double distance = newCity.distanceTo(existingCity);
            int requiredDistance = getMinDistance(newCity, existingCity); // УБРАЛ (CityPoint) allExistingCities

            if (distance < requiredDistance) {
                return true;
            }
        }
        return false;
    }

    private int getMinDistance(CityPoint newCity, CityPoint existingCity) {
        int minDistanceBetweenCenters;

        switch (newCity.size) {
            case CAPITAL:
                // Для столицы: радиус 15px + радиус другого города + зазор
                minDistanceBetweenCenters = 15 + getCityRadius(existingCity) + 15;
                break;
            case MAJOR_CITY:
                minDistanceBetweenCenters = 10 + getCityRadius(existingCity) + 10;
                break;
            case MEDIUM_CITY:
                minDistanceBetweenCenters = 6 + getCityRadius(existingCity) + 8;
                break;
            case SMALL_TOWN:
                minDistanceBetweenCenters = 3 + getCityRadius(existingCity) + 5;
                break;
            default:
                minDistanceBetweenCenters = 5 + getCityRadius(existingCity) + 5;
        }

        return minDistanceBetweenCenters;
    }

    private int getCityRadius(CityPoint city) {
        return city.getVisualSize() / 2;
    }



    private double[] getDistributionForRoadType(RoadType roadType) {
        switch (roadType) {
            case COASTAL_ROAD:
                return new double[]{5, 15, 40, 30, 10}; // Больше моряков
            case MOUNTAIN_ROAD:
                return new double[]{10, 5, 35, 45, 5};  // Больше рабочих
            case MAIN_HIGHWAY:
                return new double[]{8, 8, 35, 40, 9};   // Сбалансированное
            default:
                return new double[]{8, 12, 30, 40, 10};
        }
    }


    private List<CityPoint> createHistoricalCities() {
        List<CityPoint> historicalCities = new ArrayList<>();
        for (Map.Entry<String, Point> entry : majorCities.entrySet()) {
            String cityName = entry.getKey();
            Point location = entry.getValue();
            CityPoint city = new CityPoint(
                    location.x, location.y, cityName,
                    getCitySize(cityName), getHistoricalPopulation(cityName),
                    getHistoricalGroupDistribution(cityName)
            );
            historicalCities.add(city);
        }
        return historicalCities;
    }

    private int calculateOffset(RoadSegment road) {
        switch (road.type) {
            case MAIN_HIGHWAY: return 8;
            case SIDE_ROAD: return 12;    // было 15
            case COASTAL_ROAD: return 2; // было 12
            case MOUNTAIN_ROAD: return 10; // было 25 (немного уменьшил, но все равно больше других)
            default: return 12;
        }
    }

    private CityPoint createGeneratedCity(int x, int y, RoadSegment road) {
        String name = ""; // ИЗМЕНЕНИЕ: пустое название вместо generateMeaningfulCityName(road, cityIdCounter)
        PointSize size = determineCitySize(road);
        int population = generatePopulation(size);
        double[] groupDistribution = generateGroupDistribution(road, size);
        cityIdCounter++;
        return new CityPoint(x, y, name, size, population, groupDistribution);
    }


    private boolean isValidChileLocation(int x, int y) {
        int relativeX = Math.abs(x - 200);
        //return relativeX < 150 && y > 50 && y < 550;
        return true;
    }


    private PointSize determineCitySize(RoadSegment road) {
        if (road.type == RoadType.MAIN_HIGHWAY && random.nextDouble() < 0.15) {
            return PointSize.MEDIUM_CITY; // уменьшил шанс с 0.2 до 0.15
        } else {
            return PointSize.SMALL_TOWN; // убрал MEDIUM_CITY для других типов дорог
        }
    }

    private int generatePopulation(PointSize size) {
        switch (size) {
            case CAPITAL: return 5_000_000;
            case MAJOR_CITY: return 200_000 + random.nextInt(300_000);
            case MEDIUM_CITY: return 50_000 + random.nextInt(150_000);
            case SMALL_TOWN: return 5_000 + random.nextInt(45_000);
            default: return 10_000;
        }
    }

    private double[] getHistoricalGroupDistribution(String cityName) {
        switch (cityName) {
            case "Сантьяго":
                return new double[]{15, 5, 25, 35, 20};
            case "Вальпараисо":
                return new double[]{10, 25, 35, 25, 5};
            case "Антофагаста":
                return new double[]{5, 5, 40, 45, 5};
            case "Винья-дель-Мар":
                return new double[]{5, 5, 40, 45, 5};
            case "Картахена":
                return new double[]{5, 5, 40, 45, 5};
            case "Темуко":
                return new double[]{8, 5, 45, 35, 7}; // Сельскохозяйственный регион
            default:
                return new double[]{8, 12, 30, 40, 10};
        }
    }

    private double[] generateGroupDistribution(RoadSegment road, PointSize size) {
        double[] distribution = new double[5]; // [Армия, Флот, Гремиалисты, Рабочие, Кибернетисты]

        // Базовое распределение - в основном рабочие
        distribution[3] = 70; // 70% рабочие

        // Особые группы распределяем по типам дорог:
        switch (road.type) {
            case COASTAL_ROAD:
                distribution[1] = 15; // Флот у побережья
                distribution[3] = 55; // Соответственно меньше рабочих
                break;
            case MAIN_HIGHWAY:
                distribution[2] = 20; // Гремиалисты на торговых путях
                distribution[3] = 50;
                break;
            case MOUNTAIN_ROAD:
                distribution[0] = 10; // Армия в приграничных горных районах
                distribution[3] = 60;
                break;
            case SIDE_ROAD:
                distribution[3] = 85; // В глубинке почти все рабочие
                break;
        }

        // Кибернетисты только в крупных городах
        if (size == PointSize.CAPITAL || size == PointSize.MAJOR_CITY) {
            distribution[4] = 8;  // Кибернетисты в столице и крупных городах
            distribution[3] -= 8; // За счет рабочих
        }

        return normalizeDistribution(distribution);
    }

    private double[] normalizeDistribution(double[] distribution) {
        double sum = Arrays.stream(distribution).sum();
        double[] normalized = new double[distribution.length];
        for (int i = 0; i < distribution.length; i++) {
            normalized[i] = distribution[i] / sum * 100;
        }
        return normalized;
    }

    private PointSize getCitySize(String cityName) {
        if ("Сантьяго".equals(cityName)) return PointSize.CAPITAL;
        if (Arrays.asList("Картахена", "Консепсьон", "Антофагаста", "Винья-дель-Мар").contains(cityName))
            return PointSize.MAJOR_CITY;
        return PointSize.MEDIUM_CITY;
    }

    private int getHistoricalPopulation(String cityName) {
        Map<String, Integer> populations = Map.of(
                "Сантьяго", 3_000_000,
                "Картахена", 300_000,
                "Консепсьон", 250_000,
                "Антофагаста", 150_000,
                "Винья-дель-Мар", 200_000,
                "Темуко", 100_000,
                "Ранкагуа", 120_000,
                "Арика", 100_000,
                "Икике", 80_000,
                "Пунта-Аренас", 50_000
        );
        return populations.getOrDefault(cityName, 50_000);
    }

    private List<CityPoint> removeDuplicates(List<CityPoint> cities) {
        List<CityPoint> result = new ArrayList<>();
        Set<Point> usedLocations = new HashSet<>();

        for (CityPoint city : cities) {
            Point location = new Point(city.x, city.y);
            if (!usedLocations.contains(location)) {
                result.add(city);
                usedLocations.add(location);
            }
        }

        return result;
    }
    private void normalizeTotalPopulation(List<CityPoint> cities, int targetTotal) {
        long currentTotal = 0;
        for (CityPoint city : cities) {
            currentTotal += city.totalPopulation;
        }

        System.out.printf("Общее население до: %,d, цель: %,d%n", currentTotal, targetTotal);

        if (currentTotal == 0) return;

        double factor = (double) targetTotal / currentTotal;

        for (CityPoint city : cities) {
            city.totalPopulation = (int) Math.max(1000, city.totalPopulation * factor);
        }

        long newTotal = 0;
        for (CityPoint city : cities) {
            newTotal += city.totalPopulation;
        }
        System.out.printf("Общее население после: %,d%n", newTotal);
    }

    // ВАЛИДАЦИЯ РЕЗУЛЬТАТОВ
    public void validateHistoricalAccuracy(List<CityPoint> cities) {
        double army = calculateGroupPopulation(cities, 0);
        double navy = calculateGroupPopulation(cities, 1);
        double gremio = calculateGroupPopulation(cities, 2);
        double technocrats = calculateGroupPopulation(cities, 4);
        double workers = calculateGroupPopulation(cities, 3);
        double total = army + navy + gremio + technocrats + workers;

        System.out.println("=== ИТОГИ НОРМАЛИЗАЦИИ ===");
        System.out.printf("Армия:       %,d / %,d %s%n", (int)army, TARGET_ARMY, getCheckmark(army, TARGET_ARMY));
        System.out.printf("Флот:        %,d / %,d %s%n", (int)navy, TARGET_NAVY, getCheckmark(navy, TARGET_NAVY));
        System.out.printf("Гремиалисты: %,d / %,d %s%n", (int)gremio, TARGET_GREMIO, getCheckmark(gremio, TARGET_GREMIO));
        System.out.printf("Технократы:  %,d / %,d %s%n", (int)technocrats, TARGET_TECHNOCRATS, getCheckmark(technocrats, TARGET_TECHNOCRATS));
        System.out.printf("Рабочие:     %,d (цель: ~3,200,000)%n", (int)workers);
        System.out.printf("Общее:       %,d / %,d %s%n", (int)total, TARGET_TOTAL_POPULATION, getCheckmark(total, TARGET_TOTAL_POPULATION));
    }

    private String getCheckmark(double actual, int target) {
        return Math.abs(actual - target) < target * 0.1 ? "✓" : "✗"; // допуск 10%
    }
}