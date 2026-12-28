import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import java.util.random.RandomGenerator;

/** Calcul indépendant du moteur de jeu. L'appelant fournit l'horloge et l'éligibilité serveur. */
public final class Rotation {
    public record Window(Instant start, Instant end) {
        public Window {
            if (!start.isBefore(end)) throw new IllegalArgumentException("Intervalle vide");
        }
    }

    public static Window window(Instant epoch, Instant now, int seasonDays, int intervalDays) {
        if (seasonDays < 1 || intervalDays < 1 || now.isBefore(epoch))
            throw new IllegalArgumentException("Calendrier invalide");
        long day = Duration.between(epoch, now).toDays();
        long season = day - day % seasonDays;
        long offset = (day - season) / intervalDays * intervalDays;
        return new Window(epoch.plus(Duration.ofDays(season + offset)),
                epoch.plus(Duration.ofDays(season + Math.min(seasonDays, offset + intervalDays))));
    }

    private record Draw(Catalog.Mission mission, double score) {}
    private final Map<Catalog.Period, List<Catalog.Mission>> index = new EnumMap<>(Catalog.Period.class);

    public Rotation(List<Catalog.Mission> catalog) {
        for (Catalog.Period p : Catalog.Period.values())
            index.put(p, catalog.stream().filter(m -> m.period() == p).toList());
    }

    /** Course exponentielle pondérée, sans remise, avec préférence pour des thèmes distincts. */
    public List<Catalog.Mission> select(Catalog.Period period, int limit, Predicate<Catalog.Mission> eligible,
            List<Catalog.Mission> active, Set<String> recent, Set<String> seen, RandomGenerator random) {
        if (limit < 0) throw new IllegalArgumentException("Limite négative");
        Set<String> used = new HashSet<>();
        Set<String> themes = new HashSet<>();
        for (Catalog.Mission m : active) {
            used.add(m.id());
            themes.add(m.theme());
        }
        List<Draw> candidates = new ArrayList<>();
        for (Catalog.Mission m : index.get(period)) {
            if (used.contains(m.id()) || !eligible.test(m)) continue;
            double weight = m.weight() * (seen.contains(m.id()) ? 1 : 2);
            if (weight <= 0) throw new IllegalArgumentException(m.id());
            candidates.add(new Draw(m, -Math.log1p(-random.nextDouble()) / weight));
        }
        candidates.sort(Comparator.comparingDouble(Draw::score));
        List<Catalog.Mission> result = new ArrayList<>();
        // Relâcher d'abord la diversité, puis la récence, jamais les prérequis.
        for (int pass = 0; pass < 4; pass++) {
            for (Draw draw : candidates) {
                if (result.size() == limit) return List.copyOf(result);
                Catalog.Mission m = draw.mission();
                if (recent.contains(m.id()) != (pass >= 2)) continue;
                if (pass % 2 == 0 && themes.contains(m.theme())) continue;
                if (used.add(m.id())) {
                    themes.add(m.theme());
                    result.add(m);
                }
            }
        }
        return List.copyOf(result);
    }
}
