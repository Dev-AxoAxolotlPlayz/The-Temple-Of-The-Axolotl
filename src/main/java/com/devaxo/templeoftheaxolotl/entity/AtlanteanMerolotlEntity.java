package com.devaxo.templeoftheaxolotl.entity;

import com.devaxo.templeoftheaxolotl.item.ModItems;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.*;
import software.bernie.geckolib.util.GeckoLibUtil;
import java.util.Optional;
import java.util.UUID;

/** Underwater Atlantean citizen: true vanilla villager brain/jobs/trades with a Merolotl rig.
 * The regular hostile MerolotlEntity remains entirely separate.
 */
public class AtlanteanMerolotlEntity extends Villager implements GeoEntity {
    private final AnimatableInstanceCache animationCache=GeckoLibUtil.createInstanceCache(this);
    private int assignedTradeJob=-1;
    private long lastTradeRefresh=-1;
    /** Village-assigned profession survives vanilla POI memory resets. */
    public void forceTradeJob(int buildingType) {
        assignedTradeJob=Math.max(0,Math.min(3,buildingType));
        var profession=switch(assignedTradeJob) {
            case 1 -> net.minecraft.world.entity.npc.VillagerProfession.TOOLSMITH;
            case 2 -> net.minecraft.world.entity.npc.VillagerProfession.FISHERMAN;
            case 3 -> net.minecraft.world.entity.npc.VillagerProfession.LIBRARIAN;
            default -> net.minecraft.world.entity.npc.VillagerProfession.FARMER;
        };
        if(getVillagerData().getProfession()!=profession)
            setVillagerData(getVillagerData().setProfession(profession));
    }
    /** Vanilla underwater villager POI AI may repeatedly clear the profession
     *  when it cannot path to a workstation. That triggers offer regeneration
     *  and destroys an active MerchantMenu. Only village assignment may change
     *  the profession after initial entity construction.
     */
    @Override public void setVillagerData(net.minecraft.world.entity.npc.VillagerData data) {
        // Construction/load/network sync must stay vanilla compatible.
        if (tickCount>0 && !level().isClientSide && assignedTradeJob>=0
                && data.getProfession()!=assignedProfession()) return;
        super.setVillagerData(data);
    }
    private net.minecraft.world.entity.npc.VillagerProfession assignedProfession() {
        return switch (assignedTradeJob) {
            case 1 -> net.minecraft.world.entity.npc.VillagerProfession.TOOLSMITH;
            case 2 -> net.minecraft.world.entity.npc.VillagerProfession.FISHERMAN;
            case 3 -> net.minecraft.world.entity.npc.VillagerProfession.LIBRARIAN;
            default -> net.minecraft.world.entity.npc.VillagerProfession.FARMER;
        };
    }
    private void refreshScheduledTrades(net.minecraft.server.level.ServerLevel server) {
        long time=server.getDayTime();
        long day=Math.floorDiv(time,24000L), daytime=Math.floorMod(time,24000L);
        // Minecraft day starts at 06:00; +2000=08:00, +14000=20:00.
        if(daytime<2000)return;
        long slot=day*2+(daytime>=14000?1:0);
        if(lastTradeRefresh==slot)return;
        lastTradeRefresh=slot;
        if(offers!=null){
            for(MerchantOffer offer:offers) {
                offer.resetUses();
                offer.setSpecialPriceDiff(0);
            }
        }
    }
    private UUID angerTarget;
    private int angerTicks;
    public AtlanteanMerolotlEntity(EntityType<? extends Villager> type,Level level){
        super(type,level);
        this.moveControl=new AquaticControl(this);
    }
    private static final class AquaticControl extends net.minecraft.world.entity.ai.control.MoveControl {
        private final AtlanteanMerolotlEntity resident;
        AquaticControl(AtlanteanMerolotlEntity resident){super(resident);this.resident=resident;}
        @Override public void tick(){
            if(!resident.isInWater()){super.tick();return;}
            if(operation!=Operation.MOVE_TO){resident.setSpeed(0);return;}
            Vec3 delta=new Vec3(wantedX-resident.getX(),wantedY-resident.getY(),wantedZ-resident.getZ());
            if(delta.lengthSqr()<.09){resident.setSpeed(0);return;}
            Vec3 d=delta.normalize();
            Vec3 desired=d.scale(Math.max(.07,speedModifier*.20));
            resident.setDeltaMovement(resident.getDeltaMovement().lerp(desired,.18));
            resident.setYRot((float)(Math.atan2(d.z,d.x)*(180/Math.PI))-90f);
            resident.yBodyRot=resident.getYRot();
            resident.setSpeed(0);
        }
    }
    /** Reserve a real vanilla POI ticket before assigning the persistent job memory. */
    public boolean claimJob(net.minecraft.server.level.ServerLevel server,net.minecraft.core.BlockPos workstation){
        if(getBrain().hasMemoryValue(net.minecraft.world.entity.ai.memory.MemoryModuleType.JOB_SITE))return true;
        var profession=getVillagerData().getProfession();
        var manager=server.getPoiManager();
        if(!manager.exists(workstation,profession.heldJobSite()))return false;
        var potential=getBrain().getMemory(
                net.minecraft.world.entity.ai.memory.MemoryModuleType.POTENTIAL_JOB_SITE);
        // Vanilla may have already reserved a ticket for POTENTIAL_JOB_SITE but
        // cannot ground-pathfind through water to promote it. Reuse that ticket.
        if(potential.isPresent() && potential.get().dimension().equals(server.dimension())
                && potential.get().pos().equals(workstation)){
            getBrain().eraseMemory(net.minecraft.world.entity.ai.memory.MemoryModuleType.POTENTIAL_JOB_SITE);
            getBrain().setMemory(net.minecraft.world.entity.ai.memory.MemoryModuleType.JOB_SITE,
                    net.minecraft.core.GlobalPos.of(server.dimension(),workstation));
            return true;
        }
        var claimed=manager.take(profession.heldJobSite(),
                (poi,pos)->pos.equals(workstation),workstation,1);
        if(claimed.isEmpty())return false;
        // If vanilla was pursuing some other job site, release its stale ticket.
        potential.ifPresent(oldJob->{
            if(oldJob.dimension().equals(server.dimension()))manager.release(oldJob.pos());
        });
        getBrain().eraseMemory(net.minecraft.world.entity.ai.memory.MemoryModuleType.POTENTIAL_JOB_SITE);
        getBrain().setMemory(net.minecraft.world.entity.ai.memory.MemoryModuleType.JOB_SITE,
                net.minecraft.core.GlobalPos.of(server.dimension(),claimed.get()));
        return true;
    }

    private void restoreJob(net.minecraft.server.level.ServerLevel server){
        if(getBrain().hasMemoryValue(net.minecraft.world.entity.ai.memory.MemoryModuleType.JOB_SITE))return;
        // Existing chunks/worlds were generated without explicit POI registration.
        com.devaxo.templeoftheaxolotl.abyss.AbyssMerfolkVillages.repairNearbyJobs(server,blockPosition());
        var manager=server.getPoiManager();
        var profession=getVillagerData().getProfession();
        if(profession==net.minecraft.world.entity.npc.VillagerProfession.NONE){
            // Some legacy residents lost their initially assigned profession
            // while their ground navigator failed to reach the aquatic POI.
            // Recover using a real matching workstation, not a random job.
            var choices=new net.minecraft.world.entity.npc.VillagerProfession[]{
                    net.minecraft.world.entity.npc.VillagerProfession.FARMER,
                    net.minecraft.world.entity.npc.VillagerProfession.TOOLSMITH,
                    net.minecraft.world.entity.npc.VillagerProfession.FISHERMAN,
                    net.minecraft.world.entity.npc.VillagerProfession.LIBRARIAN};
            var pending=getBrain().getMemory(
                    net.minecraft.world.entity.ai.memory.MemoryModuleType.POTENTIAL_JOB_SITE);
            net.minecraft.world.entity.npc.VillagerProfession closest=null;
            BlockPosTarget best=null;
            for(var candidate:choices){
                java.util.Optional<net.minecraft.core.BlockPos> pos=java.util.Optional.empty();
                if(pending.isPresent() && pending.get().dimension().equals(server.dimension())
                        && manager.exists(pending.get().pos(),candidate.heldJobSite()))
                    pos=java.util.Optional.of(pending.get().pos());
                if(pos.isEmpty())pos=manager.findClosest(candidate.heldJobSite(),blockPosition(),12,
                        net.minecraft.world.entity.ai.village.poi.PoiManager.Occupancy.HAS_SPACE);
                if(pos.isEmpty())continue;
                double distance=pos.get().distSqr(blockPosition());
                if(best==null || distance<best.distance()){
                    best=new BlockPosTarget(pos.get(),distance);
                    closest=candidate;
                }
            }
            if(closest!=null && best!=null){
                setVillagerData(getVillagerData().setProfession(closest));
                claimJob(server,best.pos());
            }
            return;
        }
        manager.findClosest(profession.heldJobSite(),blockPosition(),12,
                net.minecraft.world.entity.ai.village.poi.PoiManager.Occupancy.HAS_SPACE)
                .ifPresent(pos->claimJob(server,pos));
        // The villager may own a POTENTIAL_JOB_SITE ticket that is no longer
        // HAS_SPACE. Promote it directly if that is its profession's POI.
        if(!getBrain().hasMemoryValue(net.minecraft.world.entity.ai.memory.MemoryModuleType.JOB_SITE))
            getBrain().getMemory(net.minecraft.world.entity.ai.memory.MemoryModuleType.POTENTIAL_JOB_SITE)
                    .ifPresent(potential->{
                        if(potential.dimension().equals(server.dimension())
                                && potential.pos().distSqr(blockPosition())<144
                                && manager.exists(potential.pos(),profession.heldJobSite()))
                            claimJob(server,potential.pos());
                    });
    }
    private record BlockPosTarget(net.minecraft.core.BlockPos pos,double distance){}
    // Underwater residents use their OWN short fishman language instead of
    // inherited villager nasal grunts. NeoForge sound-event registration is
    // shared with the existing Celestial music registry.
    @Override protected net.minecraft.sounds.SoundEvent getAmbientSound() {
        return com.devaxo.templeoftheaxolotl.sound.CelestialMusicSounds.ATLANTEAN_POH.get();
    }
    @Override protected net.minecraft.sounds.SoundEvent getTradeUpdatedSound(boolean success) {
        return success ? com.devaxo.templeoftheaxolotl.sound.CelestialMusicSounds.ATLANTEAN_AGREE.get() :
               com.devaxo.templeoftheaxolotl.sound.CelestialMusicSounds.ATLANTEAN_DISAGREE.get();
    }
    @Override protected net.minecraft.sounds.SoundEvent getHurtSound(net.minecraft.world.damagesource.DamageSource source) {
        return com.devaxo.templeoftheaxolotl.sound.CelestialMusicSounds.ATLANTEAN_HURT.get();
    }
    @Override protected net.minecraft.sounds.SoundEvent getDeathSound() {
        return com.devaxo.templeoftheaxolotl.sound.CelestialMusicSounds.ATLANTEAN_DEATH.get();
    }
    @Override public int getAmbientSoundInterval() { return 190 + getRandom().nextInt(120); }
    @Override protected int decreaseAirSupply(int air){return air;}
    @Override protected int increaseAirSupply(int air){return getMaxAirSupply();}
    /* Villager's constructor casts the initialized navigation to GroundPathNavigation.
     * Never replace it with WaterBoundPathNavigation here: createNavigation() is
     * dispatched during super(...), before this subclass finishes construction.
     * Keep vanilla POI/job pathfinding; AquaticControl and travel(Vec3) continue
     * to provide underwater movement without triggering a constructor crash.
     */
    @Override public void travel(Vec3 input){
        if(isInWater()){
            moveRelative(.025f,input);
            move(net.minecraft.world.entity.MoverType.SELF,getDeltaMovement());
            setDeltaMovement(getDeltaMovement().scale(.87));
        }else super.travel(input);
    }
    @Override protected void registerGoals(){
        super.registerGoals();
        goalSelector.addGoal(0,new MeleeAttackGoal(this,1.1,false){
            @Override public boolean canUse(){return angerTicks>0 && getTarget()!=null && super.canUse();}
            @Override public boolean canContinueToUse(){return angerTicks>0 && super.canContinueToUse();}
        });
    }
    public void raiseAlarm(Player aggressor){
        if(aggressor.isCreative()||aggressor.isSpectator())return;
        angerTarget=aggressor.getUUID();angerTicks=600;
        setTarget(aggressor);
        if(getTradingPlayer()!=null)setTradingPlayer(null);
    }
    @Override public InteractionResult mobInteract(Player player,InteractionHand hand){
        if(angerTicks>0)return InteractionResult.FAIL;
        // Stable merchant session: opening must NEVER replace profession/offers
        // or close/reopen the container. A short title fits the vanilla UI.
        if(hand==InteractionHand.MAIN_HAND && !isBaby()) {
            if(!level().isClientSide()) {
                setTradingPlayer(player);
                openTradingScreen(player,net.minecraft.network.chat.Component.literal("Atlantean"),
                        getVillagerData().getLevel());
            }
            return InteractionResult.sidedSuccess(level().isClientSide());
        }
        return super.mobInteract(player,hand);
    }
    @Override public void tick(){
        super.tick();
        // A merchant in active use stays in one place; vanilla MerchantMenu's
        // stillValid check must not lose its trading player due to navigation.
        if (getTradingPlayer()!=null) {
            getNavigation().stop();
            setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);
        }
        if(!level().isClientSide()){
            // Never path to workstation POIs. The biome-village building assigns
            // each merchant's profession directly; their stock refreshes at
            // 08:00 and 20:00 regardless of workstation proximity.
            if(level() instanceof net.minecraft.server.level.ServerLevel server){
                if(assignedTradeJob<0){
                    var profession=getVillagerData().getProfession();
                    assignedTradeJob=profession==net.minecraft.world.entity.npc.VillagerProfession.TOOLSMITH?1
                        :profession==net.minecraft.world.entity.npc.VillagerProfession.FISHERMAN?2
                        :profession==net.minecraft.world.entity.npc.VillagerProfession.LIBRARIAN?3:0;
                }
                // Reassign only if vanilla AI actually changed the profession;
                // otherwise keep existing MerchantOffers, uses and open GUI stable.
                if (getTradingPlayer()==null && getVillagerData().getProfession()!=assignedProfession())
                    forceTradeJob(assignedTradeJob);
                if (getTradingPlayer()==null) refreshScheduledTrades(server);
                // Prevent vanilla brain from steering toward impossible underwater
                // JOB_SITE memories; trade lifecycle is independent of them.
                getBrain().eraseMemory(net.minecraft.world.entity.ai.memory.MemoryModuleType.JOB_SITE);
                getBrain().eraseMemory(net.minecraft.world.entity.ai.memory.MemoryModuleType.POTENTIAL_JOB_SITE);
            }
            if(angerTicks>0){
                --angerTicks;
                if(angerTarget!=null && level() instanceof net.minecraft.server.level.ServerLevel server){
                    Player aggressor=server.getPlayerByUUID(angerTarget);
                    if(aggressor!=null && aggressor.isAlive() && !aggressor.isCreative()
                            && !aggressor.isSpectator() && distanceToSqr(aggressor)<48*48)
                        setTarget(aggressor);
                    else{angerTicks=0;setTarget(null);}
                }
            }
            if(angerTicks==0 && angerTarget!=null){angerTarget=null;setTarget(null);}
        }
    }
    /** No reputation penalties or price inflation; aggression replaces villager gossip. */
    @Override public void gossip(net.minecraft.server.level.ServerLevel level,Villager other,long gameTime){}
    @Override public void onReputationEventFrom(net.minecraft.world.entity.ai.village.ReputationEventType type,
            net.minecraft.world.entity.Entity target){}
    @Override public MerchantOffers getOffers(){
        MerchantOffers offers=super.getOffers();
        for(MerchantOffer offer:offers)offer.setSpecialPriceDiff(0);
        return offers;
    }
    @Override protected void updateTrades(){
        super.updateTrades();
        if(this.offers==null)return;
        for(int i=0;i<this.offers.size();i++){
            MerchantOffer offer=this.offers.get(i);
            ItemStack a=offer.getBaseCostA();
            ItemStack b=offer.getCostB();
            ItemStack result=offer.getResult().copy();
            boolean changed=false;
            if(a.is(Items.EMERALD)){
                a=new ItemStack(ModItems.ANEMONE_BUNDLE.get(),Math.max(1,(a.getCount()+1)/2));changed=true;
            }
            if(b.is(Items.EMERALD)){
                b=new ItemStack(ModItems.ANEMONE_BUNDLE.get(),Math.max(1,(b.getCount()+1)/2));changed=true;
            }
            if(result.is(Items.EMERALD)){
                result.setCount(Math.min(result.getMaxStackSize(),result.getCount()*2));changed=true;
            }
            if(!changed)continue;
            ItemCost costA=new ItemCost(a.getItem(),a.getCount());
            Optional<ItemCost> costB=b.isEmpty()?Optional.empty():Optional.of(new ItemCost(b.getItem(),b.getCount()));
            MerchantOffer replacement=new MerchantOffer(costA,costB,result,offer.getMaxUses(),offer.getXp(),0f);
            for(int n=0;n<offer.getUses();n++)replacement.increaseUses();
            this.offers.set(i,replacement);
        }
    }
    @Override public void addAdditionalSaveData(CompoundTag tag){
        super.addAdditionalSaveData(tag);
        if(angerTarget!=null)tag.putUUID("AtlanteanAngerTarget",angerTarget);
        tag.putInt("AtlanteanAngerTicks",angerTicks);
        tag.putInt("AtlanteanTradeJob",assignedTradeJob);
        tag.putLong("AtlanteanLastTradeRefresh",lastTradeRefresh);
    }
    @Override public void readAdditionalSaveData(CompoundTag tag){
        super.readAdditionalSaveData(tag);
        angerTarget=tag.hasUUID("AtlanteanAngerTarget")?tag.getUUID("AtlanteanAngerTarget"):null;
        angerTicks=tag.getInt("AtlanteanAngerTicks");
        assignedTradeJob=tag.contains("AtlanteanTradeJob")?tag.getInt("AtlanteanTradeJob"):-1;
        lastTradeRefresh=tag.contains("AtlanteanLastTradeRefresh")?tag.getLong("AtlanteanLastTradeRefresh"):-1;
    }
    @Override public void registerControllers(AnimatableManager.ControllerRegistrar controllers){
        controllers.add(new AnimationController<>(this,"movement",5,state->{
            Vec3 v=getDeltaMovement();boolean moving=v.lengthSqr()>.0025;
            state.setAnimation(RawAnimation.begin().thenLoop(moving?"animation.merolotl.swim":"animation.merolotl.idle"));
            return PlayState.CONTINUE;
        }));
    }
    @Override public AnimatableInstanceCache getAnimatableInstanceCache(){return animationCache;}
}
