package com.devaxo.templeoftheaxolotl.reef;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import java.util.UUID;

/**
 * Disenchant (including curses), extract all enchantments into an ordinary book at the
 * cost of the tool, or combine damaged identical unenchanted equipment. Every automated
 * operation requires a powered authorized conduit and space for its output.
 */
public final class CelestialGrindstoneEntity extends BlockEntity implements software.bernie.geckolib.animatable.GeoBlockEntity {
    private final software.bernie.geckolib.animatable.instance.AnimatableInstanceCache geoCache = software.bernie.geckolib.util.GeckoLibUtil.createInstanceCache(this);
    @Override public void registerControllers(software.bernie.geckolib.animation.AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new software.bernie.geckolib.animation.AnimationController<>(this, "rotating_star_wheel", 0,
                state -> state.setAndContinue(software.bernie.geckolib.animation.RawAnimation.begin().thenLoop("idle"))));
    }
    @Override public software.bernie.geckolib.animatable.instance.AnimatableInstanceCache getAnimatableInstanceCache() { return geoCache; }

    public static final int INPUT=0,SECOND=1,OUTPUT=2,FILTER_FIRST=3,FILTER_LAST=11;
    public final SimpleContainer items=new SimpleContainer(12){
        @Override public void setChanged(){super.setChanged();CelestialGrindstoneEntity.this.setChanged();}
    };
    private int storedXp;
    private boolean automation;
    private boolean whitelist=true;
    public CelestialGrindstoneEntity(BlockPos pos,BlockState state){super(ReefBlockEntities.CELESTIAL_GRINDSTONE.get(),pos,state);}
    public boolean automation(){return automation;}
    public void setAutomation(boolean value){automation=value;setChanged();}
    public boolean whitelist(){return whitelist;}
    public void setWhitelist(boolean value){whitelist=value;setChanged();}
    public int storedExperience(){return storedXp;}
    public int takeExperience(){int result=storedXp;storedXp=0;setChanged();return result;}
    public boolean filterAllows(ItemStack sample){
        if(sample.isEmpty())return false;
        boolean matched=false;
        for(int i=FILTER_FIRST;i<=FILTER_LAST;i++)
            if(!items.getItem(i).isEmpty() && items.getItem(i).is(sample.getItem())){matched=true;break;}
        return whitelist==matched;
    }
    private static ItemEnchantments enchants(ItemStack sample){
        return EnchantmentHelper.getEnchantmentsForCrafting(sample);
    }
    private static boolean enchanted(ItemStack sample){return !enchants(sample).isEmpty();}
    private static int valuation(ItemEnchantments enchants){
        long result=0;
        for(var enchant:enchants.entrySet()){
            int weight=enchant.getKey().value().getWeight();
            int rarity=weight>=10?8:weight>=5?16:weight>=2?32:64;
            int level=enchant.getIntValue();
            boolean treasure=enchant.getKey().is(EnchantmentTags.TREASURE);
            result+=(long)rarity*level*(level+1)/2*(treasure?2:1);
        }
        return (int)Math.min(Integer.MAX_VALUE,result);
    }
    private boolean canRepair(ItemStack a,ItemStack b){
        return !a.isEmpty() && !b.isEmpty() && a.is(b.getItem()) && a.isDamageableItem()
            && b.isDamageableItem() && !enchanted(a) && !enchanted(b);
    }
    private void craft(){
        if(!items.getItem(OUTPUT).isEmpty())return;
        ItemStack left=items.getItem(INPUT),right=items.getItem(SECOND);
        if(left.isEmpty())return;
        ItemEnchantments source=enchants(left);
        if(!source.isEmpty() && right.is(Items.BOOK)){
            // Destructive extraction deliberately transfers curses too, with no XP return.
            ItemStack book=new ItemStack(Items.ENCHANTED_BOOK);
            book.set(DataComponents.STORED_ENCHANTMENTS,source);
            left.shrink(1);right.shrink(1);items.setItem(OUTPUT,book);return;
        }
        if(canRepair(left,right)){
            int max=left.getMaxDamage();
            int usable1=max-left.getDamageValue(),usable2=max-right.getDamageValue();
            int repairBonus=max*5/100;
            ItemStack result=left.copyWithCount(1);
            result.setDamageValue(Math.max(0,max-usable1-usable2-repairBonus));
            left.shrink(1);right.shrink(1);items.setItem(OUTPUT,result);return;
        }
        if(!source.isEmpty() && right.isEmpty()){
            ItemStack result=left.copyWithCount(1);
            result.remove(DataComponents.ENCHANTMENTS);
            result.remove(DataComponents.STORED_ENCHANTMENTS);
            long total=(long)storedXp+valuation(source);
            storedXp=(int)Math.min(Integer.MAX_VALUE,total);
            left.shrink(1);items.setItem(OUTPUT,result);
        }
    }
    private void takeFromReef(ServerLevel server,UUID frequency){
        if(!items.getItem(INPUT).isEmpty() || !items.getItem(SECOND).isEmpty() || !items.getItem(OUTPUT).isEmpty())return;
        var storage=ReefFrequencyStorage.get(server);
        for(var variant:storage.snapshot(frequency)){
            ItemStack sample=variant.sample();
            if(!filterAllows(sample) || sample.isEmpty() || sample.is(Items.ENCHANTED_BOOK))continue;
            if(enchanted(sample)){
                ItemStack taken=storage.extract(frequency,sample,1);
                if(!taken.isEmpty()){items.setItem(INPUT,taken);return;}
            }
            // Repair from two arbitrary damage variants of the same equipment type.
            // Unlike a strict variant match this also joins differently worn tools.
            if(sample.isDamageableItem() && sample.getDamageValue()>0 && !enchanted(sample)){
                for(var partner:storage.snapshot(frequency)){
                    ItemStack other=partner.sample();
                    if(other.isEmpty() || !sample.is(other.getItem()) || !other.isDamageableItem()
                            || other.getDamageValue()<=0 || enchanted(other) || !filterAllows(other))continue;
                    if(ItemStack.isSameItemSameComponents(sample,other) && variant.quantity()<2)continue;
                    ItemStack first=storage.extract(frequency,sample,1);
                    if(first.isEmpty())continue;
                    ItemStack second=storage.extract(frequency,other,1);
                    if(second.isEmpty()){
                        int restored=storage.insertValidated(frequency,first);
                        if(restored<first.getCount())items.setItem(INPUT,first.copyWithCount(first.getCount()-restored));
                        return;
                    }
                    items.setItem(INPUT,first);items.setItem(SECOND,second);return;
                }
            }
        }
    }
    public void process(){
        if(!(level instanceof ServerLevel server) || server.getGameTime()%10L!=0L)return;
        UUID frequency=ReefAutomation.frequency(server,worldPosition);
        // Process manually inserted equipment even if the network is offline.
        craft();
        if(frequency==null)return;
        ItemStack output=items.getItem(OUTPUT);
        if(!output.isEmpty()){
            ReefAutomation.flush(server,frequency,output);items.setChanged();
            if(!output.isEmpty())return;
        }
        if(!automation)return;
        if(items.getItem(INPUT).isEmpty() && items.getItem(SECOND).isEmpty())takeFromReef(server,frequency);
        craft();
        ItemStack finished=items.getItem(OUTPUT);
        if(!finished.isEmpty()){
            ReefAutomation.flush(server,frequency,finished);items.setChanged();
        }
    }
    @Override protected void saveAdditional(CompoundTag tag,HolderLookup.Provider registries){
        super.saveAdditional(tag,registries);
        tag.putInt("StoredXp",storedXp);tag.putBoolean("AutoRecycling",automation);tag.putBoolean("Whitelist",whitelist);
        NonNullList<ItemStack> stacks=NonNullList.withSize(12,ItemStack.EMPTY);
        for(int i=0;i<12;i++)stacks.set(i,items.getItem(i));
        ContainerHelper.saveAllItems(tag,stacks,registries);
    }
    @Override protected void loadAdditional(CompoundTag tag,HolderLookup.Provider registries){
        super.loadAdditional(tag,registries);
        storedXp=Math.max(0,tag.getInt("StoredXp"));automation=tag.getBoolean("AutoRecycling");
        whitelist=!tag.contains("Whitelist") || tag.getBoolean("Whitelist");
        NonNullList<ItemStack> stacks=NonNullList.withSize(12,ItemStack.EMPTY);
        ContainerHelper.loadAllItems(tag,stacks,registries);
        for(int i=0;i<12;i++)items.setItem(i,stacks.get(i));
    }
}
