package org.kill.wpr.entities;

import net.fabricmc.fabric.api.item.v1.EquipmentSlotProvider;
import net.minecraft.block.BlockState;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.*;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Equipment;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.ServerWorldAccess;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;
import org.kill.wpr.sounds.ModSounds;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

public class UnraveledEntity extends PathAwareEntity implements GeoEntity {
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public UnraveledEntity(EntityType<? extends PathAwareEntity> entityType, World world) {
        super(entityType, world);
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
    }

    public static DefaultAttributeContainer.Builder createAttributes() {
        return MobEntity.createMobAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 100.0)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.3)
                .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 5)
                .add(EntityAttributes.GENERIC_ATTACK_KNOCKBACK, 1)
                .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 600);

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
    public @Nullable EntityData initialize(ServerWorldAccess world, LocalDifficulty difficulty, SpawnReason spawnReason, @Nullable EntityData entityData) {
        Registry<Enchantment> evilmanageridkwhattocallit = world.getRegistryManager().get(RegistryKeys.ENCHANTMENT);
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
        equipStack(EquipmentSlot.MAINHAND, hand);
        
        setEquipmentDropChance(EquipmentSlot.MAINHAND, 1.0F);
        return super.initialize(world, difficulty, spawnReason, entityData);
    }

    @Override
    public boolean tryAttack(Entity target) {
        triggerAnim("attack_controller", "attack");
        return super.tryAttack(target);
    }
}