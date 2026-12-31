package org.kill.wpr.entities;

import net.minecraft.command.argument.EntityAnchorArgumentType;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.PotionContentsComponent;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.*;
import net.minecraft.entity.ai.RangedAttackMob;
import net.minecraft.entity.ai.TargetPredicate;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.*;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.item.BowItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.trim.*;
import net.minecraft.potion.Potions;
import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Box;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.ServerWorldAccess;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

import javax.swing.*;
import java.util.ArrayList;
import java.util.List;

public class UnraveledEntity extends HostileEntity implements GeoEntity, RangedAttackMob {
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private boolean hasPoisoned = false;
    private boolean hasSlowness = false;
    private boolean hasHit = false;
    private boolean overrideShoot = false;
    private int ticker = 0;
    private ItemStack sword;

    public UnraveledEntity(EntityType<? extends HostileEntity> entityType, World world) {
        super(entityType, world);
    }

    public static DefaultAttributeContainer.Builder createAttributes() {
        return MobEntity.createMobAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 100.0)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.4)
                .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 5)
                .add(EntityAttributes.GENERIC_ATTACK_KNOCKBACK, 1)
                .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 600);

    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "controller", 5, event -> {
            if (event.isMoving()) {
                return event.setAndContinue(RawAnimation.begin().thenLoop("runalt"));
            }
            return event.setAndContinue(RawAnimation.begin().thenLoop("idle"));
        }));
        controllers.add(new AnimationController<>(this, "attack_controller", 0, event -> PlayState.STOP)
                .triggerableAnim("attack", RawAnimation.begin().thenPlay("attack")));

        controllers.add(new AnimationController<>(this, "attackbow_controller", 0, event -> PlayState.STOP)
                .triggerableAnim("attackbow", RawAnimation.begin().thenPlay("attackbow")));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }

    @Override
    protected void initGoals() {
        this.targetSelector.add(1, new ActiveTargetGoal<>(this, PlayerEntity.class, true));

        this.goalSelector.add(2, new MeleeAttackGoal(this, 1.2, false));
        this.goalSelector.add(3, new LookAtEntityGoal(this, PlayerEntity.class, 100));
    }

    @Override
    protected void mobTick() {
        ticker++;
        super.mobTick();
        ItemStack hand = getMainHandStack();

        LivingEntity attacking = this.getTarget() != null
                ? this.getTarget()
                : this.getWorld().getClosestPlayer(this.getX(), this.getY(), this.getZ(), 200, true);

        if (attacking == null) return;

        hasPoisoned = attacking.hasStatusEffect(StatusEffects.POISON);
        hasSlowness = attacking.hasStatusEffect(StatusEffects.SLOWNESS);

        if (squaredDistanceTo(attacking) >= 8 && ticker % 30 == 0 && this.canSee(attacking)) {
            overrideShoot = true;
            this.tryAttack(attacking);
        }

        if (sword == null) {return;}

        if (ticker % 5 == 0 && !hand.isOf(sword.getItem()) && squaredDistanceTo(attacking) < 8) equipStack(EquipmentSlot.MAINHAND, sword.copy());
    }

    @Override
    public @Nullable EntityData initialize(ServerWorldAccess world, LocalDifficulty difficulty, SpawnReason spawnReason, @Nullable EntityData entityData) {
        net.minecraft.registry.DynamicRegistryManager registryManager = world.getRegistryManager();
        Registry<Enchantment> evilmanageridkwhattocallit = registryManager.get(RegistryKeys.ENCHANTMENT);
        RegistryEntry<Enchantment> fire_aspect = evilmanageridkwhattocallit.getEntry(Enchantments.FIRE_ASPECT).orElseThrow();
        RegistryEntry<Enchantment> sharpness = evilmanageridkwhattocallit.getEntry(Enchantments.SHARPNESS).orElseThrow();
        RegistryEntry<Enchantment> sweep = evilmanageridkwhattocallit.getEntry(Enchantments.SWEEPING_EDGE).orElseThrow();
        RegistryEntry<Enchantment> mending = evilmanageridkwhattocallit.getEntry(Enchantments.MENDING).orElseThrow();
        RegistryEntry<Enchantment> unbreaking = evilmanageridkwhattocallit.getEntry(Enchantments.UNBREAKING).orElseThrow();
        ItemStack hand = new ItemStack(Items.GOLDEN_SWORD);
        hand.addEnchantment(fire_aspect, 2);
        hand.addEnchantment(sharpness, 11);
        hand.addEnchantment(sweep, 3);
        hand.addEnchantment(mending, 1);
        hand.addEnchantment(unbreaking, 3);
        sword = hand.copy();

        ItemStack helmet = new ItemStack(Items.IRON_HELMET);
        ItemStack chestplate = new ItemStack(Items.NETHERITE_CHESTPLATE);
        ItemStack leggings = new ItemStack(Items.DIAMOND_LEGGINGS);
        ItemStack boots = new ItemStack(Items.DIAMOND_BOOTS);

        RegistryEntry<ArmorTrimMaterial> material = registryManager
                .get(RegistryKeys.TRIM_MATERIAL)
                .entryOf(ArmorTrimMaterials.REDSTONE);

        RegistryEntry<ArmorTrimPattern> flowpattern = registryManager
                .get(RegistryKeys.TRIM_PATTERN)
                .entryOf(ArmorTrimPatterns.FLOW);

        RegistryEntry<ArmorTrimPattern> sentrypattern = registryManager
                .get(RegistryKeys.TRIM_PATTERN)
                .entryOf(ArmorTrimPatterns.SENTRY);

        RegistryEntry<ArmorTrimPattern> wayfinderpattern = registryManager
                .get(RegistryKeys.TRIM_PATTERN)
                .entryOf(ArmorTrimPatterns.WAYFINDER);

        RegistryEntry<ArmorTrimPattern> dunepattern = registryManager
                .get(RegistryKeys.TRIM_PATTERN)
                .entryOf(ArmorTrimPatterns.DUNE);

        helmet.set(DataComponentTypes.TRIM, new ArmorTrim(material, flowpattern));
        chestplate.set(DataComponentTypes.TRIM, new ArmorTrim(material, sentrypattern));
        leggings.set(DataComponentTypes.TRIM, new ArmorTrim(material, wayfinderpattern));
        boots.set(DataComponentTypes.TRIM, new ArmorTrim(material, dunepattern));

        equipStack(EquipmentSlot.HEAD, helmet);
        equipStack(EquipmentSlot.CHEST, chestplate);
        equipStack(EquipmentSlot.LEGS, leggings);
        equipStack(EquipmentSlot.FEET, boots);

        equipStack(EquipmentSlot.MAINHAND, sword);

        setEquipmentDropChance(EquipmentSlot.MAINHAND, 1.0F);
        return super.initialize(world, difficulty, spawnReason, entityData);
    }

    @Override
    public boolean tryAttack(Entity target) {
        if (overrideShoot && target instanceof LivingEntity livingTarget) {
            if (!this.getWorld().isClient) {
                equipStack(EquipmentSlot.MAINHAND, new ItemStack(Items.BOW));
                this.lookAt(EntityAnchorArgumentType.EntityAnchor.EYES, target.getEyePos());

                this.shootAt(livingTarget, 1.0F);

                triggerAnim("attackbow_controller", "attackbow");
                overrideShoot = false;
                return true;
            }
        }

        triggerAnim("attack_controller", "attack");
        hasHit = true;
        return super.tryAttack(target);
    }

    @Override
    public ItemStack getProjectileType(ItemStack stack) {
        ItemStack arrowstack = new ItemStack(Items.TIPPED_ARROW);

        if (!hasPoisoned) {
            arrowstack.set(
                    DataComponentTypes.POTION_CONTENTS,
                    new PotionContentsComponent(Potions.LONG_POISON)
            );
            hasPoisoned = true;
        } else if (!hasSlowness) {
            arrowstack.set(
                    DataComponentTypes.POTION_CONTENTS,
                    new PotionContentsComponent(Potions.LONG_SLOWNESS)
            );
        }
        else {
            arrowstack.set(
                    DataComponentTypes.POTION_CONTENTS,
                    new PotionContentsComponent(Potions.STRONG_HARMING)
            );
        }
        return arrowstack;
    }

    @Override
    public void shootAt(LivingEntity target, float pullProgress) {
        ItemStack itemStack = this.getStackInHand(ProjectileUtil.getHandPossiblyHolding(this, Items.BOW));
        ItemStack itemStack2 = this.getProjectileType(itemStack);
        PersistentProjectileEntity persistentProjectileEntity = this.createArrowProjectile(itemStack2, pullProgress, itemStack);
        double d = target.getX() - this.getX();
        double e = target.getBodyY(0.3333333333333333) - persistentProjectileEntity.getY();
        double f = target.getZ() - this.getZ();
        double g = Math.sqrt(d * d + f * f);
        persistentProjectileEntity.setVelocity(d, e + g * (double)0.2F, f, 1.6F, (float)(14 - this.getWorld().getDifficulty().getId() * 4));
        this.playSound(SoundEvents.ENTITY_SKELETON_SHOOT, 1.0F, 1.0F / (this.getRandom().nextFloat() * 0.4F + 0.8F));
        this.getWorld().spawnEntity(persistentProjectileEntity);
    }

    protected PersistentProjectileEntity createArrowProjectile(ItemStack arrow, float damageModifier, @Nullable ItemStack shotFrom) {
        return ProjectileUtil.createArrowProjectile(this, arrow, damageModifier, shotFrom);
    }
}