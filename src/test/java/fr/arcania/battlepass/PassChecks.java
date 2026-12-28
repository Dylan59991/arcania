package fr.arcania.battlepass;

import com.google.gson.Gson;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

public final class PassChecks {
    private static void verify(boolean condition, String reason) {
        if (!condition) throw new AssertionError(reason);
    }

    public static void main(String[] args) throws Exception {
        Gson gson = new Gson();
        Season season = gson.fromJson(Files.readString(Path.of(
                "src/main/resources/data/arcania/battlepass/season.json")), Season.class);
        List<Mission> definitions = new ArrayList<>();
        Set<String> gates = new HashSet<>();
        for (Mission.Period p : Mission.Period.values()) {
            Mission[] batch = gson.fromJson(Files.readString(Path.of(
                    "docs/battlepass/missions/data/" + p + ".json")), Mission[].class);
            definitions.addAll(Arrays.asList(batch));
            for (Mission m : batch) gates.addAll(m.requires());
        }
        Library library = new Library(season, definitions);
        verify(library.all.size() == 2500, "effectif");
        verify(season.threshold(100) == 731159 && season.level(731158) == 99
                && season.level(731159) == 100 && season.prestige(781159) == 1, "courbe");
        for (Mission m : definitions) {
            Assignment a = new Assignment(m, 1, 100000);
            if (m.mode().equals("sequence"))
                verify(!a.record(m.objectives().get(1).key(), 1, 3), "ordre");
            if (m.timer_minutes() > 0) {
                a.record(m.objectives().get(0).key(), 1, 2);
                if (!a.complete()) {
                    a.resetTimer(a.deadline);
                    verify(a.progress[0] == 0, "expiration chrono");
                }
            }
            for (var goal : m.objectives()) a.record(goal.key(), goal.count(), 99999);
            verify(a.complete() && !a.record(m.objectives().get(0).key(), 1, 99999), m.id());
            verify(!new Assignment(m, 1, 10).record(m.objectives().get(0).key(), 1, 10), "expiration");
        }
        Profile profile = new Profile();
        Random random = new Random(100);
        profile.advance(library, 0, 0, gates, random);
        verify(profile.active.size() == 25, "limite");
        Assignment first = profile.active.values().iterator().next();
        Mission mission = first.mission;
        for (var goal : mission.objectives()) profile.record(goal.key(), goal.count(), 5);
        verify(profile.claim(mission.id()) && !profile.claim(mission.id()), "double gain");
        Profile saved = gson.fromJson(gson.toJson(profile), Profile.class);
        saved.advance(library, 0, 20, gates, random);
        verify(saved.active.keySet().equals(profile.active.keySet())
                && !saved.claim(mission.id()) && saved.xp == mission.xp(), "reconnexion");
        saved.advance(library, 0, 86400, gates, random);
        verify(!saved.active.containsKey(mission.id()) && saved.active.size() == 25, "rotation");
        verify(!saved.purchase(season), "solde insuffisant");
        saved.coins = 3000;
        verify(saved.purchase(season) && !saved.purchase(season) && saved.coins == 500, "achat");
        saved.advance(library, 0, 121 * Season.DAY, gates, random);
        verify(saved.archives.size() == 1 && saved.archives.get(0).premium() && !saved.premium
                && saved.coins == 500 && saved.xp == 0, "archivage hors ligne");
        saved.advance(library, 0, 0, gates, random);
        verify(saved.seasonStart == 120 * Season.DAY, "retour horloge");
        Profile restricted = new Profile();
        restricted.advance(library, 0, 0, Set.of(), random);
        verify(restricted.active.isEmpty(), "prérequis");
        System.out.println("PassChecks OK : 2500 définitions, progression, sauvegarde JSON, rotations et achats.");
    }
}
