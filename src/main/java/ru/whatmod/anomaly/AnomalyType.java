package ru.whatmod.anomaly;

public enum AnomalyType {
    SLIME_RAIN("slime_rain", 1200),      // 60 sec
    CHICKEN_RAIN("chicken_rain", 1000),
    QUIET_ZONE("quiet_zone", 2400),
    STICKY_ZONE("sticky_zone", 1800),
    GIANT_CHICKEN("giant_chicken", 600), // spawn event, short flag
    BLOOD_SKY("blood_sky", 1500);

    private final String id;
    private final int defaultDurationTicks;

    AnomalyType(String id, int defaultDurationTicks) {
        this.id = id;
        this.defaultDurationTicks = defaultDurationTicks;
    }

    public String id() {
        return id;
    }

    public int defaultDurationTicks() {
        return defaultDurationTicks;
    }

    public String displayName() {
        return switch (this) {
            case SLIME_RAIN -> "Дождь из слизней";
            case CHICKEN_RAIN -> "Куриный град";
            case QUIET_ZONE -> "Тихая зона";
            case STICKY_ZONE -> "Липкое поле";
            case GIANT_CHICKEN -> "Гигатник";
            case BLOOD_SKY -> "Кровавое небо";
        };
    }
}
