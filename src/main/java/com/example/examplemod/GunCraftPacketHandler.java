package com.example.examplemod;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.function.Supplier;

public final class GunCraftPacketHandler {
    private static final String PROTOCOL = "1";
    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(ExampleMod.MODID, "main"),
            () -> PROTOCOL, PROTOCOL::equals, PROTOCOL::equals);

    private GunCraftPacketHandler() {
    }

    public static void init() {
        CHANNEL.registerMessage(0, PlaceVoxelPixelPacket.class,
                PlaceVoxelPixelPacket::encode, PlaceVoxelPixelPacket::decode,
                PlaceVoxelPixelPacket::handle);
        CHANNEL.registerMessage(1, ConfigureBulletPacket.class,
                ConfigureBulletPacket::encode, ConfigureBulletPacket::decode,
                ConfigureBulletPacket::handle);
        CHANNEL.registerMessage(2, ConfigureVoxelPixelPacket.class,
                ConfigureVoxelPixelPacket::encode, ConfigureVoxelPixelPacket::decode,
                ConfigureVoxelPixelPacket::handle);
        CHANNEL.registerMessage(3, RemoveVoxelPixelPacket.class,
                RemoveVoxelPixelPacket::encode, RemoveVoxelPixelPacket::decode,
                RemoveVoxelPixelPacket::handle);
        CHANNEL.registerMessage(4, CraftBulletPacket.class,
                CraftBulletPacket::encode, CraftBulletPacket::decode,
                CraftBulletPacket::handle);
    }

    public static void placeVoxelPixel(PlaceVoxelPixelPacket packet) {
        CHANNEL.send(PacketDistributor.SERVER.noArg(), packet);
    }

    public static void configureBullet(net.minecraft.core.BlockPos pos, int lengthDelta) {
        CHANNEL.send(PacketDistributor.SERVER.noArg(),
                new ConfigureBulletPacket(pos, lengthDelta, false));
    }

    public static void cycleBulletTip(net.minecraft.core.BlockPos pos) {
        CHANNEL.send(PacketDistributor.SERVER.noArg(),
                new ConfigureBulletPacket(pos, 0, true));
    }

    public static void configureVoxelPixel(net.minecraft.core.BlockPos crafterPos,
                                           net.minecraft.core.BlockPos pixelPos) {
        CHANNEL.send(PacketDistributor.SERVER.noArg(),
                new ConfigureVoxelPixelPacket(crafterPos, pixelPos, 1, 3));
    }

    public static void removeVoxelPixel(net.minecraft.core.BlockPos crafterPos,
                                        net.minecraft.core.BlockPos pixelPos) {
        CHANNEL.send(PacketDistributor.SERVER.noArg(),
                new RemoveVoxelPixelPacket(crafterPos, pixelPos));
    }

    public static void craftBullet(net.minecraft.core.BlockPos crafterPos) {
        CHANNEL.send(PacketDistributor.SERVER.noArg(), new CraftBulletPacket(crafterPos));
    }

    public static final class CraftBulletPacket {
        private final net.minecraft.core.BlockPos crafterPos;

        public CraftBulletPacket(net.minecraft.core.BlockPos crafterPos) {
            this.crafterPos = crafterPos;
        }

        public void encode(FriendlyByteBuf buffer) {
            buffer.writeBlockPos(crafterPos);
        }

        public static CraftBulletPacket decode(FriendlyByteBuf buffer) {
            return new CraftBulletPacket(buffer.readBlockPos());
        }

        public void handle(Supplier<net.minecraftforge.network.NetworkEvent.Context> contextSupplier) {
            net.minecraftforge.network.NetworkEvent.Context context = contextSupplier.get();
            context.enqueueWork(() -> {
                ServerPlayer player = context.getSender();
                if (player == null) {
                    return;
                }
                BlockEntity blockEntity = player.level.getBlockEntity(crafterPos);
                if (!(blockEntity instanceof BulletCrafterBlockEntity)
                        || player.distanceToSqr(crafterPos.getX() + 0.5,
                        crafterPos.getY() + 0.5, crafterPos.getZ() + 0.5) > 64.0) {
                    return;
                }
                net.minecraft.world.item.ItemStack blueprint =
                        player.getItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND);
                if (!blueprint.is(ExampleMod.BULLET_BLUEPRINT.get())) {
                    return;
                }
                int casingSlot = findStack(player, ExampleMod.CASING.get());
                int powderSlot = findStack(player, ExampleMod.GUNPOWDER.get());
                if (casingSlot < 0 || powderSlot < 0) {
                    return;
                }
                int count = BulletBlueprintItem.getCapacity(blueprint) / 10;
                net.minecraft.world.item.ItemStack result = new net.minecraft.world.item.ItemStack(
                        switch (BulletBlueprintItem.getTip(blueprint)) {
                            case ARMOR_PIERCING -> ExampleMod.ARMOR_PIERCING_ROUND.get();
                            case SHOTGUN -> ExampleMod.SHOTGUN_ROUND.get();
                            default -> ExampleMod.BULLET.get();
                        }, count);
                if (!player.getInventory().add(result)) {
                    player.drop(result, false);
                }
                player.getInventory().removeItem(casingSlot, 1);
                player.getInventory().removeItem(powderSlot, 1);
            });
            context.setPacketHandled(true);
        }

        private static int findStack(ServerPlayer player, net.minecraft.world.item.Item item) {
            for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
                if (player.getInventory().getItem(i).is(item)) {
                    return i;
                }
            }
            return -1;
        }
    }

    public static final class RemoveVoxelPixelPacket {
        private final net.minecraft.core.BlockPos crafterPos;
        private final net.minecraft.core.BlockPos pixelPos;

        public RemoveVoxelPixelPacket(net.minecraft.core.BlockPos crafterPos,
                                      net.minecraft.core.BlockPos pixelPos) {
            this.crafterPos = crafterPos;
            this.pixelPos = pixelPos;
        }

        public void encode(FriendlyByteBuf buffer) {
            buffer.writeBlockPos(crafterPos);
            buffer.writeBlockPos(pixelPos);
        }

        public static RemoveVoxelPixelPacket decode(FriendlyByteBuf buffer) {
            return new RemoveVoxelPixelPacket(buffer.readBlockPos(), buffer.readBlockPos());
        }

        public void handle(Supplier<net.minecraftforge.network.NetworkEvent.Context> contextSupplier) {
            net.minecraftforge.network.NetworkEvent.Context context = contextSupplier.get();
            context.enqueueWork(() -> {
                ServerPlayer player = context.getSender();
                if (player == null) {
                    return;
                }
                BlockEntity blockEntity = player.level.getBlockEntity(crafterPos);
                if (blockEntity instanceof GunCrafterBlockEntity crafter
                        && player.distanceToSqr(crafterPos.getX() + 0.5,
                        crafterPos.getY() + 0.5, crafterPos.getZ() + 0.5) <= 64.0) {
                    crafter.removePixel(pixelPos);
                }
            });
            context.setPacketHandled(true);
        }
    }

    public static final class ConfigureVoxelPixelPacket {
        private final net.minecraft.core.BlockPos crafterPos;
        private final net.minecraft.core.BlockPos pixelPos;
        private final int setting;
        private final int offset;

        public ConfigureVoxelPixelPacket(net.minecraft.core.BlockPos crafterPos,
                                         net.minecraft.core.BlockPos pixelPos,
                                         int setting, int offset) {
            this.crafterPos = crafterPos;
            this.pixelPos = pixelPos;
            this.setting = setting;
            this.offset = offset;
        }

        public void encode(FriendlyByteBuf buffer) {
            buffer.writeBlockPos(crafterPos);
            buffer.writeBlockPos(pixelPos);
            buffer.writeInt(setting);
            buffer.writeInt(offset);
        }

        public static ConfigureVoxelPixelPacket decode(FriendlyByteBuf buffer) {
            return new ConfigureVoxelPixelPacket(buffer.readBlockPos(), buffer.readBlockPos(),
                    buffer.readInt(), buffer.readInt());
        }

        public void handle(Supplier<net.minecraftforge.network.NetworkEvent.Context> contextSupplier) {
            net.minecraftforge.network.NetworkEvent.Context context = contextSupplier.get();
            context.enqueueWork(() -> {
                ServerPlayer player = context.getSender();
                if (player == null) {
                    return;
                }
                BlockEntity blockEntity = player.level.getBlockEntity(crafterPos);
                if (blockEntity instanceof GunCrafterBlockEntity crafter
                        && player.distanceToSqr(crafterPos.getX() + 0.5,
                        crafterPos.getY() + 0.5, crafterPos.getZ() + 0.5) <= 64.0) {
                    int nextSetting = (crafter.getPixelSetting(pixelPos) + 1) % 6;
                    int nextOffset = (crafter.getPixelOffset(pixelPos) % 24) + 1;
                    crafter.configurePixel(pixelPos, nextSetting, nextOffset);
                }
            });
            context.setPacketHandled(true);
        }
    }

    public static final class ConfigureBulletPacket {
        private final net.minecraft.core.BlockPos crafterPos;
        private final int lengthDelta;
        private final boolean cycleTip;

        public ConfigureBulletPacket(net.minecraft.core.BlockPos crafterPos, int lengthDelta,
                                     boolean cycleTip) {
            this.crafterPos = crafterPos;
            this.lengthDelta = lengthDelta;
            this.cycleTip = cycleTip;
        }

        public void encode(FriendlyByteBuf buffer) {
            buffer.writeBlockPos(crafterPos);
            buffer.writeInt(lengthDelta);
            buffer.writeBoolean(cycleTip);
        }

        public static ConfigureBulletPacket decode(FriendlyByteBuf buffer) {
            return new ConfigureBulletPacket(buffer.readBlockPos(), buffer.readInt(), buffer.readBoolean());
        }

        public void handle(Supplier<net.minecraftforge.network.NetworkEvent.Context> contextSupplier) {
            net.minecraftforge.network.NetworkEvent.Context context = contextSupplier.get();
            context.enqueueWork(() -> {
                ServerPlayer player = context.getSender();
                if (player == null || !player.getItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND)
                        .is(ExampleMod.BULLET_BLUEPRINT.get())) {
                    return;
                }
                BlockEntity blockEntity = player.level.getBlockEntity(crafterPos);
                if (!(blockEntity instanceof BulletCrafterBlockEntity)
                        || player.distanceToSqr(crafterPos.getX() + 0.5,
                        crafterPos.getY() + 0.5, crafterPos.getZ() + 0.5) > 64.0) {
                    return;
                }
                net.minecraft.world.item.ItemStack blueprint =
                        player.getItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND);
                int length = BulletBlueprintItem.getLength(blueprint);
                BulletBlueprintItem.setLength(blueprint, length + lengthDelta);
                if (cycleTip) {
                    BulletBlueprintItem.Tip tip = BulletBlueprintItem.getTip(blueprint);
                    BulletBlueprintItem.setTip(blueprint, BulletBlueprintItem.Tip.values()
                            [(tip.ordinal() + 1) % BulletBlueprintItem.Tip.values().length]);
                }
            });
            context.setPacketHandled(true);
        }
    }

    public static final class PlaceVoxelPixelPacket {
        private final net.minecraft.core.BlockPos crafterPos;
        private final net.minecraft.core.BlockPos pixelPos;
        private final VoxelPixelType type;

        public PlaceVoxelPixelPacket(net.minecraft.core.BlockPos crafterPos,
                                     net.minecraft.core.BlockPos pixelPos,
                                     VoxelPixelType type) {
            this.crafterPos = crafterPos;
            this.pixelPos = pixelPos;
            this.type = type;
        }

        public void encode(FriendlyByteBuf buffer) {
            buffer.writeBlockPos(crafterPos);
            buffer.writeBlockPos(pixelPos);
            buffer.writeUtf(type.getName());
        }

        public static PlaceVoxelPixelPacket decode(FriendlyByteBuf buffer) {
            return new PlaceVoxelPixelPacket(buffer.readBlockPos(), buffer.readBlockPos(),
                    VoxelPixelType.fromName(buffer.readUtf(32)));
        }

        public void handle(Supplier<net.minecraftforge.network.NetworkEvent.Context> contextSupplier) {
            net.minecraftforge.network.NetworkEvent.Context context = contextSupplier.get();
            context.enqueueWork(() -> {
                ServerPlayer player = context.getSender();
                if (player == null) {
                    return;
                }
                BlockEntity blockEntity = player.level.getBlockEntity(crafterPos);
                if (blockEntity instanceof GunCrafterBlockEntity crafter
                        && player.distanceToSqr(crafterPos.getX() + 0.5,
                        crafterPos.getY() + 0.5, crafterPos.getZ() + 0.5) <= 64.0
                        && type != null) {
                    crafter.placePixel(pixelPos, type);
                }
            });
            context.setPacketHandled(true);
        }
    }
}
