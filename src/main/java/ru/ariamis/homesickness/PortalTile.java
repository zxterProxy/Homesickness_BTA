package ru.ariamis.homesickness;

import com.mojang.nbt.tags.CompoundTag;
import net.minecraft.core.block.entity.TileEntity;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.net.packet.Packet;
import net.minecraft.core.net.packet.PacketTileEntityData;
import net.minecraft.core.sound.SoundCategory;
import net.minecraft.core.world.pos.TilePos;

import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

public abstract class PortalTile extends TileEntity {
    public static final int OPENING_TICKS = 48;
    public static final int AFTER_USE_TICKS = 200;
    public long openedAt = -1;
    public long closesAt = -1;
    private long synchronizedTick = -1;
    private long synchronizedAtNanos;
    private final Set<Player> occupants = Collections.newSetFromMap(new WeakHashMap<>());

    public abstract double centerX();
    public abstract double centerY();
    public abstract double centerZ();

    public boolean isOpen() {
        long tick = worldObj.getTotalWorldTime();
        return openedAt >= 0 && tick >= openedAt && (closesAt < 0 || tick < closesAt);
    }

    public boolean contains(Player player) {
        Entity body = player.vehicle instanceof Entity mount ? mount : player;
        return player.isAlive() && player.world == worldObj
            && Math.abs(body.x - centerX()) < .95 && Math.abs(body.z - centerZ()) < .95
            && body.bb.minY() > centerY() - .45 && body.bb.minY() < centerY() + 2.6;
    }

    final void ignoreArrival(Player player) { occupants.add(player); }

    @Override public void tick() {
        if (worldObj == null || worldObj.isClientSide) return;
        long now = worldObj.getTotalWorldTime();
        if (closesAt >= 0 && now >= closesAt) {
            openedAt = -1;
            closesAt = -1;
            occupants.clear();
            expire();
            return;
        }
        if (!isOpen()) return;
        occupants.removeIf(player -> !contains(player));
        for (Player player : worldObj.players) {
            if (contains(player) && occupants.add(player)) PortalProtocol.openTravel(player, this);
        }
    }

    void expire() { sync(); }

    final void used() {
        if (closesAt < 0) {
            closesAt = worldObj.getTotalWorldTime() + AFTER_USE_TICKS;
            sync();
        }
    }

    final void playOpeningSound() {
        worldObj.playSoundEffect(null, SoundCategory.WORLD_SOUNDS, centerX(), centerY(), centerZ(),
            "homesickness:portal_open", .9f, 1f);
    }

    final void sync() {
        setChanged();
        worldObj.updateTileEntityChunkAndSendToPlayer(tilePos, this);
    }

    public double renderTick(float partial) {
        if (worldObj.isClientSide && synchronizedTick >= 0) {
            return synchronizedTick + (System.nanoTime() - synchronizedAtNanos) / 50_000_000.0;
        }
        return worldObj.getTotalWorldTime() + partial;
    }

    @Override public Packet getDescriptionPacket() {
        CompoundTag tag = new CompoundTag();
        writeToNBT(tag);
        tag.putLong("SyncTick", worldObj.getTotalWorldTime());
        return new PacketTileEntityData(tag);
    }

    @Override public void readAdditionalData(CompoundTag tag) {
        openedAt = tag.getLongOrDefault("Opened", -1);
        closesAt = tag.getLongOrDefault("Closes", -1);
        synchronizedTick = tag.getLongOrDefault("SyncTick", -1);
        synchronizedAtNanos = System.nanoTime();
    }

    @Override public void writeAdditionalData(CompoundTag tag) {
        tag.putLong("Opened", openedAt);
        tag.putLong("Closes", closesAt);
    }
}
