package ru.ariamis.homesickness;

import net.minecraft.core.entity.Entity;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.net.packet.PacketCustomPayload;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePos;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Supplier;
import org.joml.primitives.AABBd;

public final class PortalProtocol {
    public static final String CHANNEL = "homesickness:portal";
    public static final int NAME = 0;
    public static final int LIST = 1;
    public static final int TRAVEL = 2;
    public static final int PAGE = 3;
    public static final int PAGE_SIZE = 8;
    public static final int MAX_NAME = 32;

    public interface Platform {
        void show(Player player, PacketCustomPayload packet);
        World world(Player player, int dimension);
        <T> T withDestinationChunks(World world, TilePos target, Supplier<T> action);
        void transfer(Player player, World world, TilePos exit, Entity mount);
        default void discardDestination(World world) {}
    }

    @FunctionalInterface public interface Payload {
        void write(DataOutputStream out) throws IOException;
    }

    private record Session(int token, World world, TilePos source, String originalName, List<Waypoints.Key> points) {}

    private static final Map<Player, Session> sessions = new WeakHashMap<>();
    private static int nextToken;
    public static Platform platform;

    private PortalProtocol() {}

    public static PacketCustomPayload packet(int type, int token, Payload payload) {
        try {
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            DataOutputStream out = new DataOutputStream(bytes);
            out.writeByte(type);
            out.writeInt(token);
            payload.write(out);
            return new PacketCustomPayload(CHANNEL, bytes.toByteArray());
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    public static DataInputStream read(PacketCustomPayload packet) {
        return new DataInputStream(new ByteArrayInputStream(packet.data == null ? new byte[0] : packet.data));
    }

    static void openName(Player player, StatueTile statue) {
        String originalName = statue.name;
        Session session = new Session(++nextToken, player.world, new TilePos(statue.tilePos), originalName, List.of());
        sessions.put(player, session);
        platform.show(player, packet(NAME, session.token, out -> out.writeUTF(originalName)));
    }

    static void openTravel(Player player, PortalTile portal) {
        var points = new ArrayList<>(Waypoints.get(player.world).names.keySet());
        if (portal instanceof StatueTile) points.remove(StatueBlock.statueKey(player.world, portal.tilePos));
        Session session = new Session(++nextToken, player.world, new TilePos(portal.tilePos), null, points);
        sessions.put(player, session);
        showPage(player, session, 0);
    }

    private static void showPage(Player player, Session session, int page) {
        int pages = Math.max(1, (session.points.size() + PAGE_SIZE - 1) / PAGE_SIZE);
        if (page < 0 || page >= pages) return;
        var names = Waypoints.get(player.world).names;
        platform.show(player, packet(LIST, session.token, out -> {
            int start = page * PAGE_SIZE;
            int count = Math.min(PAGE_SIZE, session.points.size() - start);
            out.writeInt(page);
            out.writeInt(pages);
            out.writeByte(count);
            for (int i = start; i < start + count; i++) {
                Waypoints.Key key = session.points.get(i);
                out.writeInt(key.dimension());
                out.writeUTF(names.getOrDefault(key, ""));
            }
        }));
    }

    public static void receive(Player player, PacketCustomPayload packet) {
        try (var in = read(packet)) {
            int type = in.readUnsignedByte();
            int token = in.readInt();
            Session session = sessions.get(player);
            if (session == null || token != session.token || player.world != session.world
                || !player.isAlive() || !player.getGamemode().canInteract()) return;

            var tile = session.world.getTileEntity(session.source);
            if (session.originalName != null && type == NAME && tile instanceof StatueTile statue) {
                String name = in.readUTF().strip();
                if (name.isEmpty() || name.length() > MAX_NAME || name.indexOf('§') >= 0
                    || name.codePoints().anyMatch(Character::isISOControl)
                    || !session.originalName.equals(statue.name) || session.source.distanceSquared(player) > 64) return;
                ItemStack held = player.inventory.getCurrentItem();
                if (!statue.name.isEmpty() && (held == null || held.getItem() != Homesickness.chalk)) return;
                statue.name = name;
                Waypoints.get(session.world).register(StatueBlock.statueKey(session.world, session.source), name);
                statue.sync();
                sessions.remove(player);
                return;
            }
            if (session.originalName != null || !(tile instanceof PortalTile portal) || !portal.isOpen()
                || !portal.contains(player)) return;
            int choice = in.readInt();
            if (type == PAGE) showPage(player, session, choice);
            if (type == TRAVEL && choice >= 0 && choice < session.points.size()) {
                sessions.remove(player);
                travel(player, portal, session.points.get(choice));
            }
        } catch (IOException ignored) {
            // Ignore incomplete mod packets.
        }
    }

    private static void travel(Player player, PortalTile portal, Waypoints.Key key) {
        var points = Waypoints.get(player.world);
        if (!points.names.containsKey(key)) return;
        World source = player.world;
        TilePos entrance = new TilePos(portal.tilePos);
        World destination = platform.world(player, key.dimension());
        if (destination == null) {
            player.sendStatusMessageTranslated("homesickness.travel.missing");
            return;
        }
        Entity mount = player.vehicle instanceof Entity entity ? entity : null;
        TilePos target = key.pos();
        try {
            TilePos exit = platform.withDestinationChunks(destination, target, () -> {
                destination.getChunk(target);
                if (!(destination.getTileEntity(target) instanceof StatueTile statue) || statue.name.isEmpty()) {
                    player.sendStatusMessageTranslated("homesickness.travel.missing");
                    return null;
                }
                TilePos landing = findExit(destination, target, player, mount);
                if (landing == null) player.sendStatusMessageTranslated("homesickness.travel.blocked");
                return landing;
            });
            if (exit == null) return;

            // A distant chunk can evict the entrance from the single-player chunk cache.
            if (source.getTileEntity(entrance) instanceof PortalTile currentPortal) currentPortal.used();
            platform.withDestinationChunks(destination, target, () -> {
                platform.transfer(player, destination, exit, mount);
                if (destination.getTileEntity(target) instanceof StatueTile statue) {
                    statue.openArrival(exit);
                    statue.ignoreArrival(player);
                    statue.playOpeningSound();
                }
                return null;
            });
        } finally {
            if (destination != source && player.world != destination) platform.discardDestination(destination);
        }
    }

    private static TilePos findExit(World world, TilePos statue, Player player, Entity mount) {
        var front = StatueBlock.arrivalSide(world.getBlockData(statue));
        int[][] offsets = {{0, 1}, {1, 1}, {-1, 1}, {1, 0}, {-1, 0}, {1, -1}, {-1, -1}, {0, -1}};
        int[] heights = {0, 1, -1, 2, -2};
        double halfWidth = (player.bb.maxX() - player.bb.minX()) * .5;
        double height = player.bb.maxY() - player.bb.minY();
        if (mount != null) {
            halfWidth = Math.max(halfWidth, (mount.bb.maxX() - mount.bb.minX()) * .5);
            height += mount.bb.maxY() - mount.bb.minY();
        }
        for (int[] offset : offsets) {
            int dx = offset[1] * front.offsetX() - offset[0] * front.offsetZ();
            int dz = offset[1] * front.offsetZ() + offset[0] * front.offsetX();
            for (int radius = 1; radius <= 3; radius++) {
                for (int dy : heights) {
                    TilePos p = statue.add(dx * radius, dy, dz * radius, new TilePos());
                    if (!p.inBounds(world) || !p.add(0, (int) Math.ceil(height) - 1, 0, new TilePos()).inBounds(world)
                        || !world.isBlockNormalCube(p.down(new TilePos()))) continue;
                    double x = p.x() + .5, z = p.z() + .5;
                    AABBd bounds = new AABBd(x - halfWidth, p.y(), z - halfWidth,
                        x + halfWidth, p.y() + height, z + halfWidth);
                    if (world.getCollidingSolidBlockBoundingBoxes(player, bounds).isEmpty()
                        && !world.getBlockMaterial(p).isLiquid()
                        && !world.getBlockMaterial(p.up(new TilePos())).isLiquid()) return p;
                }
            }
        }
        return null;
    }

    public static void move(Entity entity, TilePos exit) {
        double y = exit.y() + entity.y - entity.bb.minY();
        entity.moveTo(exit.x() + .5, y, exit.z() + .5, entity.yRot, entity.xRot);
        entity.xd = entity.yd = entity.zd = 0;
        entity.fallDistance = 0;
    }
}
