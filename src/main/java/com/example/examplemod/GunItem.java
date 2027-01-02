package com.example.examplemod;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

public class GunItem extends Item {
    private final float damage;
    private final int pellets;
    private final int cooldownTicks;
    private final float recoil;

    public GunItem(Properties properties, float damage, int pellets, int cooldownTicks, float recoil) {
        super(properties);
        this.damage = damage;
        this.pellets = pellets;
        this.cooldownTicks = cooldownTicks;
        this.recoil = recoil;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack gun = player.getItemInHand(hand);
        if (player.getCooldowns().isOnCooldown(this)) {
            return InteractionResultHolder.pass(gun);
        }
        int armorBonus = consumeAmmo(player);
        if (armorBonus >= 0) {
            if (!level.isClientSide) {
                int pelletCount = Math.max(1, Math.min(8, pellets));
                for (int i = 0; i < pelletCount; i++) {
                    Arrow arrow = new Arrow(level, player);
                    arrow.setBaseDamage(damage + armorBonus);
                    arrow.setOwner(player);
                    arrow.shootFromRotation(player, player.getXRot(),
                            player.getYRot() + (i - (pelletCount - 1) / 2.0f) * recoil,
                            0.0f, 3.2f, recoil);
                    level.addFreshEntity(arrow);
                }
                level.playSound(null, player.blockPosition(), SoundEvents.GENERIC_EXPLODE,
                        SoundSource.PLAYERS, 0.35f, 1.5f);
                gun.hurtAndBreak(1, player, ignored -> player.broadcastBreakEvent(hand));
            }
            player.getCooldowns().addCooldown(this, cooldownTicks);
            return InteractionResultHolder.consume(gun);
        }
        return InteractionResultHolder.pass(gun);
    }

    private int consumeAmmo(Player player) {
        if (player.getAbilities().instabuild) {
            return 0;
        }
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (stack.getItem() instanceof MagazineItem magazine && magazine.consumeRound(stack)) {
                return 0;
            }
        }
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            int bonus = 0;
            if (stack.is(ExampleMod.COPPER_ARMOR_PIERCING_ROUND.get())) {
                bonus = 1;
            } else if (stack.is(ExampleMod.GOLD_ARMOR_PIERCING_ROUND.get())) {
                bonus = 2;
            } else if (stack.is(ExampleMod.ARMOR_PIERCING_ROUND.get())) {
                bonus = 3;
            } else if (stack.is(ExampleMod.DIAMOND_ARMOR_PIERCING_ROUND.get())) {
                bonus = 5;
            } else if (stack.is(ExampleMod.NETHERITE_ARMOR_PIERCING_ROUND.get())) {
                bonus = 8;
            } else if (!stack.is(ExampleMod.BULLET.get()) && !stack.is(ExampleMod.SHOTGUN_ROUND.get())) {
                continue;
            }
            if (stack.is(ExampleMod.SHOTGUN_ROUND.get())) {
                stack.shrink(1);
                return 0;
            }
            stack.shrink(1);
            return bonus;
        }
        return -1;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.BOW;
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return 20;
    }
}
