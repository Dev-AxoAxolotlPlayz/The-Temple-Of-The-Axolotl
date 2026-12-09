package com.devaxo.templeoftheaxolotl.mixin;
import com.devaxo.templeoftheaxolotl.underworld.UnderworldSpectres;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
@Mixin(Entity.class)
public abstract class SpectreMovementMixin {
 @ModifyVariable(method="move(Lnet/minecraft/world/entity/MoverType;Lnet/minecraft/world/phys/Vec3;)V",at=@At("HEAD"),argsOnly=true,ordinal=0)
 private Vec3 tota$stayInRegion(Vec3 motion){Entity e=(Entity)(Object)this;if(!e.level().isClientSide())motion=com.devaxo.templeoftheaxolotl.underworld.BoundedAerialSwim.bound(e,motion);if(!e.level().isClientSide()&&UnderworldSpectres.ghost(e)&&e.getType()==net.minecraft.world.entity.EntityType.WANDERING_TRADER&&motion.horizontalDistanceSqr()>.35*.35){double scale=.35/Math.sqrt(motion.horizontalDistanceSqr());motion=new Vec3(motion.x*scale,motion.y,motion.z*scale);e.setDeltaMovement(motion);}if(UnderworldSpectres.permits(e,e.getX()+motion.x,e.getZ()+motion.z))return motion;if(UnderworldSpectres.permits(e,e.getX()+motion.x,e.getZ()))return new Vec3(motion.x,motion.y,0);if(UnderworldSpectres.permits(e,e.getX(),e.getZ()+motion.z))return new Vec3(0,motion.y,motion.z);return new Vec3(0,motion.y,0);}
}
