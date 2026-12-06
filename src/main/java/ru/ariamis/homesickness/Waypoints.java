package ru.ariamis.homesickness;

import com.mojang.nbt.tags.CompoundTag;
import com.mojang.nbt.tags.ListTag;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePos;
import net.minecraft.core.world.saveddata.SavedData;

import java.util.LinkedHashMap;
import java.util.Map;

public final class Waypoints extends SavedData {
    public record Key(int dimension, int x, int y, int z) {
        public TilePos pos() { return new TilePos(x, y, z); }
    }

    final Map<Key, String> names = new LinkedHashMap<>();

    public Waypoints(String id) { super(id); }

    static Waypoints get(World world) {
        Waypoints points = (Waypoints) world.getSavedData(Waypoints.class, Homesickness.ID);
        if (points == null) {
            points = new Waypoints(Homesickness.ID);
            world.setSavedData(Homesickness.ID, points);
        }
        return points;
    }

    void register(Key key, String name) {
        names.put(key, name);
        setDirty();
    }

    void remove(Key key) {
        if (names.remove(key) != null) setDirty();
    }

    @Override public void load(CompoundTag tag) {
        names.clear();
        var list = tag.getListOrDefault("Points", new ListTag());
        for (int i = 0; i < list.tagCount(); i++) {
            if (list.tagAt(i) instanceof CompoundTag point) {
                Key key = new Key(point.getInteger("Dim"), point.getInteger("X"),
                    point.getInteger("Y"), point.getInteger("Z"));
                names.put(key, point.getString("Name"));
            }
        }
    }

    @Override public void save(CompoundTag tag) {
        ListTag list = new ListTag();
        names.forEach((key, name) -> {
            CompoundTag point = new CompoundTag();
            point.putInt("Dim", key.dimension());
            point.putInt("X", key.x());
            point.putInt("Y", key.y());
            point.putInt("Z", key.z());
            point.putString("Name", name);
            list.addTag(point);
        });
        tag.putList("Points", list);
    }
}
