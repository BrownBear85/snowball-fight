package zone.bonker.snowball_fight.behavior;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SnowballItem;
import zone.bonker.snowball_fight.SnowballFight;
import zone.bonker.snowball_fight.world.SnowballLauncherItem;

import java.util.EnumSet;

//? if >=1.21.11 {
import net.minecraft.world.entity.animal.golem.SnowGolem;
import net.minecraft.world.entity.projectile.throwableitemprojectile.Snowball;
//?} else {
 /*import net.minecraft.world.entity.animal.SnowGolem;
import net.minecraft.world.entity.projectile.Snowball;
 *///?}

//? if >= 26.3
import net.minecraft.world.item.component.SwingAnimation;

public class SnowballAttackGoal extends Goal {
    private final Mob mob;
    private final double speedModifier;
    private final int attackInterval;
    private final float attackRadiusSqr;
    private int attackTime = -1;
    private int seeTime;
    private boolean strafingClockwise;
    private boolean strafingBackwards;
    private int strafingTime = -1;

    public SnowballAttackGoal(Mob mob, double speedModifier, int attackInterval, float attackRadius) {
        this.mob = mob;
        this.speedModifier = speedModifier;
        this.attackInterval = attackInterval;
        this.attackRadiusSqr = attackRadius * attackRadius;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    public boolean canUse() {
        return mob.getTarget() != null && mob.getTarget().isAlive() && !mob.getTarget().isInvulnerable() && isHoldingSnowball();
    }

    protected boolean isHoldingSnowball() {
        return mob instanceof SnowGolem || mob.isHolding(stack -> stack.getItem() instanceof SnowballItem || stack.getItem() instanceof SnowballLauncherItem);
    }

    public boolean canContinueToUse() {
        return (canUse() || !mob.getNavigation().isDone()) && isHoldingSnowball();
    }

    public void start() {
        super.start();
        mob.setAggressive(true);
    }

    public void stop() {
        super.stop();
        mob.setAggressive(false);
        seeTime = 0;
        attackTime = -1;
    }

    public boolean requiresUpdateEveryTick() {
        return true;
    }

    public void tick() {
        LivingEntity target = mob.getTarget();
        if (target != null) {
            boolean launcher = SnowballLauncherItem.isHolding(mob);

            double distanceSqr = mob.distanceToSqr(target.getX(), target.getY(), target.getZ());
            boolean hasLineOfSight = mob.getSensing().hasLineOfSight(target);
            boolean seenTarget = seeTime > 0;
            if (hasLineOfSight != seenTarget) {
                seeTime = 0;
            }

            if (hasLineOfSight) {
                ++seeTime;
            } else {
                --seeTime;
            }

            // has seen target for 1 second
            if (!(distanceSqr > attackRadiusSqr) && seeTime >= 20) {
                // tick strafing
                mob.getNavigation().stop();
                ++strafingTime;
            } else {
                // move towards target
                mob.getNavigation().moveTo(target, speedModifier);
                strafingTime = -1;
            }

            // if strafed for 1 second since
            if (strafingTime >= 20) {
                // 30% chance to switch rotation directions
                if (mob.getRandom().nextFloat() < 0.3D) {
                    strafingClockwise = !strafingClockwise;
                }
                // 30% chance to switch directions
                if (mob.getRandom().nextFloat() < 0.3D) {
                    strafingBackwards = !strafingBackwards;
                }
                // reset strafe time
                strafingTime = 0;
            }

            // if currently strafing
            if (strafingTime > -1) {
                if (distanceSqr > (attackRadiusSqr * 0.75F)) {
                    // don't strafe backwards if that would move out of target range
                    strafingBackwards = false;
                } else if (distanceSqr < (attackRadiusSqr * 0.25F)) {
                    // strafe backwards if too close to target
                    strafingBackwards = true;
                }

                mob.getMoveControl().strafe(strafingBackwards ? -0.5F : 0.5F, strafingClockwise ? 0.5F : -0.5F);

                if (mob.getControlledVehicle() instanceof Mob vehicle) {
                    vehicle.lookAt(target, 30.0F, 30.0F);
                }
                mob.lookAt(target, 30.0F, 30.0F);
            } else {
                mob.getLookControl().setLookAt(target, 30.0F, 30.0F);
            }

            if (distanceSqr < attackRadiusSqr && --attackTime <= 0 && seeTime >= -60) {
                performSnowballAttack(target);
                attackTime = launcher ? attackInterval * 3 / 4 : attackInterval;
            }
        }
    }

    public void performSnowballAttack(LivingEntity target) {
        ItemStack stack = mob.getMainHandItem();
        boolean launcher = stack.getItem() instanceof SnowballLauncherItem;

        if (!launcher) {
            //? if >=26.3
            mob.swing(InteractionHand.MAIN_HAND, SwingAnimation.DEFAULT);
            //? else
            //mob.swing(InteractionHand.MAIN_HAND);
        }

        Item ammoType = launcher
                ? SnowballLauncherItem.getAmmoType(stack)
                : stack.getItem();
        Snowball snowball = SnowballFight.snowball(mob.level(), mob);
        snowball.setItem(new ItemStack(ammoType));

        if (launcher) {
            int ammo = SnowballLauncherItem.getAmmo(stack);
            if (ammo > 0) {
                SnowballLauncherItem.setAmmo(stack, ammo - 1);
            }
        }

        double eyeY = target.getEyeY() - 1.1F;
        double dx = target.getX() - mob.getX();
        double dy = eyeY - snowball.getY();
        double dz = target.getZ() - mob.getZ();
        double scaledDistance = Math.sqrt(dx * dx + dz * dz) * (launcher ? 0.08F : 0.2);

        float velocity = switch (target.level().getDifficulty()) {
            case NORMAL -> 1.6F;
            case HARD -> 1.8F;
            default -> 1.4F;
        };

        if (launcher) velocity *= 1.3F;

        snowball.shoot(dx, dy + scaledDistance, dz, velocity, launcher ? 3 : 10);

        mob.playSound(SoundEvents.SNOW_GOLEM_SHOOT, 1.0F, 0.4F / (mob.getRandom().nextFloat() * 0.4F + 0.8F));

        mob.level().addFreshEntity(snowball);
    }
}
