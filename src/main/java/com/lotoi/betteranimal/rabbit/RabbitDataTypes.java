package com.lotoi.betteranimal.rabbit;

import net.minecraft.util.RandomSource;

public class RabbitDataTypes {

    public enum Species {
        GIANT("giant", 1.35f, 4),
        EUROPEAN("european", 1.0f, 2),
        HARE("hare", 1.15f, 2);

        private final String id;
        private final float scale;
        private final int meatDropCount;

        Species(String id, float scale, int meatDropCount) {
            this.id = id;
            this.scale = scale;
            this.meatDropCount = meatDropCount;
        }

        public String getId() {
            return id;
        }

        public float getScale() {
            return scale;
        }

        public int getMeatDropCount() {
            return meatDropCount;
        }

        public static Species byId(String id) {
            for (Species s : values()) {
                if (s.id.equals(id)) return s;
            }
            return EUROPEAN;
        }
    }

    public enum CoatColor {
        WHITE("white"),   // Белый (с красными ушами у кроликов, зимний у зайцев)
        BLACK("black"),   // Чёрный
        GRAY("gray"),     // Серый
        BROWN("brown");   // Коричневый

        private final String id;

        CoatColor(String id) {
            this.id = id;
        }

        public String getId() {
            return id;
        }

        public static CoatColor byId(String id) {
            for (CoatColor c : values()) {
                if (c.id.equals(id)) return c;
            }
            return GRAY;
        }

        public static CoatColor getRandomForSpecies(Species species, boolean isSnowyBiome, RandomSource random) {
            if (species == Species.HARE) {
                if (isSnowyBiome) {
                    return WHITE;
                }
                return random.nextBoolean() ? GRAY : BROWN;
            } else if (species == Species.GIANT) {
                int pick = random.nextInt(3);
                return switch (pick) {
                    case 0 -> WHITE;
                    case 1 -> BLACK;
                    default -> GRAY;
                };
            } else {
                int pick = random.nextInt(4);
                return switch (pick) {
                    case 0 -> WHITE;
                    case 1 -> BLACK;
                    case 2 -> GRAY;
                    default -> BROWN;
                };
            }
        }
    }

    public enum Temperament {
        DISTRUSTFUL("distrustful", 0.5f), // Недоверчивый (привязанность растёт в 2 раза медленнее)
        TRUSTING("trusting", 1.6f),       // Доверчивый (привязанность растёт быстрее)
        CURIOUS("curious", 1.0f);         // Любопытный (средняя скорость, но смелее подходит к еде и игроку)

        private final String id;
        private final float bondingMultiplier;

        Temperament(String id, float bondingMultiplier) {
            this.id = id;
            this.bondingMultiplier = bondingMultiplier;
        }

        public String getId() {
            return id;
        }

        public float getBondingMultiplier() {
            return bondingMultiplier;
        }

        public static Temperament byId(String id) {
            for (Temperament t : values()) {
                if (t.id.equals(id)) return t;
            }
            return CURIOUS;
        }

        public static Temperament getRandom(RandomSource random) {
            Temperament[] values = values();
            return values[random.nextInt(values.length)];
        }
    }

    public enum Gender {
        MALE("male"),
        FEMALE("female");

        private final String id;

        Gender(String id) {
            this.id = id;
        }

        public String getId() {
            return id;
        }

        public static Gender byId(String id) {
            return "male".equals(id) ? MALE : FEMALE;
        }

        public static Gender getRandom(RandomSource random) {
            return random.nextBoolean() ? MALE : FEMALE;
        }
    }
}
