package com.devaxo.templeoftheaxolotl.combat;

import com.devaxo.templeoftheaxolotl.item.ModItems;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

/** Server writes settings into the held Ring; normal inventory sync handles the client. */
public final class RingMiningMode {
    private static final String LEGACY = "temple_of_the_axolotl.ring_mining_mode";
    private static final String MINING = "tota_ring_mining", FARM = "tota_sustainable_farming";
    private RingMiningMode() {}
    private static boolean read(ItemStack stack,String key) {
        var data=stack.get(DataComponents.CUSTOM_DATA);
        return stack.is(ModItems.RING_OF_THE_ONE.get()) && data!=null && data.copyTag().getBoolean(key);
    }
    public static boolean isMining(ItemStack stack) { return read(stack,MINING); }
    public static boolean isMining(ServerPlayer p) { return isMining(p.getMainHandItem()); }
    public static int treeMode(ItemStack s){var n=s.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag();return n.contains("tota_tree_mode")?Math.max(0,Math.min(2,n.getInt("tota_tree_mode"))):1;}
    public static void setTreeMode(ServerPlayer p,int mode){var s=p.getMainHandItem();if(!s.is(ModItems.RING_OF_THE_ONE.get())||mode<0||mode>2)return;var n=s.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag();n.putInt("tota_tree_mode",mode);s.set(DataComponents.CUSTOM_DATA,CustomData.of(n));p.getInventory().setChanged();}
    public static boolean sustainable(ServerPlayer p) { return read(p.getMainHandItem(),FARM); }
    public static void migrate(ServerPlayer p) {
        ItemStack stack=p.getMainHandItem();
        if (!stack.is(ModItems.RING_OF_THE_ONE.get()) || !p.getPersistentData().contains(LEGACY)) return;
        var data=stack.get(DataComponents.CUSTOM_DATA);
        if (data==null || !data.copyTag().contains(MINING))
            write(stack,MINING,p.getPersistentData().getBoolean(LEGACY));
        p.getPersistentData().remove(LEGACY);
    }
    private static net.minecraft.world.item.component.Tool multitool() {
        var rules=new java.util.ArrayList<net.minecraft.world.item.component.Tool.Rule>();
        for(var item:java.util.List.of(net.minecraft.world.item.Items.NETHERITE_PICKAXE,net.minecraft.world.item.Items.NETHERITE_AXE,net.minecraft.world.item.Items.NETHERITE_SHOVEL,net.minecraft.world.item.Items.NETHERITE_HOE,net.minecraft.world.item.Items.NETHERITE_SWORD)) {
            var tool=new ItemStack(item).get(DataComponents.TOOL); if(tool!=null)rules.addAll(tool.rules());
        }
        return new net.minecraft.world.item.component.Tool(java.util.List.copyOf(rules),1.0F,0);
    }
    private static net.minecraft.world.item.component.Tool miningTool;
    public static void reconcile(ItemStack stack) {
        if(!stack.is(ModItems.RING_OF_THE_ONE.get()))return;
        if(miningTool==null)miningTool=multitool();
        var desired=isMining(stack)?miningTool:new ItemStack(stack.getItem()).get(DataComponents.TOOL);
        if(!java.util.Objects.equals(stack.get(DataComponents.TOOL),desired)){
            if(desired==null)stack.remove(DataComponents.TOOL);else stack.set(DataComponents.TOOL,desired);
        }
    }
    private static void write(ItemStack stack,String key,boolean value) {
        var data=stack.get(DataComponents.CUSTOM_DATA);
        var tag=data==null?new net.minecraft.nbt.CompoundTag():data.copyTag();
        tag.putBoolean(key,value); stack.set(DataComponents.CUSTOM_DATA,CustomData.of(tag));
        reconcile(stack);
    }
    public static boolean toggleSustainable(ServerPlayer p) {
        if (!p.getMainHandItem().is(ModItems.RING_OF_THE_ONE.get())) return false;
        write(p.getMainHandItem(),FARM,!sustainable(p)); return true;
    }
    public static void toggle(ServerPlayer p) {
        if (!p.getMainHandItem().is(ModItems.RING_OF_THE_ONE.get())) return;
        migrate(p); write(p.getMainHandItem(),MINING,!isMining(p));
        RingBoomerangCombat.setHeld(p,false);
    }
}
