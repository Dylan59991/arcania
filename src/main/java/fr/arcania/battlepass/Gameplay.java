package fr.arcania.battlepass;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.CocoaBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.NetherWartBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraftforge.event.entity.living.*;
import net.minecraftforge.event.entity.player.*;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.List;
import java.util.Set;

public final class Gameplay {
    private final PassServer server;
    public Gameplay(PassServer server) { this.server = server; }

    private void item(Player player, String action, ItemStack stack) {
        if (player instanceof ServerPlayer p && !stack.isEmpty())
            server.signal(p, action, BuiltInRegistries.ITEM.getKey(stack.getItem()).toString(), stack.getCount());
    }

    @SubscribeEvent public void craft(PlayerEvent.ItemCraftedEvent event) {
        item(event.getEntity(), "craft", event.getCrafting());
    }

    @SubscribeEvent public void smelt(PlayerEvent.ItemSmeltedEvent event) {
        item(event.getEntity(), "smelt", event.getSmelting());
    }

    @SubscribeEvent public void trade(TradeWithVillagerEvent event) {
        item(event.getEntity(), "trade", event.getMerchantOffer().getResult());
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void fish(ItemFishedEvent event) {
        event.getDrops().forEach(stack -> item(event.getEntity(), "fish", stack));
    }

    @SubscribeEvent public void consume(LivingEntityUseItemEvent.Finish event) {
        if (event.getEntity() instanceof ServerPlayer p && event.getItem().isEdible())
            server.signal(p, "eat", BuiltInRegistries.ITEM.getKey(event.getItem().getItem()).toString(), 1);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void breed(BabyEntitySpawnEvent event) {
        if (event.getCausedByPlayer() instanceof ServerPlayer p && event.getChild() != null)
            server.signal(p, "breed", BuiltInRegistries.ENTITY_TYPE.getKey(event.getChild().getType()).toString(), 1);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void tame(AnimalTameEvent event) {
        if (event.getTamer() instanceof ServerPlayer p)
            server.signal(p, "tame", BuiltInRegistries.ENTITY_TYPE.getKey(event.getAnimal().getType()).toString(), 1);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void death(LivingDeathEvent event) {
        if (!(event.getSource().getEntity() instanceof ServerPlayer p)) return;
        String id = BuiltInRegistries.ENTITY_TYPE.getKey(event.getEntity().getType()).toString();
        server.signal(p, "kill", id, 1);
        if (p.level().isNight()) server.signal(p, "night", id, 1);
        if (event.getSource().getDirectEntity() instanceof AbstractArrow arrow && !arrow.shotFromCrossbow())
            server.signal(p, "bow", id, 1);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void place(BlockEvent.EntityPlaceEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer p)) return;
        var chunk = p.serverLevel().getChunkAt(event.getPos());
        chunk.getCapability(PlacementHistory.TYPE).ifPresent(history -> {
            if (history.mark(event.getPos())) {
                chunk.setUnsaved(true);
                server.signal(p, "build", block(event.getPlacedBlock()), 1);
            }
        });
    }

    private static String block(BlockState state) {
        return BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString();
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void mine(BlockEvent.BreakEvent event) {
        if (!(event.getPlayer() instanceof ServerPlayer p)) return;
        BlockState state = event.getState();
        if (state.getBlock() instanceof CropBlock crop && crop.isMaxAge(state)
                || state.getBlock() instanceof CocoaBlock && state.getValue(CocoaBlock.AGE) == 2
                || state.getBlock() instanceof NetherWartBlock && state.getValue(NetherWartBlock.AGE) == 3) {
            server.signal(p, "harvest", block(state), 1);
        } else if (p.hasCorrectToolForDrops(state)) {
            p.serverLevel().getChunkAt(event.getPos()).getCapability(PlacementHistory.TYPE).ifPresent(history -> {
                if (!history.placed(event.getPos())) server.signal(p, "mine", block(state), 1);
            });
        }
    }

    private static final List<ResourceLocation> TRAVEL = List.of(Stats.WALK_ONE_CM, Stats.SWIM_ONE_CM,
            Stats.SPRINT_ONE_CM, Stats.MINECART_ONE_CM, Stats.HORSE_ONE_CM, Stats.BOAT_ONE_CM);
    private static final Set<String> STRUCTURES = Set.of("end_city", "fortress", "pillager_outpost");

    static void explore(PassServer server, ServerPlayer player, Profile profile) {
        var world = player.serverLevel();
        var pos = player.blockPosition();
        String biome = world.getBiome(pos).unwrapKey().orElseThrow().location().getPath();
        server.signal(player, "biome", "minecraft:" + biome, 1);
        int before = profile.access.size();
        profile.access.add(switch (biome) {
            case "crimson_forest" -> "crimson";
            case "warped_forest" -> "warped";
            case "basalt_deltas" -> "delta";
            case "dripstone_caves" -> "caves";
            case "snowy_plains" -> "snow";
            case "the_end", "end_highlands", "end_midlands" -> "end";
            case "nether_wastes" -> "nether";
            default -> biome;
        });
        if (pos.getY() < 0 && world.dimension() == net.minecraft.world.level.Level.OVERWORLD)
            profile.access.add("deep");
        for (String id : STRUCTURES) {
            ResourceKey<Structure> key = ResourceKey.create(Registries.STRUCTURE, ResourceLocation.parse(id));
            if (world.structureManager().getStructureWithPieceAt(pos, key).isValid()) {
                profile.access.add(id.equals("pillager_outpost") ? "outpost" : id);
                server.signal(player, "visit", "minecraft:" + id, 1);
            }
        }
        if (before != profile.access.size()) PassData.store(player, profile);
        for (ResourceLocation stat : TRAVEL) {
            int meters = player.getStats().getValue(Stats.CUSTOM.get(stat)) / 100;
            Integer previous = profile.distance.put(stat.toString(), meters);
            if (previous != null && previous < meters)
                server.signal(player, "travel", stat.toString(), meters - previous);
        }
    }
}
