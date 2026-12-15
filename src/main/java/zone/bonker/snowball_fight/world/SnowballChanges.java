package zone.bonker.snowball_fight.world;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SnowballItem;
import net.minecraft.world.item.context.DirectionalPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import zone.bonker.snowball_fight.Config;
import zone.bonker.snowball_fight.SnowballFight;
import zone.bonker.snowball_fight.behavior.BehaviorChanges;

//? if >=1.21.11 {
import net.minecraft.world.entity.projectile.throwableitemprojectile.Snowball;
//?} else {
/*import net.minecraft.world.entity.projectile.Snowball;
 *///?}

@EventBusSubscriber(modid = SnowballFight.MODID)
public class SnowballChanges {
    private static final ParticleOptions ICE_PARTICLE = new BlockParticleOption(ParticleTypes.BLOCK, Blocks.ICE.defaultBlockState());

    @SubscribeEvent
    public static void onProjectileImpact(final ProjectileImpactEvent event) {
        if (event.getProjectile() instanceof Snowball snowball && snowball.level() instanceof ServerLevel level) {
            // particles and sound
            Vec3 location = event.getRayTraceResult().getLocation();
            if (event.getRayTraceResult().getType() == HitResult.Type.ENTITY) location = location.add(0, 0.6, 0);

            SoundEvent sound;
            ParticleOptions particle;
            if (snowball.getItem().is(SnowballFight.ICY_SNOWBALL.get())) {
                //? if < 26.4
                sound = SoundEvents.GLASS_BREAK;
                //? else
                //sound = Blocks.GLASS.defaultBlockState().getSounds(level).hitSound().orElseThrow().value();
                particle = ICE_PARTICLE;
            } else {
                sound = SoundEvents.SNOW_GOLEM_HURT;
                particle = ParticleTypes.SNOWFLAKE;
            }

            level.playSound(null, location.x(), location.y(), location.z(), sound, SoundSource.PLAYERS, 0.8F, 1.4F + level.getRandom().nextFloat() * 0.3F);
            level.sendParticles(particle, location.x(), location.y() + 0.4, location.z(), 20, 0.4, 0.4, 0.4, 0);

            switch (event.getRayTraceResult().getType()) {
                // hurt entity
                case ENTITY -> {
                    Entity entity = ((EntityHitResult) event.getRayTraceResult()).getEntity();

                    // icy snowballs do 50% more damage
                    float baseDamage = snowball.getItem().is(SnowballFight.ICY_SNOWBALL.get()) ?
                            Config.SERVER.icySnowballDamage.get().floatValue() :
                            Config.SERVER.snowballDamage.get().floatValue();
                    // faster snowballs do more damage
                    float damage = (float) snowball.getDeltaMovement().length() * baseDamage;

                    ((EntityHitResult) event.getRayTraceResult()).getEntity().hurt(
                            entity.damageSources().mobProjectile(snowball, snowball.getOwner() instanceof LivingEntity livingEntity ? livingEntity : null),
                            damage);

                    // slow mobs if enabled in config
                    if (Config.SERVER.snowballsSlowMobs.get() && entity instanceof LivingEntity livingEntity) {
                        //? if <=1.21.1
                        //var slowness = MobEffects.MOVEMENT_SLOWDOWN;
                        //? else
                        var slowness = MobEffects.SLOWNESS;

                        livingEntity.addEffect(new MobEffectInstance(slowness, 40, 1));
                    }
                }
                // increase snow layer when impacting the ground
                case BLOCK -> {
                     BlockHitResult hitResult = (BlockHitResult) event.getRayTraceResult();

                    BlockPos pos = hitResult.getBlockPos();
                    BlockState state = level.getBlockState(pos);

                    // don't increase snow layer if the snowball hits the side of a block
                    if (hitResult.getDirection() != Direction.UP) {
                        BlockPos offsetPos = hitResult.getBlockPos().relative(hitResult.getDirection());
                        BlockState offsetState = level.getBlockState(offsetPos);
                        if (level.getBlockState(offsetPos).is(Blocks.SNOW)) {
                            pos = offsetPos;
                            state = offsetState;
                        } else if (level.getBlockState(offsetPos).isAir()) {
                            FallingBlockEntity fallingBlock = FallingBlockEntity.fall(level, offsetPos, Blocks.SNOW.defaultBlockState());
                            fallingBlock.disableDrop();
                            return;
                        }
                    }

                    // if snowball collides with a solid block under 1 layer snow,
                    // modify the snow layer instead of the solid block
                    if (notValidSnowLayer(state)) {
                        pos = pos.above();
                        state = level.getBlockState(pos);

                        // if it still isn't a snow layer
                        if (notValidSnowLayer(state)) {
                            if (state.canBeReplaced(new DirectionalPlaceContext(level, pos, Direction.DOWN, ItemStack.EMPTY, Direction.UP)) && state.getFluidState().isEmpty() && Blocks.SNOW.defaultBlockState().canSurvive(level, pos)) {
                                level.destroyBlock(pos, false);
                                // replace block with snow if possible
                                level.setBlock(pos, Blocks.SNOW.defaultBlockState(), Block.UPDATE_ALL);
                            }

                            // no snow layers to increase
                            return;
                        }
                    }

                    // increase snow layer height
                    if (state.getValue(SnowLayerBlock.LAYERS) < 8) {
                        level.setBlock(pos, state.cycle(SnowLayerBlock.LAYERS), Block.UPDATE_ALL);
                    }
                }
            }
        }
    }

    // is a snow layer block with less than 8 height
    private static boolean notValidSnowLayer(BlockState state) {
        return !state.is(Blocks.SNOW) || state.getValue(SnowLayerBlock.LAYERS) >= 8;
    }

    @SubscribeEvent
    public static void onBlockClicked(final PlayerInteractEvent.RightClickBlock event) {
        ItemStack stack = event.getItemStack();

        //? if <= 1.21.1
        //boolean onCooldown = event.getEntity().getCooldowns().isOnCooldown(stack.getItem());
        //? else
        boolean onCooldown = event.getEntity().getCooldowns().isOnCooldown(stack);

        // click the top face
        if (event.getHitVec().getDirection() != Direction.UP ||
                // require an empty main hand
                event.getHand() != InteractionHand.MAIN_HAND || (!stack.isEmpty() && !stack.is(SnowballFight.SNOWBALL_LAUNCHER.get())) ||
                // when snowball is on cooldown, the above condition succeeds incorrectly
                onCooldown) return;

        BlockPos pos = event.getPos();
        BlockState state = event.getLevel().getBlockState(pos);
        Level level = event.getLevel();

        // the offset to spawn an item at
        int offsetLayers;

        if (state.is(Blocks.SNOW)) {
            int height = state.getValue(SnowLayerBlock.LAYERS);
            if (height > 1) {
                // decrease snow height
                level.setBlock(pos, state.setValue(SnowLayerBlock.LAYERS, --height), Block.UPDATE_ALL);
                offsetLayers = height;
            } else {
                // remove snow block
                level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
                offsetLayers = 0;
            }
        } else if (state.is(Blocks.SNOW_BLOCK) && Blocks.SNOW.defaultBlockState().canSurvive(level, pos)) {
            // replace with snow layers
            level.setBlock(pos, Blocks.SNOW.defaultBlockState().setValue(SnowLayerBlock.LAYERS, 7), Block.UPDATE_ALL);
            offsetLayers = 7;
        } else {
            return;
        }

        // cancelling the events with a SUCCESS result acts like
        // returning SUCCESS from the use method of SnowballItem
        event.setCancellationResult(InteractionResult.SUCCESS);
        event.setCanceled(true);

        //? if < 26.4
        SoundEvent snowBreakSound = SoundEvents.SNOW_BREAK;
        //? else
        //SoundEvent snowBreakSound = Blocks.SNOW.defaultBlockState().getSounds(level).hitSound().orElseThrow().value();
        level.playSound(event.getEntity(), pos, snowBreakSound, SoundSource.BLOCKS, 0.8F + level.getRandom().nextFloat() * 0.4F, 0.8F);

        Vec3 spawnPos = new Vec3(pos.getX() + 0.5, pos.getY() + offsetLayers * 0.125, pos.getZ() + 0.5);
        if (!level.isClientSide()) {
            if (stack.is(SnowballFight.SNOWBALL_LAUNCHER.get()) &&
                    SnowballLauncherItem.getAmmo(stack) < Config.getLauncherAmmoSize() &&
                    (SnowballLauncherItem.getAmmoType(stack) == Items.SNOWBALL || SnowballLauncherItem.getAmmo(stack) == 0)) {
                SnowballLauncherItem.setAmmo(stack, SnowballLauncherItem.getAmmo(stack) + 1);
                SnowballLauncherItem.setAmmoType(stack, Items.SNOWBALL);
            } else {
                //? if <= 1.21.1
                //var spawnReason = MobSpawnType.EVENT;
                //? else
                var spawnReason = EntitySpawnReason.EVENT;

                EntityTypes.ITEM.spawn((ServerLevel) level, entity -> {
                    entity.setItem(new ItemStack(Items.SNOWBALL));
                    entity.setPickUpDelay(5);
                    // spawn at the surface of the snow
                    entity.setPos(spawnPos);
                    // random motion offsets
                    Vec3 delta = new Vec3(
                            level.getRandom().nextFloat() * 0.05F - 0.025F,
                            level.getRandom().nextFloat() * 0.15F - 0.025F,
                            level.getRandom().nextFloat() * 0.05F - 0.025F
                    );
                    delta = delta.add(event.getEntity().getEyePosition().subtract(spawnPos).multiply(0.1, 0.1, 0.1));
                    entity.setDeltaMovement(delta);

                }, pos, spawnReason, false, false);
            }
        } else {
            //? if <26.4
            ParticleOptions particle = ParticleTypes.ITEM_SNOWBALL;//new BlockParticleOption(ParticleTypes.BLOCK, Blocks.SNOW.defaultBlockState());
            //? else
            //ParticleOptions particle = new ItemParticleOption(ParticleTypes.ITEM, Items.SNOWBALL);
            for (int i = 0; i < 20; i++) {
                float angle = level.getRandom().nextFloat() * Mth.TWO_PI;
                level.addParticle(particle, spawnPos.x() + 0.2F * Mth.cos(angle), spawnPos.y(), spawnPos.z() + 0.2F * Mth.sin(angle), 0, 0, 0);
            }
        }
    }

    @SubscribeEvent
    public static void onItemUsed(final PlayerInteractEvent.RightClickItem event) {
        // add 10 tick cooldown to snowballs and tweak throwing logic
        if (event.getItemStack().getItem() instanceof SnowballItem) {
            Level level = event.getEntity().level();
            Player player = event.getEntity();
            ItemStack stack = event.getItemStack();

            level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.SNOWBALL_THROW, SoundSource.NEUTRAL, 0.5F, 0.4F / (level.getRandom().nextFloat() * 0.4F + 0.8F));

            // using 10 ticks for cooldown makes it easy to combo mobs
            if (!player.getAbilities().instabuild)
                //? if <=1.21.1
                //player.getCooldowns().addCooldown(stack.getItem(), Config.SERVER.snowballCooldown.get());
                //? else
                player.getCooldowns().addCooldown(stack, Config.SERVER.snowballCooldown.get());


            Vec3 angle = player.getLookAngle();

            if (!level.isClientSide()) {
                Snowball entity = SnowballFight.snowball(level, player);
                entity.setItem(stack);

                // the default shooting behavior makes vertical velocity influence the snowball's velocity.
                // using shoot() instead of shootFromRotation() removes this behavior to make
                // throwing snowballs while jumping or falling easier to aim
                entity.shoot(angle.x(), angle.y(), angle.z(), 1.4F, 1.0F);

                level.addFreshEntity(entity);
            }

            player.awardStat(Stats.ITEM_USED.get(stack.getItem()));

            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }

            event.setCancellationResult(InteractionResult.SUCCESS);
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onEntityInteract(final PlayerInteractEvent.EntityInteract event) {
        if (event.getLevel() instanceof ServerLevel level &&
                event.getEntity().isCrouching() &&
                event.getTarget().isAlive() &&
                event.getItemStack().getItem() instanceof SnowballLauncherItem &&
                (BehaviorChanges.isSnowballFighter(event.getTarget()) || event.getTarget().getType() == EntityTypes.SNOW_GOLEM) &&
                !SnowballLauncherItem.isHolding((LivingEntity) event.getTarget())) {
            Mob mob = (Mob) event.getTarget();

            // drop current held item
            //? if <=1.21.1
            //mob.spawnAtLocation(mob.getItemBySlot(EquipmentSlot.MAINHAND));
            //? else
            mob.spawnAtLocation(level, mob.getItemBySlot(EquipmentSlot.MAINHAND));

            //set snow golem's item from player's hand
            mob.setItemSlot(EquipmentSlot.MAINHAND, event.getItemStack());
            // make sure mob drops the player's item when it dies
            mob.setGuaranteedDrop(EquipmentSlot.MAINHAND);
            // remove item from player's hand
            event.getEntity().setItemInHand(event.getHand(), ItemStack.EMPTY);
        }
    }

    public static void onSnowLayerLand(Level level, BlockPos pos, FallingBlockEntity entity) {
        BlockState inState = level.getBlockState(pos);
        if (inState.is(Blocks.SNOW) && inState.hasProperty(SnowLayerBlock.LAYERS)) {
            if (inState.getValue(SnowLayerBlock.LAYERS) < 8) {
                level.setBlock(pos, inState.cycle(SnowLayerBlock.LAYERS), Block.UPDATE_ALL);
            } else {
                onSnowLayerLand(level, pos.above(), entity);
            }
        } else {
            boolean canReplace = inState.canBeReplaced(new DirectionalPlaceContext(level, pos, Direction.DOWN, ItemStack.EMPTY, Direction.UP));
            boolean isFree = FallingBlock.isFree(level.getBlockState(pos.below()));
            BlockState onState = level.getBlockState(pos.below());
            boolean canSurvive = entity.getBlockState().canSurvive(level, pos) && !isFree || onState.is(Blocks.SNOW) && onState.getValue(SnowLayerBlock.LAYERS) == 8;
            if (canReplace && canSurvive) {
                level.setBlock(pos, entity.getBlockState(), Block.UPDATE_ALL);
            }
        }
    }
}
