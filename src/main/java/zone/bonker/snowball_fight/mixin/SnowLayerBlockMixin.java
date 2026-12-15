package zone.bonker.snowball_fight.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Fallable;
import net.minecraft.world.level.block.SnowLayerBlock;
import org.spongepowered.asm.mixin.Mixin;
import zone.bonker.snowball_fight.world.SnowballChanges;

@Mixin(SnowLayerBlock.class)
public class SnowLayerBlockMixin implements Fallable {
    @Override
    public void onBrokenAfterFall(Level level, BlockPos pos, FallingBlockEntity entity) {
        SnowballChanges.onSnowLayerLand(level, pos, entity);
    }
}
