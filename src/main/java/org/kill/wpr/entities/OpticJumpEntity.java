package org.kill.wpr.entities;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.world.World;

import java.util.UUID;

public class OpticJumpEntity extends PathAwareEntity {
    private int discardAt;
    private static final double speed = 1.0;

    private enum Phase { CLIMB, WALK, DONE }

    private Phase phase = Phase.CLIMB;
    private UUID targetUuid;
    private double topY;
    private double climbX;
    private double climbZ;

    public OpticJumpEntity(EntityType<? extends PathAwareEntity> entityType, World world) {
        super(entityType, world);
    }

    public void startCutscene(ServerPlayerEntity player, double topY) {
        this.targetUuid = player.getUuid();
        this.topY = topY;
        this.climbX = this.getX();
        this.climbZ = this.getZ();
        this.phase = Phase.CLIMB;
    }

    @Override
    protected void mobTick() {
        super.mobTick();
        if (this.getWorld().isClient) {return;}

        if (this.phase == Phase.DONE) {
            if (age >= this.discardAt) {
                discard();
            }
            return;
        }

        PlayerEntity player = this.targetUuid == null ? null : getWorld().getPlayerByUuid(this.targetUuid);
        if (player == null) {discard(); return;}

        if (this.phase == Phase.CLIMB) {
            getMoveControl().moveTo(this.climbX, topY, this.climbZ - 1, speed);
            if (getY() >= topY) {this.phase = Phase.WALK;}
        }

        if (this.phase == Phase.WALK) {
            if (age % 20 == 0) {
                getNavigation().startMovingTo(player, speed);
            }

            lookAtEntity(player, 30, 30);

            if (squaredDistanceTo(player) <= 4) {
                if (tryAttack(player)) {
                    phase = Phase.DONE;
                    this.discardAt = this.age + 100;
                }
            }
        }
    }

    public static DefaultAttributeContainer.Builder createAttributes() {
        return MobEntity.createMobAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 666.0)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.3)
                .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 1)
                .add(EntityAttributes.GENERIC_ATTACK_KNOCKBACK, 1.5)
                .add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 1.0)
                .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 200);
    }
}