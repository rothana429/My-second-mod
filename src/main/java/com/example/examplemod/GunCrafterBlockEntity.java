package com.example.examplemod;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.HashSet;
import java.util.Set;

public class GunCrafterBlockEntity extends BlockEntity implements MenuProvider {
    public static final int GRID_SIZE = 24;
    private final Map<BlockPos, VoxelPixelType> pixels = new HashMap<>();
    private final Map<BlockPos, Integer> activeSignals = new HashMap<>();
    private final Map<BlockPos, Integer> pixelSettings = new HashMap<>();
    private final Map<BlockPos, Integer> pixelOffsets = new HashMap<>();
    private final Set<BlockPos> triggerPulses = new HashSet<>();

    public GunCrafterBlockEntity(BlockPos pos, BlockState state) {
        super(ExampleMod.GUN_CRAFTER_BE.get(), pos, state);
    }

    public boolean placePixel(BlockPos relativePos, VoxelPixelType type) {
        if (!isInside(relativePos) || pixels.size() >= GRID_SIZE * GRID_SIZE * GRID_SIZE) {
            return false;
        }
        pixels.put(relativePos.immutable(), type);
        triggerPulses.remove(relativePos);
        setChanged();
        sync();
        return true;
    }

    public boolean removePixel(BlockPos relativePos) {
        if (pixels.remove(relativePos) != null) {
            pixelSettings.remove(relativePos);
            pixelOffsets.remove(relativePos);
            triggerPulses.remove(relativePos);
            setChanged();
            sync();
            return true;
        }
        return false;
    }

    public Map<BlockPos, VoxelPixelType> getPixels() {
        return pixels;
    }

    public int getPixelSetting(BlockPos pos) {
        return pixelSettings.getOrDefault(pos, 0);
    }

    public int getPixelOffset(BlockPos pos) {
        return pixelOffsets.getOrDefault(pos, 3);
    }

    public void configurePixel(BlockPos pos, int setting, int offset) {
        if (!pixels.containsKey(pos)) {
            return;
        }
        pixelSettings.put(pos.immutable(), setting);
        pixelOffsets.put(pos.immutable(), Math.max(1, Math.min(24, offset)));
        if (pixels.get(pos) == VoxelPixelType.TRIGGER) {
            triggerPulses.add(pos.immutable());
        }
        setChanged();
        sync();
    }

    public boolean isInside(BlockPos pos) {
        return pos.getX() >= 0 && pos.getX() < GRID_SIZE
                && pos.getY() >= 0 && pos.getY() < GRID_SIZE
                && pos.getZ() >= 0 && pos.getZ() < GRID_SIZE;
    }

    public int getTableWidth() {
        if (level == null) {
            return 1;
        }
        int width = 1;
        int depth = 1;
        while (depth < 3 && level.getBlockState(worldPosition.north(depth))
                .is(ExampleMod.GUN_TABLE.get())) {
            depth++;
        }
        for (int east = 1; east < 4; east++) {
            boolean present = true;
            for (int north = 0; north < depth; north++) {
                if (!level.getBlockState(worldPosition.north(north).east(east))
                        .is(ExampleMod.GUN_TABLE.get())) {
                    present = false;
                    break;
                }
            }
            if (!present) {
                break;
            }
            width++;
        }
        return width * depth;
    }

    public void serverTick() {
        if (level == null || level.isClientSide) {
            return;
        }
        activeSignals.clear();
        activeSignals.putAll(triggerPulses.stream().collect(java.util.stream.Collectors.toMap(
                pos -> pos, pos -> 1)));
        triggerPulses.clear();
        for (Map.Entry<BlockPos, VoxelPixelType> entry : pixels.entrySet()) {
            VoxelPixelType type = entry.getValue();
            if (type == VoxelPixelType.TRIGGER || type == VoxelPixelType.LEVER
                    || type == VoxelPixelType.BUTTON || type == VoxelPixelType.INVERTED_BUTTON) {
                activeSignals.put(entry.getKey(), 1);
            } else if (type == VoxelPixelType.PULL_LEVER) {
                int stop = getPixelSetting(entry.getKey());
                if (stop == 0 || level.getGameTime() % 20 == stop) {
                    activeSignals.put(entry.getKey(), 1);
                }
            } else if (type == VoxelPixelType.INVERTED_LEVER) {
                activeSignals.put(entry.getKey(), level.getGameTime() % 40 < 20 ? 1 : 0);
            }
        }
        propagateSignals();
        if (level.getGameTime() % 20 == 0) {
            setChanged();
        }
    }

    private void propagateSignals() {
        for (int step = 0; step < GRID_SIZE; step++) {
            boolean changed = false;
            for (Map.Entry<BlockPos, Integer> signal : Map.copyOf(activeSignals).entrySet()) {
                BlockPos origin = signal.getKey();
                for (Direction direction : Direction.values()) {
                    BlockPos target = origin.relative(direction);
                    VoxelPixelType targetType = pixels.get(target);
                    if (targetType == VoxelPixelType.DIRECTION_CHANGER) {
                        Direction output = Direction.from3DDataValue(getPixelSetting(target));
                        BlockPos routed = target.relative(output);
                        if (pixels.get(routed) == VoxelPixelType.INTERACTION_LINE
                                || pixels.get(routed) == VoxelPixelType.IGNITER
                                || pixels.get(routed) == VoxelPixelType.MOVER
                                || pixels.get(routed) == VoxelPixelType.PULLER
                                || pixels.get(routed) == VoxelPixelType.AMMO_ACCEPTOR) {
                            activeSignals.putIfAbsent(routed, signal.getValue());
                        }
                        continue;
                    }
                    if (targetType == VoxelPixelType.INTERACTION_LINE
                            || targetType == VoxelPixelType.IGNITER
                            || targetType == VoxelPixelType.MOVER
                            || targetType == VoxelPixelType.PULLER
                            || targetType == VoxelPixelType.AMMO_ACCEPTOR) {
                        if (activeSignals.putIfAbsent(target, signal.getValue()) == null) {
                            changed = true;
                            if (targetType == VoxelPixelType.IGNITER) {
                                activeSignals.put(target, signal.getValue() + 100);
                            } else if (targetType == VoxelPixelType.MOVER) {
                                movePixel(target, direction, getPixelOffset(target));
                            } else if (targetType == VoxelPixelType.PULLER) {
                                movePixel(target, direction.getOpposite(), getPixelOffset(target));
                            } else if (targetType == VoxelPixelType.AMMO_ACCEPTOR) {
                                int acceptedSize = getPixelSetting(target);
                                if (acceptedSize > 0 && acceptedSize != signal.getValue()) {
                                    activeSignals.remove(target);
                                }
                            }
                        }
                    }
                }
            }

            if (!changed) {
                break;
            }
        }
    }

    private void movePixel(BlockPos source, Direction direction, int distance) {
        BlockPos movingPos = source.relative(direction);
        BlockPos destination = movingPos.relative(direction, distance);
        VoxelPixelType moving = pixels.remove(movingPos);
        if (moving != null && isInside(destination)) {
            pixels.put(destination.immutable(), moving);
            pixelSettings.remove(movingPos);
            pixelOffsets.remove(movingPos);
        }
    }

    private void sync() {
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("container.guncraft.gun_crafter");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int windowId, Inventory inventory, Player player) {
        return new GunCrafterMenu(windowId, inventory, this);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        ListTag pixelsTag = new ListTag();
        pixels.forEach((pos, type) -> {
            CompoundTag pixelTag = new CompoundTag();
            pixelTag.putInt("x", pos.getX());
            pixelTag.putInt("y", pos.getY());
            pixelTag.putInt("z", pos.getZ());
            pixelTag.putString("type", type.getName());
            pixelsTag.add(pixelTag);
        });
        tag.put("Pixels", pixelsTag);
        ListTag settingsTag = new ListTag();
        pixelSettings.forEach((pos, setting) -> {
            CompoundTag settingTag = new CompoundTag();
            settingTag.putInt("x", pos.getX());
            settingTag.putInt("y", pos.getY());
            settingTag.putInt("z", pos.getZ());
            settingTag.putInt("setting", setting);
            settingTag.putInt("offset", pixelOffsets.getOrDefault(pos, 3));
            settingsTag.add(settingTag);
        });
        tag.put("PixelSettings", settingsTag);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        pixels.clear();
        pixelSettings.clear();
        pixelOffsets.clear();
        ListTag pixelsTag = tag.getList("Pixels", Tag.TAG_COMPOUND);
        ListTag settingsTag = tag.getList("PixelSettings", Tag.TAG_COMPOUND);
        for (Tag rawTag : pixelsTag) {
            CompoundTag pixelTag = (CompoundTag) rawTag;
            VoxelPixelType type = VoxelPixelType.fromName(pixelTag.getString("type"));
            if (type != null) {
                BlockPos pos = new BlockPos(pixelTag.getInt("x"), pixelTag.getInt("y"), pixelTag.getInt("z"));
                if (isInside(pos)) {
                    pixels.put(pos, type);
                }
            }
        }
        for (Tag rawTag : settingsTag) {
            CompoundTag settingTag = (CompoundTag) rawTag;
            BlockPos pos = new BlockPos(settingTag.getInt("x"), settingTag.getInt("y"),
                    settingTag.getInt("z"));
            if (isInside(pos) && pixels.containsKey(pos)) {
                pixelSettings.put(pos, settingTag.getInt("setting"));
                pixelOffsets.put(pos, settingTag.getInt("offset"));
            }
        }
    }

    @Override
    public CompoundTag getUpdateTag() {
        CompoundTag tag = super.getUpdateTag();
        saveAdditional(tag);
        return tag;
    }

    @Override
    public void handleUpdateTag(CompoundTag tag) {
        load(tag);
    }

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public void onDataPacket(Connection connection, ClientboundBlockEntityDataPacket packet) {
        if (packet.getTag() != null) {
            load(packet.getTag());
        }
    }
}
