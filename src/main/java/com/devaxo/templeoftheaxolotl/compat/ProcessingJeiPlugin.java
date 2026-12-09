package com.devaxo.templeoftheaxolotl.compat;

import com.devaxo.templeoftheaxolotl.item.ModItems;
import com.devaxo.templeoftheaxolotl.registry.ModBlocks;
import com.devaxo.templeoftheaxolotl.brewing.CosmicBrewingRegistries;
import com.devaxo.templeoftheaxolotl.pre07.Pre07Fluids;
import mezz.jei.api.*;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.recipe.*;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.registration.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.*;
import java.util.*;

@JeiPlugin
public final class ProcessingJeiPlugin implements IModPlugin {
    private static final String NS = "temple_of_the_axolotl";
    public record Display(List<ItemStack> inputs, ItemStack output, String line1, String line2) {}
    private static final RecipeType<Display> KILN = RecipeType.create(NS,"annealing",Display.class);
    private static final RecipeType<Display> BREW = RecipeType.create(NS,"cosmic_brewing",Display.class);
    private static final RecipeType<Display> ANVIL = RecipeType.create(NS,"celestial_anvil",Display.class);
    @Override public ResourceLocation getPluginUid() { return ResourceLocation.fromNamespaceAndPath(NS,"processing_jei"); }
    @Override public void registerCategories(IRecipeCategoryRegistration r) {
        var h = r.getJeiHelpers().getGuiHelper();
        r.addRecipeCategories(new Category(KILN,"Annealing Kiln",h.createDrawableItemStack(new ItemStack(ModBlocks.ANNEALING_KILN_ITEM.get()))),
                new Category(BREW,"Cosmic Brewing",h.createDrawableItemStack(new ItemStack(CosmicBrewingRegistries.STAND_ITEM.get()))),
                new Category(ANVIL,"Celestial Anvil Upgrades",h.createDrawableItemStack(new ItemStack(ModBlocks.CELESTIAL_ANVIL_BLOCK.get()))));
    }
    @Override public void registerRecipeCatalysts(IRecipeCatalystRegistration r) {
        r.addRecipeCatalyst(new ItemStack(ModBlocks.CELESTIAL_ANVIL_BLOCK.get()),ANVIL);
        r.addRecipeCatalyst(new ItemStack(ModBlocks.ANNEALING_KILN_ITEM.get()),KILN);
        r.addRecipeCatalyst(new ItemStack(CosmicBrewingRegistries.STAND_ITEM.get()),BREW);
    }
    @Override public void registerRecipes(IRecipeRegistration r) {
        List<Display> kiln = new ArrayList<>();
        for(int n=1;n<=9;n++) { int cost=n*(n+7); kiln.add(new Display(List.of(new ItemStack(ModItems.MOLTEN_GLASS_IN_A_MOLD.get(),n),new ItemStack(Items.BLUE_ICE,(cost+23)/24)),new ItemStack(ModItems.PRESSURE_TREATED_ACRYLIC_PANEL.get(),n),cost+" coolant units / 10 seconds","Blue ice: 24 units; bank retained")); }
        r.addRecipes(KILN,kiln);
        List<Display> brew=new ArrayList<>();
        for (ItemStack heat : List.of(new ItemStack(Items.LAVA_BUCKET), new ItemStack(Items.MAGMA_BLOCK,4), new ItemStack(Items.SOUL_CAMPFIRE), new ItemStack(Items.CAMPFIRE,2))) {
            for (ItemStack water : List.of(new ItemStack(Items.WATER_BUCKET), new ItemStack(Items.BLUE_ICE,2))) {
                brew.add(new Display(List.of(new ItemStack(ModItems.SHARD_OF_DIVINITY.get()),water,heat,new ItemStack(Items.BUCKET)),new ItemStack(Pre07Fluids.DILUTED_BUCKET.get()),"2 heat + 1 water + 1 catalyst","Shard: 10 charges; lava: 10 heat"));
            }
        }
        for(Item item: List.of(ModItems.CELESTIAL_MAGNET.get(),ModItems.CELESTIAL_REPOSITORY.get(),ModItems.CELESTIAL_JUKEBOX.get(),ModItems.LOGISTICS_MAESTRO.get(),ModItems.DISC_COSMIC_SEAS.get(),ModItems.DISC_BENEATH_SURFACE.get(),ModItems.DISC_OUT_OF_REACH.get(),Items.ENCHANTED_BOOK)) {
            brew.add(new Display(List.of(new ItemStack(item)),new ItemStack(ModItems.SHARD_OF_DIVINITY.get()),"10% shard chance","Consumes 1000 stored Ichor"));
        }
        r.addRecipes(BREW,brew);
        List<Display> anvil=new ArrayList<>();
        anvil.add(new Display(List.of(new ItemStack(com.devaxo.templeoftheaxolotl.workstation.Workstations.ENCHANTER_ITEM.get()),new ItemStack(ModItems.CELESTIAL_KEY.get()),new ItemStack(Items.DIAMOND_BLOCK)),new ItemStack(com.devaxo.templeoftheaxolotl.workstation.Workstations.COSMIC_ENCHANTER_ITEM.get()),"Cosmic Enchanter","20000 raw XP"));
        for(Item item:List.of(ModItems.CELESTIAL_REPOSITORY.get(),ModItems.IRON_REPOSITORY.get(),ModItems.GOLD_REPOSITORY.get(),ModItems.DIAMOND_REPOSITORY.get(),ModItems.NETHERITE_REPOSITORY.get())){
            ItemStack base=new ItemStack(item);anvil.add(new Display(List.of(base,new ItemStack(ModItems.AXOLITE_PLATING.get()),new ItemStack(Items.DIAMOND_BLOCK)),com.devaxo.templeoftheaxolotl.item.AxolitePlating.apply(base),"0 XP points","One-time Axolite plating"));
        }
        for(Item item:List.of(ModItems.AXOLUTHUS_PROMISE.get(),ModItems.CELESTIAL_MAGNET.get(),ModItems.RING_OF_THE_ONE.get(),ModItems.ABYSSAL_GILLS.get())){
            ItemStack base=new ItemStack(item);ItemStack reagent=new ItemStack(item==ModItems.AXOLUTHUS_PROMISE.get()?ModItems.KRAKEN_LIMB.get():item==ModItems.ABYSSAL_GILLS.get()?ModItems.JELLY_MEMBRANE.get():ModItems.STARDUST.get());
            for(int tier=0;tier<8;tier++){var output=base.copy();var tag=output.getOrDefault(net.minecraft.core.component.DataComponents.CUSTOM_DATA,net.minecraft.world.item.component.CustomData.EMPTY).copyTag();tag.putInt("promise_upgrade",tier+1);output.set(net.minecraft.core.component.DataComponents.CUSTOM_DATA,net.minecraft.world.item.component.CustomData.of(tag));anvil.add(new Display(List.of(base,reagent),output,"U"+tier+" -> U"+(tier+1)+": "+com.devaxo.templeoftheaxolotl.promise.PromiseUpgrade.COST[tier]+" XP points",item==ModItems.RING_OF_THE_ONE.get()?"Held interaction reach +"+(tier+1):"Celestial Transmutation"));base=output;}
        }
        List<ItemStack> armor=new ArrayList<>();for(Item item:List.of(ModItems.AXOLITE_HELMET.get(),ModItems.AXOLITE_CHESTPLATE.get(),ModItems.AXOLITE_LEGGINGS.get(),ModItems.AXOLITE_BOOTS.get()))armor.add(new ItemStack(item));
        for(Item item:List.of(ModItems.AXOLOTL_ABSOLUTE.get(),ModItems.AXOLOTL_CHESTPLATE.get(),ModItems.AXOLOTL_LEGGINGS.get(),ModItems.AXOLOTL_BOOTS.get())){armor.add(new ItemStack(item));armor.add(com.devaxo.templeoftheaxolotl.item.AxolitePlating.apply(new ItemStack(item)));}
        for(ItemStack initial:armor){ItemStack base=initial;int family=com.devaxo.templeoftheaxolotl.cosmic.CosmicOxygenUpgrade.family(base);ItemStack reagent=new ItemStack(family==1?ModItems.AXOLITE_INGOT.get():family==2?ModItems.SHARD_OF_DIVINITY.get():ModItems.ORB_OF_ENVY.get());for(int tier=0;tier<8;tier++){int xp=com.devaxo.templeoftheaxolotl.cosmic.CosmicOxygenUpgrade.cost(base,reagent);ItemStack output=com.devaxo.templeoftheaxolotl.cosmic.CosmicOxygenUpgrade.upgrade(base);anvil.add(new Display(List.of(base,reagent),output,"U"+tier+" -> U"+(tier+1)+": "+xp+" XP points","O2 conservation: +"+(2*(tier+1))+"%"));base=output;}}
        List<ItemStack> overdrive=new ArrayList<>();for(Item item:List.of(ModItems.COSMIC_TRIDENT.get(),ModItems.AXOLITE_TRIDENT.get(),ModItems.RING_OF_THE_ONE.get(),ModItems.AXOLUTHUS_PROMISE.get()))overdrive.add(new ItemStack(item));for(var base:armor)if(com.devaxo.templeoftheaxolotl.item.CelestialOverdrive.eligible(base))overdrive.add(base);
        for(var initial:overdrive){ItemStack base=initial;for(int tier=0;tier<4;tier++){ItemStack reagent=new ItemStack(tier<3?ModItems.HEART_OF_THE_ABYSS.get():ModItems.EYE_OF_THE_ABYSS.get());int cost=com.devaxo.templeoftheaxolotl.item.CelestialOverdrive.upgradeCost(base,reagent);var output=com.devaxo.templeoftheaxolotl.item.CelestialOverdrive.upgrade(base);anvil.add(new Display(List.of(base,reagent,new ItemStack(Items.DIAMOND_BLOCK)),output,com.devaxo.templeoftheaxolotl.item.CelestialOverdrive.name(tier+1),((cost+1)/2)+" XP points"));base=output;}}
        var world=net.minecraft.client.Minecraft.getInstance().level;
        if(world!=null){var enchantments=world.registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT).holders().toList();
            for(var h:enchantments){int max=h.value().getMaxLevel();ItemStack a=book(h,max),b=book(h,max);addEnchantDisplay(anvil,a,b,"Level breaker: "+max+" to "+(max+1));}
            // Books are compact representative inputs for the same transmutation used on gear.
            // Both orders are valid examples and may have different raw XP costs.
            for(var a:enchantments)for(var b:enchantments)if(!a.equals(b)&&!net.minecraft.world.item.enchantment.Enchantment.areCompatible(a,b))addEnchantDisplay(anvil,book(a,1),book(b,1),"Incompatibility override");
        }
        var compass=new ItemStack(ModItems.TEMPLE_SEEKER.get());
        anvil.add(new Display(List.of(compass,new ItemStack(Items.OAK_SAPLING),new ItemStack(Items.DIAMOND_BLOCK)),com.devaxo.templeoftheaxolotl.compass.TempleSeekerItem.upgrade(compass),"Biome search","1000 XP points; any sapling"));
        r.addRecipes(ANVIL,anvil);
    }
    private static void addEnchantDisplay(List<Display> list,ItemStack left,ItemStack right,String label){var result=com.devaxo.templeoftheaxolotl.eclipse.EnchantmentTransmutation.merge(left,right);if(!result.output().isEmpty())list.add(new Display(List.of(left,right,new ItemStack(Items.DIAMOND_BLOCK)),result.output(),label,result.xp()+" XP points (fresh books)"));}
    private static ItemStack book(net.minecraft.core.Holder<net.minecraft.world.item.enchantment.Enchantment> h,int level){
        ItemStack stack=new ItemStack(Items.ENCHANTED_BOOK);var ench=new net.minecraft.world.item.enchantment.ItemEnchantments.Mutable(net.minecraft.world.item.enchantment.ItemEnchantments.EMPTY);ench.set(h,level);stack.set(net.minecraft.core.component.DataComponents.STORED_ENCHANTMENTS,ench.toImmutable());return stack;
    }
    private record Category(RecipeType<Display> type,String name,IDrawable icon) implements IRecipeCategory<Display> {
        @Override public RecipeType<Display> getRecipeType(){return type;}
        @Override public Component getTitle(){return Component.literal(name);}
        @Override public IDrawable getIcon(){return icon;}
        @Override public int getWidth(){return 184;}
        @Override public int getHeight(){return 65;}
        @Override public void setRecipe(IRecipeLayoutBuilder b,Display d,IFocusGroup f){
            for(int i=0;i<d.inputs().size();i++) b.addSlot(RecipeIngredientRole.INPUT,5+i*22,8).addItemStack(d.inputs().get(i));
            b.addSlot(RecipeIngredientRole.OUTPUT,160,8).addItemStack(d.output());
        }
        @Override public void draw(Display d,IRecipeSlotsView s,GuiGraphics g,double mx,double my){
            var font=net.minecraft.client.Minecraft.getInstance().font;
            g.drawString(font,"→",124,12,0xFF555555,false);
            g.drawString(font,d.line1(),3,34,0xFF333333,false);
            g.drawString(font,d.line2(),3,47,0xFF333333,false);
        }
    }
}
