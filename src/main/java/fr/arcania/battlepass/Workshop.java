package fr.arcania.battlepass;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.BrewingStandMenu;
import net.minecraft.world.inventory.ContainerListener;
import net.minecraft.world.inventory.EnchantmentMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraftforge.event.brewing.PotionBrewEvent;
import net.minecraftforge.event.entity.player.PlayerContainerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

/** Une potion produite ne crédite que le premier observateur de l'alambic ouvert. */
public final class Workshop {
    private final PassServer server;
    private final Set<ItemStack> brewed = Collections.newSetFromMap(new WeakHashMap<>());

    public Workshop(PassServer server) { this.server = server; }

    @SubscribeEvent public void brewed(PotionBrewEvent.Post event) {
        for (int i = 0; i < Math.min(event.getLength(), 3); i++) {
            ItemStack stack = event.getItem(i);
            if (stack.is(Items.POTION)) brewed.add(stack);
        }
    }

    @SubscribeEvent public void open(PlayerContainerEvent.Open event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        var menu = event.getContainer();
        if (!(menu instanceof EnchantmentMenu || menu instanceof BrewingStandMenu)) return;
        menu.addSlotListener(new ContainerListener() {
            int enchants = player.getStats().getValue(Stats.CUSTOM.get(Stats.ENCHANT_ITEM));
            final ItemStack[] previous = {menu.getSlot(0).getItem().copy(),
                    menu.getSlot(1).getItem().copy(), menu.getSlot(2).getItem().copy()};

            @Override public void slotChanged(AbstractContainerMenu current, int slot, ItemStack value) {
                if (slot < 0 || slot > 2 || player.containerMenu != current) return;
                ItemStack original = previous[slot];
                previous[slot] = value.copy();
                if (original == null) return;
                if (current instanceof EnchantmentMenu && slot == 0) {
                    int count = player.getStats().getValue(Stats.CUSTOM.get(Stats.ENCHANT_ITEM));
                    if (count > enchants && !original.isEmpty()
                            && (value.isEnchanted() || value.is(Items.ENCHANTED_BOOK))) {
                        server.signal(player, "enchant", BuiltInRegistries.ITEM.getKey(original.getItem()).toString(), 1);
                    }
                    enchants = count;
                } else if (current instanceof BrewingStandMenu && original.is(Items.POTION)
                        && value.is(Items.POTION) && PotionUtils.getPotion(original) != PotionUtils.getPotion(value)
                        && brewed.remove(current.getSlot(slot).getItem())) {
                    server.signal(player, "brew",
                            BuiltInRegistries.POTION.getKey(PotionUtils.getPotion(value)).toString(), 1);
                }
            }

            @Override public void dataChanged(AbstractContainerMenu menu, int slot, int value) {}
        });
    }
}
