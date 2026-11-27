package com.devaxo.templeoftheaxolotl.celestial;
import com.devaxo.templeoftheaxolotl.reef.ReefBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import software.bernie.geckolib.animatable.GeoBlockEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;
/** Rendering anchor only; table's existing vanilla crafting menu is unchanged. */
public final class CelestialTableEntity extends BlockEntity implements GeoBlockEntity {
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    public CelestialTableEntity(BlockPos pos, BlockState state) { super(ReefBlockEntities.CELESTIAL_TABLE.get(), pos, state); }
    @Override public void registerControllers(AnimatableManager.ControllerRegistrar controllers) { }
    @Override public AnimatableInstanceCache getAnimatableInstanceCache() { return cache; }
}
