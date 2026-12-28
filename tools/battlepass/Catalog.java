import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

/** Source éditoriale V2. Exécution hors jeu avec le seul JDK 17. */
public final class Catalog {
    enum Period {
        DAILY(1, 5, 24), WEEKLY(7, 7, 14), SEASONAL(60, 10, 10), LEGENDARY(15, 3, 2);
        final int days, active, perTheme;

        Period(int days, int active, int perTheme) {
            this.days = days;
            this.active = active;
            this.perTheme = perTheme;
        }

        String key() {
            return name().toLowerCase(Locale.ROOT);
        }
    }

    enum Difficulty {
        EASY("Facile", 1000), NORMAL("Normal", 1800), INTERMEDIATE("Intermédiaire", 4000),
        HARD("Difficile", 7000), EXPERT("Expert", 14000), LEGENDARY("Légendaire", 26000),
        MYTHIC("Mythique", 40000);

        final String label;
        final int xp;

        Difficulty(String label, int xp) {
            this.label = label;
            this.xp = xp;
        }
    }

    record Objective(String event, String target, int count, String label) {
        static Objective parse(String field) {
            String[] parts = field.split("[:=]", 4);
            return new Objective(parts[0], parts[1], Integer.parseInt(parts[2]), parts[3]);
        }

        String key() {
            return event + ":" + target;
        }

        String verb() {
            return switch (event) {
                case "mine" -> "Extraire";
                case "craft" -> "Fabriquer";
                case "build" -> "Placer";
                case "kill" -> "Vaincre";
                case "night" -> "Vaincre de nuit";
                case "bow" -> "Vaincre à l’arc";
                case "harvest" -> "Récolter à maturité";
                case "breed" -> "Reproduire";
                case "fish" -> "Pêcher";
                case "tame" -> "Apprivoiser";
                case "smelt" -> "Cuire";
                case "brew" -> "Préparer";
                case "eat" -> "Consommer";
                case "travel" -> "Parcourir";
                case "visit", "biome" -> "Visiter";
                case "trade" -> "Obtenir par commerce";
                case "enchant" -> "Enchanter";
                default -> throw new IllegalArgumentException(event);
            };
        }

        Objective scale(int factor) {
            boolean fixed = Set.of("visit", "biome", "tame", "enchant").contains(event)
                    || Set.of("wither", "ender_dragon", "shulker", "end_rod").contains(target)
                    || count == 1;
            return new Objective(event, target, fixed ? count : count * factor, label);
        }

        String json() {
            return """
                    {"event":"%s","target":"minecraft:%s","count":%d,"label_fr":"%s"}"""
                    .formatted(event, target, count, label);
        }
    }

    record Mission(String id, Period period, String theme, String requirement, String mode,
                   Difficulty difficulty, int minutes, int weight, List<Objective> objectives) {
        String signature() {
            return objectives.stream().map(Objective::key).sorted().collect(Collectors.joining(","));
        }

        String description() {
            return objectives.stream().map(o -> o.verb() + " · " + o.label + " × " + o.count)
                    .collect(Collectors.joining(mode.equals("sequence") ? " → " : " + "))
                    + (minutes == 0 ? "" : " en " + minutes + " min");
        }

        String title() {
            return theme + " — " + objectives.stream().map(Objective::label)
                    .collect(Collectors.joining(" · "));
        }

        String json() {
            String icon = switch (period) {
                case DAILY -> "clock";
                case WEEKLY -> "compass";
                case SEASONAL -> "book";
                case LEGENDARY -> "nether_star";
            };
            return """
                {"id":"%s","name_fr":"%s","description_fr":"%s","category":"%s","mode":"%s","difficulty":"%s","icon":"minecraft:%s","objectives":[%s],"xp":%d,"requires":["%s"],"eligibility":"all_targets_accessible","weight":%d,"availability_days":%d,"timer_minutes":%d,"validation":"server_confirmed","abuse_policy":"unique_action_by_source","secret":%s}"""
                .formatted(id, title(), description(), period.key(), mode, difficulty.label, icon,
                        objectives.stream().map(Objective::json).collect(Collectors.joining(",")),
                        difficulty.xp, requirement, weight, period.days, minutes,
                        period == Period.LEGENDARY && objectives.get(0).event.equals("visit"));
        }
    }

    private static List<Objective> select(List<Objective> pool, int mask, int multiplier) {
        List<Objective> selected = new ArrayList<>();
        for (int i = 0; i < pool.size(); i++) {
            if ((mask & (1 << i)) != 0) selected.add(pool.get(i).scale(multiplier));
        }
        return List.copyOf(selected);
    }

    private static List<Integer> masks(int size) {
        List<Integer> result = new ArrayList<>();
        for (int mask = 1; mask < 64; mask++) {
            if (Integer.bitCount(mask) == size) result.add(mask);
        }
        // Alterner les objectifs dominants au sein du thème.
        result.sort(Comparator.comparingInt(mask -> mask * 37 % 64));
        return result;
    }

    private static List<Integer> combinations(Period period) {
        List<Integer> result = new ArrayList<>();
        switch (period) {
            case DAILY -> {
                result.addAll(masks(1));
                result.addAll(masks(2));
                result.addAll(masks(3).subList(0, 3));
            }
            case WEEKLY -> result.addAll(masks(3).subList(3, 17));
            case SEASONAL -> result.addAll(masks(4).subList(0, 10));
            case LEGENDARY -> result.addAll(List.of(31, 61));
        }
        return result;
    }

    static List<Mission> load(Path source) throws IOException {
        List<Mission> missions = new ArrayList<>();
        Set<String> signatures = new HashSet<>();
        Set<String> ids = new HashSet<>();
        for (String line : Files.readAllLines(source, StandardCharsets.UTF_8)) {
            if (line.startsWith("#")) continue;
            if (line.contains("\"") || line.contains("\\") || line.chars().anyMatch(Character::isISOControl))
                throw new IllegalArgumentException("Caractère non pris en charge : " + line);
            String[] fields = line.split(";");
            if (fields.length != 8) throw new IllegalArgumentException(line);
            String gate = fields[1];
            boolean boss = gate.equals("wither") || gate.equals("dragon");
            for (Period p : Period.values()) {
                List<Objective> pool = new ArrayList<>();
                for (int i = 2; i < fields.length; i++) pool.add(Objective.parse(fields[i]));
                if (boss && (p == Period.DAILY || p == Period.WEEKLY)) {
                    pool.set(0, Objective.parse(gate.equals("dragon")
                            ? "craft:purpur_slab:6=Dalle de purpur" : "mine:soul_soil:6=Terre des âmes"));
                }
                List<Integer> choices = combinations(p);
                if (choices.size() != p.perTheme) throw new IllegalStateException(p.key());
                for (int mask : choices) {
                    int multiplier = switch (p) {
                        case DAILY -> 1;
                        case WEEKLY -> 3;
                        case SEASONAL -> 8;
                        case LEGENDARY -> 6;
                    };
                    List<Objective> goals = select(pool, mask, multiplier);
                    String first = goals.get(0).event;
                    boolean timed = goals.size() == 1 && gate.equals("basic")
                            && Set.of("mine", "build").contains(first);
                    String mode = timed ? "timed" : goals.size() == 1 ? "single"
                            : goals.size() >= 3 && first.equals("mine") ? "sequence" : "combined";
                    boolean advanced = boss || Set.of("end", "end_city", "fortress").contains(gate);
                    Difficulty difficulty = switch (p) {
                        case DAILY -> advanced ? Difficulty.INTERMEDIATE :
                                goals.size() == 1 && !timed ? Difficulty.EASY : Difficulty.NORMAL;
                        case WEEKLY -> advanced ? Difficulty.EXPERT : Difficulty.HARD;
                        case SEASONAL -> advanced ? Difficulty.LEGENDARY : Difficulty.EXPERT;
                        case LEGENDARY -> advanced ? Difficulty.MYTHIC : Difficulty.LEGENDARY;
                    };
                    String id = p.key() + "/" + gate + "_" + pool.get(0).event + "_" + pool.get(0).target + "_" + mask;
                    Mission mission = new Mission(id, p, fields[0], gate, mode, difficulty,
                            timed ? 30 : 0, advanced ? 2 : 5, goals);
                    if (!ids.add(id) || !signatures.add(mission.signature())
                            || goals.stream().anyMatch(g -> g.count <= 0))
                        throw new IllegalStateException(id + " " + mission.signature());
                    missions.add(mission);
                }
            }
        }
        if (missions.size() != 2500) throw new IllegalStateException("Effectif " + missions.size());
        return List.copyOf(missions);
    }

    public static void main(String[] args) throws IOException {
        List<Mission> missions = load(Path.of("tools/battlepass/themes.tsv"));
        Path out = Path.of(args[0]);
        Files.createDirectories(out.resolve("data"));
        for (Period p : Period.values()) {
            List<Mission> rows = missions.stream().filter(m -> m.period == p).toList();
            String data = rows.stream().map(Mission::json).collect(Collectors.joining(",\n", "[\n", "\n]\n"));
            Files.writeString(out.resolve("data/" + p.key() + ".json"), data);
            StringBuilder table = new StringBuilder("# " + p.key() + " · " + rows.size()
                    + " définitions candidates\n\nID | Nom | Objectifs | Accès | Difficulté | XP\n---|---|---|---|---|---\n");
            for (Mission m : rows) {
                table.append(String.join(" | ", m.id, m.title(), m.description(), m.requirement,
                        m.difficulty.label, Integer.toString(m.difficulty.xp))).append('\n');
            }
            Files.writeString(out.resolve(p.key() + ".md"), table);
            System.out.println(p.key() + " " + rows.size());
        }
    }
}
