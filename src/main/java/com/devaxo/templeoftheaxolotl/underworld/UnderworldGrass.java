package com.devaxo.templeoftheaxolotl.underworld;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
public final class UnderworldGrass extends Block implements BonemealableBlock {
 public static final net.minecraft.world.level.block.state.properties.BooleanProperty LIT=net.minecraft.world.level.block.state.properties.BlockStateProperties.LIT;
 private final String region;
 @Override protected void createBlockStateDefinition(net.minecraft.world.level.block.state.StateDefinition.Builder<Block,BlockState> b){b.add(LIT);}
 @Override protected void tick(BlockState s,ServerLevel l,BlockPos p,RandomSource r){if(s.getValue(LIT))l.setBlock(p,s.setValue(LIT,false),3);}

 public UnderworldGrass(String region,Properties p){super(p);this.region=region;registerDefaultState(defaultBlockState().setValue(LIT,false));}
 @Override public void stepOn(Level l,BlockPos p,BlockState s,Entity e){super.stepOn(l,p,s,e);if(!(l instanceof ServerLevel level)||!region.equals("scorched"))return;
  if(e instanceof Player player&&!player.isSpectator()||UnderworldSpectres.ghost(e)){if(!s.getValue(LIT))l.setBlock(p,s.setValue(LIT,true),3);level.scheduleTick(p,this,80);}
  if((e instanceof Player player&&!player.isCreative()&&!player.isSpectator()||e instanceof net.minecraft.world.entity.TamableAnimal tame&&tame.isTame())&&e.tickCount%20==0&&level.random.nextFloat()<.05f)UnderworldHellfire.place(level,p.above(),true);}
 @Override public boolean isValidBonemealTarget(LevelReader l,BlockPos p,BlockState s){return l.getBlockState(p.above()).isAir();}
 @Override public boolean isBonemealSuccess(Level l,RandomSource r,BlockPos p,BlockState s){return true;}
 @Override public void performBonemeal(ServerLevel l,RandomSource r,BlockPos p,BlockState s){String[][] plants={ {"forsaken_grass_tuft","withered_bush","ghost_reed"},{"asphodel","pale_meadow_grass","tall_meadow_grass"},{"mourning_grass","weeping_fern","sorrow_bloom","gloom_bush","wiltroot"},{"charred_brush","ash_grass","cinder_thorns","basalt_bloom","hellroot","fire_flower"},{"elysian_grass_tuft","tall_elysian_grass","sunpetal","halo_blossom","soulbloom_bush","elysian_lily","gracebell","dawnberry_bush","blessed_tuft","golden_reed","sunveil_bush","halo_shrub","softglow_bloom","paradise_orchid","petal_carpet","soul_moss","elysian_fern"}};int n=java.util.Arrays.asList(UnderworldBlocks.SOILS).indexOf(region);for(int k=0;k<24;k++){var q=p.offset(r.nextInt(7)-3,0,r.nextInt(7)-3);if(l.getBlockState(q).is(this)&&l.isEmptyBlock(q.above())){var plant=UnderworldBlocks.get(plants[n][r.nextInt(plants[n].length)]);if(plant instanceof DoublePlantBlock){if(l.isEmptyBlock(q.above(2)))DoublePlantBlock.placeAt(l,plant.defaultBlockState(),q.above(),3);}else l.setBlock(q.above(),plant.defaultBlockState(),3);}}}
}
