import java.nio.file.Path;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

public final class SeasonStudy {
    static void check(boolean value, String message) {
        if (!value) throw new AssertionError(message);
    }

    static int cost(int tier) {
        if (tier < 1 || tier > 100) throw new IllegalArgumentException("Palier hors limites");
        return 1000 + (int) Math.round(49000 * Math.pow((tier - 1) / 99.0, 7));
    }

    static void verify(Rotation selector, List<Catalog.Mission> catalog) {
        Instant origin = Instant.parse("2026-01-01T04:30:00Z");
        for (Catalog.Period p : Catalog.Period.values()) {
            for (int day = 0; day < 180; day++) {
                Instant now = origin.plus(day, ChronoUnit.DAYS);
                Rotation.Window w = Rotation.window(origin, now, 60, p.days);
                check(w.start().equals(origin.plus(day - day % 60 % p.days, ChronoUnit.DAYS)), "Début");
                check(w.end().equals(origin.plus(Math.min(day - day % 60 % p.days + p.days,
                        (day / 60 + 1) * 60), ChronoUnit.DAYS)), "Fin");
                check(w.equals(Rotation.window(origin, w.end().minusNanos(1), 60, p.days)), "Frontière");
            }
            Catalog.Mission only = catalog.stream().filter(m -> m.period() == p).findFirst().orElseThrow();
            Random rng = new Random(37);
            var limited = selector.select(p, 25, only::equals, List.of(), Set.of(only.id()), Set.of(), rng);
            check(limited.equals(List.of(only)), "Prérequis de repli");
            check(selector.select(p, 25, only::equals, limited, Set.of(), Set.of(), rng).isEmpty(), "Doublon");
        }
        var daily = Catalog.Period.DAILY;
        var a = selector.select(daily, 5, m -> true, List.of(), Set.of(), Set.of(), new Random(1));
        var b = selector.select(daily, 5, m -> true, List.of(), Set.of(), Set.of(), new Random(2));
        check(!a.equals(b), "Tirages individuels");
        var light = catalog.stream().filter(m -> m.period() == daily && m.weight() == 2).findFirst().orElseThrow();
        var heavy = catalog.get(0);
        Rotation pair = new Rotation(List.of(light, heavy));
        Random rng = new Random(21);
        int wins = 0;
        for (int i = 0; i < 10000; i++)
            if (pair.select(daily, 1, m -> true, List.of(), Set.of(), Set.of(), rng).contains(heavy)) wins++;
        check(wins > 6800 && wins < 7500, "Pondération 5:2");
        System.out.println("Poids 5 contre 2 : " + wins + "/10000");
    }

    static int[] season(Rotation selector, int seed, long[] totals) {
        Random random = new Random(seed);
        Set<String> seen = new HashSet<>();
        List<Catalog.Mission> active = new ArrayList<>();
        int[] xp = new int[60];
        for (int day = 0; day < 60; day++) {
            Set<String> expired = new HashSet<>();
            int today = day;
            active.removeIf(m -> today % m.period().days == 0 && expired.add(m.id()));
            for (Catalog.Period p : Catalog.Period.values()) {
                if (day % p.days != 0) continue;
                var selection = selector.select(p, p.active, m -> true, active, expired, seen, random);
                int days = Math.min(60 - day, p.days);
                for (var m : selection) {
                    check(!expired.contains(m.id()), "Répétition immédiate");
                    seen.add(m.id());
                    active.add(m);
                    totals[p.ordinal()] += m.difficulty().xp;
                    // Pour l'étude seulement, distribuer le potentiel XP sur les jours de la fenêtre.
                    for (int d = 0; d < days; d++)
                        xp[day + d] += m.difficulty().xp / days + (d < m.difficulty().xp % days ? 1 : 0);
                }
            }
            check(active.size() == 25 && new HashSet<>(active).size() == 25, "Effectif actif");
        }
        return xp;
    }

    public static void main(String[] args) throws Exception {
        var catalog = Catalog.load(Path.of("tools/battlepass/themes.tsv"));
        Rotation selector = new Rotation(catalog);
        verify(selector, catalog);
        int required = 0;
        for (int tier = 1; tier <= 100; tier++) required += cost(tier);
        System.out.println("XP requise : " + required);
        for (int players : new int[]{1, 10, 50, 100}) {
            long[] totals = new long[4];
            int[] potential = new int[60];
            long start = System.nanoTime();
            for (int player = 0; player < players; player++) {
                int[] earned = season(selector, 157 + player, totals);
                for (int i = 0; i < 60; i++) potential[i] += earned[i];
            }
            System.out.printf("%d saisons, %.1f ms, XP par catégorie %s%n", players,
                    (System.nanoTime() - start) / 1e6, Arrays.toString(totals));
            for (int percent : new int[]{35, 55, 75, 100}) {
                long sum = 0;
                int day = 0;
                while (day < 60 && sum * percent < (long) required * players * 100)
                    sum += potential[day++];
                System.out.printf("%d%% : %d jours, %d XP%n", percent, day, sum * percent / (players * 100));
            }
        }
    }
}
