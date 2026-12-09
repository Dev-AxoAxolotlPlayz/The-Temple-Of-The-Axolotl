package com.devaxo.templeoftheaxolotl.entity;
import java.util.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.*;
public final class NoodleFetchRules {
 public record Order(Map<Item,Integer> items,int xp){}
 public static boolean forbidden(String path){return path.equals("bedrock")||(path.equals("star_shocked_bedrock")||path.equals("star_blasted_bedrock"))||path.equals("axolite_ingot")||path.endsWith("_ore")||path.matches("raw_.*_block")||protectedCraft(path)||path.matches("(iron|gold|copper|diamond|emerald|lapis|redstone|coal|netherite|quartz|amethyst|axolite)_block")||path.matches("block_of_(iron|gold|copper|diamond|emerald|lapis|redstone|coal|netherite|quartz|amethyst|axolite)");}
 private static boolean protectedCraft(String path){return path.contains("trap_stone")||path.contains("essence_block")||path.contains("block_of_essence");}
 private static boolean tagged(Item item,String namespace,String path){return new ItemStack(item).is(net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM,net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(namespace,path)));}
 public static boolean forbidden(Item item){return item==Items.AIR||forbidden(BuiltInRegistries.ITEM.getKey(item).getPath())||tagged(item,"c","storage_blocks")||tagged(item,"c","ores")||tagged(item,"temple_of_the_axolotl","noodle_fetch_forbidden");}
 public static boolean natural(Item item){if(forbidden(item))return false;var id=BuiltInRegistries.ITEM.getKey(item);return tagged(item,"temple_of_the_axolotl","noodle_fetch_natural")||tagged(item,"c","raw_materials")||tagged(item,"c","ingots")||tagged(item,"c","nuggets")||tagged(item,"c","gems")||(id.getNamespace().equals("minecraft")&&BabyNoodleChat.eligible(id.getPath()))||tagged(item,"minecraft","logs")||tagged(item,"minecraft","leaves")||tagged(item,"minecraft","saplings")||tagged(item,"minecraft","flowers")||tagged(item,"c","crops")||tagged(item,"c","seeds")||tagged(item,"c","fruits")||tagged(item,"c","vegetables")||tagged(item,"c","raw_meats")||tagged(item,"c","raw_fishes")||tagged(item,"c","mushrooms");}
 public static Order plan(ServerPlayer p,AbyssalAxolotlEntity a,Map<Item,Integer> request){
  Map<Item,Integer> actual=new LinkedHashMap<>();long total=0;
  for(var entry:request.entrySet()){
   Item item=entry.getKey();int qty=entry.getValue();String path=BuiltInRegistries.ITEM.getKey(item).getPath();if(qty<1||qty>4096||forbidden(item)||!NoodleProgression.known(p,item))return null;
   if(natural(item)){actual.put(item,qty);continue;}
   long best=Long.MAX_VALUE;int bestQty=0;
   for(var holder:p.serverLevel().getRecipeManager().getRecipes()){
    var r=holder.value();var out=r.getResultItem(p.registryAccess());if(out.isEmpty()||!out.is(item))continue;
    int slots=(int)r.getIngredients().stream().filter(i->!i.isEmpty()).count();long cost;
    if(r instanceof ShapedRecipe shaped && shaped.getWidth()<=3&&shaped.getHeight()<=3&&slots>0&&slots<=9)cost=20L*slots;
    else if(r instanceof ShapelessRecipe && slots>0&&slots<=9)cost=10L*slots;
    else if(r instanceof StonecutterRecipe)cost=5L*out.getCount();else continue;
    if(!ItemStack.isSameItemSameComponents(out,new ItemStack(item)))continue;
    long batches=(qty+(long)out.getCount()-1)/out.getCount(),price=batches*cost;int rounded=(int)(batches*out.getCount());
    if(price<best||(price==best&&rounded<bestQty)){best=price;bestQty=rounded;}
   }
   if(!a.hasInnate("gill_knowledge")||protectedCraft(path)||best==Long.MAX_VALUE)return null;
   actual.put(item,bestQty);total+=best;if(total>Integer.MAX_VALUE)return null;
  }
  return new Order(actual,(int)total);
 }
}
