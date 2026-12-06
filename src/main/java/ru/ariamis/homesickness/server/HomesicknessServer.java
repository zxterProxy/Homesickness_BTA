package ru.ariamis.homesickness.server;

import net.fabricmc.api.DedicatedServerModInitializer;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.net.packet.PacketCustomPayload;
import net.minecraft.core.world.Dimension;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.entity.player.PlayerServer;
import net.minecraft.server.world.WorldServer;
import ru.ariamis.homesickness.PortalProtocol;

import java.util.function.Supplier;

public final class HomesicknessServer implements DedicatedServerModInitializer, PortalProtocol.Platform {
    @Override public void onInitializeServer() { PortalProtocol.platform = this; }

    @Override public void show(Player player, PacketCustomPayload packet) {
        ((PlayerServer) player).playerNetServerHandler.sendPacket(packet);
    }

    @Override public World world(Player player, int dimension) {
        return Dimension.getDimensionList().containsKey(dimension)
            ? MinecraftServer.getInstance().getDimensionWorld(dimension) : null;
    }

    @Override public <T> T withDestinationChunks(World world, TilePos target, Supplier<T> action) {
        var chunks = ((WorldServer) world).getChunkProvider();
        boolean previous = chunks.chunkLoadOverride;
        chunks.chunkLoadOverride = true;
        try {
            return action.get();
        } finally {
            chunks.chunkLoadOverride = previous;
        }
    }

    @Override public void transfer(Player player, World destination, TilePos exit, Entity mount) {
        PlayerServer rider = (PlayerServer) player;
        var server = MinecraftServer.getInstance();
        if (rider.world != destination) {
            World source = rider.world;
            if (mount != null) {
                rider.startRiding(null);
                source.removePlayer(mount);
            }
            double scale = Dimension.getCoordScale(source.dimension, destination.dimension);
            rider.moveTo((exit.x() + .5) / scale, exit.y(), (exit.z() + .5) / scale, rider.yRot, rider.xRot);
            server.playerList.sendPlayerToOtherDimension(rider, destination.dimension.id, null, false);
            if (mount != null) {
                mount.removed = false;
                mount.setWorld(destination);
                PortalProtocol.move(mount, exit);
                destination.entityJoinedWorld(mount);
                rider.startRiding(mount);
            }
        }
        if (mount != null) {
            PortalProtocol.move(mount, exit);
            mount.positionRider();
        } else {
            PortalProtocol.move(rider, exit);
        }
        rider.playerNetServerHandler.teleportAndRotate(rider.x, rider.y, rider.z, rider.yRot, rider.xRot);
        server.playerList.resendChunksAfterTeleport(rider);
    }
}
