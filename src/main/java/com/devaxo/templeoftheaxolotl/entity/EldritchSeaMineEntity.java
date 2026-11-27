package com.devaxo.templeoftheaxolotl.entity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraft.network.syncher.SynchedEntityData;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;
import java.util.UUID;
/** A visible, non-gravity, block-sized hazard. Explosion remains authoritative
 * in the boss's swept player-collision simulation, never in client rendering. */
public final class EldritchSeaMineEntity extends Entity implements GeoEntity {
    private final AnimatableInstanceCache cache=GeckoLibUtil.createInstanceCache(this);
    private UUID owner;
    public EldritchSeaMineEntity(EntityType<? extends EldritchSeaMineEntity> type,Level level) {
        super(type,level); noPhysics=true; setNoGravity(true);
    }
    public void setBoss(UUID id){owner=id;}
    public UUID boss(){return owner;}
    @Override protected void defineSynchedData(SynchedEntityData.Builder builder) { }
    @Override protected void readAdditionalSaveData(CompoundTag tag) {
        owner=tag.hasUUID("EldritchMineOwner")?tag.getUUID("EldritchMineOwner"):null;
    }
    @Override protected void addAdditionalSaveData(CompoundTag tag) {
        if(owner!=null)tag.putUUID("EldritchMineOwner",owner);
    }
    @Override public void tick(){
        super.tick();noPhysics=true;setNoGravity(true);setDeltaMovement(Vec3.ZERO);
        if(level() instanceof ServerLevel server && tickCount%100==0 &&
                (owner==null || !(server.getEntity(owner) instanceof AxoCthuluEntity boss) || !boss.isAlive()))discard();
    }
    @Override public boolean isPushable(){return false;}
    @Override public boolean canBeCollidedWith(){return false;}
    @Override public boolean isPickable(){return false;}
    @Override public void registerControllers(AnimatableManager.ControllerRegistrar controllers) { }
    @Override public AnimatableInstanceCache getAnimatableInstanceCache(){return cache;}
}
