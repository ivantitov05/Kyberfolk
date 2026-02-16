import java.util.*;
import javax.swing.*;

/**
 * Контроллер для управления всеми социальными волнами
 * Отделяет логику волн от основной симуляции
 */
public class WaveController {
    private List<SocialWave> activeWaves = new ArrayList<>();
    private Map<String, SocialWave> waveByEventKey = new HashMap<>();
    private SimpleChileVisualization simulation;

    public WaveController(SimpleChileVisualization simulation) {
        this.simulation = simulation;
    }

    /**
     * Создание новой волны
     */
    public SocialWave createWave(String eventKey, String targetGroup,
                                 double intensity, int durationDays,
                                 List<Agent> allAgents) {

        // Проверяем, нет ли уже активной волны для этого события
        if (waveByEventKey.containsKey(eventKey)) {
            SocialWave existing = waveByEventKey.get(eventKey);
            // Усиливаем существующую волну вместо создания новой
            System.out.printf("[ВОЛНА] Волна '%s' уже активна, усиливаем%n", eventKey);
            return existing;
        }

        SocialWave wave = new SocialWave(eventKey, targetGroup, intensity,
                durationDays, allAgents);

        activeWaves.add(wave);
        waveByEventKey.put(eventKey, wave);

        System.out.printf("[КОНТРОЛЛЕР] Создана волна: %s → %s (сила: %.2f, дней: %d)%n",
                eventKey, targetGroup, intensity, durationDays);

        return wave;
    }

    /**
     * Обновление всех активных волн
     */
    public void updateAllWaves(Calendar currentDate) {
        if (activeWaves.isEmpty()) return;

        Iterator<SocialWave> iterator = activeWaves.iterator();
        while (iterator.hasNext()) {
            SocialWave wave = iterator.next();

            wave.updateWave(currentDate);

            // Удаляем неактивные волны
            if (!wave.isActive()) {
                System.out.printf("[КОНТРОЛЛЕР] Волна '%s' завершилась%n",
                        wave.getEventKey());
                waveByEventKey.remove(wave.getEventKey());
                iterator.remove();
            }
        }
    }

    /**
     * Усиление существующей волны
     */
    public void strengthenWave(String eventKeyPart, double boostFactor) {
        int strengthened = 0;

        for (SocialWave wave : activeWaves) {
            if (wave.getEventKey().contains(eventKeyPart)) {
                // Находим волну для усиления
                System.out.printf("[КОНТРОЛЛЕР] Усиление волны '%s' на %.0f%%%n",
                        wave.getEventKey(), boostFactor * 100);
                strengthened++;
            }
        }

        if (strengthened == 0) {
            System.out.printf("[КОНТРОЛЛЕР] Не найдено волн для усиления: %s%n",
                    eventKeyPart);
        }
    }

    /**
     * Получение статистики по всем волнам
     */
    public String getWaveStatistics() {
        if (activeWaves.isEmpty()) return "Нет активных волн";

        StringBuilder sb = new StringBuilder();
        sb.append("=== АКТИВНЫЕ ВОЛНЫ ===\n");
        sb.append(String.format("Всего: %d волн%n", activeWaves.size()));

        int totalInfected = 0;
        Map<String, Integer> infectedByGroup = new HashMap<>();

        for (SocialWave wave : activeWaves) {
            totalInfected += wave.getInfectedCount();
            sb.append(String.format("  • %s: %d дней, %d агентов, сила: %.2f%n",
                    wave.getEventKey(),
                    wave.getDaysActive(),
                    wave.getInfectedCount(),
                    wave.getCurrentIntensity()));

            // Статистика по группам
            for (String group : wave.getTargetGroups()) {
                infectedByGroup.put(group,
                        infectedByGroup.getOrDefault(group, 0) + wave.getInfectedCount());
            }
        }

        sb.append(String.format("Всего заражено: %d агентов%n", totalInfected));

        if (!infectedByGroup.isEmpty()) {
            sb.append("По группам:\n");
            for (Map.Entry<String, Integer> entry : infectedByGroup.entrySet()) {
                sb.append(String.format("  • %s: %d агентов%n",
                        entry.getKey(), entry.getValue()));
            }
        }

        return sb.toString();
    }

    /**
     * Получение количества волн, влияющих на группу
     */
    public int getWavesAffectingGroup(String groupName) {
        int count = 0;
        for (SocialWave wave : activeWaves) {
            if (wave.getTargetGroups().contains(groupName)) {
                count++;
            }
        }
        return count;
    }

    /**
     * Получение общей силы воздействия на группу
     */
    public double getTotalImpactOnGroup(String groupName) {
        double totalImpact = 0.0;
        for (SocialWave wave : activeWaves) {
            if (wave.getTargetGroups().contains(groupName)) {
                totalImpact += wave.getCurrentIntensity();
            }
        }
        return totalImpact;
    }

    /**
     * Очистка всех волн (при сбросе симуляции)
     */
    public void clearAllWaves() {
        System.out.printf("[КОНТРОЛЛЕР] Очищено %d волн%n", activeWaves.size());
        activeWaves.clear();
        waveByEventKey.clear();
    }

    /**
     * Проверка активности волны
     */
    public boolean isWaveActive(String eventKeyPart) {
        for (SocialWave wave : activeWaves) {
            if (wave.getEventKey().contains(eventKeyPart)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Запуск каскадной волны
     */
    public void triggerCascadeWave(String waveType, double intensity) {
        String[] targetGroups;
        int duration;

        switch(waveType) {
            case "economic_collapse":
                targetGroups = new String[]{"Рабочие", "Гремиалисты", "Кибернетисты"};
                duration = 180;
                break;
            case "social_unrest":
                targetGroups = new String[]{"Рабочие", "Армия", "Флот"};
                duration = 120;
                break;
            case "political_crisis":
                targetGroups = new String[]{"Гремиалисты", "Армия", "Флот"};
                duration = 90;
                break;
            case "system_collapse":
                targetGroups = new String[]{"Рабочие", "Кибернетисты", "Армия", "Флот", "Гремиалисты"};
                duration = 9999;
                break;
            default:
                targetGroups = new String[]{"Рабочие"};
                duration = 60;
        }

        for (String group : targetGroups) {
            String waveKey = waveType + "_каскад_" + System.currentTimeMillis();
            createWave(waveKey, group, intensity, duration, simulation.getAllAgents());
        }

        System.out.printf("[КАСКАД] Запущены каскадные волны типа '%s'%n", waveType);
    }

    // Геттеры
    public List<SocialWave> getActiveWaves() { return new ArrayList<>(activeWaves); }
    public int getActiveWaveCount() { return activeWaves.size(); }
    public int getTotalInfectedAgents() {
        int total = 0;
        for (SocialWave wave : activeWaves) {
            total += wave.getInfectedCount();
        }
        return total;
    }
}