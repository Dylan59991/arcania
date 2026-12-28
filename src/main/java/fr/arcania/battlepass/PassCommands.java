package fr.arcania.battlepass;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.Arrays;

import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;

public final class PassCommands {
    private final PassServer server;

    public PassCommands(PassServer server) { this.server = server; }

    @SubscribeEvent public void register(RegisterCommandsEvent event) {
        var missions = literal("missions").executes(c -> list(c, null));
        for (Mission.Period p : Mission.Period.values())
            missions.then(literal(p.name()).executes(c -> list(c, p)));
        missions.then(literal("claim").then(argument("id", StringArgumentType.greedyString())
                .executes(c -> claim(c, StringArgumentType.getString(c, "id")))));
        var admin = literal("admin").requires(source -> source.hasPermission(2));
        var catalog = literal("mission");
        catalog.then(literal("count").executes(c -> message(c, server.library.all.size() + " missions")));
        catalog.then(literal("reload").executes(c -> reload(c, true)));
        catalog.then(literal("validate").executes(c -> reload(c, false)));
        catalog.then(literal("list").executes(c -> page(c, 1))
                .then(argument("page", IntegerArgumentType.integer(1, 100000))
                        .executes(c -> page(c, IntegerArgumentType.getInteger(c, "page")))));
        for (String action : new String[]{"inspect", "history", "debug"}) {
            catalog.then(literal(action).then(argument("joueur", EntityArgument.player()).executes(c -> {
                Profile profile = server.get(EntityArgument.getPlayer(c, "joueur"));
                if (profile == null) return 0;
                if (action.equals("history")) return message(c, String.join(", ",
                        profile.history.subList(Math.max(0, profile.history.size() - 10), profile.history.size())));
                return message(c, action.equals("inspect") ? profile.active.keySet().toString()
                        : "Schéma " + profile.schema + " · rotations " + profile.next);
            })));
        }
        admin.then(catalog);
        admin.then(literal("reload").executes(c -> reload(c, true)));
        for (String action : new String[]{"addxp", "removexp", "setlevel", "prestige"}) {
            admin.then(literal(action).then(argument("joueur", EntityArgument.player())
                    .then(argument("valeur", IntegerArgumentType.integer(0, 10000000))
                            .executes(c -> edit(c, action)))));
        }
        admin.then(literal("premium").then(argument("joueur", EntityArgument.player())
                .then(argument("actif", com.mojang.brigadier.arguments.BoolArgumentType.bool()).executes(c -> {
                    ServerPlayer player = EntityArgument.getPlayer(c, "joueur");
                    Profile profile = server.get(player);
                    if (profile == null) return 0;
                    profile.premium = com.mojang.brigadier.arguments.BoolArgumentType.getBool(c, "actif");
                    PassData.store(player, profile);
                    return message(c, "Premium : " + profile.premium);
                }))));
        event.getDispatcher().register(literal("pass").requires(s -> server.library != null)
                .executes(this::info).then(literal("info").executes(this::info))
                .then(missions).then(admin));
    }

    private int edit(CommandContext<CommandSourceStack> c, String action) throws CommandSyntaxException {
        ServerPlayer target = EntityArgument.getPlayer(c, "joueur");
        Profile profile = server.get(target);
        if (profile == null) return 0;
        int n = IntegerArgumentType.getInteger(c, "valeur");
        Season season = server.library.season;
        if (action.equals("setlevel") && n > season.costs().size()) return 0;
        profile.xp = switch (action) {
            case "addxp" -> Math.addExact(profile.xp, n);
            case "removexp" -> Math.max(0, profile.xp - n);
            case "setlevel" -> season.threshold(n);
            case "prestige" -> season.threshold(season.costs().size()) + (long) n * season.prestigeCost();
            default -> throw new IllegalArgumentException(action);
        };
        PassData.store(target, profile);
        c.getSource().sendSuccess(() -> Component.literal(target.getScoreboardName() + " · Pass "
                + profile.xp + " XP"), true);
        return 1;
    }

    private int page(CommandContext<CommandSourceStack> c, int page) {
        var keys = server.library.all.keySet();
        long offset = (page - 1L) * 10;
        if (offset >= keys.size()) return 0;
        return message(c, page + "/" + (keys.size() + 9) / 10 + "\n"
                + String.join("\n", keys.stream().skip(offset).limit(10).toList()));
    }

    private int reload(CommandContext<CommandSourceStack> c, boolean apply) {
        try {
            if (apply) server.reload(c.getSource().getServer());
            else PassData.load(c.getSource().getServer());
            return message(c, apply ? "Pass rechargé" : "Catalogue valide");
        } catch (Exception failure) {
            c.getSource().sendFailure(Component.literal("Catalogue refusé : " + failure.getMessage()));
            return 0;
        }
    }

    private static int message(CommandContext<CommandSourceStack> c, String message) {
        c.getSource().sendSuccess(() -> Component.literal(message), false);
        return 1;
    }

    private int info(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        Profile profile = server.get(c.getSource().getPlayerOrException());
        if (profile == null) return 0;
        Season season = server.library.season;
        return message(c, season.name() + " · Palier " + season.level(profile.xp) + "/" + season.costs().size()
                + " · " + profile.xp + " XP · Prestige " + season.prestige(profile.xp) + " · "
                + profile.coins + " pièces · /pass missions");
    }

    private int list(CommandContext<CommandSourceStack> c, Mission.Period filter) throws CommandSyntaxException {
        ServerPlayer player = c.getSource().getPlayerOrException();
        Profile profile = server.get(player);
        if (profile == null) return 0;
        int count = 0;
        for (Assignment a : profile.active.values()) {
            Mission m = a.mission;
            if (filter != null && m.category() != filter) continue;
            count++;
            if (m.secret() && Arrays.stream(a.progress).sum() == 0) {
                player.sendSystemMessage(Component.literal("✦ Mission secrète"));
                continue;
            }
            var line = Component.literal(m.category() + " · " + m.description_fr() + " "
                    + Arrays.toString(a.progress) + " · " + m.xp() + " XP · "
                    + Math.max(0, a.expires - PassServer.now()) + " s");
            if (a.claimed) line.append(" ✓");
            else if (a.complete()) line.append(Component.literal(" [Récupérer]").withStyle(style ->
                    style.withColor(0x66ff99).withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND,
                            "/pass missions claim " + m.id()))));
            player.sendSystemMessage(line);
        }
        return message(c, count + " missions attribuées");
    }

    private int claim(CommandContext<CommandSourceStack> c, String id) throws CommandSyntaxException {
        ServerPlayer player = c.getSource().getPlayerOrException();
        Profile profile = server.get(player);
        if (profile == null || !profile.claim(id)) return 0;
        PassData.store(player, profile);
        return info(c);
    }
}
