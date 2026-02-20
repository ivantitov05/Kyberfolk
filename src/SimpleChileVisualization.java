import javax.swing.Timer;
import javax.swing.*;
import java.awt.*;
import java.util.*;
import java.util.List;

public class SimpleChileVisualization extends JFrame {
    private boolean algenododEnable = true;
    private SimpleChileMap chileMap;
    private SimpleAlghedonodePanel alghedonodePanel;
    private SimpleGroupPanel groupPanel;
    private SimpleControlPanel controlPanel;
    private DatePanel datePanel;
    private SpeedControlPanel speedControlPanel;
    private int currentSpeed = 500; // Начальная скорость
    private CyberstrideController cyberstrideController;
    private Terminal historyTerminal;
    private boolean isTerminalActive = false;
    private Map<String, Boolean> triggeredEvents = new HashMap<>();
    private CIAEscalationSystem ciaEscalation;
    private GroupMetricsChart metricsChart;
    private boolean isChartActive = false;
    private List<SocialWave> activeWaves = new ArrayList<>();
    private Map<String, SocialWave> waveByEvent = new HashMap<>();


    private WaveController waveController;
    private long simulationDay = 0; // Добавляем счетчик дней симуляции

    private List<CityPoint> cities;
    private List<Agent> allAgents;
    private Calendar currentDate;
    private Timer simulationTimer;
    private boolean isSimulationRunning = false;

    public SimpleChileVisualization() {
        setTitle("Чили 1971 - Кибернетическая модель общества");
        setLayout(new BorderLayout());
        cyberstrideController = new CyberstrideController();

        initializeSimulationData();

        chileMap = new SimpleChileMap();
        alghedonodePanel = new SimpleAlghedonodePanel();
        groupPanel = new SimpleGroupPanel();
        controlPanel = new SimpleControlPanel(this);
        datePanel = new DatePanel();
        waveController = new WaveController(this);


        speedControlPanel = new SpeedControlPanel();

        JPanel topPanel = new JPanel(new BorderLayout());

        JPanel leftTopPanel = new JPanel(new BorderLayout());
        leftTopPanel.add(datePanel, BorderLayout.NORTH);
        leftTopPanel.add(speedControlPanel, BorderLayout.CENTER);
        topPanel.add(leftTopPanel, BorderLayout.WEST);
        topPanel.add(alghedonodePanel, BorderLayout.CENTER);

        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.add(chileMap, BorderLayout.CENTER);
        centerPanel.add(groupPanel, BorderLayout.EAST);

        ciaEscalation = new CIAEscalationSystem();
        add(topPanel, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER); // Теперь здесь объединенная панель
        add(controlPanel, BorderLayout.SOUTH);

        historyTerminal = new Terminal();
        historyTerminal.setSimulationDate((Calendar) currentDate.clone());
        historyTerminal.setVisible(false);

        if (currentDate.get(Calendar.YEAR) >= 1971) {
            System.out.println("[ЦРУ] Автоматическая активация (симуляция начата после 1970)");
            ciaEscalation.activate();
        }

        // Уменьшаем высоту карты
        chileMap.setPreferredSize(new Dimension(800, 450)); // было 600, стало 450

        // Добавляем все к главному окну
        add(topPanel, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);
        add(controlPanel, BorderLayout.SOUTH);

        pack();
        setSize(1200, 900);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        updateGroupPanels();
        setupSpeedControl();
    }

    private void setupSpeedControl() {
        speedControlPanel.setSpeedChangeListener(new SpeedControlPanel.SpeedChangeListener() {
            @Override
            public void onSpeedChanged(int delayMs) {
                currentSpeed = delayMs;
                if (isSimulationRunning) {
                    // Перезапускаем таймер с новой скоростью
                    pauseSimulation();
                    startSimulation();
                }
            }
        });
    }

    public List<Agent> getAllAgents() {
        return new ArrayList<>(allAgents);
    }


    private void initializeSimulationData() {

        currentDate = Calendar.getInstance();
        currentDate.set(1971, Calendar.JANUARY, 1);


        RoadNetworkGenerator roadGenerator = new RoadNetworkGenerator();
        List<RoadSegment> roadNetwork = roadGenerator.generateChileRoadNetwork();

        CityGenerator cityGenerator = new CityGenerator();
        cities = cityGenerator.generateCitiesAlongRoads(roadNetwork);


        allAgents = new ArrayList<>();
        for (CityPoint city : cities) {
            allAgents.addAll(city.agents);
        }
    }

    void startSimulation() {
        if (isSimulationRunning) return;

        isSimulationRunning = true;
        setControlPanelRunningState(true);

        simulationTimer = new javax.swing.Timer(currentSpeed, e -> {
            simulateOneDay();
        });
        simulationTimer.start();
    }

    void pauseSimulation() {
        if (simulationTimer != null) {
            simulationTimer.stop();
            isSimulationRunning = false;
            setControlPanelRunningState(false);
        }
    }


    void resetSimulation() {
        pauseSimulation();
        setControlPanelRunningState(false);

        initializeSimulationData();
        updateGroupPanels();

        chileMap.setCities(cities);

        datePanel.setDate(currentDate);
        alghedonodePanel.resetHistory();

        double initialSatisfaction = calculateOverallSatisfaction();
        alghedonodePanel.updateSatisfaction(initialSatisfaction, cities, "Мониторинг", "Медиа: ожидание данных");

        chileMap.repaint();

        // Очищаем историю графика если он существует
        if (metricsChart != null) {
            // Здесь нужно добавить метод clearHistory() в GroupMetricsChart
            // или создать новый экземпляр
            metricsChart.dispose();
            metricsChart = null;
        }

        System.out.println("Симуляция полностью сброшена. Городов: " + cities.size());
    }

    private void createMetricsChart() {
        if (metricsChart == null) {
            metricsChart = new GroupMetricsChart();

            // Устанавливаем обработчик закрытия окна
            metricsChart.addWindowListener(new java.awt.event.WindowAdapter() {
                @Override
                public void windowClosing(java.awt.event.WindowEvent windowEvent) {
                    hideMetricsChart();
                }
            });

            System.out.println("[ГРАФИК] Окно графика создано");
        }
    }

    public void toggleMetricsChart() {
        createMetricsChart(); // Создаем если еще не создан

        if (metricsChart.isVisible()) {
            hideMetricsChart();
        } else {
            showMetricsChart();
        }
    }

    public void showMetricsChart() {
        if (metricsChart == null) {
            createMetricsChart();
        }

        if (!metricsChart.isVisible()) {
            // Увеличиваем размер для двух графиков + легенды
            metricsChart.setSize(1100, 650);

            // Позиционируем относительно главного окна (правее)
            Point mainLoc = getLocation();
            int chartX = mainLoc.x + getWidth() + 10;
            int chartY = mainLoc.y;

            // Проверяем границы экрана
            Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
            if (chartX + metricsChart.getWidth() > screenSize.width) {
                chartX = screenSize.width - metricsChart.getWidth() - 50;
            }
            if (chartY + metricsChart.getHeight() > screenSize.height) {
                chartY = screenSize.height - metricsChart.getHeight() - 50;
            }

            metricsChart.setLocation(chartX, chartY);
            metricsChart.setResizable(true);
            metricsChart.setVisible(true);
            isChartActive = true;

            System.out.println("[ГРАФИК] Окно показано в позиции: " + metricsChart.getLocation());
        } else {
            // Если уже видно, просто выводим на передний план
            metricsChart.toFront();
        }

        // Обновляем кнопку
        if (controlPanel != null) {
            controlPanel.updateMetricsChartButton();
        }
    }

    public void hideMetricsChart() {
        if (metricsChart != null && metricsChart.isVisible()) {
            metricsChart.setVisible(false);
            isChartActive = false;
            System.out.println("[ГРАФИК] Окно скрыто");
        }

        // Обновляем кнопку
        if (controlPanel != null) {
            controlPanel.updateMetricsChartButton();
        }
    }

    public boolean isMetricsChartVisible() {
        return metricsChart != null && metricsChart.isVisible();
    }


    private void simulateOneDay() {
        // 1. Переходим на следующий день
        currentDate.add(Calendar.DAY_OF_MONTH, 1);
        simulationDay++; // Увеличиваем счетчик дней
        datePanel.setDate(currentDate);

        // 1.5. ДЕТАЛЬНЫЙ ВЫВОД СОСТОЯНИЯ ЦРУ ДЛЯ ОТЛАДКИ
        debugCIAStateDetailed();

        // 1.6. СИСТЕМНОЕ ВЛИЯНИЕ ЦРУ НА РАДИКАЛИЗМ (ДОБАВЛЕНО)
        applyCIASystematicRadicalismEffects();

        for (Agent agent : allAgents) {
            agent.recoverBaseSatisfaction();
            // ДОБАВЛЯЕМ ЗДЕСЬ: вызов затухания памяти с передачей текущего дня
            agent.decayHistoricalMemory(simulationDay);
        }

        // 2. ОБНОВЛЯЕМ СИСТЕМУ ЦРУ (ДОБАВЛЕНО)
        if (ciaEscalation != null) {
            Map<String, Double> groupLoyalty = calculateGroupLoyalty();
            Map<String, Double> groupRadicalism = calculateGroupRadicalism();
            double govScore = calculateGovernmentScore();

            List<EventOutcome> ciaEvents = ciaEscalation.updateAndGetEvents(
                    (Calendar) currentDate.clone(),
                    groupLoyalty,
                    groupRadicalism,
                    govScore
            );

            // Применяем события ЦРУ, если они есть
            for (EventOutcome event : ciaEvents) {
                displayEventInTerminal(event);
            }
        }

        if (waveController != null) {
            waveController.updateAllWaves(currentDate);
        } else {
            updateAllWaves(); // ручное обновление
        }

        // 3. Обновляем взаимодействия агентов
        updateAgentInteractions();

        // 4. Рассчитываем общую удовлетворенность
        double overallSatisfaction = calculateOverallSatisfaction();
        // 4.5 обновление графика
        if (isChartActive && metricsChart != null) {
            updateMetricsChart();
        }

        // 5. КИБЕРСИН: Анализируем и реагируем (ВКЛЮЧАЯ МЕДИА)
        cyberstrideController.analyzeAndRespond(overallSatisfaction, cities);

        // 6. ПРИМЕНЯЕМ СТРАТЕГИЧЕСКОЕ МЕДИА-ВОЗДЕЙСТВИЕ
        cyberstrideController.applyMediaInfluence(allAgents);

        // 7. Обновляем алгедонод с ТЕКУЩИМ действием
        String currentAction = cyberstrideController.getCurrentAction(); // ИСПОЛЬЗУЕМ НОВЫЙ МЕТОД
        System.out.println("Текущее состояние киберстрайд: " + currentAction);
        String mediaInfo = cyberstrideController.getMediaStrategyInfo();

        alghedonodePanel.updateSatisfaction(overallSatisfaction, cities, currentAction, mediaInfo);

        // 8. Обновляем карту
        chileMap.repaint();
        List<CityPoint> mapCities = chileMap.getCities();
        for (int i = 0; i < Math.min(cities.size(), mapCities.size()); i++) {
            mapCities.get(i).updateSatisfaction(cities.get(i).satisfaction);
        }

        // 9. РЕАЛЬНЫЕ ИСТОРИЧЕСКИЕ СОБЫТИЯ (по датам с эффектами)
        checkHistoricalEvents();

        // 10. ЦРУ - ПРОСТАЯ ЛОГИКА
        if (ciaEscalation != null) {
            int year = currentDate.get(Calendar.YEAR);
            int month = currentDate.get(Calendar.MONTH) + 1;
            int day = currentDate.get(Calendar.DAY_OF_MONTH);

            // Проверяем ключевые события
            checkCIASimpleEvents(year, month, day);

            // Статус раз в месяц
            if (day == 1) {
                System.out.printf("[ЦРУ СИМУЛЯЦИЯ] Уровень: %s%n", ciaEscalation.getCurrentLevelName());
            }
        }

        // 11. Обновляем группы (если нужно)
        updateGroupPanels();

        // 12. ВЫВОДИМ НАСЕЛЕНИЕ В ТЕРМИНАЛ
        printPopulationStats();

    }

    // Старый метод (для простых случаев)
    private void applyTraumaToGroup(String groupName, double traumaIntensity, String eventKey) {
        applyTraumaWithCustomSettings(groupName, traumaIntensity, eventKey, 120, 0.4, 0.0002);
    }

    // Перегруженный метод без customDecayRate
    private void applyTraumaWithCustomSettings(String groupName,
                                               double traumaIntensity,
                                               String eventKey,
                                               int durationDays,
                                               double persistenceLevel) {
        applyTraumaWithCustomSettings(groupName, traumaIntensity, eventKey,
                durationDays, persistenceLevel, 0.0002); // Дефолтное затухание 0.02%
    }

    /**
     * Системное влияние ЦРУ на радикализм групп в зависимости от уровня эскалации
     */
    private void applyCIASystematicRadicalismEffects() {
        if (ciaEscalation == null || !ciaEscalation.isActive()) return;

        int year = currentDate.get(Calendar.YEAR);
        int month = currentDate.get(Calendar.MONTH) + 1;
        CIAEscalationLevel currentLevel = ciaEscalation.getCurrentLevel();

        // Базовые коэффициенты влияния в зависимости от уровня
        double baseRadicalismEffect = 0.0;
        String[] targetGroups = {};

        switch(currentLevel) {
            case LEVEL_1_MONITORING:
                // Никакого влияния
                return;

            case LEVEL_2_POLITICAL:
                // Уровень 2: начало радикализации оппозиции
                baseRadicalismEffect = 0.0003; // +0.03% в день (очень медленно)
                targetGroups = new String[]{"Гремиалисты"};
                break;

            case LEVEL_3_ECONOMIC:
                // Уровень 3: радикализация через экономический кризис
                baseRadicalismEffect = 0.0005; // +0.05% в день
                targetGroups = new String[]{"Гремиалисты", "Рабочие"};
                break;

            case LEVEL_4_PSYOPS:
                // Уровень 4: активная психологическая война
                baseRadicalismEffect = 0.0008/3; // +0.08% в день
                targetGroups = new String[]{"Гремиалисты", "Рабочие", "Армия", "Флот"};
                break;

            case LEVEL_5_COVERT_OPS:
                // Уровень 5: прямая работа с военными
                baseRadicalismEffect = 0.0012/3; // +0.12% в день
                targetGroups = new String[]{"Армия", "Флот", "Гремиалисты"};
                break;

            case LEVEL_6_DIRECT_INTERVENTION:
                // Уровень 6: подготовка к перевороту
                baseRadicalismEffect = 0.002; // +0.2% в день
                targetGroups = new String[]{"Армия", "Флот"};
                break;
        }

        // Модификаторы по годам (эскалация со временем)
        double yearMultiplier = 1.0 + (year - 1971) * 0.1; // +10% каждый год (было +20%)

        // Модификатор по месяцам (активнее во второй половине года)
        double monthMultiplier = (month >= 7) ? 1.1 : 1.0; // было 1.2

        double finalEffect = baseRadicalismEffect * yearMultiplier * monthMultiplier;

        // Применяем эффект к целевым группам
        for (String group : targetGroups) {
            // Случайный элемент (не каждый день)
            if (Math.random() < 0.3) {  // БЫЛО: 0.5, СТАЛО: 0.3 (-40%)
                applyRadicalismEffect(group, finalEffect);

                // Отладка (только раз в 30 дней для группы)
                if (Math.random() < 0.03) { // было 0.1
                    System.out.printf("[ЦРУ РАДИКАЛИЗМ] %s: +%.3f%% (уровень: %s)%n",
                            group, finalEffect * 100, currentLevel.getName());
                }
            }
        }
    }

    private void updateAllWaves() {
        if (activeWaves.isEmpty()) return;

        Iterator<SocialWave> iterator = activeWaves.iterator();
        while (iterator.hasNext()) {
            SocialWave wave = iterator.next();

            // Просто обновляем - волна сама решит, как распространяться
            wave.updateWave(currentDate);

            // Удаляем старые волны (через 30 дней максимум)
            if (wave.getDaysActive() > 30) {
                iterator.remove();
                System.out.println("[ВОЛНА] Удалена старая волна: " + wave.getEventKey());
            }
        }
    }

    /**
     * Создание новой волны из события
     */
    /**
     * Создание волны из события (исправленная версия)
     */
    /**
     * Создание волны из события (исправленная версия)
     */
    public void createWaveFromEvent(String eventKey, String groupName,
                                    double intensity, int durationDays) {
        // Проверяем, нет ли уже активной волны для этого события
        boolean alreadyExists = false;
        for (SocialWave wave : activeWaves) {
            if (wave.getEventKey().contains(eventKey)) {
                alreadyExists = true;
                break;
            }
        }

        if (alreadyExists) {
            System.out.printf("[ВОЛНА] Волна '%s' уже активна%n", eventKey);
            return;
        }

        // Создаём новую волну (ТЕПЕРЬ БЕЗ simulation параметра!)
        SocialWave newWave = new SocialWave(
                eventKey,
                groupName,
                intensity,
                durationDays,
                allAgents  // ТОЛЬКО 5 параметров
        );

        // Регистрируем волну
        activeWaves.add(newWave);

        System.out.printf("[ВОЛНА] Создана волна: %s → %s (сила=%.2f, дней=%d)%n",
                eventKey, groupName, intensity, durationDays);
    }

    /**
     * Поиск существующей волны по ключу
     */
    private String findExistingWaveKey(String eventKey) {
        for (SocialWave wave : activeWaves) {
            if (wave.getEventKey().contains(eventKey)) {
                return wave.getEventKey();
            }
        }
        return null;
    }

    /**
     * Получение волны по ключу
     */
    private SocialWave getWaveByKey(String waveKey) {
        for (SocialWave wave : activeWaves) {
            if (wave.getEventKey().equals(waveKey)) {
                return wave;
            }
        }
        return null;
    }

    /**
     * Перманентное влияние волн на группу
     */
    private void applyPersistentWaveEffect(String groupName, double effect) {
        // Мягкое, но постоянное влияние
        for (Agent agent : allAgents) {
            if (agent.getGroupName().equals(groupName)) {
                // Не мгновенный удар, а постепенное снижение
                agent.satisfaction = Math.max(0.0,
                        agent.satisfaction + effect * 0.005);

                // Дополнительная радикализация от волн
                if (effect < -0.1) {
                    agent.radicalism = Math.min(0.9,
                            agent.radicalism + Math.abs(effect) * 0.02);
                }
            }
        }
    }

    /**
     * Запуск каскадной волны (для системных кризисов)
     */
    public void triggerCascadeWave(String waveType, double intensity) {
        String[] targetGroups;
        int duration;

        if (waveType.equals("economic_collapse")) {
            targetGroups = new String[]{"Рабочие", "Гремиалисты", "Кибернетисты"};
            duration = 180;
        } else if (waveType.equals("social_unrest")) {
            targetGroups = new String[]{"Рабочие", "Армия", "Флот"};
            duration = 120;
        } else {
            targetGroups = new String[]{"Рабочие"};
            duration = 60;
        }

        for (String group : targetGroups) {
            String waveKey = waveType + "_каскад_" + System.currentTimeMillis();
            createWaveFromEvent(waveKey, group, intensity, duration);
        }

        System.out.printf("[КАСКАД] Запущены каскадные волны типа '%s'%n", waveType);
    }

    /**
     * Финальные перманентные эффекты завершившейся волны
     */
    private void applyFinalWaveEffects(SocialWave wave) {
        System.out.printf("[ВОЛНА-ФИНАЛ] Применение перманентных эффектов от '%s'%n",
                wave.getEventKey());

        // Уменьшаем базовую скорость восстановления для затронутых групп
        for (String group : wave.getTargetGroups()) {
            reduceGroupRecoveryRate(group, 0.3); // -30%
        }

        // Увеличиваем восприимчивость к будущим кризисам
        increaseGroupSusceptibility(wave.getTargetGroups(), 0.2);
    }

    /**
     * Уменьшение скорости восстановления группы
     */
    private void reduceGroupRecoveryRate(String groupName, double reduction) {
        for (Agent agent : allAgents) {
            if (agent.getGroupName().equals(groupName)) {
                    agent.addHistoricalMemory(
                            "recovery_reduction_" + groupName,
                            reduction,
                            9999, // Практически навсегда
                            0.8,  // Высокая персистентность
                            0.00001 // Очень медленное затухание
                    );
            }
        }

        System.out.printf("  [ВОССТАНОВЛЕНИЕ] Группа %s: скорость восстановления -%.0f%%%n",
                groupName, reduction * 100);
    }

    /**
     * Вывод статуса системы волн
     */
    private void printWaveSystemStatus() {
        System.out.println("\n=== СИСТЕМА ВОЛН ===");
        System.out.printf("Активных волн: %d%n", activeWaves.size());

        for (SocialWave wave : activeWaves) {
            System.out.printf("  • %s: %d дней, %d заражённых, интенсивность %.2f%n",
                    wave.getEventKey(),
                    wave.getDaysActive(),
                    wave.getInfectedCount(),
                    wave.getCurrentIntensity());
        }

        // Общая статистика по заражённым агентам
        int totalInfected = 0;
        Map<String, Integer> infectedByGroup = new HashMap<>();

        for (SocialWave wave : activeWaves) {
            totalInfected += wave.getInfectedCount();
        }

        System.out.printf("Всего заражённых агентов: %d (%.1f%% от всех)%n",
                totalInfected, (totalInfected * 100.0) / allAgents.size());
        System.out.println("=====================\n");
    }

    private void debugCIAStateDetailed() {
        if (ciaEscalation == null) return;

        int year = currentDate.get(Calendar.YEAR);
        int month = currentDate.get(Calendar.MONTH) + 1;
        int day = currentDate.get(Calendar.DAY_OF_MONTH);

        System.out.println("\n=== [CIA СОБЫТИЯ - СТАТУС] ===");
        System.out.printf("Дата: %d-%02d-%02d | Уровень ЦРУ: %s%n",
                year, month, day, ciaEscalation.getCurrentLevelName());

        Map<String, Double> loyalty = calculateGroupLoyalty();
        Map<String, Double> radicalism = calculateGroupRadicalism();
        CIAEscalationLevel level = ciaEscalation.getCurrentLevel();

        // Ключевые метрики
        double gremioLoy = loyalty.getOrDefault("Гремиалисты", 0.4);
        double gremioRad = radicalism.getOrDefault("Гремиалисты", 0.3);
        double armyLoy = loyalty.getOrDefault("Армия", 0.7);
        double armyRad = radicalism.getOrDefault("Армия", 0.3);
        double navyLoy = loyalty.getOrDefault("Флот", 0.65);
        double navyRad = radicalism.getOrDefault("Флот", 0.3);

        // 1. ЗАБАСТОВКИ ГРЕМИАЛИСТОВ - ТЕПЕРЬ БЕЗ ВЕРОЯТНОСТИ
        System.out.println("\n1. ЗАБАСТОВКИ ГРЕМИАЛИСТОВ:");
        boolean gremioDateOk = (year >= 1972 && month >= 10);
        boolean gremioLevelOk = (level.ordinal() >= 2);
        boolean gremioLoyOk = (gremioLoy < 0.4);
        boolean gremioRadOk = (gremioRad > 0.4);
        boolean gremioTrigger = gremioDateOk && gremioLevelOk && gremioLoyOk && gremioRadOk;

        String strikeKey = String.format("gremio_strike_%d-%02d-%02d", year, month, day);
        boolean alreadyTriggered = triggeredEvents.containsKey(strikeKey);

        if (gremioDateOk && gremioLevelOk) {
            if (gremioTrigger) {
                if (alreadyTriggered) {
                    System.out.printf("   Статус: ✅ СРАБОТАЛО СЕГОДНЯ (уже было)%n");
                } else {
                    System.out.printf("   Статус: ✅ ТРИГГЕР ГОТОВ - СРАБОТАЕТ СЕГОДНЯ%n");
                }
            } else {
                System.out.printf("   Статус: ❌ УСЛОВИЯ НЕ ВЫПОЛНЕНЫ%n");
            }

            System.out.printf("   Триггер: дата>=1972.10 И уровень>=2 И лояльность<40%% И радикализм>40%%%n");
            System.out.printf("   Условия: дата %s | уровень %d %s%n",
                    gremioDateOk ? "✅" : "❌", level.ordinal(), gremioLevelOk ? "✅" : "❌");
            System.out.printf("           лояльность %.1f%% %s | радикализм %.1f%% %s%n",
                    gremioLoy * 100, gremioLoyOk ? "✅" : "❌",
                    gremioRad * 100, gremioRadOk ? "✅" : "❌");
        } else {
            System.out.println("   Статус: ❌ ТРИГГЕР ЗАБЛОКИРОВАН");
            System.out.printf("   Требуется: 1972.10+ (%s) И уровень>=2 (%s)%n",
                    gremioDateOk ? "✅" : "❌", gremioLevelOk ? "✅" : "❌");
        }

        // 2. ТАНКЕТАСО
        System.out.println("\n2. ПУТЧ ТАНКЕТАСО (29.06.1973):");
        boolean tanquetasoDate = (year == 1973 && month == 6 && day == 29);
        boolean tanquetasoLoyOk = (armyLoy < 0.55);
        boolean tanquetasoRadOk = (armyRad > 0.4);
        boolean tanquetasoTrigger = tanquetasoDate && tanquetasoLoyOk && tanquetasoRadOk;

        if (tanquetasoDate) {
            System.out.printf("   Статус: %s%n",
                    tanquetasoTrigger ? "✅ ТРИГГЕР СРАБОТАЕТ" : "❌ ТРИГГЕР ПРОВАЛИТСЯ");
            System.out.printf("   Триггер: дата=29.06.1973 И армия: лояльность<55%% И радикализм>40%%%n");
            System.out.printf("   Условия: дата ✅ | лояльность %.1f%% %s | радикализм %.1f%% %s%n",
                    armyLoy * 100, tanquetasoLoyOk ? "✅" : "❌",
                    armyRad * 100, tanquetasoRadOk ? "✅" : "❌");
        } else if (year <= 1973 && (year < 1973 || month < 6 || (month == 6 && day < 29))) {
            System.out.printf("   Статус: ⏳ ДО ТРИГГЕРА%n");
            System.out.printf("   Триггер: 29.06.1973 И армия: лояльность<55%% И радикализм>40%%%n");
            System.out.printf("   Текущее: лояльность %.1f%% %s | радикализм %.1f%% %s%n",
                    armyLoy * 100, tanquetasoLoyOk ? "✅" : "❌",
                    armyRad * 100, tanquetasoRadOk ? "✅" : "❌");
        } else {
            System.out.println("   Статус: ❌ ДАТА ПРОПУЩЕНА");
        }

        // 3. ПЕРЕВОРОТ
        System.out.println("\n3. ВОЕННЫЙ ПЕРЕВОРОТ (11.09.1973):");
        boolean coupDate = (year == 1973 && month == 9 && day == 11);
        boolean armyLoyOk = (armyLoy < 0.45);
        boolean armyRadOk = (armyRad > 0.5);
        boolean navyLoyOk = (navyLoy < 0.50);
        boolean navyRadOk = (navyRad > 0.45);
        boolean armyReady = armyLoyOk && armyRadOk;
        boolean navyReady = navyLoyOk && navyRadOk;
        boolean coupTrigger = coupDate && armyReady && navyReady;

        if (coupDate) {
            System.out.printf("   Статус: %s%n",
                    coupTrigger ? "✅ ТРИГГЕР СРАБОТАЕТ" : "❌ ТРИГГЕР ПРОВАЛИТСЯ");
            System.out.printf("   Триггер: дата=11.09.1973 И армия: лояльность<45%% И радикализм>50%%%n");
            System.out.printf("                       И флот: лояльность<50%% И радикализм>45%%%n");
            System.out.printf("   Армия: лояльность %.1f%% %s | радикализм %.1f%% %s%n",
                    armyLoy * 100, armyLoyOk ? "✅" : "❌",
                    armyRad * 100, armyRadOk ? "✅" : "❌");
            System.out.printf("   Флот:  лояльность %.1f%% %s | радикализм %.1f%% %s%n",
                    navyLoy * 100, navyLoyOk ? "✅" : "❌",
                    navyRad * 100, navyRadOk ? "✅" : "❌");
        } else if (year <= 1973 && (year < 1973 || month < 9 || (month == 9 && day < 11))) {
            System.out.printf("   Статус: ⏳ ДО ТРИГГЕРА%n");
            System.out.printf("   Триггер: 11.09.1973 И армия: лояльность<45%% И радикализм>50%%%n");
            System.out.printf("                       И флот: лояльность<50%% И радикализм>45%%%n");
            System.out.printf("   Армия: лояльность %.1f%% %s | радикализм %.1f%% %s%n",
                    armyLoy * 100, armyLoyOk ? "✅" : "❌",
                    armyRad * 100, armyRadOk ? "✅" : "❌");
            System.out.printf("   Флот:  лояльность %.1f%% %s | радикализм %.1f%% %s%n",
                    navyLoy * 100, navyLoyOk ? "✅" : "❌",
                    navyRad * 100, navyRadOk ? "✅" : "❌");
        } else {
            System.out.println("   Статус: ❌ ДАТА ПРОПУЩЕНА");
        }

        System.out.println("\n=====================================\n");
    }

    // Вспомогательный метод для прогресс-бара
    private String getProgressBar(double progress) {
        int length = 10;
        int filled = (int) (progress * length);
        filled = Math.max(0, Math.min(length, filled));

        StringBuilder bar = new StringBuilder();
        for (int i = 0; i < length; i++) {
            bar.append(i < filled ? "█" : "░");
        }
        return bar.toString();
    }

    // Вспомогательный метод для расчета эффекта радикализации
    private double getDailyRadicalismEffect() {
        if (ciaEscalation == null || !ciaEscalation.isActive()) return 0.0;

        CIAEscalationLevel level = ciaEscalation.getCurrentLevel();
        int year = currentDate.get(Calendar.YEAR);
        int month = currentDate.get(Calendar.MONTH) + 1;

        double baseEffect = 0.0;
        switch(level) {
            case LEVEL_2_POLITICAL: baseEffect = 0.0003; break;
            case LEVEL_3_ECONOMIC: baseEffect = 0.0005; break;
            case LEVEL_4_PSYOPS: baseEffect = 0.0008; break;
            case LEVEL_5_COVERT_OPS: baseEffect = 0.0012; break;
            case LEVEL_6_DIRECT_INTERVENTION: baseEffect = 0.002; break;
            default: return 0.0;
        }

        double yearMultiplier = 1.0 + (year - 1971) * 0.1;
        double monthMultiplier = (month >= 7) ? 1.1 : 1.0;

        return baseEffect * yearMultiplier * monthMultiplier;
    }

    private void applyTraumaWithCustomSettings(String groupName,
                                               double traumaIntensity,
                                               String eventKey,
                                               int durationDays,
                                               double persistenceLevel,
                                               double customDecayRate) {

        System.out.printf("[ТРАВМА] %s: интенсивность=%.2f, длительность=%d дней, остаток=%.0f%%, затухание=%.5f/день (событие: %s)%n",
                groupName, traumaIntensity, durationDays, persistenceLevel * 100, customDecayRate, eventKey);

        for (Agent agent : allAgents) {
            if (agent.getGroupName().equals(groupName)) {
                agent.addHistoricalMemory(
                        eventKey,
                        traumaIntensity,
                        durationDays,
                        persistenceLevel,
                        customDecayRate  // Новый параметр: скорость затухания
                );
            }
        }
    }

    private void checkCIASimpleEvents(int year, int month, int day) {
        if (ciaEscalation == null) return;

        CIAEscalationLevel currentLevel = ciaEscalation.getCurrentLevel();

        // === 1. ЗАБАСТОВКИ ГРЕМИАЛИСТОВ (ПРОСТЫЕ И ЭФФЕКТИВНЫЕ) ===
        if (currentLevel.ordinal() >= 2 && year >= 1972 && month >= 10) {
            Map<String, Double> loyalty = calculateGroupLoyalty();
            Map<String, Double> radicalism = calculateGroupRadicalism();

            double gremioLoy = loyalty.getOrDefault("Гремиалисты", 0.4);
            double gremioRad = radicalism.getOrDefault("Гремиалисты", 0.3);

            boolean gremioTrigger = (gremioLoy < 0.4 && gremioRad > 0.4);
            String todayKey = String.format("gremio_strike_%d-%02d-%02d", year, month, day);

            if (gremioTrigger && !triggeredEvents.containsKey(todayKey)) {
                System.out.println("[ЦРУ СОБЫТИЕ] Спонтанная забастовка гремиалистов");
                System.out.printf("  Условия: лояльность=%.1f%% (<40%%), радикализм=%.1f%% (>40%%)%n",
                        gremioLoy * 100, gremioRad * 100);

                triggeredEvents.put(todayKey, true);

                // ПРЯМЫЕ ЭФФЕКТЫ (сильные)
                applyEffectToGroup("Гремиалисты", -0.25);
                applyEffectToGroup("Рабочие", -0.15);

                // ВОЛНЫ (средние)
                createWaveFromEvent("ЦРУ_забастовка_" + todayKey, "Гремиалисты", 0.6, 60);
                createWaveFromEvent("ЦРУ_забастовка_рабочие_" + todayKey, "Рабочие", 0.4, 45);

                // После эмбарго - усиление эффектов
                if (year >= 1972 && month >= 5) {
                    applyRadicalismEffect("Гремиалисты", 0.003);
                    applyRadicalismEffect("Рабочие", 0.001);
                }
            }
        }

        // === 2. ТАНКЕТАСО (29 июня 1973) ===
        if (year == 1973 && month == 6 && day == 29) {
            Map<String, Double> loyalty = calculateGroupLoyalty();
            Map<String, Double> radicalism = calculateGroupRadicalism();

            double armyLoyalty = loyalty.getOrDefault("Армия", 0.7);
            double armyRadicalism = radicalism.getOrDefault("Армия", 0.3);

            boolean tanquetasoTrigger = (armyLoyalty < 0.55 && armyRadicalism > 0.4);

            if (tanquetasoTrigger) {
                System.out.println("[ЦРУ СОБЫТИЕ] Путч Танкетасо 29 июня 1973");

                // СИЛЬНЫЕ ПРЯМЫЕ ЭФФЕКТЫ
                applyEffectToGroup("Армия", -0.35);
                applyEffectToGroup("Флот", -0.25);

                // СИЛЬНЫЕ ВОЛНЫ
                createWaveFromEvent("Путч_Танкетасо_армия", "Армия", 0.8, 120);
                createWaveFromEvent("Путч_Танкетасо_флот", "Флот", 0.6, 90);

                // ШОК ДЛЯ ОБЩЕСТВА
                applyEffectToGroup("Рабочие", -0.20);
                applyEffectToGroup("Кибернетисты", -0.15);
                applyEffectToGroup("Гремиалисты", 0.10);

                String tanquetasoKey = "tanquetaso_19730629";
                triggeredEvents.put(tanquetasoKey, true);
            }
        }

        // === 3. ПЕРЕВОРОТ (11 сентября 1973) ===
        if (year == 1973 && month == 9 && day == 11) {
            Map<String, Double> loyalty = calculateGroupLoyalty();
            Map<String, Double> radicalism = calculateGroupRadicalism();

            double armyLoyalty = loyalty.getOrDefault("Армия", 0.7);
            double navyLoyalty = loyalty.getOrDefault("Флот", 0.65);
            double armyRadicalism = radicalism.getOrDefault("Армия", 0.3);
            double navyRadicalism = radicalism.getOrDefault("Флот", 0.3);

            boolean armyReady = (armyLoyalty < 0.45 && armyRadicalism > 0.5);
            boolean navyReady = (navyLoyalty < 0.50 && navyRadicalism > 0.45);
            boolean coupTrigger = armyReady && navyReady;

            if (coupTrigger) {
                System.out.println("[ЦРУ СОБЫТИЕ] ВОЕННЫЙ ПЕРЕВОРОТ 11 СЕНТЯБРЯ!");

                // КАТАСТРОФИЧЕСКИЕ ЭФФЕКТЫ
                applyEffectToGroup("Армия", -0.60);
                applyEffectToGroup("Флот", -0.50);
                applyEffectToGroup("Гремиалисты", -0.40);
                applyEffectToGroup("Рабочие", -0.80);
                applyEffectToGroup("Кибернетисты", -0.90);

                // МЕГА-ВОЛНЫ
                createWaveFromEvent("Переворот_армия_финал", "Армия", 1.0, 9999);
                createWaveFromEvent("Переворот_флот_финал", "Флот", 0.9, 9999);
                createWaveFromEvent("Переворот_рабочие_финал", "Рабочие", 0.9, 9999);
                createWaveFromEvent("Переворот_кибернетисты_финал", "Кибернетисты", 0.8, 9999);

                System.out.println("\n===========================================");
                System.out.println("   ⚠️  ВОЕННЫЙ ПЕРЕВОРОТ УСПЕШЕН!");
                System.out.println("   ⚠️  ПРАВИТЕЛЬСТВО АЛЬЕНДЕ СВЕРГНУТО!");
                System.out.println("===========================================\n");

                pauseSimulation();
            }
        }

        // === 4. МЕЛКИЕ СОБЫТИЯ (редкие, но заметные) ===
        if (currentLevel.ordinal() >= 3 && Math.random() < 0.003) {
            String[] possibleEvents = {
                    "[ЦРУ] Утечка компрометирующих материалов о правительстве",
                    "[ЦРУ] Распространение слухов о коррупции"
            };

            String event = possibleEvents[(int)(Math.random() * possibleEvents.length)];
            System.out.println(event);

            String[] allGroups = {"Армия", "Флот", "Гремиалисты", "Рабочие", "Кибернетисты"};
            String targetGroup = allGroups[(int)(Math.random() * allGroups.length)];

            // ЛЁГКОЕ ВОЗДЕЙСТВИЕ
            applyRadicalismEffect(targetGroup, 0.03);

            // КОРОТКАЯ ВОЛНА
            createWaveFromEvent("ЦРУ_мелкое_событие", targetGroup, 0.3, 15);
        }
    }


    private void printPopulationStats() {
        int totalPopulation = 0;
        int totalAgents = 0;

        for (CityPoint city : cities) {
            totalPopulation += city.totalPopulation;
            totalAgents += city.agents.size();
        }

        System.out.printf("👥 %,d чел. (%,d агентов)%n", totalPopulation, totalAgents);
    }

    private void updateAgentInteractions() {
        Collections.shuffle(allAgents);
        int interactions = Math.min(100, allAgents.size() / 10);

        for (int i = 0; i < interactions; i++) {
            Agent agent1 = allAgents.get(i);

            // ИЗМЕНЯЕМ ЗДЕСЬ: передаем текущий день симуляции
            agent1.spontaneousChange(simulationDay);

            List<Agent> cityAgents = agent1.city.agents;
            if (cityAgents.size() > 1) {
                Agent agent2 = cityAgents.get(new Random().nextInt(cityAgents.size()));
                if (agent1 != agent2) {
                    agent1.interactWith(agent2);
                }
            }

            double globalSatisfaction = calculateOverallSatisfaction();
            if (algenododEnable) {
                agent1.influenceByAlghedonode(globalSatisfaction);
            }
        }

        for (CityPoint city : cities) {
            updateCitySatisfaction(city);
        }
    }

    private long calculateCurrentDay() {
        // Рассчитываем количество дней с начала симуляции (1 января 1971)
        Calendar startDate = Calendar.getInstance();
        startDate.set(1971, Calendar.JANUARY, 1);

        long diffInMillis = currentDate.getTimeInMillis() - startDate.getTimeInMillis();
        return diffInMillis / (1000 * 60 * 60 * 24); // Конвертируем в дни
    }

    private double calculateOverallSatisfaction() {
        if (allAgents.isEmpty()) return 0.5;

        double totalSatisfaction = 0;
        for (Agent agent : allAgents) {
            totalSatisfaction += agent.satisfaction;
        }

        return totalSatisfaction / allAgents.size();
    }


    private void updateCitySatisfaction(CityPoint city) {
        if (city.agents.isEmpty()) return;

        double totalSatisfaction = 0;
        for (Agent agent : city.agents) {
            totalSatisfaction += agent.satisfaction;
        }

        double averageSatisfaction = totalSatisfaction / city.agents.size();

        city.updateSatisfaction(averageSatisfaction);

    }

    private void updateGroupPanels() {
        Map<String, Double> groupSatisfaction = calculateGroupSatisfaction();
        Map<String, Double> groupLoyalty = calculateGroupLoyalty();
        Map<String, Double> groupRadicalism = calculateGroupRadicalism();
        Map<String, Integer> groupPopulation = calculateGroupPopulation();

        groupPanel.updateAllGroups(groupSatisfaction, groupLoyalty, groupRadicalism, groupPopulation);
    }

    private Map<String, Double> calculateGroupRadicalism() {
        Map<String, Double> radicalismMap = new HashMap<>();
        Map<String, Double> totalRadicalism = new HashMap<>();
        Map<String, Integer> agentCount = new HashMap<>();

        String[] groupNames = {"Армия", "Флот", "Гремиалисты", "Рабочие", "Кибернетисты"};

        for (String group : groupNames) {
            totalRadicalism.put(group, 0.0);
            agentCount.put(group, 0);
        }

        double ciaMultiplier = 1.0;
        if (ciaEscalation != null && ciaEscalation.isActive()) {
            int level = ciaEscalation.getCurrentLevel().ordinal();
            // Нелинейный рост: первые уровоны слабее, последние сильнее
            switch(level) {
                case 1: ciaMultiplier = 1.01; break; // +1%
                case 2: ciaMultiplier = 1.02; break; // +2%
                case 3: ciaMultiplier = 1.03; break; // +3% (вместо +15%)
                case 4: ciaMultiplier = 1.04; break; // +4%
                case 5: ciaMultiplier = 1.05; break; // +5%
                default: ciaMultiplier = 1.0;
            }
        }
        for (Agent agent : allAgents) {
            String groupName = agent.getGroupName();

            // Применяем множитель ЦРУ к радикализму агента
            double adjustedRadicalism = Math.min(1.0, agent.radicalism * ciaMultiplier);

            totalRadicalism.put(groupName, totalRadicalism.get(groupName) + adjustedRadicalism);
            agentCount.put(groupName, agentCount.get(groupName) + 1);
        }

        for (String group : groupNames) {
            int count = agentCount.get(group);
            if (count > 0) {
                double avgRadicalism = totalRadicalism.get(group) / count;
                radicalismMap.put(group, avgRadicalism);
            } else {
                radicalismMap.put(group, 0.3);
            }
        }

        return radicalismMap;
    }

    private void showHistoricalEventWithEffect(String title, String description,
                                               int urgency, String eventKey,
                                               Runnable longTermEffects) {
        // 1. Выводим событие в терминал
        showHistoricalEvent(title, description, urgency, eventKey);

        // 2. Применяем ДОЛГОСРОЧНЫЕ эффекты вместо мгновенных
        if (longTermEffects != null) {
            longTermEffects.run();
        }

        // 3. Записываем в историю
        System.out.println("=== ДОЛГОСРОЧНЫЕ ЭФФЕКТЫ ПРИМЕНЕНЫ ===");
    }



    private Map<String, Double> calculateGroupSatisfaction() {
        Map<String, Double> satisfactionMap = new HashMap<>();
        Map<String, Double> totalSatisfaction = new HashMap<>();
        Map<String, Integer> agentCount = new HashMap<>();

        String[] groupNames = {"Армия", "Флот", "Гремиалисты", "Рабочие", "Кибернетисты"};


        for (String group : groupNames) {
            totalSatisfaction.put(group, 0.0);
            agentCount.put(group, 0);
        }


        for (Agent agent : allAgents) {
            String groupName = agent.getGroupName();
            totalSatisfaction.put(groupName, totalSatisfaction.get(groupName) + agent.satisfaction);
            agentCount.put(groupName, agentCount.get(groupName) + 1);
        }


        for (String group : groupNames) {
            int count = agentCount.get(group);
            if (count > 0) {
                double avgSatisfaction = totalSatisfaction.get(group) / count;
                satisfactionMap.put(group, avgSatisfaction);
            } else {
                satisfactionMap.put(group, 0.5); // Значение по умолчанию
            }
        }

        return satisfactionMap;
    }

    private void updateMetricsChart() {
        // Проверяем, существует ли график и активен ли он
        if (metricsChart != null && isChartActive) {
            Map<String, Double> groupLoyalty = calculateGroupLoyalty();
            Map<String, Double> groupRadicalism = calculateGroupRadicalism();
            double globalSatisfaction = calculateOverallSatisfaction(); // НОВОЕ

            metricsChart.updateMetrics(currentDate, groupLoyalty, groupRadicalism, globalSatisfaction);
        }
    }
    private Map<String, Double> calculateGroupLoyalty() {
        Map<String, Double> loyaltyMap = new HashMap<>();
        Map<String, Double> totalLoyalty = new HashMap<>();
        Map<String, Integer> agentCount = new HashMap<>();

        String[] groupNames = {"Армия", "Флот", "Гремиалисты", "Рабочие", "Кибернетисты"};


        for (String group : groupNames) {
            totalLoyalty.put(group, 0.0);
            agentCount.put(group, 0);
        }


        for (Agent agent : allAgents) {
            String groupName = agent.getGroupName();


            double baseLoyalty = getGroupBaseLoyalty(groupName);


            double opinionEffect = (agent.opinion > 0) ?
                    1.0 - (agent.opinion * 0.2) :
                    1.0 - (Math.abs(agent.opinion) * 0.6);


            double radicalismEffect = 1.0 - (agent.radicalism * 0.3);


            double satisfactionEffect = 0.7 + (agent.satisfaction * 0.3);


            double regionalBonus = (agent.regionalFactor > 0.6) ? 0.1 : 0.0;

            double loyalty = baseLoyalty * opinionEffect * radicalismEffect * satisfactionEffect + regionalBonus;
            loyalty = Math.max(0.2, Math.min(1.0, loyalty));

            totalLoyalty.put(groupName, totalLoyalty.get(groupName) + loyalty);
            agentCount.put(groupName, agentCount.get(groupName) + 1);
        }


        for (String group : groupNames) {
            int count = agentCount.get(group);
            if (count > 0) {
                double avgLoyalty = totalLoyalty.get(group) / count;
                loyaltyMap.put(group, avgLoyalty);
            } else {
                loyaltyMap.put(group, getGroupBaseLoyalty(group)); // Значение по умолчанию
            }
        }

        return loyaltyMap;
    }

    private double getGroupBaseLoyalty(String groupName) {
        switch(groupName) {
            case "Армия": return 0.7;      // Высокая структурная лояльность
            case "Флот": return 0.65;      // Высокая
            case "Гремиалисты": return 0.4; // Низкая - оппозиционеры по природе
            case "Рабочие": return 0.6;    // Средняя - но могут быть лояльны при хороших условиях
            case "Кибернетисты": return 0.8; // ОЧЕНЬ высокая - технологический оптимизм
            default: return 0.5;
        }
    }

    private Map<String, Integer> calculateGroupPopulation() {
        Map<String, Integer> populationMap = new HashMap<>();

        String[] groupNames = {"Армия", "Флот", "Гремиалисты", "Рабочие", "Кибернетисты"};

        for (String group : groupNames) {
            populationMap.put(group, 0);
        }


        for (CityPoint city : cities) {
            int[] groupCounts = city.getGroupCounts();
            for (int i = 0; i < groupCounts.length; i++) {
                String groupName = getGroupNameByIndex(i);
                populationMap.put(groupName, populationMap.get(groupName) + groupCounts[i]);
            }
        }

        return populationMap;
    }

    private String getGroupNameByIndex(int index) {
        switch(index) {
            case 0: return "Армия";
            case 1: return "Флот";
            case 2: return "Гремиалисты";
            case 3: return "Рабочие";
            case 4: return "Кибернетисты";
            default: return "Рабочие";
        }
    }

    private void displayEventInTerminal(EventOutcome event) {
        if (historyTerminal != null) {
            // Показываем событие в историческом терминале
            historyTerminal.showHistoricalEvent(
                    event.getTitle(),
                    event.getDescription(),
                    event.getUrgency()
            );

            // Автоматически открываем терминал для важных событий
            if (event.getUrgency() >= 3) {
                showTerminal();
            }
        }

        // Логируем в консоль для отладки
        System.out.println("[СОБЫТИЕ] " + event.getTitle());
    }

    /**
     * Увеличение восприимчивости группы к будущим волнам
     */
    private void increaseGroupSusceptibility(Set<String> targetGroups, double increaseAmount) {
        System.out.printf("[ВОСПРИИМЧИВОСТЬ] Увеличение на %.0f%% для групп: %s%n",
                increaseAmount * 100, targetGroups);

        for (Agent agent : allAgents) {
            if (targetGroups.contains(agent.getGroupName())) {
                // Увеличиваем восприимчивость к медиа (как прокси для восприимчивости к волнам)
                agent.mediaSusceptibility = Math.min(1.0,
                        agent.mediaSusceptibility + increaseAmount * 0.3);

                // Уменьшаем гибкость (меньше сопротивляемся изменениям)
                agent.flexibility = Math.max(0.1,
                        agent.flexibility - increaseAmount * 0.2);

                // Увеличиваем радикализм (более склонны к крайним реакциям)
                agent.radicalism = Math.min(0.9,
                        agent.radicalism + increaseAmount * 0.15);
            }
        }
    }

    /**
     * Усиление существующей волны
     */
    private void strengthenExistingWave(String waveKeyPart, double boostFactor) {
        if (waveController == null) {
            // Ручная реализация если контроллера нет
            for (SocialWave wave : activeWaves) {
                if (wave.getEventKey().contains(waveKeyPart)) {
                    // Усиливаем через отражение в интенсивности
                    // (В реальности у SocialWave должен быть метод boostIntensity)
                    System.out.printf("[УСИЛЕНИЕ] Волна '%s' усилена на %.0f%%%n",
                            wave.getEventKey(), boostFactor * 100);

                    // Создаём дополнительную микроволну для усиления
                    String boostKey = "усиление_" + waveKeyPart + "_" +
                            System.currentTimeMillis();
                    createWaveFromEvent(boostKey,
                            wave.getTargetGroups().iterator().next(),
                            wave.getCurrentIntensity() * boostFactor,
                            30); // 30 дней усиления
                    return;
                }
            }
            System.out.printf("[УСИЛЕНИЕ] Не найдено волн для усиления: %s%n", waveKeyPart);
        } else {
            // Используем контроллер если он есть
            waveController.strengthenWave(waveKeyPart, boostFactor);
        }
    }

    /**
     * Сохраняем метод для радикализма (используется в ЦРУ событиях)
     */
    private void applyRadicalismEffect(String groupName, double effect) {
        for (Agent agent : allAgents) {
            if (agent.getGroupName().equals(groupName)) {
                agent.radicalism = Math.max(0.0, Math.min(1.0,
                        agent.radicalism + effect));
            }
        }
        System.out.printf("  → %s: радикализм %+.0f%%%n", groupName, effect * 100);
    }

    private void checkHistoricalEvents() {
        int year = currentDate.get(Calendar.YEAR);
        int month = currentDate.get(Calendar.MONTH) + 1;
        int day = currentDate.get(Calendar.DAY_OF_MONTH);
        String dateKey = String.format("%d-%02d-%02d", year, month, day);

        if (triggeredEvents.containsKey(dateKey)) {
            return;
        }

        // === ИСТОРИЧЕСКИЕ СОБЫТИЯ (УСИЛЕННЫЕ) ===

        // 1970 - Приход Альенде к власти
        if (year == 1970 && month == 11 && day == 4) {
            showHistoricalEventWithEffect(
                    "ПОБЕДА САЛЬВАДОРА АЛЬЕНДЕ НА ВЫБОРАХ",
                    "Сальвадор Альенде становится первым марксистом, избранным президентом через демократические выборы.",
                    4,
                    dateKey,
                    () -> {
                        System.out.println("[Эффект] Смешанные чувства");

                        // ПРЯМЫЕ ЭФФЕКТЫ (усиленные)
                        applyEffectToGroup("Рабочие", 0.25);      // БЫЛО: +0.20
                        applyEffectToGroup("Кибернетисты", 0.15); // БЫЛО: +0.10
                        applyEffectToGroup("Гремиалисты", -0.20); // БЫЛО: -0.15
                        applyEffectToGroup("Армия", -0.10);       // БЫЛО: -0.08
                        applyEffectToGroup("Флот", -0.10);        // БЫЛО: -0.08

                        // ВОЛНЫ (обычные)
                        createWaveFromEvent("Победа_Альенде_надежда", "Рабочие", 0.5, 90);
                        createWaveFromEvent("Победа_Альенде_тревога", "Гремиалисты", 0.6, 120);
                    }
            );
        }

        // 1971 - Национализация меди (СИЛЬНОЕ)
        else if (year == 1971 && month == 7 && day == 11) {
            showHistoricalEventWithEffect(
                    "НАЦИОНАЛИЗАЦИЯ МЕДНЫХ ШАХТ",
                    "Правительство принимает закон о национализации медных месторождений компаний Anaconda и Kennecott.",
                    5,
                    dateKey,
                    () -> {
                        System.out.println("[Эффект] Национализация: поляризация");

                        // СИЛЬНЫЕ ПРЯМЫЕ ЭФФЕКТЫ
                        applyEffectToGroup("Рабочие", 0.35);      // БЫЛО: +0.30
                        applyEffectToGroup("Кибернетисты", 0.20); // БЫЛО: +0.15
                        applyEffectToGroup("Гремиалисты", -0.30); // БЫЛО: -0.25
                        applyEffectToGroup("Армия", -0.15);       // БЫЛО: -0.12
                        applyEffectToGroup("Флот", -0.15);        // БЫЛО: -0.12

                        // ДОЛГИЕ ВОЛНЫ
                        createWaveFromEvent("Национализация_энтузиазм", "Рабочие", 0.7, 180);
                        createWaveFromEvent("Национализация_гнев", "Гремиалисты", 0.8, 365);
                    }
            );
        }

        // 1971 - Прибытие Стаффорда Бира
        else if (year == 1971 && month == 9 && day == 15) {
            showHistoricalEventWithEffect(
                    "СТАФФОРД БИР ПРИБЫВАЕТ В ЧИЛИ",
                    "Британский кибернетик Стаффорд Бир начинает работу над проектом Киберсин.",
                    3,
                    dateKey,
                    () -> {
                        System.out.println("[Эффект] Технократический оптимизм");

                        applyEffectToGroup("Кибернетисты", 0.20); // БЫЛО: +0.18
                        applyEffectToGroup("Рабочие", 0.08);      // БЫЛО: +0.05
                        applyEffectToGroup("Гремиалисты", -0.10); // БЫЛО: -0.08

                        createWaveFromEvent("Прибытие_Бира_оптимизм", "Кибернетисты", 0.6, 120);
                    }
            );
        }

        // 1971 - Визит Фиделя Кастро
        else if (year == 1971 && month == 11 && day == 10) {
            showHistoricalEventWithEffect(
                    "ВИЗИТ ФИДЕЛЯ КАСТРО В ЧИЛИ",
                    "Фидель Кастро прибывает с 25-дневным визитом. Массовые митинги и усиление политической поляризации.",
                    4,
                    dateKey,
                    () -> {
                        System.out.println("[Эффект] Поляризация");

                        applyEffectToGroup("Рабочие", 0.10);       // БЫЛО: +0.08
                        applyEffectToGroup("Кибернетисты", 0.05);  // БЫЛО: +0.04
                        applyEffectToGroup("Гремиалисты", -0.15);  // БЫЛО: -0.12
                        applyEffectToGroup("Армия", -0.09);        // БЫЛО: -0.07
                        applyEffectToGroup("Флот", -0.09);         // БЫЛО: -0.07

                        createWaveFromEvent("Визит_Кастро_воодушевление", "Рабочие", 0.5, 90);
                        createWaveFromEvent("Визит_Кастро_страх", "Гремиалисты", 0.7, 180);
                    }
            );
        }

        // 1972 - Запуск Киберсина
        else if (year == 1972 && month == 1 && day == 15) {
            showHistoricalEventWithEffect(
                    "ЗАПУСК ПРОЕКТА CYBERSYN",
                    "Начало реализации кибернетической системы управления экономикой. Создается Operations Room.",
                    3,
                    dateKey,
                    () -> {
                        System.out.println("[Эффект] Технологический оптимизм");

                        applyEffectToGroup("Кибернетисты", 0.25);  // БЫЛО: +0.22
                        applyEffectToGroup("Рабочие", 0.10);       // БЫЛО: +0.07
                        applyEffectToGroup("Армия", 0.04);         // БЫЛО: +0.03
                        applyEffectToGroup("Флот", 0.04);          // БЫЛО: +0.03
                        applyEffectToGroup("Гремиалисты", -0.05);  // БЫЛО: -0.05

                        createWaveFromEvent("Запуск_Киберсина_восторг", "Кибернетисты", 0.8, 180);
                    }
            );
        }

        // 1972 - Экономическое эмбарго США (САМОЕ СИЛЬНОЕ - УСИЛЕНО В 2 РАЗА)
        else if (year == 1972 && month == 5 && day == 10) {
            showHistoricalEventWithEffect(
                    "ЭКОНОМИЧЕСКОЕ ЭМБАРГО США",
                    "США вводят экономические санкции против Чили. Начинается экономическое удушение страны.",
                    5,
                    dateKey,
                    () -> {
                        System.out.println("[Эффект] Эмбарго: КАТАСТРОФИЧЕСКОЕ ВОЗДЕЙСТВИЕ");

                        // КАТАСТРОФИЧЕСКИЕ ПРЯМЫЕ ЭФФЕКТЫ (в 2 раза сильнее!)
                        applyEffectToGroup("Рабочие", -0.70);      // БЫЛО: -0.35
                        applyEffectToGroup("Кибернетисты", -0.56); // БЫЛО: -0.28
                        applyEffectToGroup("Гремиалисты", -0.30);  // БЫЛО: -0.15
                        applyEffectToGroup("Армия", -0.30);        // БЫЛО: -0.15
                        applyEffectToGroup("Флот", -0.30);         // БЫЛО: -0.15

                        // МЕГА-ВОЛНЫ (сильные и долгие)
                        createWaveFromEvent("ЭМБАРГО_МЕГА_РАБОЧИЕ", "Рабочие", 0.9, 365);
                        createWaveFromEvent("ЭМБАРГО_МЕГА_КИБЕРНЕТИСТЫ", "Кибернетисты", 0.8, 365);
                        createWaveFromEvent("ЭМБАРГО_МЕГА_ГРЕМИАЛИСТЫ", "Гремиалисты", 0.7, 365);

                        // ДОПОЛНИТЕЛЬНО: НЕМЕДЛЕННЫЙ УДАР ПО ВСЕМ АГЕНТАМ
                        applyImmediateEmbargoShock();
                    }
            );
        }

        // 1972 - Забастовки грузовиков
        else if (year == 1972 && month == 10 && day == 11) {
            showHistoricalEventWithEffect(
                    "МАССОВЫЕ ЗАБАСТОВКИ ВЛАДЕЛЬЦЕВ ГРУЗОВИКОВ",
                    "Начинается общенациональная забастовка владельцев грузовиков. Транспортный коллапс парализует экономику.",
                    4,
                    dateKey,
                    () -> {
                        System.out.println("[Эффект] Транспортный коллапс");

                        applyEffectToGroup("Рабочие", -0.25);      // БЫЛО: -0.18
                        applyEffectToGroup("Кибернетисты", -0.15); // БЫЛО: -0.10
                        applyEffectToGroup("Гремиалисты", 0.08);   // БЫЛО: +0.05
                        applyEffectToGroup("Армия", -0.12);        // БЫЛО: -0.08
                        applyEffectToGroup("Флот", -0.12);         // БЫЛО: -0.08

                        createWaveFromEvent("Забастовки_грузовиков", "Гремиалисты", 0.6, 180);
                        createWaveFromEvent("Забастовки_отзвук", "Рабочие", 0.5, 150);
                    }
            );
        }

        // 1973 - Парламентские выборы
        else if (year == 1973 && month == 3 && day == 4) {
            showHistoricalEventWithEffect(
                    "ПАРЛАМЕНТСКИЕ ВЫБОРЫ",
                    "UNIDAD POPULAR увеличивает свою долю голосов до 43%. Политический тупик усиливается.",
                    3,
                    dateKey,
                    () -> {
                        System.out.println("[Эффект] Демократический парадокс");

                        applyEffectToGroup("Рабочие", 0.15);       // БЫЛО: +0.12
                        applyEffectToGroup("Кибернетисты", 0.08);  // БЫЛО: +0.06
                        applyEffectToGroup("Гремиалисты", -0.05);  // БЫЛО: -0.04
                        applyEffectToGroup("Армия", 0.03);         // БЫЛО: +0.02
                        applyEffectToGroup("Флот", 0.03);          // БЫЛО: +0.02

                        createWaveFromEvent("Выборы_1973_надежда", "Рабочие", 0.5, 60);
                    }
            );
        }

        // 1973 - Назначение Пиночета
        else if (year == 1973 && month == 8 && day == 23) {
            showHistoricalEventWithEffect(
                    "АУГУСТО ПИНОЧЕТ НАЗНАЧЕН КОМАНДУЮЩИМ АРМИЕЙ",
                    "Генерал Аугусто Пиночет становится главнокомандующим чилийской армии.",
                    4,
                    dateKey,
                    () -> {
                        System.out.println("[Эффект] Военная переориентация");

                        applyEffectToGroup("Армия", -0.25);        // БЫЛО: -0.18
                        applyEffectToGroup("Флот", -0.15);         // БЫЛО: -0.10
                        applyEffectToGroup("Гремиалисты", 0.12);   // БЫЛО: +0.08
                        applyEffectToGroup("Рабочие", -0.15);      // БЫЛО: -0.10
                        applyEffectToGroup("Кибернетисты", -0.12); // БЫЛО: -0.08

                        createWaveFromEvent("Назначение_Пиночета_армия", "Армия", 0.8, 365);
                        createWaveFromEvent("Назначение_Пиночета_тревога", "Рабочие", 0.7, 120);
                    }
            );
        }

        // 1973 - Последняя речь Альенде
        else if (year == 1973 && month == 9 && day == 4) {
            showHistoricalEventWithEffect(
                    "ПОСЛЕДНЯЯ ПУБЛИЧНАЯ РЕЧЬ АЛЬЕНДЕ",
                    "Альенде выступает перед сторонниками на митинге UNIDAD POPULAR. Эмоциональное обращение.",
                    3,
                    dateKey,
                    () -> {
                        System.out.println("[Эффект] Эмоциональный подъём");

                        applyEffectToGroup("Рабочие", 0.10);       // БЫЛО: +0.08
                        applyEffectToGroup("Кибернетисты", 0.06);  // БЫЛО: +0.05
                        applyEffectToGroup("Гремиалисты", -0.04);  // БЫЛО: -0.04

                        createWaveFromEvent("Последняя_речь_Альенде", "Рабочие", 0.6, 30);
                    }
            );
        }
    }



    // Применить эффект к группе (изменение лояльности)
    private void applyEffectToGroup(String groupName, double effect) {
        // effect: положительное = увеличение лояльности, отрицательное = уменьшение
        for (Agent agent : allAgents) {
            if (agent.getGroupName().equals(groupName)) {
                // Влияем на удовлетворенность (которая влияет на лояльность)
                agent.satisfaction = Math.max(0.0, Math.min(1.0,
                        agent.satisfaction + effect * 0.3));

                // Также немного влияем на мнение
                if (effect > 0) {
                    agent.opinion = Math.min(1.0, agent.opinion + effect * 0.1);
                } else {
                    agent.opinion = Math.max(-1.0, agent.opinion + effect * 0.1);
                }
            }
        }
        System.out.printf("  → %s: лояльность %+.0f%%%n", groupName, effect * 100);
    }

    /**
     * Немедленный шок от эмбарго (дополнительный эффект)
     */
    private void applyImmediateEmbargoShock() {
        System.out.println("[ЭМБАРГО-ШОК] Немедленное воздействие на всех агентов");

        // ПРЯМОЕ ВОЗДЕЙСТВИЕ НА КАЖДОГО АГЕНТА
        for (Agent agent : allAgents) {
            double shock = -0.2; // -20% сразу всем

            // Дополнительный шок для уязвимых групп
            if (agent.getGroupName().equals("Рабочие")) {
                shock = -0.3;
            } else if (agent.getGroupName().equals("Кибернетисты")) {
                shock = -0.25;
            }

            agent.satisfaction = Math.max(0.1, agent.satisfaction + shock);

            // ПЕРМАНЕНТНАЯ ТРАВМА
            agent.addHistoricalMemory(
                    "ЭМБАРГО_НЕМЕДЛЕННЫЙ_ШОК_1972",
                    0.4,
                    9999,
                    0.6,
                    0.00001
            );
        }
    }


    // Широкий эффект на все группы
    private void applyBroadEffect(double loyaltyEffect, double radicalismEffect) {
        String[] groups = {"Рабочие", "Кибернетисты", "Армия", "Флот", "Гремиалисты"};
        for (String group : groups) {
            applyEffectToGroup(group, loyaltyEffect);
            applyRadicalismEffect(group, radicalismEffect);
        }
    }

    private long getCurrentSimulationDay() {
        return simulationDay;
    }

    private void showHistoricalEvent(String title, String description, int urgency, String eventKey) {
        // Помечаем событие как сработавшее
        triggeredEvents.put(eventKey, true);

        // Управление видимостью терминала
        if (!historyTerminal.isVisible()) {
            // Если терминал не виден, показываем его
            historyTerminal.setVisible(true);
            isTerminalActive = true;

            // Позиционируем терминал рядом с основным окном
            Point mainLoc = getLocation();
            historyTerminal.setLocation(mainLoc.x + getWidth() + 10, mainLoc.y);
        }

        // Передаем текущую дату симуляции в терминал
        historyTerminal.setSimulationDate((Calendar) currentDate.clone());

        // Всегда выводим терминал на передний план и делаем поверх всех окон
        historyTerminal.toFront();
        historyTerminal.setAlwaysOnTop(true);
        historyTerminal.setExtendedState(JFrame.NORMAL);

        // Передаем событие в терминал
        historyTerminal.showHistoricalEvent(title, description, urgency);

        // Убираем режим "всегда поверх" через время, но оставляем терминал открытым
        int closeDelay = getCloseDelayForUrgency(urgency);
        Timer closeTimer = new Timer(closeDelay, e -> {
            historyTerminal.setAlwaysOnTop(false);
        });
        closeTimer.setRepeats(false);
        closeTimer.start();

        // Также выводим в консоль для отладки
        System.out.println("=== ИСТОРИЧЕСКОЕ СОБЫТИЕ ===");
        System.out.println("Время симуляции: " +
                String.format("%d-%02d-%02d",
                        currentDate.get(Calendar.YEAR),
                        currentDate.get(Calendar.MONTH) + 1,
                        currentDate.get(Calendar.DAY_OF_MONTH)));
        System.out.println("Событие: " + title);
        System.out.println("Важность: " + urgency);
        System.out.println("=============================");
    }

    private int getCloseDelayForUrgency(int urgency) {
        switch (urgency) {
            case 1: return 15000; // 15 секунд - низкая важность
            case 2: return 20000; // 20 секунд - средняя важность
            case 3: return 25000; // 25 секунд - высокая важность
            case 4: return 35000; // 35 секунд - критическая важность
            default: return 20000;
        }
    }

    public void showTerminal() {
        if (historyTerminal != null && !historyTerminal.isVisible()) {
            // Если терминал не виден, показываем его
            historyTerminal.setAlwaysOnTop(true); // Временно поверх всех окон

            // Позиционируем терминал
            Point mainLoc = getLocation();
            int terminalX = mainLoc.x + getWidth() + 10;
            int terminalY = mainLoc.y;

            // Проверяем, чтобы терминал не ушел за границы экрана
            Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
            if (terminalX + historyTerminal.getWidth() > screenSize.width) {
                terminalX = screenSize.width - historyTerminal.getWidth() - 50;
            }
            if (terminalY + historyTerminal.getHeight() > screenSize.height) {
                terminalY = screenSize.height - historyTerminal.getHeight() - 50;
            }

            historyTerminal.setLocation(terminalX, terminalY);

            // Настройки для удобного перемещения
            historyTerminal.setResizable(true);
            historyTerminal.setMinimumSize(new Dimension(600, 400));

            historyTerminal.setVisible(true);
            historyTerminal.toFront();
            historyTerminal.setExtendedState(JFrame.NORMAL);

            updateTerminalButtonState();

            System.out.println("Терминал открыт. Можно свободно перемещать и изменять размер.");

            // Через 3 секунды убираем alwaysOnTop для нормальной работы
            Timer topTimer = new Timer(3000, e -> {
                historyTerminal.setAlwaysOnTop(false);
            });
            topTimer.setRepeats(false);
            topTimer.start();

        } else if (historyTerminal != null && historyTerminal.isVisible()) {
            // Если терминал уже виден, просто выводим на передний план
            historyTerminal.toFront();
            historyTerminal.setAlwaysOnTop(true);
            historyTerminal.setExtendedState(JFrame.NORMAL);

            // Через 2 секунды убираем alwaysOnTop
            Timer topTimer = new Timer(2000, e -> {
                historyTerminal.setAlwaysOnTop(false);
            });
            topTimer.setRepeats(false);
            topTimer.start();

            updateTerminalButtonState();
        }
    }
    public void setControlPanelRunningState(boolean isRunning) {
        if (controlPanel != null) {
            controlPanel.setSimulationRunning(isRunning);
        }
    }

    private double calculateGovernmentScore() {
        // Успешность правительства = удовлетворённость ключевых групп поддержки
        Map<String, Double> satisfaction = calculateGroupSatisfaction();

        double workersSatisfaction = satisfaction.getOrDefault("Рабочие", 0.5);
        double cyberneticsSatisfaction = satisfaction.getOrDefault("Кибернетисты", 0.5);

        // Веса: рабочие важнее, кибернетисты - технологическая элита
        return workersSatisfaction * 0.6 + cyberneticsSatisfaction * 0.4;
    }

    public void updateTerminalButtonState() {
        if (controlPanel != null) {
            // Используем новый метод из упрощенного ControlPanel
            controlPanel.updateTerminalButton(isTerminalVisible());
        }
    }


    public void hideTerminal() {
        if (historyTerminal != null) {
            historyTerminal.setVisible(false);
            historyTerminal.setAlwaysOnTop(false); // Гарантируем сброс режима
        }
        isTerminalActive = false;
        updateTerminalButtonState();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new SimpleChileVisualization().setVisible(true);
        });
    }

    public boolean isTerminalVisible() {
        return historyTerminal != null && historyTerminal.isVisible();
    }

    public SimulationController getSimulationController() {
        // Возвращаем контроллер или создаем анонимный класс
        return new SimulationController() {
            @Override
            public void onSimulationStart() {
                startSimulation();
            }

            @Override
            public void onSimulationPause() {
                pauseSimulation();
            }

            @Override
            public void onSimulationReset() {
                resetSimulation();
            }
        };
    }
}




class DatePanel extends JPanel {
    private JLabel dateLabel;
    private Calendar currentDate;

    public DatePanel() {
        setLayout(new FlowLayout());
        setPreferredSize(new Dimension(200, 80));
        setBorder(BorderFactory.createTitledBorder("Дата"));

        dateLabel = new JLabel();
        dateLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        add(dateLabel);

        setDate(Calendar.getInstance());
    }

    public void setDate(Calendar date) {
        this.currentDate = date;
        updateDisplay();
    }

    private void updateDisplay() {
        if (currentDate != null) {
            String dateStr = String.format("%d %s %d",
                    currentDate.get(Calendar.DAY_OF_MONTH),
                    getMonthName(currentDate.get(Calendar.MONTH)),
                    currentDate.get(Calendar.YEAR));
            dateLabel.setText(dateStr);
        }
    }

    private String getMonthName(int month) {
        String[] months = {"Январь", "Февраль", "Март", "Апрель", "Май", "Июнь",
                "Июль", "Август", "Сентябрь", "Октябрь", "Ноябрь", "Декабрь"};
        return months[month];
    }



}
