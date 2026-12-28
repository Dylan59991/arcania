package fr.arcania.battlepass;

import java.util.List;
import java.util.Map;

public record Season(String name, int days, List<Integer> costs, int prestigeCost, int premiumPrice,
                     int historyLimit, Map<Mission.Period, Rule> rotations) {
    public static final long DAY = 86400L;
    public record Rule(int limit, int days) {
        public Rule {
            if (limit < 0 || limit > 50 || days < 1 || days > 3650)
                throw new IllegalArgumentException("Rotation invalide");
        }
    }
    public record Window(long start, long end) {}

    public Season {
        costs = List.copyOf(costs);
        rotations = Map.copyOf(rotations);
        if (name.isBlank() || days < 1 || days > 3650 || costs.isEmpty() || costs.size() > 500
                || costs.stream().anyMatch(x -> x < 1000 || x > 50000)
                || prestigeCost < 1 || premiumPrice < 1 || historyLimit < 0 || historyLimit > 2500
                || rotations.size() != Mission.Period.values().length
                || rotations.get(Mission.Period.seasonal).days() != days)
            throw new IllegalArgumentException("Saison invalide");
    }

    public Window window(long origin, long now, Mission.Period category) {
        if (now < origin) throw new IllegalArgumentException("Saison future");
        long start = origin + (now - origin) / (DAY * days) * (DAY * days);
        long step = DAY * rotations.get(category).days();
        long from = start + (now - start) / step * step;
        return new Window(from, Math.min(from + step, start + DAY * days));
    }

    public int level(long xp) {
        int tier = 0;
        for (int cost : costs) {
            if (xp < cost) break;
            xp -= cost;
            tier++;
        }
        return tier;
    }

    public long threshold(int tier) {
        return costs.subList(0, tier).stream().mapToLong(Integer::longValue).sum();
    }

    public long prestige(long xp) {
        return Math.max(0, xp - threshold(costs.size())) / prestigeCost;
    }
}
