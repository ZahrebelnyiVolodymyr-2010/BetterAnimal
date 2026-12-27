package com.lotoi.betteranimal.goose;

import net.minecraft.util.RandomSource;

public class GooseDataTypes {

    public enum GooseColor {
        GRAY("gray", "Серый"),
        WHITE("white", "Белый");

        private final String id;
        private final String displayName;

        GooseColor(String id, String displayName) {
            this.id = id;
            this.displayName = displayName;
        }

        public String getId() { return this.id; }
        public String getDisplayName() { return this.displayName; }

        public static GooseColor byId(String id) {
            for (GooseColor c : values()) {
                if (c.id.equals(id)) return c;
            }
            return GRAY;
        }

        public static GooseColor getRandom(RandomSource random) {
            return random.nextBoolean() ? GRAY : WHITE;
        }
    }

    public enum GooseGender {
        MALE("male", "Гусак"),
        FEMALE("female", "Гусыня");

        private final String id;
        private final String displayName;

        GooseGender(String id, String displayName) {
            this.id = id;
            this.displayName = displayName;
        }

        public String getId() { return this.id; }
        public String getDisplayName() { return this.displayName; }

        public static GooseGender byId(String id) {
            for (GooseGender g : values()) {
                if (g.id.equals(id)) return g;
            }
            return FEMALE;
        }

        public static GooseGender getRandom(RandomSource random) {
            return random.nextInt(100) < 35 ? MALE : FEMALE;
        }
    }

    public enum GooseStage {
        NEWBORN(1, "Новорождённый гусёнок", 0, 10),
        GOSLING(2, "Подрастающий гусёнок", 10, 30),
        JUVENILE(3, "Молодой гусь", 30, 75),
        ADULT(4, "Взрослый гусь", 75, 550),
        ELDER(5, "Старый гусь", 550, 800);

        private final int id;
        private final String displayName;
        private final int minDay;
        private final int maxDay;

        GooseStage(int id, String displayName, int minDay, int maxDay) {
            this.id = id;
            this.displayName = displayName;
            this.minDay = minDay;
            this.maxDay = maxDay;
        }

        public int getId() { return this.id; }
        public String getDisplayName() { return this.displayName; }
        public int getMinDay() { return this.minDay; }
        public int getMaxDay() { return this.maxDay; }

        public static GooseStage fromAgeDays(int days) {
            if (days < 10) return NEWBORN;
            if (days < 30) return GOSLING;
            if (days < 75) return JUVENILE;
            if (days < 550) return ADULT;
            return ELDER;
        }
    }
}
