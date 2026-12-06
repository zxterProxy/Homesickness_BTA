package ru.ariamis.homesickness.client;

import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.player.PlayerLocalMultiplayer;
import net.minecraft.client.world.WorldClient;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.net.packet.PacketCustomPayload;
import net.minecraft.core.world.Dimension;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.ChunkPos;
import net.minecraft.core.world.pos.TilePos;
import ru.ariamis.homesickness.PortalProtocol;

import java.io.IOException;
import java.util.ArrayList;
import java.util.function.Supplier;

public final class HomesicknessClient implements ClientModInitializer, PortalProtocol.Platform {
    @Override public void onInitializeClient() { PortalProtocol.platform = this; }

    @Override public void show(Player player, PacketCustomPayload packet) { receive(packet); }

    @Override public World world(Player player, int id) {
        if (player.world.dimension.id == id) return player.world;
        Dimension dimension = Dimension.getDimensionList().get(id);
        return dimension == null ? null : new WorldClient((WorldClient) player.world, dimension);
    }

    @Override public <T> T withDestinationChunks(World world, TilePos target, Supplier<T> action) {
        var chunks = world.getChunkProvider();
        chunks.setCurrentChunkOver(new ChunkPos(target));
        try {
            return action.get();
        } finally {
            var player = Minecraft.getMinecraft().thePlayer;
            if (player != null && player.world == world) {
                chunks.setCurrentChunkOver(new ChunkPos(player));
            }
        }
    }

    @Override public void discardDestination(World world) { world.close(); }

    @Override public void transfer(Player player, World destination, TilePos exit, Entity mount) {
        destination.getChunkProvider().setCurrentChunkOver(new ChunkPos(exit));
        destination.getChunk(exit);
        if (player.world != destination) {
            World source = player.world;
            if (mount != null) {
                player.startRiding(null);
                source.removePlayer(mount);
            }
            source.removePlayer(player);
            player.removed = false;
            player.dimension = destination.dimension.id;
            player.setWorld(destination);
            PortalProtocol.move(player, exit);
            Minecraft.getMinecraft().changeWorld((WorldClient) destination, "", player);
            if (mount != null) {
                mount.removed = false;
                mount.setWorld(destination);
                PortalProtocol.move(mount, exit);
                destination.entityJoinedWorld(mount);
                player.startRiding(mount);
            }
        }
        if (mount == null) {
            PortalProtocol.move(player, exit);
        } else {
            PortalProtocol.move(mount, exit);
            mount.positionRider();
        }
    }

    public static void send(PacketCustomPayload packet) {
        Player player = Minecraft.getMinecraft().thePlayer;
        if (player instanceof PlayerLocalMultiplayer remote) {
            remote.sendQueue.addToSendQueue(packet);
        } else if (player != null) {
            PortalProtocol.receive(player, packet);
        }
    }

    public static void receive(PacketCustomPayload packet) {
        try (var in = PortalProtocol.read(packet)) {
            var mc = Minecraft.getMinecraft();
            int type = in.readUnsignedByte();
            int token = in.readInt();
            if (type == PortalProtocol.NAME) {
                mc.displayScreen(new NameScreen(token, in.available() == 0 ? "" : in.readUTF()));
            } else if (type == PortalProtocol.LIST) {
                int page = in.readInt(), pages = in.readInt(), count = in.readUnsignedByte();
                var rows = new ArrayList<WaypointScreen.Row>(count);
                for (int i = 0; i < count; i++) rows.add(new WaypointScreen.Row(in.readInt(), in.readUTF()));
                mc.displayScreen(new WaypointScreen(token, page, pages, rows));
            }
        } catch (IOException ignored) {
            // Ignore incomplete mod packets.
        }
    }
}
