package fr.arcania;

import fr.arcania.battlepass.Gameplay;
import fr.arcania.battlepass.PassCommands;
import fr.arcania.battlepass.PassServer;
import fr.arcania.battlepass.PlacementHistory;
import fr.arcania.battlepass.Workshop;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;

@Mod(Arcania.ID)
public final class Arcania {
    public static final String ID = "arcania";

    public Arcania() {
        var bus = MinecraftForge.EVENT_BUS;
        PassServer pass = new PassServer();
        bus.register(pass);
        bus.register(new Gameplay(pass));
        bus.register(new Workshop(pass));
        bus.register(new PassCommands(pass));
        bus.addGenericListener(LevelChunk.class, PlacementHistory::attach);
    }
}
