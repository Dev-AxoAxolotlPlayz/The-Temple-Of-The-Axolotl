package com.devaxo.templeoftheaxolotl.pre07;
import com.devaxo.templeoftheaxolotl.TempleOfTheAxolotl;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.*;
import net.neoforged.neoforge.fluids.*;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;
import net.neoforged.neoforge.registries.*;
import java.util.function.Supplier;
/** Lava-paced fluids: 30 tick flow delay, 2-block spread, 4-tick slope search. */
public final class Pre07Fluids {
 private static final class IchorFluidType extends FluidType {
  private IchorFluidType(Properties properties, int tint) { super(properties); }

 }
 public static final DeferredRegister<FluidType> TYPES=DeferredRegister.create(net.neoforged.neoforge.registries.NeoForgeRegistries.Keys.FLUID_TYPES,TempleOfTheAxolotl.MODID);
 public static final DeferredRegister<Fluid> FLUIDS=DeferredRegister.create(Registries.FLUID,TempleOfTheAxolotl.MODID);
 public static final DeferredRegister.Items ITEMS=DeferredRegister.createItems(TempleOfTheAxolotl.MODID);
 public static final DeferredRegister.Blocks BLOCKS=DeferredRegister.createBlocks(TempleOfTheAxolotl.MODID);
 // Suspended, source-only Abyss thermocline. A high tick delay and source-only
 // worldgen keep the generated layer stationary; this is an experimental fluid.
 public static final DeferredHolder<FluidType,FluidType> THERMOCLINE_TYPE=TYPES.register("abyssal_thermocline_type",()->new FluidType(FluidType.Properties.create().density(1000).viscosity(1000).canSwim(true).canDrown(true)) {});
 public static final DeferredHolder<Fluid,BaseFlowingFluid.Source> THERMOCLINE=FLUIDS.register("abyssal_thermocline",()->new BaseFlowingFluid.Source(thermoclineProps()));
 public static final DeferredHolder<Fluid,BaseFlowingFluid.Flowing> THERMOCLINE_FLOWING=FLUIDS.register("flowing_abyssal_thermocline",()->new BaseFlowingFluid.Flowing(thermoclineProps()));
 public static final DeferredBlock<SubthermalThermoclineBlock> THERMOCLINE_BLOCK=BLOCKS.register("abyssal_thermocline",()->new SubthermalThermoclineBlock(THERMOCLINE.get(),BlockBehaviour.Properties.ofFullCopy(Blocks.WATER).isSuffocating((state, level, pos) -> false).isViewBlocking((state, level, pos) -> false).noLootTable()));
 public static final DeferredItem<Item> THERMOCLINE_BUCKET=ITEMS.register("abyssal_thermocline_bucket",()->new BucketItem(THERMOCLINE.get(),new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1)));
 private static BaseFlowingFluid.Properties thermoclineProps(){return new BaseFlowingFluid.Properties(THERMOCLINE_TYPE,THERMOCLINE,THERMOCLINE_FLOWING).block(THERMOCLINE_BLOCK).bucket(THERMOCLINE_BUCKET).slopeFindDistance(1).levelDecreasePerBlock(8).tickRate(1000000);}
 public static final DeferredHolder<FluidType,FluidType> PURE_TYPE=TYPES.register("pure_ichor_type",()->new IchorFluidType(FluidType.Properties.create().density(3000).viscosity(6000).lightLevel(12).canSwim(true).canDrown(false), 0xFFFFC936));
 public static final DeferredHolder<FluidType,FluidType> DILUTED_TYPE=TYPES.register("diluted_ichor_type",()->new IchorFluidType(FluidType.Properties.create().density(3000).viscosity(6000).lightLevel(8).canSwim(true).canDrown(false), 0xFFF3E2A6));
 public static final DeferredHolder<Fluid,BaseFlowingFluid.Source> PURE=FLUIDS.register("pure_ichor",()->new BaseFlowingFluid.Source(pureProps()));
 public static final DeferredHolder<Fluid,BaseFlowingFluid.Flowing> PURE_FLOWING=FLUIDS.register("flowing_pure_ichor",()->new BaseFlowingFluid.Flowing(pureProps()));
 public static final DeferredHolder<Fluid,BaseFlowingFluid.Source> DILUTED=FLUIDS.register("diluted_ichor",()->new BaseFlowingFluid.Source(dilutedProps()));
 public static final DeferredHolder<Fluid,BaseFlowingFluid.Flowing> DILUTED_FLOWING=FLUIDS.register("flowing_diluted_ichor",()->new BaseFlowingFluid.Flowing(dilutedProps()));
 public static final DeferredBlock<LiquidBlock> PURE_BLOCK=BLOCKS.register("pure_ichor",()->new LiquidBlock(PURE.get(),BlockBehaviour.Properties.ofFullCopy(Blocks.LAVA).lightLevel(s->12)));
 public static final DeferredBlock<LiquidBlock> DILUTED_BLOCK=BLOCKS.register("diluted_ichor",()->new DecayingDilutedIchorBlock(DILUTED.get(),BlockBehaviour.Properties.ofFullCopy(Blocks.LAVA).lightLevel(s->8)));
 public static final DeferredItem<Item> PURE_BUCKET=ITEMS.register("pure_ichor_bucket",()->new BucketItem(PURE.get(),new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1)));
 public static final DeferredItem<Item> DILUTED_BUCKET=ITEMS.register("diluted_ichor_bucket",()->new DrinkableDilutedIchorBucket(DILUTED.get(),new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1)));
 private static BaseFlowingFluid.Properties pureProps(){return new BaseFlowingFluid.Properties(PURE_TYPE,PURE,PURE_FLOWING).block(PURE_BLOCK).bucket(PURE_BUCKET).slopeFindDistance(2).levelDecreasePerBlock(2).tickRate(30);}
 private static BaseFlowingFluid.Properties dilutedProps(){return new BaseFlowingFluid.Properties(DILUTED_TYPE,DILUTED,DILUTED_FLOWING).block(DILUTED_BLOCK).bucket(DILUTED_BUCKET).slopeFindDistance(2).levelDecreasePerBlock(2).tickRate(30);}

 public static final DeferredHolder<FluidType,FluidType> STYX_TYPE=TYPES.register("styx_water_type",()->new FluidType(FluidType.Properties.create().density(1000).viscosity(1000).canSwim(true).canDrown(true).canConvertToSource(true)) { @Override public boolean supportsBoating(net.minecraft.world.entity.vehicle.Boat boat){return true;} });
 public static final DeferredHolder<FluidType,FluidType> AMBROSIA_TYPE=TYPES.register("ambrosia_type",()->new FluidType(FluidType.Properties.create().density(1000).viscosity(1000).canSwim(true).canDrown(true).canConvertToSource(true)) {});
 public static final DeferredHolder<Fluid,BaseFlowingFluid.Source> STYX=FLUIDS.register("styx_water",()->new BaseFlowingFluid.Source(styxProps()));
 public static final DeferredHolder<Fluid,BaseFlowingFluid.Flowing> STYX_FLOWING=FLUIDS.register("flowing_styx_water",()->new BaseFlowingFluid.Flowing(styxProps()));
 public static final DeferredHolder<Fluid,BaseFlowingFluid.Source> AMBROSIA=FLUIDS.register("ambrosia",()->new BaseFlowingFluid.Source(ambrosiaProps()));
 public static final DeferredHolder<Fluid,BaseFlowingFluid.Flowing> AMBROSIA_FLOWING=FLUIDS.register("flowing_ambrosia",()->new BaseFlowingFluid.Flowing(ambrosiaProps()));
 public static final DeferredBlock<LiquidBlock> STYX_BLOCK=BLOCKS.register("styx_water",()->new LiquidBlock(STYX.get(),BlockBehaviour.Properties.ofFullCopy(Blocks.WATER).noLootTable()));
 public static final DeferredBlock<LiquidBlock> AMBROSIA_BLOCK=BLOCKS.register("ambrosia",()->new com.devaxo.templeoftheaxolotl.underworld.AmbrosiaFluidBlock(AMBROSIA.get(),BlockBehaviour.Properties.ofFullCopy(Blocks.WATER).noLootTable()));
 public static final DeferredItem<Item> STYX_BUCKET=ITEMS.register("styx_water_bucket",()->new BucketItem(STYX.get(),new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1)));
 public static final DeferredItem<Item> AMBROSIA_BOTTLE=ITEMS.register("ambrosia_bottle",()->new com.devaxo.templeoftheaxolotl.underworld.AmbrosiaBottle(new Item.Properties().stacksTo(16).craftRemainder(Items.GLASS_BOTTLE)));
 private static BaseFlowingFluid.Properties styxProps(){return new BaseFlowingFluid.Properties(STYX_TYPE,STYX,STYX_FLOWING).block(STYX_BLOCK).bucket(STYX_BUCKET).slopeFindDistance(4).levelDecreasePerBlock(1).tickRate(5);}
 private static BaseFlowingFluid.Properties ambrosiaProps(){return new BaseFlowingFluid.Properties(AMBROSIA_TYPE,AMBROSIA,AMBROSIA_FLOWING).block(AMBROSIA_BLOCK).bucket(()->Items.AIR).slopeFindDistance(4).levelDecreasePerBlock(1).tickRate(5);}
 public static final DeferredHolder<FluidType,FluidType> ELYSIUM_TYPE=TYPES.register("waters_of_elysium_type",()->new FluidType(FluidType.Properties.create()
  .descriptionId("block.temple_of_the_axolotl.waters_of_elysium").density(1000).viscosity(1000).canSwim(true).canDrown(true)
  .fallDistanceModifier(0F).canExtinguish(true).canHydrate(true).canConvertToSource(true).supportsBoating(true)
  .sound(net.neoforged.neoforge.common.SoundActions.BUCKET_FILL,SoundEvents.BUCKET_FILL)
  .sound(net.neoforged.neoforge.common.SoundActions.BUCKET_EMPTY,SoundEvents.BUCKET_EMPTY)
  .sound(net.neoforged.neoforge.common.SoundActions.FLUID_VAPORIZE,SoundEvents.FIRE_EXTINGUISH)) {
   @Override public boolean canConvertToSource(FluidState state,net.minecraft.world.level.LevelReader reader,net.minecraft.core.BlockPos pos){return reader instanceof net.minecraft.world.level.Level l?l.getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_WATER_SOURCE_CONVERSION):super.canConvertToSource(state,reader,pos);}
   @Override public net.minecraft.world.level.pathfinder.PathType getBlockPathType(FluidState state,net.minecraft.world.level.BlockGetter level,net.minecraft.core.BlockPos pos,net.minecraft.world.entity.Mob mob,boolean canFluidLog){return canFluidLog?super.getBlockPathType(state,level,pos,mob,true):null;}
  });
 public static final DeferredHolder<Fluid,BaseFlowingFluid.Source> ELYSIUM=FLUIDS.register("waters_of_elysium",()->new BaseFlowingFluid.Source(elysiumProps()));
 public static final DeferredHolder<Fluid,BaseFlowingFluid.Flowing> ELYSIUM_FLOWING=FLUIDS.register("flowing_waters_of_elysium",()->new BaseFlowingFluid.Flowing(elysiumProps()));
 public static final DeferredBlock<LiquidBlock> ELYSIUM_BLOCK=BLOCKS.register("waters_of_elysium",()->new LiquidBlock(ELYSIUM.get(),BlockBehaviour.Properties.ofFullCopy(Blocks.WATER).noLootTable()));
 public static final DeferredItem<Item> ELYSIUM_BUCKET=ITEMS.register("waters_of_elysium_bucket",()->new BucketItem(ELYSIUM.get(),new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1)));
 private static BaseFlowingFluid.Properties elysiumProps(){return new BaseFlowingFluid.Properties(ELYSIUM_TYPE,ELYSIUM,ELYSIUM_FLOWING).block(ELYSIUM_BLOCK).bucket(ELYSIUM_BUCKET).slopeFindDistance(4).levelDecreasePerBlock(1).tickRate(5);}
}
