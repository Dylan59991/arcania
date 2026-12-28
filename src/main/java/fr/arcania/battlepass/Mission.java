package fr.arcania.battlepass;

import java.util.List;
import java.util.Objects;
import java.util.Set;

public record Mission(String id, String name_fr, String description_fr, Period category,
                      String mode, String difficulty, String icon, List<Goal> objectives,
                      int xp, List<String> requires, int weight, int timer_minutes, boolean secret) {
    public enum Period { daily, weekly, seasonal, legendary }

    public record Goal(String event, String target, int count) {
        public Goal {
            if (count < 1 || count > 1_000_000 || target == null || !target.contains(":")
                    || !Set.of("mine", "build", "craft", "smelt", "harvest", "kill", "night",
                    "bow", "fish", "breed", "tame", "eat", "trade", "brew", "travel",
                    "biome", "visit", "enchant").contains(event)) {
                throw new IllegalArgumentException("Objectif invalide " + event + "/" + target);
            }
        }

        public String key() { return event + "/" + target; }
    }

    public Mission {
        Objects.requireNonNull(category);
        objectives = List.copyOf(objectives);
        requires = List.copyOf(requires);
        if (!id.matches(category + "/[a-z0-9_./-]{1,120}") || xp < 1 || xp > 50_000
                || weight < 1 || weight > 10000 || name_fr.isBlank() || description_fr.isBlank()
                || icon.isBlank() || difficulty.isBlank() || objectives.isEmpty() || objectives.size() > 16
                || objectives.stream().map(Goal::key).distinct().count() != objectives.size()
                || !Set.of("single", "timed", "sequence", "combined").contains(mode)
                || timer_minutes < 0 || timer_minutes > 86400 || mode.equals("timed") != (timer_minutes > 0)) {
            throw new IllegalArgumentException("Mission invalide " + id);
        }
    }

    String theme() {
        int split = name_fr.indexOf(" — ");
        return split < 0 ? name_fr : name_fr.substring(0, split);
    }
}
