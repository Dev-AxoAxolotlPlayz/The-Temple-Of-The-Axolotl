package com.devaxo.templeoftheaxolotl.promise;

import com.devaxo.templeoftheaxolotl.compass.TempleHudModules;
import com.devaxo.templeoftheaxolotl.item.ModItems;
import com.devaxo.templeoftheaxolotl.entity.WaifuAxoluthuEntity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;

/** Server-owned foundation. No movement or automated actions in this stage. */
public final class PromiseState {
    public static final int SLOT = 12;
    private static final String RECEIVED = "tota_promise_received", SETTINGS = "tota_promise_settings", DELIVERY = "tota_promise_delivery";
    private PromiseState() {}
    public static boolean installed(ServerPlayer p) { return TempleHudModules.getSlot(p,SLOT).is(ModItems.AXOLUTHUS_PROMISE.get()); }
    public static CompoundTag settings(ServerPlayer p) { var s=p.getPersistentData().getCompound(SETTINGS);if(!s.contains("miningMode")){s.putInt("miningMode",s.getBoolean("mining")?(s.getBoolean("veinMining")?3:1):0);s.putBoolean("limitbreaker",false);set(p,s);}if(installed(p)&&!shapeValid(p,s)){int cap=Math.max(1,PromiseUpgrade.reach(p)*3/4);for(String k:java.util.List.of("left","right","above","below"))s.putInt(k,Math.max(0,Math.min(cap-1,s.getInt(k))));s.putInt("right",Math.min(s.getInt("right"),cap-1-s.getInt("left")));s.putInt("below",Math.min(s.getInt("below"),cap-1-s.getInt("above")));s.putInt("depth",Math.max(1,Math.min(cap,s.getInt("depth"))));while(volume(s)>budget(p)){String k=java.util.List.of("depth","right","left","above","below").stream().max(java.util.Comparator.comparingInt(s::getInt)).orElse("depth");if(s.getInt(k)<=(k.equals("depth")?1:0))break;s.putInt(k,s.getInt(k)-1);}set(p,s);}return s; }
    public static void miningMode(CompoundTag s,int mode){s.putInt("miningMode",mode);s.putBoolean("mining",mode!=0);s.putBoolean("veinMining",mode==3);}
    public static long volume(CompoundTag s){return (1L+s.getInt("left")+s.getInt("right"))*(1L+s.getInt("above")+s.getInt("below"))*Math.max(1,s.getInt("depth"));}
    public static int budget(ServerPlayer p){return PromiseUpgrade.width(p)*PromiseUpgrade.height(p)*PromiseUpgrade.depth(p);}
    public static boolean shapeValid(ServerPlayer p,CompoundTag s){for(String key:java.util.List.of("left","right","above","below","depth"))if(s.getInt(key)<0||s.getInt(key)>budget(p))return false;int cap=Math.max(1,PromiseUpgrade.reach(p)*3/4);return 1L+s.getInt("left")+s.getInt("right")<=cap&&1L+s.getInt("above")+s.getInt("below")<=cap&&Math.max(1,s.getInt("depth"))<=cap&&volume(s)<=budget(p);}

    public static void set(ServerPlayer p, CompoundTag value) { p.getPersistentData().put(SETTINGS,value.copy()); }
    public static boolean gift(ServerPlayer p) {
        if (p.getPersistentData().getBoolean(RECEIVED)) return false;
        if (installed(p) || p.getInventory().contains(new ItemStack(ModItems.AXOLUTHUS_PROMISE.get()))) {
            p.getPersistentData().putBoolean(RECEIVED,true); return false;
        }
        ItemStack stack = new ItemStack(ModItems.AXOLUTHUS_PROMISE.get());
        if (!p.getInventory().add(stack) && !stack.isEmpty()) p.drop(stack,false);
        p.getPersistentData().putBoolean(RECEIVED,true);
        p.sendSystemMessage(Component.literal("Axoluthu gifted you her Promise."));
        return true;
    }
    public static boolean requestDelivery(WaifuAxoluthuEntity a, ServerPlayer target) {
        if (a.level()!=target.level() || target.getPersistentData().getBoolean(RECEIVED) || installed(target)) return false;
        if (a.getPersistentData().hasUUID(DELIVERY)) return false;
        a.getPersistentData().putUUID(DELIVERY,target.getUUID());
        a.getPersistentData().putLong(DELIVERY+"_until",a.level().getGameTime()+1200);
        return true;
    }
    public static boolean deliveryTick(WaifuAxoluthuEntity a, ServerLevel level) {
        var data=a.getPersistentData();
        if (!data.hasUUID(DELIVERY)) return false;
        ServerPlayer p=level.getServer().getPlayerList().getPlayer(data.getUUID(DELIVERY));
        if (p==null || p.level()!=level || !p.isAlive() || level.getGameTime()>data.getLong(DELIVERY+"_until") || p.getPersistentData().getBoolean(RECEIVED)) {
            data.remove(DELIVERY); a.getNavigation().stop(); return false;
        }
        if (a.distanceToSqr(p)<=4) {
            gift(p); data.remove(DELIVERY); a.getNavigation().stop(); return false;
        }
        if (a.tickCount%10==0) a.getNavigation().moveTo(p,1.15);
        return true;
    }
}
