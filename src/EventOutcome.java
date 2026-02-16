public class EventOutcome {
    private final String id;
    private final String title;
    private final String description;
    private final int urgency; // 1-5
    private final Runnable effects;

    public EventOutcome(String id, String title, String description,
                        int urgency, Runnable effects) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.urgency = urgency;
        this.effects = effects;
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public int getUrgency() { return urgency; }

    public void applyEffects() {
        if (effects != null) {
            effects.run();
        }
    }
}