import javax.swing.*;
import javax.swing.Timer;
import java.awt.*;
import java.util.*;
import java.util.List;


public class SimpleChileMap extends JPanel {
    private List<CityPoint> cities = new ArrayList<>();
    private List<RoadSegment> roadNetwork = new ArrayList<>();
    private Timer simulationTimer;
    private boolean isSimulationRunning = false;

    public SimpleChileMap() {
        setPreferredSize(new Dimension(800, 600));
        setBackground(Color.WHITE);
        initializeMap();
    }

    private void initializeMap() {
        // 1. Генерируем дорожную сеть
        RoadNetworkGenerator roadGen = new RoadNetworkGenerator();
        this.roadNetwork = roadGen.generateChileRoadNetwork();

        // 2. Генерируем города вдоль дорог
        CityGenerator cityGen = new CityGenerator();
        this.cities = cityGen.generateCitiesAlongRoads(this.roadNetwork);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;

        // 1. Рисуем дороги
        drawRoads(g2d);

        // 2. Рисуем города
        for (CityPoint city : cities) {
            int size = city.getVisualSize();
            Color color = city.getColor();

            g2d.setColor(color);
            g2d.fillOval(city.x - size/2, city.y - size/2, size, size);

            g2d.setColor(Color.BLACK);
            g2d.drawOval(city.x - size/2, city.y - size/2, size, size);

            // ПОДПИСЫВАЕМ ВСЕ ГОРОДА, НО РАЗНЫМ ШРИФТОМ
            if (city.size == PointSize.CAPITAL || city.size == PointSize.MAJOR_CITY) {
                g2d.setFont(new Font("SansSerif", Font.BOLD, 12));
                // Для Вальпараисо/Картахены - надпись СЛЕВА
                if ("Картахена".equals(city.name) ||"Сантьяго".equals(city.name)||"Винья-дель-Мар".equals(city.name)) {
                    int textWidth = g2d.getFontMetrics().stringWidth(city.name);
                    g2d.drawString(city.name, city.x - size/2 - textWidth - 2, city.y + size/2);
                } else {
                    // Для остальных - справа как обычно
                    g2d.drawString(city.name, city.x + size/2 + 2, city.y + size/2);
                }
            } else if (city.size == PointSize.MEDIUM_CITY) {
                // Средние города - меньшим шрифтом
                g2d.setFont(new Font("SansSerif", Font.PLAIN, 10));
                g2d.drawString(city.name, city.x + size/2 + 2, city.y + size/2);
            }
            // Малые города не подписываем
        }

        // Подписываем карту
        g2d.setColor(Color.BLACK);
        g2d.setFont(new Font("SansSerif", Font.BOLD, 14));
        g2d.drawString("Карта Чили: Удовлетворенность населения", 10, 20);

        // Легенда
        drawLegend(g2d);
    }

    private void drawRoads(Graphics2D g2d) {
        g2d.setColor(new Color(200, 200, 200, 150)); // Полупрозрачный серый
        for (RoadSegment road : roadNetwork) {
            // Разная толщина для разных типов дорог
            int strokeWidth = 1;
            switch (road.type) {
                case MAIN_HIGHWAY: strokeWidth = 3; break;
                case SIDE_ROAD: strokeWidth = 2; break;
                default: strokeWidth = 1;
            }

            g2d.setStroke(new BasicStroke(strokeWidth));
            g2d.drawLine(road.startX, road.startY, road.endX, road.endY);
        }
        // Возвращаем стандартную толщину
        g2d.setStroke(new BasicStroke(1));
    }

    private void drawLegend(Graphics2D g2d) {
        int legendX = 650;
        int legendY = 100;

        g2d.drawString("Легенда:", legendX, legendY - 10);

        g2d.setColor(Color.GREEN);
        g2d.fillOval(legendX, legendY, 10, 10);
        g2d.setColor(Color.BLACK);
        g2d.drawString("Удовлетворенность растёт", legendX + 15, legendY + 10);

        g2d.setColor(Color.YELLOW);
        g2d.fillOval(legendX, legendY + 20, 10, 10);
        g2d.setColor(Color.BLACK);
        g2d.drawString("Удовлетворенность стабильна", legendX + 15, legendY + 30);

        g2d.setColor(Color.RED);
        g2d.fillOval(legendX, legendY + 40, 10, 10);
        g2d.setColor(Color.BLACK);
        g2d.drawString("Удовлетворенность падает", legendX + 15, legendY + 50);

        g2d.drawString("Населённые пункты:", legendX, legendY + 80);

        g2d.setColor(Color.BLUE);
        g2d.fillOval(legendX, legendY + 100, 30, 30);
        g2d.setColor(Color.BLACK);
        g2d.drawString(" - Столица", legendX + 35, legendY + 115);

        g2d.setColor(Color.BLUE);
        g2d.fillOval(legendX, legendY + 130, 20, 20);
        g2d.setColor(Color.BLACK);
        g2d.drawString(" - Крупный город (>100 000)", legendX + 25, legendY + 142);

        g2d.setColor(Color.BLUE);
        g2d.fillOval(legendX, legendY + 160, 12, 12);
        g2d.setColor(Color.BLACK);
        g2d.drawString(" - Средний город", legendX + 17, legendY + 168);

        g2d.setColor(Color.BLUE);
        g2d.fillOval(legendX, legendY + 180, 6, 6);
        g2d.setColor(Color.BLACK);
        g2d.drawString(" - Малый город", legendX + 11, legendY + 185);

        g2d.setColor(Color.BLUE);
        g2d.fillOval(legendX, legendY + 160, 12, 12);
        g2d.setColor(Color.BLACK);
        g2d.drawString(" - Средний город (>50 000)", legendX + 17, legendY + 168);

        g2d.setColor(Color.BLUE);
        g2d.fillOval(legendX, legendY + 180, 6, 6);
        g2d.setColor(Color.BLACK);
        g2d.drawString(" - Малый город", legendX + 11, legendY + 185);
    }


    public void stopSimulation() {
        if (simulationTimer != null) {
            simulationTimer.stop();
        }
        isSimulationRunning = false;
        repaint();
        System.out.println("Симуляция остановлена");
    }

    public void resetSimulation() {
        stopSimulation();
        // Сбрасываем удовлетворенность к начальным значениям
        for (CityPoint city : cities) {
            city.updateSatisfaction(0.5);
        }
        repaint();
        System.out.println("Симуляция сброшена");
    }


    public void setCities(List<CityPoint> cities) {
        this.cities = cities;
        repaint(); // Перерисовываем карту с новыми городами
    }


    public int getCityCount() {
        return cities.size();
    }

    public List<CityPoint> getCities() {
        return new ArrayList<>(cities);
    }

    public CityPoint getCity(String cityName) {
        for (CityPoint city : cities) {
            if (city.name.equals(cityName)) {
                return city;
            }
        }
        return null;
    }

    public List<RoadSegment> getRoadNetwork() {
        return new ArrayList<>(roadNetwork);
    }

    public boolean isSimulationRunning() {
        return isSimulationRunning;
    }

    public double getAverageSatisfaction() {
        if (cities.isEmpty()) return 0.5;

        double sum = 0;
        for (CityPoint city : cities) {
            sum += city.satisfaction;
        }
        return sum / cities.size();
    }

    // === УТИЛИТЫ ===

    public void printCityInfo() {
        System.out.println("=== ИНФОРМАЦИЯ О ГОРОДАХ ===");
        for (CityPoint city : cities) {
            System.out.printf("%s: население=%d, удовлетворенность=%.2f%n",
                    city.name, city.totalPopulation, city.satisfaction);
        }
        System.out.println("Всего городов: " + cities.size());
    }

}