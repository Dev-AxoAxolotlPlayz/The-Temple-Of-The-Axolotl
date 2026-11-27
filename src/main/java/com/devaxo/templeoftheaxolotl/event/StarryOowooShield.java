package com.devaxo.templeoftheaxolotl.event;

import com.devaxo.templeoftheaxolotl.TempleOfTheAxolotl;
import com.devaxo.templeoftheaxolotl.item.AxolitePlating;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

/** Item-persistent protection shared by equipped, Axolite-plated CELESTIAL armor only.
 * Unlike the separate Axolite armor family, these are the existing Axolotl Celestial items.
 */
@EventBusSubscriber(modid = TempleOfTheAxolotl.MODID)
public final class StarryOowooShield {
    private StarryOowooShield() {}
    private static final String KEY = "starry_oowoo_charge";
    private static final EquipmentSlot[] ORDER = {EquipmentSlot.CHEST, EquipmentSlot.LEGS,
            EquipmentSlot.HEAD, EquipmentSlot.FEET};

    public static int capacity(ItemStack stack) {
        if (!AxolitePlating.armor(stack) || !AxolitePlating.plated(stack)) return 0;
        int base = stack.is(com.devaxo.templeoftheaxolotl.item.ModItems.AXOLOTL_ABSOLUTE.get()) ? 300
             : stack.is(com.devaxo.templeoftheaxolotl.item.ModItems.AXOLOTL_CHESTPLATE.get()) ? 800
             : stack.is(com.devaxo.templeoftheaxolotl.item.ModItems.AXOLOTL_LEGGINGS.get()) ? 600
             : stack.is(com.devaxo.templeoftheaxolotl.item.ModItems.AXOLOTL_BOOTS.get()) ? 300 : 0;
        // Each individual piece contributes +10% of its own base capacity per stage.
        return base * (10 + com.devaxo.templeoftheaxolotl.item.CelestialOverdrive.level(stack)) / 10;
    }
    public static int charge(ItemStack stack) {
        int cap=capacity(stack);
        if(cap==0)return 0;
        return Math.max(0,Math.min(cap,stack.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag().getInt(KEY)));
    }
    public static void setCharge(ItemStack stack,int amount) {
        int cap=capacity(stack);
        if(cap==0)return;
        CompoundTag tag=stack.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag();
        tag.putInt(KEY,Math.max(0,Math.min(cap,amount)));
        stack.set(DataComponents.CUSTOM_DATA,CustomData.of(tag));
    }
    /** Called only for a legitimate, powered pedestal. Returns charge actually added. */
    public static int recharge(ItemStack stack,int offered){
        int missing=capacity(stack)-charge(stack);
        int gained=Math.max(0,Math.min(missing,offered));
        if(gained>0)setCharge(stack,charge(stack)+gained);
        return gained;
    }
    public static int total(Player player){
        int sum=0;
        for(EquipmentSlot slot:ORDER)sum+=charge(player.getItemBySlot(slot));
        return sum;
    }
    public static int maximum(Player player){
        int sum=0;
        for(EquipmentSlot slot:ORDER)sum+=capacity(player.getItemBySlot(slot));
        return sum;
    }
    private static double multiplier(net.minecraft.world.damagesource.DamageSource source){
        // Eldritch tentacles strip 2.5x more charge than other armor-piercing attacks.
        if(source.getDirectEntity() instanceof com.devaxo.templeoftheaxolotl.entity.AttackTentacleEntity)
            return 12.5D;
        // A tag that pierces armor takes precedence over magic: 5x, never 15x.
        if(source.is(DamageTypeTags.BYPASSES_ARMOR))return 5;
        if(source.is(DamageTypes.MAGIC)||source.is(DamageTypes.INDIRECT_MAGIC)
                ||source.is(DamageTypeTags.WITCH_RESISTANT_TO))return 3;
        return 1;
    }
    @SubscribeEvent(priority=EventPriority.LOWEST)
    public static void absorb(LivingIncomingDamageEvent event){
        if(!(event.getEntity() instanceof Player player) || player.level().isClientSide())return;
        float incoming=event.getAmount();
        if(incoming<=0 || total(player)<=0)return;
        double rate=multiplier(event.getSource());
        int needed=(int)Math.ceil(incoming*rate);
        int available=total(player);
        int spent=Math.min(needed,available);
        int left=spent;
        // Deterministic draw order avoids double charges when multiple pieces are equipped.
        for(EquipmentSlot slot:ORDER){
            ItemStack armor=player.getItemBySlot(slot);
            int take=Math.min(charge(armor),left);
            if(take>0){setCharge(armor,charge(armor)-take);left-=take;}
            if(left==0)break;
        }
        event.setAmount(Math.max(0f,incoming-(float)(spent/rate)));
    }
}
