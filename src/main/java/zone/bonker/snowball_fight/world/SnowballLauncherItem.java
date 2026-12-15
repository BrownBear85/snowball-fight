package zone.bonker.snowball_fight.world;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import zone.bonker.snowball_fight.Config;
import zone.bonker.snowball_fight.SnowballFight;

import java.util.function.Consumer;

//? if >=1.21.11 {
import net.minecraft.world.entity.projectile.throwableitemprojectile.Snowball;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.component.TooltipDisplay;
//?} else {
 /*import net.minecraft.world.entity.projectile.Snowball;
import net.minecraft.world.InteractionResultHolder;
import java.util.List;
 *///?}

//? if >=26.4 {
/*import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
 *///?}

public class SnowballLauncherItem extends Item {
    private static final String AMMO_TAG = "Ammo";
    private static final String ITEM_TAG = "AmmoType";
    private static final int STANDARD_COLOR = 0xd6fff8;
    private static final int ICY_COLOR = 0x85adf8;
    private static final Style TOOLTIP_STYLE = Style.EMPTY.withColor(STANDARD_COLOR);

    public SnowballLauncherItem(Properties properties) {
        super(properties);
    }

    //? if <= 1.21.1 {
    /*@Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.BOW;
    }*///?} else {
    @Override
    public ItemUseAnimation getUseAnimation(ItemStack stack) {
        return ItemUseAnimation.BOW;
    }
    //?}

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return Config.getLauncherLoadTime() * Config.getLauncherAmmoSize() + 5;
    }

    // start loading or shoot
    @Override
    //? if <=1.21.1
    //public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
    //? else
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        // shoot
        int ammo = getAmmo(stack);
        if (ammo > 0 && !(player.isCrouching() && ammo < Config.getLauncherAmmoSize())) {
            Vec3 angle = player.getLookAngle();

            Snowball entity = SnowballFight.snowball(level, player);

            Item ammoItem = getAmmoType(stack);
            entity.setItem(new ItemStack(ammoItem));
            entity.shoot(angle.x(), angle.y(), angle.z(), 2.4F, 0.8F);
            level.addFreshEntity(entity);

            if (level.isClientSide())
                level.playLocalSound(player.getX(), player.getY() + 1, player.getZ(), SoundEvents.SNOWBALL_THROW, SoundSource.PLAYERS, 1.2F, 1.0F + level.getRandom().nextFloat() * 0.4F, false);

            if (!player.getAbilities().instabuild)
                //? if <=1.21.1
                //player.getCooldowns().addCooldown(this, Config.getLauncherCooldown());
                //? else
                player.getCooldowns().addCooldown(stack, Config.getLauncherCooldown());

            setAmmo(stack, ammo - 1);
        } else {
            ItemStack ammoStack = getFirstAmmoStack(player, getAmmo(stack) == 0 ? null : getAmmoType(stack));

            // start using
            SoundEvent sound;
            if (player.getAbilities().instabuild || !ammoStack.isEmpty()) {
                player.startUsingItem(hand);
                setAmmoType(stack, ammoStack.isEmpty() ? Items.SNOWBALL : ammoStack.getItem());
                sound = SoundEvents.CROSSBOW_LOADING_START.value();
            } else {
                //? if < 26.4
                sound = SoundEvents.POWDER_SNOW_HIT;
                //? else
                //sound = Blocks.POWDER_SNOW.defaultBlockState().getSounds(level).hitSound().orElseThrow().value();
            }
            if (level.isClientSide())
                level.playLocalSound(player.getX(), player.getY() + 1, player.getZ(), sound, SoundSource.PLAYERS, 0.5F, 1.0F, false);
        }

        //? if <=1.21.1
        //return InteractionResultHolder.consume(stack);
        //? else
        return InteractionResult.CONSUME;
    }

    @Override
    public void onUseTick(Level level, LivingEntity entity, ItemStack stack, int ticksRemaining) {
        if (!level.isClientSide() && entity instanceof Player player) {
            // tick doesn't get called on last tick, so offset ticks by 1 tick to get everything to happen earlier
            ticksRemaining--;
            if (ticksRemaining < Config.getLauncherLoadTime() * Config.getLauncherAmmoSize() && ticksRemaining % Config.getLauncherLoadTime() == 0) {
                // load
                ItemStack ammoStack = getFirstAmmoStack(player, getAmmoType(stack));
                if (getAmmo(stack) < Config.getLauncherAmmoSize() && (player.getAbilities().instabuild || !ammoStack.isEmpty())) {

                    int ammo = getAmmo(stack) + 1;
                    setAmmo(stack, ammo);

                    if (!player.getAbilities().instabuild)
                        ammoStack.shrink(1);

                    //? if < 26.4
                    SoundEvent snowHitSound = SoundEvents.SNOW_HIT;
                    //? else
                    //SoundEvent snowHitSound = Blocks.SNOW.defaultBlockState().getSounds(level).hitSound().orElseThrow().value();
                    level.playSound(null, player.getX(), player.getY() + 1, player.getZ(), snowHitSound, SoundSource.PLAYERS, 1.0F, 0.2F + level.getRandom().nextFloat() * 0.4F);
                }
            }
        }
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return getAmmo(stack) > 0;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Math.round(getAmmo(stack) * 13F / Config.getLauncherAmmoSize());
    }

    @Override
    public int getBarColor(ItemStack stack) {
        if (getAmmoType(stack) == SnowballFight.ICY_SNOWBALL.get()) return ICY_COLOR;
        return STANDARD_COLOR;
    }

    @Override
    //? if <=1.21.1
    //public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
    //? else
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltipConsumer, TooltipFlag flag) {
        //? if <=1.21.1
        //Consumer<Component> tooltipConsumer = tooltip::add;

        if (getAmmo(stack) == 0)
            tooltipConsumer.accept(Component.translatable("item.snowball_fight.snowball_launcher.empty").withStyle(TOOLTIP_STYLE));
        else
            tooltipConsumer.accept(Component.translatable("item.snowball_fight.snowball_launcher.ammo",
                    Component.translatable(getAmmoType(stack).getDescriptionId()), getAmmo(stack), Config.getLauncherAmmoSize()).withStyle(TOOLTIP_STYLE));
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return false;
    }

    // don't automatically shoot after fully loading
    @Override
    public boolean useOnRelease(ItemStack stack) {
        return stack.is(this);
    }

    public static int getAmmo(ItemStack stack) {
        return stack.getOrDefault(SnowballFight.LAUNCHER_AMMO_COUNT, 0);
    }

    public static void setAmmo(ItemStack stack, int ammo) {
        if (ammo <= 0) {
            stack.remove(SnowballFight.LAUNCHER_AMMO_TYPE);
            stack.remove(SnowballFight.LAUNCHER_AMMO_COUNT);
        } else {
            stack.set(SnowballFight.LAUNCHER_AMMO_COUNT, ammo);
        }
    }

    public static Item getAmmoType(ItemStack stack) {
        return stack.getOrDefault(SnowballFight.LAUNCHER_AMMO_TYPE, Items.SNOWBALL);
    }

    public static void setAmmoType(ItemStack stack, Item type) {
        stack.set(SnowballFight.LAUNCHER_AMMO_TYPE, type);
    }

    public static ItemStack getFirstAmmoStack(Player player, @Nullable Item type) {
        for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
            ItemStack inventoryStack = player.getInventory().getItem(slot);
            if (!inventoryStack.isEmpty() &&
                    (type == null && inventoryStack.is(SnowballFight.SNOWBALL_LAUNCHER_AMMO)) ||
                    (type != null && inventoryStack.is(type))) {
                return inventoryStack;
            }
        }
        return ItemStack.EMPTY;
    }

    public static boolean isHolding(LivingEntity entity) {
        return entity.isHolding(stack -> stack.getItem() instanceof SnowballLauncherItem);
    }
}
