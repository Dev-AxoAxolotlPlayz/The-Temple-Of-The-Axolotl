package com.devaxo.templeoftheaxolotl.promise;

import java.util.*;
import net.minecraft.core.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.minecraft.commands.Commands;

@EventBusSubscriber(modid="temple_of_the_axolotl")
public final class PromiseLocomotion {
    private static final Map<ServerPlayer,State> STATES = new WeakHashMap<>();
    // Slots 2/6 and 3/7 always handle locomotion. Slots 1/5 are borrowed
    // only when BOTH Mining and Combat are OFF, protecting four-arm combat.
    private static final int[] STANDARD_LOCOMOTION = {2, 6, 3, 7};
    private static final int[] EXPANDED_LOCOMOTION = {2, 6, 3, 7, 1, 5};
    private static class State {
        final List<PromiseAnchorPlanner.Candidate> anchors = new ArrayList<>();
        Object level;
        int cursor;
        int nextArm;
        int lastTransfer=-1000;
        final Map<PromiseAnchorPlanner.Candidate,Integer> slots=new HashMap<>();
        int lastSync=-1000;
        double altitude=Double.NaN;
        boolean suspended, engaged, lastUp, lastVertical, activationHeld, swimming; boolean hoverGravity, previousGravity;
    }
    @SubscribeEvent public static void commands(RegisterCommandsEvent e) {
        e.getDispatcher().register(Commands.literal("tota").then(Commands.literal("promise")
            .then(Commands.literal("mobility").executes(c -> {
                ServerPlayer p=c.getSource().getPlayerOrException();
                var s=PromiseState.settings(p); s.putBoolean("mobility", !s.getBoolean("mobility")); PromiseState.set(p,s); return 1;
            }))));
    }
    /**
     * Physically occupied tentacles, for PromiseActions to borrow ONLY idle chains.
     * Merely enabling mobility does not reserve all four swimming/walking chains.
     * Swimming is special: those chains are all actively stroking even without anchors.
     */
    static Set<Integer> occupiedArms(ServerPlayer p) {
        if (!permitted(p)||!PromiseState.settings(p).getBoolean("mobility")) return Set.of();
        if (p.isInWater() && p.isSwimming()) {
            // Combat uses arms 0/4 and may recruit 1/5 even while swimming.
            // Swimming may borrow 1/5 only when Mining and Combat are both off.
            var settings = PromiseState.settings(p);
            return settings.getBoolean("mining") || settings.getInt("combat") != 0
                    ? Set.of(2, 3, 6, 7) : Set.of(1, 2, 3, 5, 6, 7);
        }
        State state = STATES.get(p);
        if (state == null || state.level != p.level() || !state.engaged) return Set.of();
        Set<Integer> used = new HashSet<>();
        int reach = PromiseUpgrade.reach(p);
        for (var anchor : state.anchors) {
            Integer arm = state.slots.get(anchor);
            if (arm != null && valid(p, anchor, reach)) used.add(arm);
        }
        return used;
    }
    @SubscribeEvent(priority=net.neoforged.bus.api.EventPriority.HIGHEST)
    public static void miningSpeed(net.neoforged.neoforge.event.entity.player.PlayerEvent.BreakSpeed e){
        if(e.getEntity() instanceof ServerPlayer p && !p.onGround() && PromiseState.installed(p)
                && !occupiedArms(p).isEmpty() && !p.isSwimming()) e.setNewSpeed(e.getNewSpeed()*5f);
    }
    public static boolean permitted(ServerPlayer p){return !com.devaxo.templeoftheaxolotl.grave.LimboRecovery.isLimbo(p.level())||com.devaxo.templeoftheaxolotl.underworld.UnderworldGeography.trialArea(p.blockPosition().getX(),p.blockPosition().getZ())&&!p.isPassenger();}
    private static boolean active(ServerPlayer p) { var settings=PromiseState.settings(p); return settings.getBoolean("mobility") || settings.getBoolean("mining") || settings.getInt("combat")!=0; }
    private static boolean valid(ServerPlayer p, PromiseAnchorPlanner.Candidate a,int reach) {
        var l=p.serverLevel(); var b=a.block(); var outside=b.relative(a.face());
        return l.hasChunk(b.getX()>>4,b.getZ()>>4) && l.hasChunk(outside.getX()>>4,outside.getZ()>>4)
            && PromiseAnchorPlanner.inCube(p.position().add(0,1,0),a.contact(),reach)
            && l.getBlockState(b).isFaceSturdy(l,b,a.face()) && l.getBlockState(outside).getCollisionShape(l,outside).isEmpty();
    }
    public static void releaseHover(ServerPlayer p){State s=STATES.get(p);if(s!=null&&s.hoverGravity){p.setNoGravity(s.previousGravity);s.hoverGravity=false;}if(p.getPersistentData().contains("tota_hover_prior_gravity")){p.setNoGravity(p.getPersistentData().getBoolean("tota_hover_prior_gravity"));p.getPersistentData().remove("tota_hover_prior_gravity");}}
    @SubscribeEvent public static void logout(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent e){if(e.getEntity() instanceof ServerPlayer p){releaseHover(p);STATES.remove(p);}}
    @SubscribeEvent public static void login(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent e){if(e.getEntity() instanceof ServerPlayer p)releaseHover(p);}
    @SubscribeEvent public static void tick(PlayerTickEvent.Post e) {
        if (!(e.getEntity() instanceof ServerPlayer p)) return;
        if(PromiseRecall.active(p)){STATES.remove(p);return;}
        if (!permitted(p) || !PromiseState.installed(p) || !PromiseState.settings(p).getBoolean("mobility") || p.isSpectator() || p.getAbilities().flying || p.isFallFlying() || p.isPassenger()) {
            releaseHover(p);if(STATES.remove(p)!=null) {
                var packet=new com.devaxo.templeoftheaxolotl.network.PromiseSyncPayload(p.getUUID(),PromiseSnapshot.EMPTY);
                for(ServerPlayer viewer:p.serverLevel().players()) if(viewer.distanceToSqr(p)<16384)
                    net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(viewer,packet);
            }
            if(p.tickCount%2==0 && PromiseState.installed(p)) {
                var packet=new com.devaxo.templeoftheaxolotl.network.PromiseSyncPayload(p.getUUID(),new PromiseSnapshot(true,PromiseState.settings(p).getBoolean("mobility"),PromiseState.settings(p).getBoolean("mining"),PromiseState.settings(p).getInt("combat")!=0,PromiseUpgrade.level(p),PromiseActions.contacts(p,8)));
                for(ServerPlayer viewer:p.serverLevel().players()) if(viewer.distanceToSqr(p)<16384) net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(viewer,packet);
            } else if(p.tickCount%20==0 && !PromiseState.installed(p)) {
                var packet=new com.devaxo.templeoftheaxolotl.network.PromiseSyncPayload(p.getUUID(),PromiseSnapshot.EMPTY);
                for(ServerPlayer viewer:p.serverLevel().players()) if(viewer.distanceToSqr(p)<16384) net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(viewer,packet);
            }
            return;
        }
        State s=STATES.computeIfAbsent(p,k->new State());
        releaseHover(p);
        if(s.level!=p.level()){s.level=p.level();s.anchors.clear();s.slots.clear();s.cursor=0;s.nextArm=0;s.lastTransfer=-1000;s.altitude=Double.NaN;s.suspended=false;s.engaged=false;s.lastUp=false;s.activationHeld=false;}
        int reach=PromiseUpgrade.reach(p);
        Vec3 origin=p.position().add(0,1,0), v=p.getDeltaMovement();
        var settings=PromiseState.settings(p);
        boolean up=PromiseInputState.up(p), down=p.isShiftKeyDown(), hover=settings.getBoolean("suspend");
        Vec3 input=PromiseInputState.direction(p);
        boolean swimming=p.isInWater() && p.isSwimming();
        if(swimming){
            s.anchors.clear();s.slots.clear();s.altitude=Double.NaN;s.engaged=false;s.lastUp=up;s.swimming=true;
            // Swim sprint is now a continuous server-authoritative SWIM_SPEED modifier
            // paid from the O2 tank; no timed velocity pulses or bubble bursts.
            var packet=new com.devaxo.templeoftheaxolotl.network.PromiseSyncPayload(p.getUUID(),new PromiseSnapshot(true,true,settings.getBoolean("mining"),settings.getInt("combat")!=0,PromiseUpgrade.level(p) + 2 * PromiseUpgrade.overdrive(p),PromiseActions.contacts(p,8).stream().filter(c->c.arm()%4<2).toList()));
            for(ServerPlayer viewer:p.serverLevel().players())if(viewer.distanceToSqr(p)<16384)net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(viewer,packet);
            return;
        }
        if(s.swimming){s.swimming=false;s.engaged=p.isInWater();}
        // Switching Mining OR Combat on releases locomotion's borrowed 1/5.
        // In Combat ON + Mining OFF, both are available for the four-arm spread.
        if (settings.getBoolean("mining") || settings.getInt("combat") != 0) {
            s.anchors.removeIf(a -> {
                Integer slot = s.slots.get(a);
                return slot != null && slot % 4 == 1;
            });
        }
        s.anchors.removeIf(a->!valid(p,a,reach));
        boolean releasedAll=s.anchors.isEmpty();
        if(releasedAll)s.altitude=Double.NaN;
        s.slots.keySet().retainAll(s.anchors);
        boolean activate=up&&!s.lastUp&&down&&!s.engaged;
        s.lastUp=up;
        if(activate){s.engaged=true;s.activationHeld=true;s.altitude=p.getY();}
        if(!up)s.activationHeld=false;
        if(s.activationHeld)down=false;
        boolean commanded=up!=down;boolean released=s.lastVertical&&!commanded;s.lastVertical=commanded;if(released){s.altitude=p.getY();}
        if(s.engaged&&!activate&&!s.activationHeld&&p.onGround()&&down){s.engaged=false;}
        if(!s.engaged&&!hover&&v.y<-.45&&!p.onGround()){s.engaged=true;}
        if(!s.engaged){s.altitude=Double.NaN;s.anchors.clear();}
        if(activate&&hover&&p.onGround())s.altitude=p.getY()+2;
        s.suspended=hover;
        boolean assist=s.engaged;
        s.slots.keySet().retainAll(s.anchors);
        int[] locomotionArms = settings.getBoolean("mining") || settings.getInt("combat") != 0
                ? STANDARD_LOCOMOTION : EXPANDED_LOCOMOTION;
        int capacity = locomotionArms.length;
        if(assist){
            Vec3 travel=new Vec3(input.x,0,input.z);
            if(travel.lengthSqr()<.001)travel=new Vec3(v.x,0,v.z);
            Vec3 prediction=origin.add(travel.lengthSqr()<.001?Vec3.ZERO:travel.normalize().scale(5)).add(0,up?1:down?-1:0,0);
            // Keep one physical arm available for the next transfer.
            int desired=capacity-1;
            if(s.anchors.size()>desired && s.anchors.size()>1)s.anchors.remove(s.anchors.size()-1);
            if(p.tickCount%3==0 && (p.tickCount-s.lastTransfer>=8 || s.anchors.size()<desired)){
                List<BlockPos> blocks=new ArrayList<>();BlockPos center=BlockPos.containing(origin);
                int side=2*reach+1,volume=side*side*side;
                for(int i=0;i<512;i++){int n=Math.floorMod(s.cursor++,volume);blocks.add(center.offset(n%side-reach,(n/side)%side-reach,n/(side*side)-reach));}
                for(int x=-2;x<=2;x++)for(int z=-2;z<=2;z++)for(int y=-reach;y<=reach;y++)blocks.add(center.offset(x,y,z));
                BlockPos ahead=BlockPos.containing(prediction);
                for(int x=-2;x<=2;x++)for(int z=-2;z<=2;z++)for(int y=-reach;y<=reach;y++)blocks.add(ahead.offset(x,y,z));
                var loaded=new LinkedHashSet<BlockPos>();
                for(var b:blocks)if(p.serverLevel().hasChunk(b.getX()>>4,b.getZ()>>4)
                    && !p.serverLevel().getBlockState(b).isAir())loaded.add(b);
                var candidates=new ArrayList<>(PromiseAnchorPlanner.candidates(origin,loaded,reach,20000));
                int free=-1;
                for(int i=0;i<capacity;i++){int index=(s.nextArm+i)%capacity;if(!s.slots.containsValue(locomotionArms[index])){free=index;break;}}
                final int chosen=free<0?0:free;
                final int arm=locomotionArms[chosen];
                double angle=Math.toRadians(p.yBodyRot);
                Vec3 left=new Vec3(Math.cos(angle),0,Math.sin(angle));
                candidates.sort(Comparator.comparingDouble(a->prediction.distanceToSqr(a.contact())+Math.max(0,-a.contact().subtract(origin).dot(left)*(arm<4?1:-1))*3));
                for(var a:candidates){
                    if(!valid(p,a,reach)||s.anchors.stream().anyMatch(old->old.block().equals(a.block())||old.contact().distanceToSqr(a.contact())<12.25))continue;
                    if(s.anchors.size()<desired){s.anchors.add(a);s.slots.put(a,arm);s.nextArm=(chosen+1)%capacity;break;}
                    var worst=s.anchors.stream().max(Comparator.comparingDouble(old->prediction.distanceToSqr(old.contact()))).orElse(null);
                    if(worst!=null&&prediction.distanceToSqr(a.contact())+9<prediction.distanceToSqr(worst.contact())){
                        s.anchors.add(a);s.slots.put(a,arm);s.nextArm=(chosen+1)%capacity;
                        s.anchors.remove(worst);s.slots.remove(worst);s.lastTransfer=p.tickCount;break;
                    }
                }
            }
            if(!s.anchors.isEmpty()){
                if(!Double.isFinite(s.altitude))s.altitude=p.getY();
                if(!hover&&!up&&!down&&p.onGround())s.altitude=p.getY();
                if(up&&!down)s.altitude+=.22+.05*PromiseUpgrade.overdrive(p);else if(down&&!up)s.altitude-=.22+.05*PromiseUpgrade.overdrive(p);
                // Never clamp altitude to anchor reach: that turns the limb into a rigid tether.
                double verticalCap=.28+.05*PromiseUpgrade.overdrive(p);
                double y=Math.max(-verticalCap,Math.min(verticalCap,(s.altitude-p.getY())*.32));
                if(!hover&&!up&&!down&&p.onGround())y=v.y;
                if(released)y=0;
                Vec3 horizontal=new Vec3(v.x,0,v.z).add(input.scale(.045));
                // +1 block/s horizontal mobility per Overdrive stage (20 ticks/s).
                double speed=((p.isSprinting()?.40:.25)+.05*PromiseUpgrade.overdrive(p))*(PromiseUpgrade.overdrive(p)==4?2:1);
                if(horizontal.length()>speed)horizontal=horizontal.normalize().scale(speed);
                if(input.lengthSqr()<.001)horizontal=horizontal.scale(.85);
                Vec3 next=new Vec3(horizontal.x,y,horizontal.z);
                Vec3 predictedNext=origin.add(next);
                // Release an arm before its next step exceeds reach, including an
                // already fast incoming velocity. With no support, leave physics alone.
                s.anchors.removeIf(a->!PromiseAnchorPlanner.inCube(predictedNext,a.contact(),reach)
                    || !PromiseAnchorPlanner.inCube(origin.add(v),a.contact(),reach));
                s.slots.keySet().retainAll(s.anchors);
                if(s.anchors.isEmpty())s.altitude=Double.NaN;
                else {p.fallDistance=0;if(hover&&!up&&!down&&input.lengthSqr()<.001){double correction=s.altitude-p.getY();if(Math.abs(correction)<.35&&p.level().noCollision(p,p.getBoundingBox().move(0,correction,0))){p.setPos(p.getX(),s.altitude,p.getZ());next=new Vec3(next.x,0,next.z);s.previousGravity=p.isNoGravity();s.hoverGravity=true;p.getPersistentData().putBoolean("tota_hover_prior_gravity",s.previousGravity);p.setNoGravity(true);}}if(!hover&&!up&&!down&&!p.onGround()&&Math.abs(s.altitude-p.getY())<.12){next=new Vec3(next.x,0,next.z);s.previousGravity=p.isNoGravity();s.hoverGravity=true;p.getPersistentData().putBoolean("tota_hover_prior_gravity",s.previousGravity);p.setNoGravity(true);}p.setDeltaMovement(next);p.hurtMarked=true;}
            }else s.altitude=Double.NaN;
        }else{s.anchors.clear();s.altitude=Double.NaN;}
        if(p.tickCount-s.lastSync>=1){
            s.slots.keySet().retainAll(s.anchors);
            List<PromiseSnapshot.Contact> contacts=new ArrayList<>();
            for(var a:s.anchors){
                if(!s.slots.containsKey(a))for(int arm:locomotionArms)if(!s.slots.containsValue(arm)){s.slots.put(a,arm);break;}
                contacts.add(new PromiseSnapshot.Contact(s.slots.get(a),a.contact(),a.face().get3DDataValue()));
            }
            for(var c:PromiseActions.contacts(p,8))if(contacts.stream().noneMatch(a->a.arm()==c.arm()))contacts.add(c);
            var packet=new com.devaxo.templeoftheaxolotl.network.PromiseSyncPayload(p.getUUID(),new PromiseSnapshot(true,true,settings.getBoolean("mining"),settings.getInt("combat")!=0,PromiseUpgrade.level(p) + 2 * PromiseUpgrade.overdrive(p),contacts));
            for(ServerPlayer viewer:p.serverLevel().players())if(viewer.distanceToSqr(p)<16384)net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(viewer,packet);
            s.lastSync=p.tickCount;
        }
    }
}
