import java.util.ArrayList;
import java.util.List;
import java.util.Random;

class RoadNetworkGenerator {
    private Random random = new Random(42);

    public List<RoadSegment> generateChileRoadNetwork() {
        List<RoadSegment> network = new ArrayList<>();

        // Главная ветвь
        network.addAll(createMainHighway());

        network.addAll(createAllSecondaryRoads());

        return network;
    }

    private List<RoadSegment> createMainHighway() {
        List<RoadSegment> mainRoad = new ArrayList<>();
        // Север: Арика -> Антофагаста
        mainRoad.add(new RoadSegment(360, 80, 380, 150, RoadType.MAIN_HIGHWAY, 1.0));
        // Центр: Антофагаста -> Сантьяго
        mainRoad.add(new RoadSegment(380, 150, 400, 300, RoadType.MAIN_HIGHWAY, 1.0));
        // Юг: Сантьяго -> Консепсьон -> Темуко
        mainRoad.add(new RoadSegment(400, 300, 420, 400, RoadType.MAIN_HIGHWAY, 1.0));
        // Крайний юг: Темуко -> Пунта-Аренас
        mainRoad.add(new RoadSegment(420, 400, 450, 480, RoadType.MAIN_HIGHWAY, 1.0));
        mainRoad.add(new RoadSegment(450, 480, 550, 520, RoadType.MAIN_HIGHWAY, 1.0));
        return mainRoad;
    }

    private List<RoadSegment> createAllSecondaryRoads() {
        List<RoadSegment> allRoads = new ArrayList<>();

        // ==================== СЕВЕРНЫЙ РЕГИОН ====================

        // От Антофагасты на ВОСТОК (в горы)
        allRoads.add(new RoadSegment(380, 150, 450, 130, RoadType.MOUNTAIN_ROAD, 0.6));

        // От Антофагасты на ЗАПАД (к побережью)
        allRoads.add(new RoadSegment(380, 150, 330, 140, RoadType.COASTAL_ROAD, 0.6));

        // От Икике в горы
        allRoads.add(new RoadSegment(370, 120, 400, 100, RoadType.MOUNTAIN_ROAD, 0.5));

        // Прибрежная дорога от Арики до Антофагасты
        allRoads.add(new RoadSegment(360, 80, 378, 148, RoadType.COASTAL_ROAD, 0.7));

        // ==================== ЦЕНТРАЛЬНЫЙ РЕГИОН ====================

        // От Сантьяго к побережью
        allRoads.add(new RoadSegment(400, 300, 350, 280, RoadType.SIDE_ROAD, 0.8));

        // От Сантьяго в горы
        allRoads.add(new RoadSegment(400, 300, 440, 250, RoadType.MOUNTAIN_ROAD, 0.6));

        // Прибрежные дороги от Картахены и Винья-дель-Мар
        allRoads.add(new RoadSegment(345, 285, 335, 200, RoadType.COASTAL_ROAD, 0.8));
        allRoads.add(new RoadSegment(345, 285, 360, 350, RoadType.COASTAL_ROAD, 0.8));

        // Дороги от Ранкагуа
        allRoads.add(new RoadSegment(420, 310, 415, 350, RoadType.SIDE_ROAD, 0.5));
        allRoads.add(new RoadSegment(420, 310, 450, 290, RoadType.SIDE_ROAD, 0.5));

        // ==================== ЮЖНЫЙ РЕГИОН ====================

        // От Консепсьона на СЕВЕР (побережье)
        allRoads.add(new RoadSegment(420, 400, 450, 350, RoadType.COASTAL_ROAD, 0.7));

        // От Консепсьона на ЗАПАД (к побережью) - ДОБАВЛЕНО
        allRoads.add(new RoadSegment(420, 400, 390, 370, RoadType.COASTAL_ROAD, 0.7));

        // От Консепсьона на ВОСТОК (в горы)
        allRoads.add(new RoadSegment(420, 400, 440, 390, RoadType.MOUNTAIN_ROAD, 0.6));

        // Горные дороги от Темуко
        allRoads.add(new RoadSegment(435, 450, 450, 435, RoadType.MOUNTAIN_ROAD, 0.6));
        allRoads.add(new RoadSegment(435, 450, 425, 460, RoadType.MOUNTAIN_ROAD, 0.5));

        // Дорога от Темуко к озерам
        allRoads.add(new RoadSegment(435, 450, 480, 430, RoadType.SIDE_ROAD, 0.5));

        // Соединение Консепсьон - Темуко
        allRoads.add(new RoadSegment(420, 400, 435, 450, RoadType.SIDE_ROAD, 0.7));

        // ==================== КРАЙНИЙ ЮГ ====================

        // Соединение с Пунта-Аренас
        allRoads.add(new RoadSegment(550, 520, 525, 510, RoadType.SIDE_ROAD, 0.6));

        return allRoads;
    }
}