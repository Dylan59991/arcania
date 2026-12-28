package fr.arcania.battlepass;

import com.mojang.logging.LogUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.item.Items;
import net.minecraft.stats.Stats;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.io.IOException;
import java.time.Instant;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.random.RandomGenerator;

public final class PassServer {
    private static final org.slf4j.Logger LOG = LogUtils.getLogger();
    private final Map<UUID, Profile> profiles = new HashMap<>();
    private final RandomGenerator random = new java.util.Random();
    private long epoch;
    Library library;

    public void reload(MinecraftServer server) throws IOException {
        Library candidate = PassData.load(server);
        library = candidate;
        LOG.info("Arcania: {} missions chargées", library.all.size());
    }

    @SubscribeEvent public void start(ServerStartedEvent event) {
        try {
            epoch = PassData.world(event.getServer(), now()).epoch;
            reload(event.getServer());
        } catch (Exception failure) {
            LOG.error("Pass désactivé : chargement impossible", failure);
        }
    }

    @SubscribeEvent public void stop(ServerStoppedEvent event) {
        profiles.clear();
        library = null;
    }

    static long now() { return Instant.now().getEpochSecond(); }

    @SubscribeEvent public void login(PlayerEvent.PlayerLoggedInEvent event) {
        if (library == null || !(event.getEntity() instanceof ServerPlayer player) || player instanceof FakePlayer)
            return;
        try {
            Profile profile = PassData.read(player);
            update(player, profile);
            profiles.put(player.getUUID(), profile);
        } catch (RuntimeException failure) {
            LOG.error("Profil Arcania conservé hors ligne : {}", player.getUUID(), failure);
        }
    }

    @SubscribeEvent public void logout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) profiles.remove(player.getUUID());
    }

    @SubscribeEvent public void tick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)
                || player.tickCount % 20 != 0) return;
        Profile profile = get(player);
        if (profile == null) return;
        if (player.isAlive() && !player.isSpectator() && !player.isCreative())
            Gameplay.explore(this, player, profile);
        for (Assignment a : profile.active.values()) a.resetTimer(now());
    }

    Profile get(ServerPlayer player) {
        Profile profile = profiles.get(player.getUUID());
        long clock = now();
        if (profile != null && profile.next.values().stream().anyMatch(end -> end <= clock))
            update(player, profile);
        return profile;
    }

    private void update(ServerPlayer player, Profile profile) {
        Set<String> gates = new HashSet<>(profile.access);
        gates.add("basic");
        if (gates.contains("river") || gates.contains("ocean")) gates.add("water");
        String biome = player.level().getBiome(player.blockPosition()).unwrapKey()
                .map(k -> k.location().getPath()).orElse("");
        gates.add(biome);
        var inventory = player.getInventory();
        if (inventory.contains(new net.minecraft.world.item.ItemStack(Items.BOW))) gates.add("archery");
        if (player.getStats().getValue(Stats.CUSTOM.get(Stats.TRADED_WITH_VILLAGER)) > 0) gates.add("village");
        if (player.getStats().getValue(Stats.CUSTOM.get(Stats.INTERACT_WITH_BREWINGSTAND)) > 0) gates.add("alchemy");
        if (player.getStats().getValue(Stats.CUSTOM.get(Stats.ENCHANT_ITEM)) > 0) gates.add("enchant");
        if (player.getStats().getValue(Stats.CUSTOM.get(Stats.ANIMALS_BRED)) > 0) gates.add("farm");
        if (player.getStats().getValue(Stats.CUSTOM.get(Stats.HORSE_ONE_CM)) > 0) gates.add("ranch");
        if (player.getStats().getValue(Stats.ITEM_PICKED_UP.get(Items.IRON_INGOT)) > 0) gates.add("iron");
        if (player.getStats().getValue(Stats.ITEM_PICKED_UP.get(Items.REDSTONE)) > 0) gates.add("redstone");
        if (player.getStats().getValue(Stats.ITEM_PICKED_UP.get(Items.AMETHYST_SHARD)) > 0) gates.add("geode");
        if (gates.containsAll(Set.of("plains", "river", "forest"))) gates.add("explore");
        if (gates.contains("end") && gates.contains("enchant")
                && player.getStats().getValue(Stats.ITEM_PICKED_UP.get(Items.ELYTRA)) > 0) gates.add("dragon");
        if (gates.contains("fortress") && gates.contains("enchant")
                && player.getStats().getValue(Stats.ITEM_PICKED_UP.get(Items.WITHER_SKELETON_SKULL)) > 0)
            gates.add("wither");
        if (player.level().getDifficulty() != Difficulty.PEACEFUL) gates.add("hostile");
        else gates.removeAll(Set.of("hostile", "archery", "desert", "outpost", "ocean", "snow",
                "nether", "crimson", "warped", "delta", "fortress", "end_city", "dragon", "wither"));
        profile.advance(library, epoch, now(), gates, random);
        PassData.store(player, profile);
    }

    void signal(ServerPlayer player, String event, String target, int amount) {
        if (player.isCreative() || player.isSpectator() || player instanceof FakePlayer || amount <= 0) return;
        Profile profile = profiles.get(player.getUUID());
        if (profile == null) return;
        var changes = profile.record(event + "/" + target, amount, now());
        if (changes.isEmpty()) return;
        PassData.store(player, profile);
        for (Assignment a : changes) {
            if (a.complete()) player.sendSystemMessage(Component.literal("✦ Mission terminée : "
                    + a.mission.name_fr() + " · +" + a.mission.xp() + " XP disponibles"));
            else if (a.tracked) player.displayClientMessage(Component.literal(a.mission.name_fr()
                    + " " + java.util.Arrays.toString(a.progress)), true);
        }
    }
}
