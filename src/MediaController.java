public class MediaController {
    private boolean proGovernment = true;
    private double mediaStrength = 0.5;
    private String currentFocus = "NATIONAL"; // NATIONAL, REGIONAL, CLASS_TARGETED
    private int[] targetGroups = null; // null = все группы, иначе массив целевых групп
    private String targetRegion = null; // null = все регионы

    public void setProGovernment(boolean proGovernment) {
        this.proGovernment = proGovernment;
    }

    public void setMediaStrength(double strength) {
        this.mediaStrength = Math.max(0.1, Math.min(1.0, strength));
    }

    public void setTargetGroups(int[] groups) {
        this.targetGroups = groups;
        this.currentFocus = "CLASS_TARGETED";
    }

    public void setTargetRegion(String region) {
        this.targetRegion = region;
        this.currentFocus = "REGIONAL";
    }

    public void setNationalFocus() {
        this.targetGroups = null;
        this.targetRegion = null;
        this.currentFocus = "NATIONAL";
    }

    public boolean isProGovernment() {
        return proGovernment;
    }

    public double getMediaStrength() {
        return mediaStrength;
    }

    public String getStrategyInfo() {
        String direction = proGovernment ? "✅ Поддержка" : "⚠️ Критика";
        String focus = "";

        switch (currentFocus) {
            case "NATIONAL":
                focus = "вся страна";
                break;
            case "REGIONAL":
                focus = "регион: " + targetRegion;
                break;
            case "CLASS_TARGETED":
                focus = "группы: " + getTargetGroupsNames();
                break;
        }

        return String.format("Медиа: %s (сила: %.1f) → %s", direction, mediaStrength, focus);
    }

    private String getTargetGroupsNames() {
        if (targetGroups == null) return "все";
        String[] groupNames = {"Армия", "Флот", "Гремиалисты", "Рабочие", "Кибернетисты"};
        StringBuilder sb = new StringBuilder();
        for (int group : targetGroups) {
            if (sb.length() > 0) sb.append(", ");
            sb.append(groupNames[group]);
        }
        return sb.toString();
    }

    // агент цель медиа-воздействия
    public boolean isTarget(Agent agent) {
        if (currentFocus.equals("NATIONAL")) {

            double targetProbability = 0.6;

            if (agent.isModerate()) {
                targetProbability = 0.9;
            }
            else if (agent.city.isMajorCity()) {
                targetProbability = 0.8;
            }
            else if (agent.socialGroup == 3 || agent.socialGroup == 4) { // Рабочие и кибернетисты
                targetProbability = 0.7;
            }

            return Math.random() < targetProbability;
        }

        // ✅ РЕГИОНАЛЬНЫЙ ФОКУС
        if (currentFocus.equals("REGIONAL") && targetRegion != null) {
            return agent.getRegion().equals(targetRegion);
        }

        // ✅ ЦЕЛЕВЫЕ ГРУППЫ
        if (currentFocus.equals("CLASS_TARGETED") && targetGroups != null) {
            for (int targetGroup : targetGroups) {
                if (agent.socialGroup == targetGroup) {
                    return true;
                }
            }
            return false;
        }

        return false; // По умолчанию - не цель
    }

    public int[] getTargetGroups() {
        return this.targetGroups != null ? this.targetGroups.clone() : null;
    }

    public String getTargetRegion() {
        return this.targetRegion;
    }

    public String getCurrentFocus() {
        return this.currentFocus;
    }
}