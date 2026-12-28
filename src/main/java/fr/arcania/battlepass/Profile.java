package fr.arcania.battlepass;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.random.RandomGenerator;

/** État individuel, manipulé exclusivement sur le thread du serveur. */
public final class Profile {
    record Archive(long start, long xp, int level, long prestige, boolean premium, int completions) {}
    int schema = 1;
    long seasonStart = -1;
    long lastTime;
    long xp;
    long careerXp;
    long coins;
    int completions;
    boolean premium;
    final Map<String, Long> next = new HashMap<>();
    final Map<String, Assignment> active = new LinkedHashMap<>();
    final List<String> history = new ArrayList<>();
    final Set<String> seen = new HashSet<>();
    final Map<String, Long> statistics = new HashMap<>();
    final List<Archive> archives = new ArrayList<>();
    final Set<String> access = new HashSet<>();
    final Set<String> collected = new HashSet<>();
    final transient Map<String, Integer> distance = new HashMap<>();
    private transient Map<String, List<Assignment>> index;

    private void indexGoals() {
        index = new HashMap<>();
        for (Assignment a : active.values()) {
            if (a.complete()) continue;
            for (Mission.Goal goal : a.mission.objectives())
                index.computeIfAbsent(goal.key(), k -> new ArrayList<>()).add(a);
        }
    }

    boolean interested(String key) {
        if (index == null) indexGoals();
        return index.containsKey(key);
    }

    List<Assignment> record(String key, int amount, long now) {
        if (!interested(key)) return List.of();
        List<Assignment> updated = new ArrayList<>();
        for (Assignment a : index.get(key)) {
            if (!a.record(key, amount, Math.max(now, lastTime))) continue;
            updated.add(a);
            if (a.complete()) {
                completions++;
                statistics.merge("category/" + a.mission.category(), 1L, Long::sum);
                statistics.merge("difficulty/" + a.mission.difficulty(), 1L, Long::sum);
            }
        }
        if (!updated.isEmpty()) lastTime = Math.max(lastTime, now);
        return updated;
    }

    boolean claim(String id) {
        Assignment a = active.get(id);
        if (a == null || !a.complete() || a.claimed) return false;
        int reward = a.mission.xp();
        long newXp = Math.addExact(xp, reward);
        long total = Math.addExact(careerXp, reward);
        long balance = Math.addExact(coins, Math.max(1, reward / 100));
        xp = newXp;
        careerXp = total;
        coins = balance;
        a.claimed = true;
        statistics.merge("claimed", 1L, Long::sum);
        return true;
    }

    boolean purchase(Season season) {
        if (premium || coins < season.premiumPrice()) return false;
        coins -= season.premiumPrice();
        premium = true;
        return true;
    }

    void advance(Library library, long epoch, long clock, Set<String> gates, RandomGenerator random) {
        long now = Math.max(lastTime, Math.max(epoch, clock));
        lastTime = now;
        Season season = library.season;
        long start = season.window(epoch, now, Mission.Period.seasonal).start();
        boolean rollover = seasonStart != start;
        if (!rollover && next.size() == Mission.Period.values().length
                && next.values().stream().allMatch(end -> end > now)) return;

        // Les gains virtuels sont réglés dans le même profil avant l'archivage.
        for (Assignment a : List.copyOf(active.values())) {
            if (!rollover && now < a.expires) continue;
            claim(a.mission.id());
            history.add(a.mission.id());
            active.remove(a.mission.id());
        }
        if (history.size() > season.historyLimit())
            history.subList(0, history.size() - season.historyLimit()).clear();
        if (rollover) {
            if (seasonStart >= 0) archives.add(new Archive(seasonStart, xp, season.level(xp),
                    season.prestige(xp), premium, completions));
            xp = 0;
            completions = 0;
            premium = false;
            collected.clear();
            next.clear();
            seasonStart = start;
        }
        for (Mission.Period p : Mission.Period.values()) {
            if (next.getOrDefault(p.name(), -1L) > now) continue;
            Season.Window window = season.window(epoch, now, p);
            for (Mission m : library.draw(p, this, gates, window.end() - now, random)) {
                active.put(m.id(), new Assignment(m, now, window.end()));
                seen.add(m.id());
            }
            next.put(p.name(), window.end());
        }
        index = null;
    }
}
