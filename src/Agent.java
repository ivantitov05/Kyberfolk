import java.util.*;

class Agent {
    // Идентификатор
    public final int id;
    private static int idCounter = 0;
    private double baseSatisfaction;  // Начальное значение: 0.5
    private static final double BASE_RECOVERY_RATE = 0.0001;


    // Мнение от -1 (радикально против) до +1 (радикально за)
    public double opinion;

    // Уровень доверия (порог для взаимодействия) 0.1-0.8
    public double confidence;

    // Социальная группа: 0=Армия, 1=Флот, 2=Гремиалисты, 3=Рабочие, 4=Кибернетисты
    public final int socialGroup;

    // Индивидуальная удовлетворенность 0.0-1.0
    public double satisfaction;

    // Эмоциональное состояние - влияет на восприимчивость
    public double emotionalState;

    // Восприимчивость к медиа (индивидуальная)
    public double mediaSusceptibility;

    // Радикальность - склонность к крайним мнениям
    public double radicalism;

    // Ссылка на город проживания
    public final CityPoint city;

    // История мнений для анализа
    private List<Double> opinionHistory;
    private static final int MAX_HISTORY = 100;
    private Map<String, MemoryRecord> eventMemories = new HashMap<>();
    private double totalHistoricalTrauma = 0.0;

    // Счетчик бездействия - для спонтанных изменений
    private int stagnationCounter = 0;

    // Влияние региональных факторов
    double regionalFactor;


    public double flexibility;

    public Agent(double opinion, double confidence, int socialGroup, CityPoint city) {
        this.id = idCounter++;
        this.opinion = opinion;
        this.confidence = confidence;
        this.socialGroup = socialGroup;
        this.city = city;
        this.emotionalState = 0.4 + Math.random() * 0.2;
        this.mediaSusceptibility = generateMediaSusceptibility();
        this.radicalism = Math.random() * 0.5;
        this.flexibility = 0.3 + Math.random() * 0.4;
        this.regionalFactor = calculateRegionalFactor();
        this.satisfaction = calculateInitialSatisfaction();
        this.opinionHistory = new ArrayList<>();
        this.opinionHistory.add(opinion);
        this.baseSatisfaction = calculateInitialSatisfaction();
        this.satisfaction = baseSatisfaction;
    }


    // Добавляем новый внутренний класс
    private static class MemoryRecord {
        double initialIntensity;    // Начальная интенсивность (0.0-1.0)
        double currentIntensity;     // Текущая интенсивность с затуханием
        long creationDay;            // День создания (от начала симуляции)
        int effectDuration;          // Длительность активной фазы (дней)
        double persistenceLevel;     // Уровень персистентности (0.0-1.0)
        double customDecayRate;      // Скорость затухания (0.0-0.01)
        boolean initialized = false; // Флаг инициализации

        MemoryRecord(double intensity, long creationDay, int duration,
                     double persistence, double decayRate) {
            this.initialIntensity = intensity;
            this.currentIntensity = intensity;
            this.creationDay = creationDay;
            this.effectDuration = duration;
            this.persistenceLevel = persistence;
            this.customDecayRate = Math.max(0.00001, Math.min(0.01, decayRate)); // Ограничиваем
        }

        // Обновляет интенсивность в зависимости от текущего дня
        void updateIntensity(long currentDay) {
            // Если creationDay = 0 (не инициализирован), устанавливаем текущий день
            if (creationDay == 0 && !initialized) {
                creationDay = currentDay;
                initialized = true;
                return;
            }

            long age = currentDay - creationDay;

            if (age <= effectDuration) {
                // ФАЗА 1: Активное влияние - затухание по кастомной скорости
                currentIntensity *= (1.0 - customDecayRate);
            } else {
                // ФАЗА 2: Стабилизация - быстрое затухание к остаточному уровню (1% в день)
                double residual = initialIntensity * persistenceLevel;
                double stabilizationRate = 0.01;

                // Быстро снижаем до остаточного уровня
                if (currentIntensity > residual) {
                    currentIntensity *= (1.0 - stabilizationRate);
                    if (currentIntensity < residual) {
                        currentIntensity = residual;
                    }
                }
            }
        }

        boolean shouldRemove() {
            return currentIntensity < 0.001;
        }
    }


    private double calculateRegionalFactor() {
        if (city.y < 200) return 0.6 + Math.random() * 0.3; // Север
        if (city.y < 400) return 0.4 + Math.random() * 0.5; // Центр
        return 0.5 + Math.random() * 0.4; // Юг
    }


    private double generateMediaSusceptibility() {
        double base = getGroupMediaSusceptibility();
        return Math.max(0.1, Math.min(1.0, base + (Math.random() - 0.5) * 0.3));
    }


    private double calculateInitialSatisfaction() {
        double baseSatisfaction = city.getGroupSatisfaction(socialGroup);

        double opinionEffect = 1.0 - (Math.abs(opinion) * 0.4);
        double radicalismEffect = 1.0 - (radicalism * 0.3);
        double flexibilityEffect = 0.7 + flexibility * 0.3;
        double regionalEffect = 0.6 + regionalFactor * 0.4;

        return Math.max(0.0, Math.min(1.0,
                baseSatisfaction * opinionEffect * radicalismEffect * flexibilityEffect * regionalEffect));
    }

    /**
     * Коэффициент радикализации в зависимости от групп агентов
     * Некоторые комбинации групп сильнее радикализуют друг друга
     */
    /**
     * Коэффициент радикализации с дифференциацией по группам
     * Некоторые группы устойчивее, некоторые радикализуются быстрее
     */
    private double calculateGroupRadicalismFactor(Agent other) {
        // БАЗОВЫЕ КОЭФФИЦИЕНТЫ УСТОЙЧИВОСТИ ГРУПП (чем выше, тем устойчивее)
        double[] groupResistance = {0.7, 0.6, 0.4, 0.5, 0.8}; // Армия, Флот, Гремиалисты, Рабочие, Кибернетисты

        double myResistance = groupResistance[this.socialGroup];
        double otherResistance = groupResistance[other.socialGroup];

        // Базовый фактор (меньше 1.0 - устойчивые, больше - склонные к радикализации)
        double baseFactor = 1.2 - (myResistance + otherResistance) / 2.0;

        // КРИТИЧЕСКИЕ КОМБИНАЦИИ ГРУПП (умеренные)
        int[][] radicalCombinations = {
                {2, 3},  // Гремиалисты ↔ Рабочие (умеренное усиление)
                {0, 3},  // Армия ↔ Рабочие
                {1, 3},  // Флот ↔ Рабочие
        };

        for (int[] combo : radicalCombinations) {
            if ((this.socialGroup == combo[0] && other.socialGroup == combo[1]) ||
                    (this.socialGroup == combo[1] && other.socialGroup == combo[0])) {
                baseFactor *= 1.4; // Умеренное усиление
                break;
            }
        }

        // РЕГИОНАЛЬНЫЙ ФАКТОР: в определённых регионах медленнее
        if (this.regionalFactor < 0.4) { // Центральные регионы
            baseFactor *= 0.8;
        } else if (this.regionalFactor > 0.7) { // Северные/приграничные
            baseFactor *= 1.2; // Умеренно выше
        }

        // ФАКТОР РАЗМЕРА ГОРОДА: в крупных городах радикализация слабее
        if (this.city.isMajorCity() && other.city.isMajorCity()) {
            baseFactor *= 0.6; // Сильное снижение
        } else if (!this.city.isMajorCity() && !other.city.isMajorCity()) {
            baseFactor *= 1.1; // В малых городах немного выше
        }

        // ИНЕРЦИОННЫЙ ФАКТОР: высокий радикализм защищает от быстрых изменений
        if (this.radicalism > 0.6) {
            baseFactor *= 0.7; // Снижение скорости изменений
        }

        return Math.max(0.3, Math.min(1.8, baseFactor)); // Жёсткие ограничения
    }

    public void interactWith(Agent other) {
        double opinionDiff = Math.abs(this.opinion - other.opinion);
        double emotionalConnection = calculateEmotionalConnection(other);

        // ГРУППОВОЙ КОЭФФИЦИЕНТ РАДИКАЛИЗАЦИИ с балансировкой
        double groupRadicalismFactor = calculateGroupRadicalismFactor(other);

        // КОНФЛИКТНЫЙ КОЭФФИЦИЕНТ (умеренный)
        double conflictCoefficient = getGroupConflictLevel(this.socialGroup, other.socialGroup);

        if (opinionDiff < this.confidence * 0.8) {
            // СХОДСТВО МНЕНИЙ - УМЕРЕННЫЕ ЭФФЕКТЫ

            // Влияние на мнение (базовая логика)
            double adjustment = 0.12 * this.confidence * (other.opinion - this.opinion) * (1.0 + emotionalConnection * 0.5); // уменьшено
            adjustment *= (1.0 + this.radicalism * 0.3); // уменьшено
            adjustment *= this.flexibility;
            this.opinion += adjustment;

            // УМЕРЕННОЕ ВЛИЯНИЕ НА РАДИКАЛИЗМ
            if (Math.abs(other.opinion) > 0.6 && this.radicalism < 0.7) { // Ограничение
                double radicalismTransfer = 0.02 * Math.abs(other.opinion) * emotionalConnection; // уменьшено
                radicalismTransfer *= groupRadicalismFactor;
                radicalismTransfer *= (1.0 - this.flexibility * 0.4); // Гибкие меньше подвержены
                this.radicalism = Math.min(0.8, this.radicalism + radicalismTransfer); // ограничение сверху

                // Радикальный агент слабо усиливается
                if (Math.signum(this.opinion) == Math.signum(other.opinion) && Math.abs(this.opinion) > 0.5) {
                    double radicalReinforcement = 0.01 * emotionalConnection * Math.abs(this.opinion); // уменьшено
                    this.radicalism = Math.min(0.8, this.radicalism + radicalReinforcement);
                }
            }

            // УМЕРЕННЫЙ АГЕНТ СТАНОВИТСЯ МЕНЕЕ РАДИКАЛЬНЫМ
            else if (Math.abs(other.opinion) < 0.3 && this.radicalism > 0.2) {
                double moderationEffect = 0.02 * emotionalConnection * (1.0 - Math.abs(other.opinion)); // уменьшено
                moderationEffect *= this.flexibility; // Гибкие легче меняются
                this.radicalism = Math.max(0.0, this.radicalism - moderationEffect);
            }

            this.emotionalState = Math.min(0.9, this.emotionalState + 0.06); // уменьшено
            influenceSatisfaction(other, true);
        }

        else if (opinionDiff > 0.6) {
            // КОНФЛИКТ МНЕНИЙ - УМЕРЕННАЯ РАДИКАЛИЗАЦИЯ

            double repulsion = 0.08 * (this.opinion > other.opinion ? 1 : -1); // уменьшено
            repulsion *= (1.0 + this.radicalism * 0.4 + Math.abs(this.emotionalState - 0.5) * 0.5); // уменьшено
            repulsion *= (1.0 - this.flexibility * 0.3);
            this.opinion += repulsion;

            // УМЕРЕННАЯ РАДИКАЛИЗАЦИЯ ПРИ КОНФЛИКТЕ
            if (this.radicalism < 0.75) { // Ограничение
                double conflictRadicalismGain = 0.04 * conflictCoefficient * opinionDiff; // уменьшено
                conflictRadicalismGain *= (1.0 + this.radicalism * 0.3); // уменьшено
                conflictRadicalismGain *= groupRadicalismFactor;
                conflictRadicalismGain *= (1.0 - this.flexibility * 0.3); // Гибкие меньше радикализуются
                this.radicalism = Math.min(0.85, this.radicalism + conflictRadicalismGain); // ограничение
            }

            // ЭМОЦИОНАЛЬНАЯ РЕАКЦИЯ
            double emotionalImpact = 0.1 * conflictCoefficient * opinionDiff; // уменьшено
            this.emotionalState = Math.max(0.1, this.emotionalState - emotionalImpact);

            // ГРУППОВАЯ ИДЕНТИФИКАЦИЯ (редко)
            if (conflictCoefficient > 0.6 && Math.random() < 0.2) { // уменьшена вероятность
                double groupIdentityBoost = 0.015 * conflictCoefficient; // уменьшено
                this.radicalism = Math.min(0.85, this.radicalism + groupIdentityBoost);
            }

            influenceSatisfaction(other, false);
        }

        else {
            // НЕЙТРАЛЬНОЕ ВЗАИМОДЕЙСТВИЕ - СЛАБЫЕ ЭФФЕКТЫ
            double neutralInfluence = 0.015 * (other.opinion - this.opinion) * emotionalConnection; // уменьшено
            this.opinion += neutralInfluence * this.confidence * 0.4;

            // ОЧЕНЬ СЛАБОЕ ВЛИЯНИЕ НА РАДИКАЛИЗМ
            if (Math.abs(neutralInfluence) > 0.02 && Math.random() < 0.3) { // уменьшено
                double neutralRadicalismEffect = 0.005 * Math.abs(neutralInfluence) * (1.0 - this.flexibility); // уменьшено
                if (Math.signum(this.opinion) == Math.signum(other.opinion)) {
                    this.radicalism = Math.min(0.8, this.radicalism + neutralRadicalismEffect * 0.2);
                } else {
                    this.radicalism = Math.max(0.0, this.radicalism - neutralRadicalismEffect * 0.15);
                }
            }
        }

        this.opinion = Math.max(-1.0, Math.min(1.0, this.opinion));
        updateSatisfactionFromOpinion();
        saveOpinionToHistory();

        stagnationCounter = 0;
    }

    public void decayHistoricalMemory(long currentDay) {
        if (eventMemories.isEmpty()) return;

        Iterator<Map.Entry<String, MemoryRecord>> iterator = eventMemories.entrySet().iterator();
        List<String> toRemove = new ArrayList<>();

        while (iterator.hasNext()) {
            Map.Entry<String, MemoryRecord> entry = iterator.next();
            MemoryRecord record = entry.getValue();

            // Обновляем интенсивность с учетом двухфазного затухания
            record.updateIntensity(currentDay);

            // Проверяем, нужно ли удалить запись
            if (record.shouldRemove()) {
                toRemove.add(entry.getKey());
                // Логирование можно включить для отладки
                // System.out.printf("[ПАМЯТЬ] Агент %d забыл '%s'%n", id, entry.getKey());
            }
        }

        // Удаляем забытые события
        for (String eventKey : toRemove) {
            eventMemories.remove(eventKey);
        }

        // Пересчитываем суммарную травму
        if (!toRemove.isEmpty()) {
            recalculateTotalTrauma();
        }
    }

    // Перегружаем метод без параметров для обратной совместимости
    public void decayHistoricalMemory() {
        // По умолчанию используем 0 дней - не будет затухания
        // Этот метод нужен только для обратной совместимости
        System.out.println("[ВНИМАНИЕ] Вызван decayHistoricalMemory() без параметров. Используйте версию с параметром currentDay.");
    }

    private double calculateEmotionalConnection(Agent other) {
        double groupAffinity = 1.0 - getGroupConflictLevel(this.socialGroup, other.socialGroup);
        double opinionSimilarity = 1.0 - Math.abs(this.opinion - other.opinion);
        double regionalSimilarity = 1.0 - Math.abs(this.regionalFactor - other.regionalFactor);
        double flexibilityEffect = (this.flexibility + other.flexibility) * 0.5;

        return (groupAffinity + opinionSimilarity + regionalSimilarity) * 0.35 * flexibilityEffect;
    }

    public void influenceByAlghedonode(double globalSatisfaction) {
        double targetOpinion = (globalSatisfaction - 0.5) * 2;
        double traumaResistance = 1.0 - (totalHistoricalTrauma * 0.3);

        // влияние алгедонода
        double emotionalMultiplier = 1.0 + Math.abs(this.emotionalState - 0.5) * 2.0;
        double regionalMultiplier = this.regionalFactor;
        double influence = 0.06 * (targetOpinion - this.opinion) * emotionalMultiplier * regionalMultiplier;

        this.opinion += influence * this.confidence * (1.0 + this.mediaSusceptibility * 0.7) * traumaResistance;
        this.opinion = Math.max(-1.0, Math.min(1.0, this.opinion));

        // влияние на удовлетворенность
        this.satisfaction += 0.1 * (globalSatisfaction - this.satisfaction) * emotionalMultiplier;
        this.satisfaction = Math.max(0.0, Math.min(1.0, this.satisfaction));

        this.emotionalState += 0.04 * (globalSatisfaction - 0.5);
        this.emotionalState = Math.max(0.0, Math.min(1.0, this.emotionalState));

        saveOpinionToHistory();
    }

    // влияние медиа
    public void influenceByMedia(double mediaStrength, boolean isProGovernment, String mediaType) {
        double targetOpinion = isProGovernment ? 0.7 : -0.7;

        double mediaEffect = getMediaTypeEffect(mediaType);
        double influence = mediaStrength * 0.1 * (targetOpinion - this.opinion) * mediaEffect;

        // Региональные вариации восприимчивости
        double regionalEffect = this.regionalFactor;
        if (city.isMajorCity()) {
            regionalEffect *= 1.25;
        }

        // Сопротивление радикалов противоположной пропаганде
        if (this.isRadical() && Math.signum(this.opinion) != Math.signum(targetOpinion)) {
            influence *= (1.0 - this.radicalism * 0.5);
        }

        this.opinion += influence * this.mediaSusceptibility * regionalEffect;
        this.opinion = Math.max(-1.0, Math.min(1.0, this.opinion));

        // Влияние на удовлетворенность
        double satisfactionChange = 0.06 * mediaStrength * (isProGovernment ? 1 : -1) * this.mediaSusceptibility;
        this.satisfaction += satisfactionChange;
        this.satisfaction = Math.max(0.0, Math.min(1.0, this.satisfaction));

        // Влияние на эмоциональное состояние
        this.emotionalState += 0.05 * mediaStrength * (isProGovernment ? 1 : -0.4);
        this.emotionalState = Math.max(0.0, Math.min(1.0, this.emotionalState));

        // Медиа может усиливать радикальность
        if (Math.abs(influence) > 0.08 && Math.random() < 0.3) {
            this.radicalism = Math.min(1.0, this.radicalism + 0.02);
        }

        saveOpinionToHistory();
    }

    //типы медиа
    private double getMediaTypeEffect(String mediaType) {
        switch(mediaType) {
            case "TELEVISION": return 1.15;
            case "RADIO": return 0.95;
            case "NEWSPAPER": return 0.65;
            case "RUMOR": return 0.45;
            default: return 0.85;
        }
    }

    private void influenceSatisfaction(Agent other, boolean positive) {
        double influenceStrength = 0.06;

        if (positive) {
            double multiplier = (this.socialGroup == other.socialGroup) ? 1.8 : 1.0;
            this.satisfaction += influenceStrength * multiplier * (1.0 + this.emotionalState * 0.7);
        } else {
            double conflictLevel = getGroupConflictLevel(this.socialGroup, other.socialGroup);
            this.satisfaction -= influenceStrength * (1.0 + conflictLevel * 0.8 + this.radicalism * 0.6);
        }

        this.satisfaction = Math.max(0.0, Math.min(1.0, this.satisfaction));
    }

    // СБАЛАНСИРОВАННАЯ матрица конфликтности
    private double getGroupConflictLevel(int group1, int group2) {
        if (group1 == group2) return 0.0;

        double[][] conflictMatrix = {
                // К   А   Ф   Г   Р
                {0.0, 0.6, 0.7, 0.7, 0.3}, // Кибернетисты
                {0.6, 0.0, 0.4, 0.7, 0.8}, // Армия
                {0.7, 0.4, 0.0, 0.7, 0.8}, // Флот
                {0.7, 0.7, 0.7, 0.0, 0.6}, // Гремиалисты
                {0.3, 0.8, 0.8, 0.6, 0.0}  // Рабочие
        };

        return conflictMatrix[group1][group2];
    }

    private void updateSatisfactionFromOpinion() {
        // Вычисляем влияние исторической памяти с двухфазным затуханием
        double historicalImpact = 1.0 - (totalHistoricalTrauma * 0.4);

        this.satisfaction = Math.max(0.0, Math.min(1.0,
                baseSatisfaction *                      // 1. Индивидуальная база
                        (1.0 - Math.abs(opinion) * 0.35) *      // 2. Влияние мнения
                        (0.7 + this.emotionalState * 0.3) *     // 3. Эмоциональное состояние
                        historicalImpact *                      // 4. Историческая память (двухфазная)
                        this.regionalFactor *                   // 5. Региональный фактор
                        (0.85 + this.flexibility * 0.15)));     // 6. Гибкость

        // Логируем для отладки
        if (totalHistoricalTrauma > 0.1) {
            System.out.printf("[УДОВЛЕТВОРЕННОСТЬ] Агент %d: база=%.2f, травма=%.2f, влияние=%.2f, итог=%.2f%n",
                    id, baseSatisfaction, totalHistoricalTrauma, historicalImpact, this.satisfaction);
        }
    }

    public void applySatisfactionShock(double shock) {
        baseSatisfaction = Math.max(0.0, Math.min(1.0, baseSatisfaction + shock));
    }

    public void recoverBaseSatisfaction() {
        double target = 0.5; // Или другое значение в зависимости от группы
        double diff = target - baseSatisfaction;
        baseSatisfaction += diff * BASE_RECOVERY_RATE;
    }



    public void spontaneousChange(long currentDay) {
        stagnationCounter++;

        // Обновляем память с учетом текущего дня
        decayHistoricalMemory(currentDay);

        if (stagnationCounter > 8 && Math.random() < 0.3) {
            double changeMagnitude = 0.15 * (1.0 + this.radicalism * 0.5);
            changeMagnitude *= (1.0 - this.flexibility * 0.2);
            double change = (Math.random() - 0.5) * changeMagnitude;

            this.opinion += change;
            this.opinion = Math.max(-1.0, Math.min(1.0, this.opinion));

            if (Math.abs(change) > 0.08 && Math.random() < 0.4) {
                double radicalismChange = 0.02 * Math.abs(change);

                if (Math.abs(this.opinion) > 0.7 && this.radicalism < 0.8) {
                    this.radicalism = Math.min(0.85, this.radicalism + radicalismChange * 0.5);
                } else if (Math.abs(this.opinion) < 0.2 && this.radicalism > 0.2) {
                    this.radicalism = Math.max(0.1, this.radicalism - radicalismChange * 0.8);
                }
            }

            this.emotionalState += (Math.random() - 0.5) * 0.3;
            this.emotionalState = Math.max(0.1, Math.min(0.9, this.emotionalState));

            if (Math.abs(this.emotionalState - 0.5) > 0.4 && Math.random() < 0.25) {
                double emotionalRadicalismEffect = 0.015 * Math.abs(this.emotionalState - 0.5);
                if (this.emotionalState < 0.2 || this.emotionalState > 0.8) {
                    this.radicalism = Math.min(0.9, this.radicalism + emotionalRadicalismEffect);
                }
            }

            if (this.flexibility > 0.6 && Math.random() < 0.2) {
                double moderationEffect = 0.02 * this.flexibility * (1.0 - this.radicalism);
                this.radicalism = Math.max(0.0, this.radicalism - moderationEffect);
            }

            stagnationCounter = 0;
            saveOpinionToHistory();
        }
    }
    // Восприимчивость к медиа по группам
    private double getGroupMediaSusceptibility() {
        switch(socialGroup) {
            case 0: return 0.55; // Армия
            case 1: return 0.65; // Флот
            case 2: return 0.85; // Гремиалисты
            case 3: return 0.75; // Рабочие
            case 4: return 0.65; // Кибернетисты
            default: return 0.6;
        }
    }


    private void saveOpinionToHistory() {
        opinionHistory.add(opinion);
        if (opinionHistory.size() > MAX_HISTORY) {
            opinionHistory.remove(0);
        }
    }

    public void addHistoricalMemory(String eventKey, double intensity, int durationDays,
                                    double persistenceLevel, double customDecayRate) {
        // Нормализуем интенсивность
        double normalizedIntensity = Math.max(0.0, Math.min(1.0, intensity));

        // Создаем запись с временным creationDay = 0
        MemoryRecord record = new MemoryRecord(
                normalizedIntensity,
                0, // Временное значение, обновится при первом decayHistoricalMemory
                durationDays,
                persistenceLevel,
                customDecayRate  // НОВЫЙ параметр
        );

        eventMemories.put(eventKey, record);

        // Обновляем суммарную травму
        recalculateTotalTrauma();

        System.out.printf("[ПАМЯТЬ] Агент %d: '%s' интенсивность=%.2f, длительность=%d, остаток=%.0f%%, затухание=%.5f%n",
                id, eventKey, normalizedIntensity, durationDays,
                persistenceLevel * 100, customDecayRate);
    }

    private void recalculateTotalTrauma() {
        totalHistoricalTrauma = 0.0;
        for (MemoryRecord record : eventMemories.values()) {
            totalHistoricalTrauma += record.currentIntensity;
        }
        totalHistoricalTrauma = Math.min(1.0, totalHistoricalTrauma);
    }


    public boolean isRadical() {
        return Math.abs(opinion) > 0.55;
    }

    public boolean isModerate() {
        return Math.abs(opinion) <= 0.35;
    }

    public String getGroupName() {
        String[] groupNames = {"Армия", "Флот", "Гремиалисты", "Рабочие", "Кибернетисты"};
        return groupNames[socialGroup];
    }

    public double getHistoricalTrauma() {
        return totalHistoricalTrauma;
    }

    /**
     * Возвращает количество запомненных событий
     */
    public int getMemoryCount() {
        return eventMemories.size();
    }


    public String getRegion() {
        if (city.y < 200) return "Север";
        if (city.y < 400) return "Центр";
        return "Юг";
    }

    @Override
    public String toString() {
        return String.format("Agent{id=%d, group=%s, region=%s, opinion=%.2f, satisfaction=%.2f, radical=%.2f, flex=%.2f}",
                id, getGroupName(), getRegion(), opinion, satisfaction, radicalism, flexibility);
    }
}