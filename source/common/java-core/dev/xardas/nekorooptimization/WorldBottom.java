package dev.xardas.nekorooptimization;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

/** The underside of the lowest block layer can only be seen from the void, so it is not drawn. */
public final class WorldBottom {
    private WorldBottom() { }

    public static boolean hideFace(BlockPos pos, Direction side) {
        if (side != Direction.DOWN || !OptimizationConfig.get().cullWorldBottom) return false;
        ClientLevel level = Minecraft.getInstance().level;
        return level != null && pos.getY() == level.getMinBuildHeight();
    }
}
