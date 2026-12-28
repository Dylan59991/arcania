package fr.arcania.battlepass;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraftforge.common.capabilities.AutoRegisterCapability;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;
import net.minecraftforge.common.capabilities.ICapabilitySerializable;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.event.AttachCapabilitiesEvent;

import java.util.BitSet;

/** Un bit par emplacement et par section modifiée, sauvegardé avec le chunk. */
@AutoRegisterCapability
public final class PlacementHistory implements ICapabilitySerializable<CompoundTag> {
    static final Capability<PlacementHistory> TYPE = CapabilityManager.get(new CapabilityToken<>() {});
    private final LazyOptional<PlacementHistory> reference = LazyOptional.of(() -> this);
    private final java.util.Map<Integer, BitSet> sections = new java.util.HashMap<>();

    public static void attach(AttachCapabilitiesEvent<LevelChunk> event) {
        if (event.getObject().getLevel().isClientSide) return;
        PlacementHistory history = new PlacementHistory();
        event.addCapability(ResourceLocation.fromNamespaceAndPath("arcania", "placement"), history);
        event.addListener(history.reference::invalidate);
    }

    private static int index(BlockPos pos) {
        return (pos.getX() & 15) | ((pos.getZ() & 15) << 4) | ((pos.getY() & 15) << 8);
    }

    boolean mark(BlockPos pos) {
        BitSet bits = sections.computeIfAbsent(pos.getY() >> 4, key -> new BitSet());
        int index = index(pos);
        if (bits.get(index)) return false;
        bits.set(index);
        return true;
    }

    boolean placed(BlockPos pos) {
        BitSet bits = sections.get(pos.getY() >> 4);
        return bits != null && bits.get(index(pos));
    }

    @Override public <T> LazyOptional<T> getCapability(Capability<T> cap, Direction side) {
        return TYPE.orEmpty(cap, reference);
    }

    @Override public CompoundTag serializeNBT() {
        CompoundTag tag = new CompoundTag();
        sections.forEach((y, bits) -> tag.putLongArray(y.toString(), bits.toLongArray()));
        return tag;
    }

    @Override public void deserializeNBT(CompoundTag tag) {
        sections.clear();
        for (String key : tag.getAllKeys())
            sections.put(Integer.parseInt(key), BitSet.valueOf(tag.getLongArray(key)));
    }
}
