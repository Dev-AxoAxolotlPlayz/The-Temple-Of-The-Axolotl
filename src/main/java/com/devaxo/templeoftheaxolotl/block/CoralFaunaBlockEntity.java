package com.devaxo.templeoftheaxolotl.block;
import com.devaxo.templeoftheaxolotl.reef.ReefBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import software.bernie.geckolib.animatable.GeoBlockEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;
public final class CoralFaunaBlockEntity extends BlockEntity implements GeoBlockEntity {
    private final AnimatableInstanceCache cache=GeckoLibUtil.createInstanceCache(this);
    public CoralFaunaBlockEntity(BlockPos pos,BlockState state){super(ReefBlockEntities.CORAL_FAUNA.get(),pos,state);}
    public boolean lunar(){return getBlockState().getBlock() instanceof CoralFaunaBlock block&&block.lunar();}
    public int size(){return getBlockState().getBlock() instanceof CoralFaunaBlock block?block.size():1;}
    @Override public void registerControllers(AnimatableManager.ControllerRegistrar controllers){
        controllers.add(new AnimationController<>(this,"gentle_reef_sway",5,state->{
            state.setAnimation(RawAnimation.begin().thenLoop("animation.coral_fauna.sway"));
            return PlayState.CONTINUE;
        }));
    }
    @Override public AnimatableInstanceCache getAnimatableInstanceCache(){return cache;}
}
