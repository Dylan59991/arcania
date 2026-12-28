package fr.arcania.battlepass;

import com.mojang.authlib.GameProfile;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.UUID;

@GameTestHolder("arcania")
@PrefixGameTestTemplate(false)
public final class PassGameTests {
    @GameTest(template = "test_cell")
    public static void catalogAndProfile(GameTestHelper helper) throws Exception {
        var world = helper.getLevel();
        var minecraft = world.getServer();
        PassServer pass = new PassServer();
        pass.start(new net.minecraftforge.event.server.ServerStartedEvent(minecraft));
        helper.assertTrue(pass.library != null && pass.library.all.size() == 2500, "Registres des missions");
        ServerPlayer player = new ServerPlayer(minecraft, world, new GameProfile(UUID.randomUUID(), "PassCheck"));
        pass.login(new PlayerEvent.PlayerLoggedInEvent(player));
        Profile profile = pass.get(player);
        helper.assertTrue(profile != null && profile.active.size() == 25, "Attributions");
        helper.assertTrue(PassData.read(player).active.keySet().equals(profile.active.keySet()), "NBT");
        var chunk = world.getChunkAt(helper.absolutePos(net.minecraft.core.BlockPos.ZERO));
        helper.assertTrue(chunk.getCapability(PlacementHistory.TYPE).isPresent(), "Historique de pose");
        var mission = pass.library.all.values().stream().filter(m -> m.objectives().size() == 1
                && m.objectives().get(0).key().equals("craft/minecraft:torch")).findFirst().orElseThrow();
        profile.active.clear();
        var assignment = new Assignment(mission, PassServer.now(), PassServer.now() + 60);
        profile.active.put(mission.id(), assignment);
        new Gameplay(pass).craft(new PlayerEvent.ItemCraftedEvent(player, new ItemStack(Items.TORCH, 4),
                new SimpleContainer(9)));
        helper.assertTrue(PassData.read(player).active.get(mission.id()).progress[0] == 4, "Fabrication");
        helper.succeed();
    }

    @GameTest(template = "test_cell")
    public static void permissionsAndClaims(GameTestHelper helper) throws Exception {
        var world = helper.getLevel();
        var minecraft = world.getServer();
        var root = minecraft.getCommands().getDispatcher().getRoot().getChild("pass");
        helper.assertTrue(root != null, "Commande absente");
        var admin = root.getChild("admin");
        var source = minecraft.createCommandSourceStack();
        helper.assertTrue(!admin.canUse(source.withPermission(0)) && admin.canUse(source.withPermission(2)),
                "Permissions admin");
        var chunk = world.getChunkAt(helper.absolutePos(net.minecraft.core.BlockPos.ZERO));
        var marks = chunk.getCapability(PlacementHistory.TYPE).orElseThrow(IllegalStateException::new);
        var position = helper.absolutePos(net.minecraft.core.BlockPos.ZERO);
        marks.mark(position);
        PlacementHistory copy = new PlacementHistory();
        copy.deserializeNBT(marks.serializeNBT());
        helper.assertTrue(!copy.mark(position) && copy.placed(position), "Pose répétée");
        var player = new ServerPlayer(minecraft, world, new GameProfile(UUID.randomUUID(), "PassClaim"));
        var library = PassData.load(minecraft);
        var profile = new Profile();
        var first = library.all.values().iterator().next();
        var assignment = new Assignment(first, 0, 100);
        profile.active.put(first.id(), assignment);
        helper.assertTrue(!profile.claim(first.id()), "Remise anticipée");
        for (Mission.Goal goal : first.objectives()) profile.record(goal.key(), goal.count(), 1);
        helper.assertTrue(profile.claim(first.id()), "Remise refusée");
        PassData.store(player, profile);
        Profile after = PassData.read(player);
        helper.assertTrue(!after.claim(first.id()) && after.xp == first.xp(), "Double remise après NBT");
        helper.succeed();
    }
}
