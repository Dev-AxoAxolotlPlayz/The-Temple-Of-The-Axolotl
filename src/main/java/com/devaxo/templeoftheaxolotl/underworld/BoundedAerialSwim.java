package com.devaxo.templeoftheaxolotl.underworld;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.animal.WaterAnimal;
import net.minecraft.world.entity.monster.Guardian;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import com.devaxo.templeoftheaxolotl.grave.LimboRecovery;
@EventBusSubscriber(modid="temple_of_the_axolotl")
public final class BoundedAerialSwim {
 private static final String ORIGIN="tota_sentinel_origin",DEST="tota_air_swim_destination",NEXT="tota_air_swim_next";
 private static boolean sentinel(Mob m){return m instanceof Guardian&&m.getPersistentData().getBoolean("tota_sentinel_reward");}
 public static boolean applies(Mob m){return sentinel(m)||LimboRecovery.isLimbo(m.level())&&UnderworldSpectres.spectral(m)&&m.getPersistentData().getInt(UnderworldSpectres.REGION)>0&&m.getPersistentData().getInt(UnderworldSpectres.REGION)<4&&(m instanceof Guardian||m instanceof WaterAnimal||m.getType()==EntityType.AXOLOTL);}
 private static double base(Mob m,int x,int z){if(sentinel(m))return BlockPos.of(m.getPersistentData().getLong(ORIGIN)).getY();int h=UnderworldGeography.surface(x,z);if(!(m.level() instanceof ServerLevel l)||!l.hasChunk(x>>4,z>>4))return h+1;boolean river=UnderworldGeography.river(x,z);int expected=river?UnderworldGeography.WATER:h;for(int y=expected+2;y>=expected-3;y--){var q=new BlockPos(x,y,z);if(river){var f=l.getFluidState(q);if(f.isSource()&&f.is(com.devaxo.templeoftheaxolotl.pre07.Pre07Fluids.STYX.get())&&l.getFluidState(q.above()).isEmpty())return y+1;}else if(l.getBlockState(q).getBlock() instanceof UnderworldGrass)return y+1;}return expected+1;}
 private static boolean allowed(Mob m,ServerLevel l,Vec3 pos){var q=BlockPos.containing(pos);if(!l.hasChunk(q.getX()>>4,q.getZ()>>4)||!UnderworldSpectres.permits(m,pos.x,pos.z))return false;if(pos.y>base(m,q.getX(),q.getZ())+5||pos.y<base(m,q.getX(),q.getZ())+(sentinel(m)?0:0.2))return false;return l.noCollision(m,m.getBoundingBox().move(pos.subtract(m.position())));}
 private static boolean route(Mob m,ServerLevel l,Vec3 dest){Vec3 from=m.position(),delta=dest.subtract(from);int n=Math.max(1,(int)Math.ceil(delta.length()*2));for(int i=1;i<=n;i++)if(!allowed(m,l,from.add(delta.scale((double)i/n))))return false;return true;}
 private static Vec3 pick(Mob m,ServerLevel l){var random=m.getRandom();Vec3 best=null;double score=Double.POSITIVE_INFINITY;var target=m.getTarget();for(int i=0;i<20;i++){int x=m.blockPosition().getX()+random.nextInt(15)-7,z=m.blockPosition().getZ()+random.nextInt(15)-7;double y=base(m,x,z)+.35+random.nextDouble()*4.6;if(!sentinel(m)&&target==null&&UnderworldGeography.river(x,z))y=base(m,x,z)+.35;Vec3 q=new Vec3(x+.5,y,z+.5);if(!allowed(m,l,q)||!route(m,l,q))continue;double v=target==null?(UnderworldGeography.river(x,z)&&!sentinel(m)?-20:0)+random.nextDouble()*10:q.distanceToSqr(target.position());if(v<score){score=v;best=q;}}return best;}
 public static Vec3 bound(Entity e,Vec3 motion){if(!(e instanceof Mob m)||!(m.level() instanceof ServerLevel)||!applies(m)||m.isPassenger()||m.isInWater()||sentinel(m)&&!m.getPersistentData().contains(ORIGIN))return motion;int x=(int)Math.floor(m.getX()+motion.x),z=(int)Math.floor(m.getZ()+motion.z);double ceiling=base(m,x,z)+5;double y=Math.min(motion.y,Math.max(-.3,ceiling-m.getY()));return new Vec3(motion.x,y,motion.z);}
 @SubscribeEvent(priority=EventPriority.LOWEST) public static void tick(EntityTickEvent.Post e){if(!(e.getEntity() instanceof Mob m)||!(m.level() instanceof ServerLevel l)||!applies(m))return;var data=m.getPersistentData();if(sentinel(m)&&!data.contains(ORIGIN)){data.putLong(ORIGIN,m.blockPosition().below().asLong());}if(m.isPassenger()||m.isInWater()){m.setNoGravity(false);data.remove(DEST);return;}m.setNoGravity(true);m.setAirSupply(m.getMaxAirSupply());m.getNavigation().stop();
 double floor=base(m,m.blockPosition().getX(),m.blockPosition().getZ()), ceiling=floor+5;Vec3 dest=data.contains(DEST)?Vec3.atBottomCenterOf(BlockPos.of(data.getLong(DEST))).add(0,.5,0):null;
 if(l.getGameTime()>=data.getLong(NEXT)||dest!=null&&m.distanceToSqr(dest)<.6){dest=pick(m,l);if(dest==null)data.remove(DEST);else data.putLong(DEST,BlockPos.containing(dest).asLong());data.putLong(NEXT,l.getGameTime()+20+m.getRandom().nextInt(20));}
 if(dest!=null&&m.horizontalCollision){data.remove(DEST);dest=null;}Vec3 v=dest==null?new Vec3(0,Math.max(-.22,Math.min(.18,(floor+1-m.getY())*.16)),0):dest.subtract(m.position()).scale(.18);if(v.length()>.24)v=v.normalize().scale(.24);if(m.getY()>ceiling)v=new Vec3(0,-.24,0);if(!sentinel(m)&&m.getTarget()==null&&UnderworldGeography.river(m.blockPosition().getX(),m.blockPosition().getZ())&&m.getY()<floor+1)v=new Vec3(0,-.18,0);v=bound(m,v);if(!l.noCollision(m,m.getBoundingBox().move(v)))v=Vec3.ZERO;m.setDeltaMovement(v);if(v.horizontalDistanceSqr()>.0001){float yaw=(float)(Math.atan2(v.z,v.x)*180/Math.PI-90);m.setYRot(yaw);m.setYBodyRot(yaw);if(m.getTarget()==null)m.setYHeadRot(yaw);} }
}
