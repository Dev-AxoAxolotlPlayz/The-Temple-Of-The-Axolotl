package com.devaxo.templeoftheaxolotl.reef;

import com.devaxo.templeoftheaxolotl.event.StarryOowooShield;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Single-item display, with powered OowoO charging for plated Celestial armor. */
public final class StarryPedestalEntity extends BlockEntity implements software.bernie.geckolib.animatable.GeoBlockEntity {
    private final software.bernie.geckolib.animatable.instance.AnimatableInstanceCache geoCache = software.bernie.geckolib.util.GeckoLibUtil.createInstanceCache(this);
    @Override public void registerControllers(software.bernie.geckolib.animation.AnimatableManager.ControllerRegistrar controllers) { }
    @Override public software.bernie.geckolib.animatable.instance.AnimatableInstanceCache getAnimatableInstanceCache() { return geoCache; }
    /** Immediate local visual reset; the server still owns actual inventory changes. */
    public void clearClientPreview() {
        if (level != null && level.isClientSide) held = ItemStack.EMPTY;
    }

    private ItemStack held = ItemStack.EMPTY;
    private boolean arcActive;
    private int homecomingTicks;
    private int lastBlooms;
    private static final int HOMECOMING_DURATION = 100; // five seconds at 20 TPS
    public boolean isHomecomingCharging() { return homecomingTicks > 0; }
    public float homecomingProgress() { return Math.min(1.0f, homecomingTicks / (float)HOMECOMING_DURATION); }
    /** Expose the same animation/arc pipeline while the Tesseract has left the slot. */
    public boolean arcActive(){return isHomecomingCharging() || (arcActive && !held.isEmpty());}
    private void setArcActive(boolean active){
        if(arcActive!=active){arcActive=active;sync();}
    }
    public StarryPedestalEntity(BlockPos pos,BlockState state){super(ReefBlockEntities.STARRY_PEDESTAL.get(),pos,state);}
    public ItemStack held(){return held.copy();}
    public boolean insert(ItemStack stack){
        if(isHomecomingCharging() || !held.isEmpty() || stack.isEmpty())return false;
        held=stack.copyWithCount(1);setArcActive(false);sync();return true;
    }
    public ItemStack extract(){
        if(isHomecomingCharging()) return ItemStack.EMPTY;
        ItemStack result=held;held=ItemStack.EMPTY;setArcActive(false);sync();return result;
    }
    /** Owner-independent ingredient recovery for a destroyed/interrupted pedestal. */
    public ItemStack abortHomecoming(){
        if(!isHomecomingCharging())return extract();
        homecomingTicks=0;lastBlooms=currentBlooms();
        held=ItemStack.EMPTY;setArcActive(false);sync();
        return new ItemStack(com.devaxo.templeoftheaxolotl.item.ModItems.CELESTIAL_TESSERACT.get());
    }
    private int currentBlooms() {
        if(level==null)return 0;
        int mask=0;
        var directions=net.minecraft.core.Direction.Plane.HORIZONTAL;
        for(var direction:directions){
            if(level.getBlockState(worldPosition.relative(direction)).is(
                    com.devaxo.templeoftheaxolotl.cosmic.CosmicFloraBlocks.POTTED_PEARLESCENT_HIBISCUS.get()))
                mask|=1<<direction.get2DDataValue();
        }
        return mask;
    }
    private net.minecraft.core.Direction homecomingDirection(ServerLevel server,int freshBlooms){
        for(net.minecraft.core.Direction front:net.minecraft.core.Direction.Plane.HORIZONTAL){
            int bit=1<<front.get2DDataValue();
            // The flower must just have been planted, not already sitting in a pot.
            if((freshBlooms&bit)==0)continue;
            if(!server.getBlockState(worldPosition.relative(front)).is(
                    com.devaxo.templeoftheaxolotl.cosmic.CosmicFloraBlocks.POTTED_PEARLESCENT_HIBISCUS.get()))continue;
            var rear=server.getBlockState(worldPosition.relative(front.getOpposite()));
            if(!rear.is(com.devaxo.templeoftheaxolotl.registry.ModBlocks.ABYSSAL_TORCH.get()))continue;
            if(rear.hasProperty(com.devaxo.templeoftheaxolotl.block.AbyssalTorchBlock.HALF)
                    && rear.getValue(com.devaxo.templeoftheaxolotl.block.AbyssalTorchBlock.HALF)
                        != net.minecraft.world.level.block.state.properties.DoubleBlockHalf.LOWER)continue;
            return front;
        }
        return null;
    }
    private boolean sonsPresent(ServerLevel server){
        var bounds=new net.minecraft.world.phys.AABB(worldPosition).inflate(3.0);
        var above=server.getEntitiesOfClass(com.devaxo.templeoftheaxolotl.entity.AxolotlAbsoluteEntity.class,
                bounds, a->a.isAlive() && a.isOrderedToSit() && a.position().distanceToSqr(worldPosition.getCenter())<=9.0);
        var wrath=server.getEntitiesOfClass(com.devaxo.templeoftheaxolotl.entity.TameableWrathEntity.class,
                bounds, a->a.isAlive() && a.isOrderedToSit() && a.position().distanceToSqr(worldPosition.getCenter())<=9.0);
        return !above.isEmpty() && !wrath.isEmpty();
    }
    private boolean alreadySummoned(ServerLevel server){
        return !server.getEntitiesOfClass(com.devaxo.templeoftheaxolotl.entity.AxolotlAllfatherEntity.class,
                new net.minecraft.world.phys.AABB(worldPosition).inflate(48),
                a->a.isAlive()).isEmpty();
    }
    private void tickHomecoming(ServerLevel server){
        int blooms=currentBlooms();
        int fresh=blooms&~lastBlooms;
        lastBlooms=blooms;
        if(homecomingTicks==0){
            if(!held.is(com.devaxo.templeoftheaxolotl.item.ModItems.CELESTIAL_TESSERACT.get()))return;
            if(homecomingDirection(server,fresh)==null || !sonsPresent(server) || alreadySummoned(server))return;
            // The crown gem leaves the pedestal the instant the summoning starts.
            held=ItemStack.EMPTY;
            homecomingTicks=2;
            arcActive=true;
            sync();
            return;
        }
        // Never sacrifice the sons or destroy the moai/flower; restore the gem on failure.
        if(homecomingDirection(server,blooms)==null || !sonsPresent(server) || alreadySummoned(server)){
            held=new ItemStack(com.devaxo.templeoftheaxolotl.item.ModItems.CELESTIAL_TESSERACT.get());
            homecomingTicks=0;arcActive=false;sync();return;
        }
        homecomingTicks+=2;
        if(homecomingTicks<HOMECOMING_DURATION){if(homecomingTicks%10==0)sync();return;}
        var father=com.devaxo.templeoftheaxolotl.entity.ModEntities.AXOLOTL_ALLFATHER.get().create(server);
        if(father!=null){
            father.setPersistenceRequired();
            father.setHealth(father.getMaxHealth());
            father.moveTo(worldPosition.getX()+.5,worldPosition.getY()+2.15,worldPosition.getZ()+.5,
                    server.random.nextFloat()*360.0F,0);
        }
        if(father==null || !server.noCollision(father) || !server.addFreshEntity(father)){
            held=new ItemStack(com.devaxo.templeoftheaxolotl.item.ModItems.CELESTIAL_TESSERACT.get());
        } else {
            // The tesseract now lives in the Allfather's orbital crown.
            server.sendParticles(net.minecraft.core.particles.ParticleTypes.END_ROD,
                    father.getX(),father.getY()+1.0,father.getZ(),60,1.0,1.0,1.0,.05);
        }
        homecomingTicks=0;arcActive=false;sync();
    }
    private void sync(){
        setChanged();
        if (level instanceof ServerLevel server) {
            // Send both block-entity update packets and a fresh chunk block
            // update so every tracking client invalidates the old item render.
            server.getChunkSource().blockChanged(worldPosition);
            server.sendBlockUpdated(worldPosition,getBlockState(),getBlockState(),3);
        }
    }
    public static void serverTick(Level level,BlockPos pos,BlockState state,StarryPedestalEntity pedestal){
        if(!(level instanceof ServerLevel server) || server.getGameTime()%2 != 0)return;
        pedestal.tickHomecoming(server);
        if(pedestal.isHomecomingCharging())return;
        boolean powered=!pedestal.held.isEmpty()
                && StarryOowooShield.capacity(pedestal.held)>0
                && StarryOowooShield.charge(pedestal.held)<StarryOowooShield.capacity(pedestal.held)
                && OowooAquariumNetwork.controllerFor(server,pos)!=null;
        pedestal.setArcActive(powered);
        if(powered && StarryOowooShield.recharge(pedestal.held,1)>0)pedestal.sync();
    }
    @Override protected void saveAdditional(CompoundTag tag,HolderLookup.Provider registries){
        super.saveAdditional(tag,registries);
        if(!held.isEmpty())tag.put("DisplayedItem",held.save(registries));
        tag.putBoolean("ArcActive",arcActive);
        tag.putInt("AllfatherChargeTicks",homecomingTicks);
        tag.putInt("AllfatherLastBloomMask",lastBlooms);
    }
    @Override protected void loadAdditional(CompoundTag tag,HolderLookup.Provider registries){
        super.loadAdditional(tag,registries);
        held=ItemStack.parseOptional(registries,tag.getCompound("DisplayedItem"));
        homecomingTicks=Math.min(HOMECOMING_DURATION,Math.max(0,tag.getInt("AllfatherChargeTicks")));
        lastBlooms=tag.getInt("AllfatherLastBloomMask");
        arcActive=tag.getBoolean("ArcActive") && (!held.isEmpty() || isHomecomingCharging());
    }
    @Override public CompoundTag getUpdateTag(HolderLookup.Provider provider){return saveWithoutMetadata(provider);}
    @Override public ClientboundBlockEntityDataPacket getUpdatePacket(){return ClientboundBlockEntityDataPacket.create(this);}
}
