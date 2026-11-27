package com.devaxo.templeoftheaxolotl.mixin;
import com.devaxo.templeoftheaxolotl.item.AxoliteTridentMode;
import com.devaxo.templeoftheaxolotl.trident.PersistentTridents;
import net.minecraft.world.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.stats.Stats;
import net.minecraft.sounds.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
@Mixin(TridentItem.class)
public abstract class PersistentTridentItemMixin {
    // Vanilla requires 10 draw ticks. Make both Axolite-family variants ready
    // after one game tick, while leaving the ordinary Minecraft trident alone.
    // Native releaseUsing remains responsible for Riptide propulsion/sounds.
    @ModifyConstant(method = "releaseUsing", constant = @Constant(intValue = 10))
    private int tota$oneTickDraw(int vanilla, ItemStack stack, Level level, LivingEntity user, int remaining) {
        return AxoliteTridentMode.isAxoliteFamily(stack) ? 1 : vanilla;
    }

    // Active projectile UUIDs can survive logout/teleport/world recovery after
    // their projectile is gone. A stale entry previously made all future throws
    // fail silently on the server, although the client kept the charge animation.
    private static boolean tota$hasLiveProjectile(ServerLevel server, Player owner, ItemStack stack) {
        var data = owner.getPersistentData();
        String key = PersistentTridents.key(stack);
        if (!data.hasUUID(key)) return false;
        java.util.UUID uuid = data.getUUID(key);
        for (var world : server.getServer().getAllLevels()) {
            if (world.getEntity(uuid) instanceof ThrownTrident trident
                    && PersistentTridents.marked(trident)
                    && trident.getOwner() != null
                    && trident.getOwner().getUUID().equals(owner.getUUID())) return true;
        }
        data.remove(key);
        return false;
    }
    @Inject(method="use",at=@At("HEAD"),cancellable=true)
    private void tota$recall(Level level, Player p, InteractionHand hand, CallbackInfoReturnable<InteractionResultHolder<ItemStack>> cir){
        ItemStack stack=p.getItemInHand(hand);
        if(!AxoliteTridentMode.isAxoliteFamily(stack))return;
        if (com.devaxo.templeoftheaxolotl.item.AxoliteCondition.broken(stack)) {
            cir.setReturnValue(InteractionResultHolder.fail(stack)); return;
        }
        var data=p.getPersistentData(); String key=PersistentTridents.key(stack);
        if(p.isShiftKeyDown()) {
            if(level instanceof ServerLevel s && data.hasUUID(key)) {
                ThrownTrident found=null;
                for(var world:s.getServer().getAllLevels()) if(world.getEntity(data.getUUID(key)) instanceof ThrownTrident t && PersistentTridents.marked(t)){found=t;break;}
                if(found!=null && found.level()==level)found.getPersistentData().putBoolean(PersistentTridents.RECALL,true);
                else {if(found!=null)found.discard();data.remove(key);}
            }
            cir.setReturnValue(InteractionResultHolder.sidedSuccess(stack,level.isClientSide));
        } else if (level instanceof ServerLevel server && tota$hasLiveProjectile(server, p, stack)) {
            cir.setReturnValue(InteractionResultHolder.fail(stack));
        }
    }
    @Inject(method="releaseUsing",at=@At("HEAD"),cancellable=true)
    private void tota$retain(ItemStack stack,Level level,LivingEntity user,int remaining,CallbackInfo ci){
        if(!AxoliteTridentMode.isAxoliteFamily(stack)||!(user instanceof Player p))return;
        if (com.devaxo.templeoftheaxolotl.item.AxoliteCondition.broken(stack)) { ci.cancel(); return; }
        var reg=level.registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT);
        if(stack.getOrDefault(net.minecraft.core.component.DataComponents.ENCHANTMENTS,net.minecraft.world.item.enchantment.ItemEnchantments.EMPTY).getLevel(reg.getHolderOrThrow(net.minecraft.world.item.enchantment.Enchantments.RIPTIDE))>0)return;
        ci.cancel();
        if(!(level instanceof ServerLevel s)||stack.getUseDuration(user)-remaining<1||(com.devaxo.templeoftheaxolotl.item.AxoliteCondition.broken(stack))||p.isShiftKeyDown())return;
        var data=p.getPersistentData();String key=PersistentTridents.key(stack);
        if(tota$hasLiveProjectile(s,p,stack)) return;
        ThrownTrident t=new ThrownTrident(s,p,stack.copy());
        t.getPersistentData().putBoolean(PersistentTridents.MARK,true);
        t.pickup=AbstractArrow.Pickup.DISALLOWED;
        // Overdrive: +0.5 thrown flight speed per stage, 2.5 -> 4.5 at Eldritch.
        // The projectile carries a copy of the ascended item already, while
        // retained recall, target-seeking and Riptide behavior stay untouched.
        t.shootFromRotation(p,p.getXRot(),p.getYRot(),0,
                com.devaxo.templeoftheaxolotl.item.CelestialOverdrive.tridentFlightSpeed(stack),1);
        if(s.addFreshEntity(t)) {
            data.putUUID(key,t.getUUID());
            if (!p.getAbilities().instabuild && !stack.is(com.devaxo.templeoftheaxolotl.item.ModItems.COSMIC_TRIDENT.get()))
                stack.hurtAndBreak(1,p,p.getUsedItemHand()==InteractionHand.MAIN_HAND?EquipmentSlot.MAINHAND:EquipmentSlot.OFFHAND);
            s.playSound(null,t,SoundEvents.TRIDENT_THROW.value(),SoundSource.PLAYERS,1,1);
            p.awardStat(Stats.ITEM_USED.get(stack.getItem()));
        }
    }
}
