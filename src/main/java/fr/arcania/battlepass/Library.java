package fr.arcania.battlepass;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.random.RandomGenerator;

public final class Library {
    final Season season;
    final Map<String, Mission> all = new LinkedHashMap<>();
    private final Map<Mission.Period, List<Mission>> categories = new EnumMap<>(Mission.Period.class);

    Library(Season season, Collection<Mission> definitions) {
        this.season = season;
        for (Mission.Period p : Mission.Period.values()) categories.put(p, new ArrayList<>());
        for (Mission m : definitions) {
            if (all.putIfAbsent(m.id(), m) != null) throw new IllegalArgumentException("Doublon " + m.id());
            categories.get(m.category()).add(m);
        }
    }

    private record Candidate(Mission mission, double rank) {}

    List<Mission> draw(Mission.Period period, Profile profile, Set<String> access,
                       long remaining, RandomGenerator random) {
        int count = season.rotations().get(period).limit();
        Set<String> recent = new HashSet<>(profile.history);
        Set<String> themes = new HashSet<>();
        for (Assignment a : profile.active.values()) themes.add(a.mission.theme());
        List<Candidate> pool = new ArrayList<>();
        int level = season.level(profile.xp);
        for (Mission m : categories.get(period)) {
            if (profile.active.containsKey(m.id()) || !access.containsAll(m.requires())) continue;
            if (remaining < Math.max(60L, m.timer_minutes() * 60L)) continue;
            double weight = m.weight() * (profile.seen.contains(m.id()) ? 1.0 : 2.0);
            if (level < 10 && m.xp() > 10_000) weight *= 0.6;
            if (remaining < Season.DAY) weight /= m.objectives().size();
            pool.add(new Candidate(m, -Math.log1p(-random.nextDouble()) / weight));
        }
        pool.sort(Comparator.comparingDouble(Candidate::rank));
        List<Mission> result = new ArrayList<>();
        Set<String> chosen = new HashSet<>();
        for (int pass = 0; pass < 4; pass++) {
            for (Candidate c : pool) {
                if (result.size() == count) return result;
                Mission m = c.mission();
                if (recent.contains(m.id()) != (pass >= 2)) continue;
                if (pass % 2 == 0 && themes.contains(m.theme())) continue;
                if (chosen.add(m.id())) {
                    themes.add(m.theme());
                    result.add(m);
                }
            }
        }
        return result;
    }
}
