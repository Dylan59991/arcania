package fr.arcania.battlepass;

import com.google.gson.Gson;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraftforge.registries.ForgeRegistries;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public final class PassData extends SavedData {
    private static final Gson JSON = new Gson();
    private static final String KEY = "arcania_pass";
    final long epoch;

    private PassData(long epoch) {
        this.epoch = epoch;
        setDirty();
    }

    static PassData world(MinecraftServer server, long now) {
        return server.overworld().getDataStorage().computeIfAbsent(tag -> {
            if (tag.getInt("schema") != 1 || !tag.contains("epoch"))
                throw new IllegalStateException("Calendrier Arcania incompatible");
            return new PassData(tag.getLong("epoch"));
        }, () -> new PassData(now), KEY);
    }

    @Override public CompoundTag save(CompoundTag tag) {
        tag.putInt("schema", 1);
        tag.putLong("epoch", epoch);
        return tag;
    }

    static Profile read(ServerPlayer player) {
        CompoundTag stored = player.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG);
        if (!stored.contains(KEY)) return new Profile();
        String data = new String(stored.getByteArray(KEY), StandardCharsets.UTF_8);
        var root = com.google.gson.JsonParser.parseString(data).getAsJsonObject();
        if (root.get("schema").getAsInt() != 1) throw new IllegalArgumentException("Schéma du Pass");
        Profile profile = JSON.fromJson(root, Profile.class);
        profile.active.forEach((id, a) -> {
            if (!id.equals(a.mission.id()) || a.progress.length != a.mission.objectives().size())
                throw new IllegalArgumentException("Attribution invalide " + id);
        });
        return profile;
    }

    static void store(ServerPlayer player, Profile profile) {
        CompoundTag data = player.getPersistentData();
        CompoundTag stored = data.getCompound(Player.PERSISTED_NBT_TAG);
        stored.putByteArray(KEY, JSON.toJson(profile).getBytes(StandardCharsets.UTF_8));
        data.put(Player.PERSISTED_NBT_TAG, stored);
    }

    static Library load(MinecraftServer server) throws IOException {
        var resources = server.getResourceManager();
        Season season;
        try (Reader reader = resources.getResourceOrThrow(
                ResourceLocation.fromNamespaceAndPath("arcania", "battlepass/season.json")).openAsReader()) {
            season = JSON.fromJson(reader, Season.class);
        }
        List<Mission> definitions = new ArrayList<>();
        var sources = resources.listResources("battlepass/missions", id ->
                id.getNamespace().equals("arcania") && id.getPath().endsWith(".json"));
        for (Resource file : sources.values()) {
            try (Reader reader = file.openAsReader()) {
                for (Mission m : JSON.fromJson(reader, Mission[].class)) {
                    validate(m, server);
                    definitions.add(m);
                }
            }
        }
        Library library = new Library(season, definitions);
        int[] minimum = {1200, 700, 500, 100};
        for (var period : Mission.Period.values()) {
            if (definitions.stream().filter(m -> m.category() == period).count() < minimum[period.ordinal()])
                throw new IllegalArgumentException("Catalogue incomplet " + period);
        }
        return library;
    }

    private static void validate(Mission m, MinecraftServer server) {
        if (!ForgeRegistries.ITEMS.containsKey(ResourceLocation.parse(m.icon())))
            throw new IllegalArgumentException("Icône " + m.id());
        for (var goal : m.objectives()) {
            ResourceLocation key = ResourceLocation.parse(goal.target());
            boolean valid = switch (goal.event()) {
                case "mine", "build", "harvest" -> ForgeRegistries.BLOCKS.containsKey(key);
                case "kill", "night", "bow", "breed", "tame" -> ForgeRegistries.ENTITY_TYPES.containsKey(key);
                case "brew" -> ForgeRegistries.POTIONS.containsKey(key);
                case "travel" -> net.minecraft.core.registries.BuiltInRegistries.CUSTOM_STAT.containsKey(key);
                case "visit" -> server.registryAccess().registryOrThrow(
                        net.minecraft.core.registries.Registries.STRUCTURE).containsKey(key);
                case "biome" -> server.registryAccess().registryOrThrow(
                        net.minecraft.core.registries.Registries.BIOME).containsKey(key);
                default -> ForgeRegistries.ITEMS.containsKey(key);
            };
            if (!valid) throw new IllegalArgumentException(m.id() + " : " + key);
        }
    }
}
