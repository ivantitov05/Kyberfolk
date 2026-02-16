public enum CIAEscalationLevel {
    LEVEL_1_MONITORING("Мониторинг", "Наблюдение без вмешательства"),
    LEVEL_2_POLITICAL("Политическое давление", "Финансирование оппозиции, медиа-кампании"),
    LEVEL_3_ECONOMIC("Экономическая война", "Санкции, поддержка забастовок"),
    LEVEL_4_PSYOPS("Психологические операции", "Дезинформация, радикализация"),
    LEVEL_5_COVERT_OPS("Тайные операции", "Контакты с военными, подготовка переворота"),
    LEVEL_6_DIRECT_INTERVENTION("Прямое вмешательство", "Поддержка военного переворота");

    private final String name;
    private final String description;

    CIAEscalationLevel(String name, String description) {
        this.name = name;
        this.description = description;
    }

    public String getName() { return name; }
    public String getDescription() { return description; }
}