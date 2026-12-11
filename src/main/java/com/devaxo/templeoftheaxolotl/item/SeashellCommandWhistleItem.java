package com.devaxo.templeoftheaxolotl.item;

import com.devaxo.templeoftheaxolotl.entity.*;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import java.util.List;

/** A reusable, server-authoritative four-mode command tool. */
public final class SeashellCommandWhistleItem extends Item {
    private static final String KEY="tota_whistle_mode";
    private static final String[] MODES={"sit","follow","guard","recall"};
    public SeashellCommandWhistleItem(Properties properties){super(properties);}
    private static int mode(ItemStack stack){return Math.floorMod(stack.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag().getInt(KEY),4);}
    private static Component label(int mode){return Component.translatable("item.temple_of_the_axolotl.seashell_command_whistle.mode."+MODES[mode]);}
    @Override public void appendHoverText(ItemStack stack,TooltipContext context,List<Component> lines,TooltipFlag flag){
        lines.add(Component.translatable("item.temple_of_the_axolotl.seashell_command_whistle.selected",label(mode(stack))));
        lines.add(Component.translatable("item.temple_of_the_axolotl.seashell_command_whistle.hint"));
    }
    @Override public UseAnim getUseAnimation(ItemStack stack){return UseAnim.TOOT_HORN;}
    @Override public int getUseDuration(ItemStack stack,net.minecraft.world.entity.LivingEntity user){return 20;}
    @Override public InteractionResultHolder<ItemStack> use(Level level,Player player,InteractionHand hand){
        ItemStack stack=player.getItemInHand(hand);
        if(!(player instanceof ServerPlayer p)){if(!player.isShiftKeyDown())player.startUsingItem(hand);return InteractionResultHolder.success(stack);}
        if(p.isSpectator()||!p.isAlive())return InteractionResultHolder.fail(stack);
        int m=mode(stack);
        if(p.isShiftKeyDown()){
            m=(m+1)%4;
            var tag=stack.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag();tag.putInt(KEY,m);
            stack.set(DataComponents.CUSTOM_DATA,CustomData.of(tag));p.getInventory().setChanged();
            p.displayClientMessage(Component.translatable("item.temple_of_the_axolotl.seashell_command_whistle.selected",label(m)),true);
        }else{
            if(p.isUsingItem())return InteractionResultHolder.consume(stack);
            p.startUsingItem(hand);
            var targets=HeyCompanionCommand.nearbyOwnedNoodles(p).stream().filter(a->!a.reefIsDocked()&&com.devaxo.templeoftheaxolotl.reef.VirtualNoodleDocks.get(p.serverLevel()).find(a.getUUID())==null
                &&!a.getPersistentData().getBoolean("tota_forgotten_ghost")
                &&!a.getPersistentData().getBoolean("tota_damned_return")).toList();
            int count=0;
            if(m==3)count=AbyssalCompanionRegistry.recallNearby(p,targets);
            else for(var a:targets){BabyNoodleChat.applyMode(a,m);count++;}
            level.playSound(null,p.blockPosition(),SoundEvents.NOTE_BLOCK_FLUTE.value(),SoundSource.PLAYERS,.7F,1.5F);
            p.displayClientMessage(Component.translatable("item.temple_of_the_axolotl.seashell_command_whistle.commanded",label(m),count),true);
        }
        return InteractionResultHolder.consume(stack);
    }
}
