package com.devaxo.templeoftheaxolotl.reef;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import java.util.ArrayList;
import java.util.List;

/** Each aquarium block holds one original bucket. Fish swim visually through adjacent tank blocks. */
public final class AquariumBlockEntity extends BlockEntity {
    private static final int SWIM_TICKS = 55;
    private static final int MAX_WANDER_DISTANCE = 32;
    private ItemStack fishBucket = ItemStack.EMPTY;
    private BlockPos from;
    private BlockPos to;
    private long started;

    public AquariumBlockEntity(BlockPos pos, BlockState state) {
        super(ReefBlockEntities.AQUARIUM_BLOCK.get(),pos,state);
        from=pos.immutable();to=pos.immutable();
    }
    public static boolean isFishBucket(ItemStack stack) {
        return stack.is(Items.AXOLOTL_BUCKET) || stack.is(Items.COD_BUCKET) || stack.is(Items.SALMON_BUCKET)
                || stack.is(Items.TROPICAL_FISH_BUCKET) || stack.is(Items.PUFFERFISH_BUCKET);
    }
    public ItemStack fishBucket() {return fishBucket.copy();}
    public BlockPos swimFrom(){return from;}
    public BlockPos swimTo(){return to;}
    public long swimStarted(){return started;}
    public int swimDuration(){return SWIM_TICKS;}
    public boolean acceptFish(ItemStack bucket){
        if(level==null || level.isClientSide || !fishBucket.isEmpty() || !isFishBucket(bucket))return false;
        if(bucket.is(Items.AXOLOTL_BUCKET)) {
            BlockPos cube=axolotlCube(level,worldPosition);
            if(cube==null)return false;
            // Limit each enclosed 2x2x2 region to a single axolotl occupant.
            for(int dx=0;dx<2;dx++)for(int dy=0;dy<2;dy++)for(int dz=0;dz<2;dz++){
                if(level.getBlockEntity(cube.offset(dx,dy,dz)) instanceof AquariumBlockEntity tank
                        && tank.fishBucket.is(Items.AXOLOTL_BUCKET))return false;
            }
        }
        fishBucket=bucket.copyWithCount(1);
        from=worldPosition.immutable();to=from;started=level.getGameTime();
        sync();return true;
    }
    public ItemStack removeFish(){
        if(level==null || level.isClientSide)return ItemStack.EMPTY;
        ItemStack stored=fishBucket;
        fishBucket=ItemStack.EMPTY;
        from=worldPosition.immutable();to=from;
        sync();return stored;
    }
    /** The resident axolotl's home is exactly one fully enclosed 2x2x2 cube. */
    public static BlockPos axolotlCube(Level level,BlockPos resident){
        for(int dx=-1;dx<=0;dx++)for(int dy=-1;dy<=0;dy++)for(int dz=-1;dz<=0;dz++){
            BlockPos base=resident.offset(dx,dy,dz);
            boolean valid=true;
            for(int x=0;x<2&&valid;x++)for(int y=0;y<2&&valid;y++)for(int z=0;z<2;z++){
                BlockPos p=base.offset(x,y,z);
                if(!level.getChunkSource().hasChunk(p.getX()>>4,p.getZ()>>4)
                        || !(level.getBlockState(p).getBlock() instanceof AquariumBlock)){
                    valid=false;break;
                }
            }
            if(valid)return base;
        }
        return null;
    }
    private void sync(){
        setChanged();
        if(level!=null && !level.isClientSide)level.sendBlockUpdated(worldPosition,getBlockState(),getBlockState(),3);
    }
    public static void tick(Level level, BlockPos pos, BlockState state, AquariumBlockEntity be){
        if(be.fishBucket.isEmpty())return;
        // Do not eject a resident merely because a neighboring chunk is unloaded.
        if(be.fishBucket.is(Items.AXOLOTL_BUCKET) && !residentNeighborhoodLoaded(level,pos))return;
        BlockPos cube=be.fishBucket.is(Items.AXOLOTL_BUCKET)?axolotlCube(level,pos):null;
        if(be.fishBucket.is(Items.AXOLOTL_BUCKET) && cube==null){
            // The enclosure was dismantled. Return its ORIGINAL bucket, including variant data.
            ItemStack recovered=be.removeFish();
            if(!recovered.isEmpty())net.minecraft.world.Containers.dropItemStack(level,
                    pos.getX()+.5,pos.getY()+.5,pos.getZ()+.5,recovered);
            return;
        }
        long now=level.getGameTime();
        if(now-be.started<SWIM_TICKS)return;
        // A broken connection cannot teleport a fish out of its owner tank.
        if(!AquariumBlock.connectable(level.getBlockState(be.to))) {
            be.from=pos.immutable();be.to=be.from;
        } else {
            be.from=be.to.immutable();
        }
        List<BlockPos> options=new ArrayList<>();
        if(cube!=null && !insideCube(cube,be.from))be.from=pos.immutable();
        options.add(be.from);
        for(Direction direction:Direction.values()) {
            BlockPos next=be.from.relative(direction);
            if(Math.abs(next.getX()-pos.getX())>MAX_WANDER_DISTANCE
                    || Math.abs(next.getY()-pos.getY())>MAX_WANDER_DISTANCE
                    || Math.abs(next.getZ()-pos.getZ())>MAX_WANDER_DISTANCE)continue;
            if(cube!=null && !insideCube(cube,next))continue;
            if(level.getChunkSource().hasChunk(next.getX()>>4,next.getZ()>>4)
                    && AquariumBlock.connectable(level.getBlockState(next)))
                options.add(next.immutable());
        }
        be.to=options.get(level.random.nextInt(options.size())).immutable();
        be.started=now;
        be.sync();
    }
    private static boolean residentNeighborhoodLoaded(Level level,BlockPos pos){
        for(int dx=-1;dx<=1;dx++)for(int dz=-1;dz<=1;dz++){
            BlockPos other=pos.offset(dx,0,dz);
            if(!level.getChunkSource().hasChunk(other.getX()>>4,other.getZ()>>4))return false;
        }
        return true;
    }
    private static boolean insideCube(BlockPos cube,BlockPos pos){
        return pos.getX()>=cube.getX() && pos.getX()<cube.getX()+2
                && pos.getY()>=cube.getY() && pos.getY()<cube.getY()+2
                && pos.getZ()>=cube.getZ() && pos.getZ()<cube.getZ()+2;
    }
    @Override protected void saveAdditional(CompoundTag tag,HolderLookup.Provider registries){
        super.saveAdditional(tag,registries);
        if(!fishBucket.isEmpty())tag.put("FishBucket",fishBucket.save(registries));
        tag.putLong("From",from.asLong());tag.putLong("To",to.asLong());tag.putLong("SwimStart",started);
    }
    @Override protected void loadAdditional(CompoundTag tag,HolderLookup.Provider registries){
        super.loadAdditional(tag,registries);
        fishBucket=ItemStack.parseOptional(registries,tag.getCompound("FishBucket"));
        if(!isFishBucket(fishBucket))fishBucket=ItemStack.EMPTY;
        from=tag.contains("From")?BlockPos.of(tag.getLong("From")):worldPosition.immutable();
        to=tag.contains("To")?BlockPos.of(tag.getLong("To")):worldPosition.immutable();
        started=tag.getLong("SwimStart");
    }
    @Override public CompoundTag getUpdateTag(HolderLookup.Provider registries){return saveWithoutMetadata(registries);}
    @Override public ClientboundBlockEntityDataPacket getUpdatePacket(){return ClientboundBlockEntityDataPacket.create(this);}
}
