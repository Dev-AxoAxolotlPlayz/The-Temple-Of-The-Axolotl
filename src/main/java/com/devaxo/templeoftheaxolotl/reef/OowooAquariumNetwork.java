package com.devaxo.templeoftheaxolotl.reef;

import com.devaxo.templeoftheaxolotl.registry.ModBlocks;
import com.devaxo.templeoftheaxolotl.brewing.CosmicBrewingRegistries;
import com.devaxo.templeoftheaxolotl.block.AbyssalChestEntity;
import com.devaxo.templeoftheaxolotl.workstation.Workstations;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import java.util.*;

/** Unloaded chunks are never visited. One counted machine = one channel, regardless of cable faces. */
public final class OowooAquariumNetwork {
    private OowooAquariumNetwork() {}
    private static final int MAX_VISITS=4096;
    private static boolean loaded(ServerLevel level,BlockPos p){
        return level.getChunkSource().hasChunk(p.getX()>>4,p.getZ()>>4);
    }
    public static boolean cable(ServerLevel level,BlockPos p){
        return loaded(level,p) && level.getBlockState(p).getBlock() instanceof AquariumCableBlock;
    }
    public static boolean port(Direction fromMachine) {return fromMachine!=Direction.UP;}
    /** From a cable toward a machine: cable is at side/below; never above. */
    public static boolean accepts(ServerLevel level,BlockPos machinePos,BlockPos cablePos) {
        if(!loaded(level,machinePos))return false;
        Direction direction = null;
        for(Direction d:Direction.values())if(machinePos.relative(d).equals(cablePos)){direction=d;break;}
        if(direction==null || (!port(direction)&&!freeEndpoint(level,machinePos)))return false;
        BlockState block=level.getBlockState(machinePos);
        if(block.is(ModBlocks.CORAL_REEF.get()))return direction==Direction.DOWN;
        if(block.is(ModBlocks.OOWOO_CONDUIT.get()))return direction!=Direction.UP;
        return channelDevice(level,machinePos);
    }
    private static boolean freeEndpoint(ServerLevel level,BlockPos p){var s=level.getBlockState(p);return s.is(ModBlocks.REEF_DASHBOARD.get())||s.is(ModBlocks.ABYSSAL_CHEST.get())||s.is(Workstations.DRIVE.get());}
    public static boolean channelDevice(ServerLevel level,BlockPos p){
        if(!loaded(level,p))return false;
        BlockState s=level.getBlockState(p);
        return s.is(ModBlocks.STARRY_PEDESTAL.get()) || s.is(ModBlocks.CORAL_REEF.get()) || s.is(ModBlocks.REEF_DASHBOARD.get())
            || s.is(ModBlocks.ABYSSAL_CHEST.get()) || s.is(Workstations.DRIVE.get()) || s.is(ModBlocks.DIVINE_CLUSTER.get())
            || s.is(CosmicBrewingRegistries.STAND.get())
            || s.is(ModBlocks.CELESTIAL_GRINDSTONE.get())
            || s.is(ModBlocks.CELESTIAL_ANVIL_BLOCK.get()) || s.is(ModBlocks.OOWOO_PRINTER.get())
            || ReefDashboardNetwork.WorkstationKind.identify(s)!=null;
    }
    /**
     * One connected aquarium cable component = one shared channel pool.
     * Every distinct, LIVE powered Conduit contributes four machine channels,
     * of which at most two can be Reefs. Unoccupied Conduits do not grant capacity.
     * Reefs and processing workstations are counted by unique BlockPos, never by cable faces.
     * Reef Dashboards, Abyssal Chests and KelpDrives are free I/O/access endpoints.
     */
    public record Graph(Map<BlockPos,Integer> cables,Set<BlockPos> reefs,
            Set<BlockPos> workstations,Set<BlockPos> freeEndpoints,
            Set<BlockPos> controllers,int poweredControllers,boolean truncated){
        // Keep the original constructor used by client-side/empty graph fallbacks.
        public Graph(Map<BlockPos,Integer> cables,Set<BlockPos> reefs,
                     Set<BlockPos> workstations,Set<BlockPos> controllers,
                     int poweredControllers,boolean truncated){
            this(cables,reefs,workstations,Set.of(),controllers,poweredControllers,truncated);
        }
        // Dashboard + Abyssal Chest remain discoverable, but cost zero channels.
        public int channels(){return reefs.size()+workstations.size()-freeEndpoints.size();}
        public int maxChannels(){return 4 * poweredControllers;}
        public int maxReefs(){return 2 * poweredControllers;}
        public boolean overloaded(){
            // An idle, unpowered network must not advertise overload merely
            // because its attached machines exceed zero available channels.
            return truncated || (poweredControllers>0
                    && (reefs.size()>maxReefs() || channels()>maxChannels()));
        }
        public boolean contains(BlockPos p){return reefs.contains(p)||workstations.contains(p);}
    }
    /** Discover the entire loaded cable component adjacent to this controller. */
    public static Graph fromConduit(ServerLevel level,BlockPos controller){
        Map<BlockPos,Integer> distances=new LinkedHashMap<>();
        ArrayDeque<BlockPos> queue=new ArrayDeque<>();
        Set<BlockPos> reefs=new HashSet<>(),workstations=new HashSet<>(),controllers=new HashSet<>();
        Set<BlockPos> freeEndpoints=new HashSet<>();
        controllers.add(controller.immutable());
        for(Direction d:Direction.values()){
            if(!port(d))continue;
            BlockPos next=controller.relative(d);
            if(loaded(level,next)&&freeEndpoint(level,next)){workstations.add(next.immutable());freeEndpoints.add(next.immutable());}
            if(cable(level,next)&&!distances.containsKey(next)){
                distances.put(next.immutable(),1);queue.add(next.immutable());
            }
        }
        boolean truncated=false;
        while(!queue.isEmpty()){
            BlockPos pos=queue.removeFirst();
            if(distances.size()>MAX_VISITS){truncated=true;break;}
            int distance=distances.get(pos);
            for(Direction direction:Direction.values()){
                BlockPos other=pos.relative(direction);
                if(!loaded(level,other))continue;
                if(cable(level,other)){
                    if(!distances.containsKey(other)){
                        distances.put(other.immutable(),distance+1);queue.add(other.immutable());
                    }
                }else if(accepts(level,other,pos)){
                    if(level.getBlockState(other).is(ModBlocks.OOWOO_CONDUIT.get()))controllers.add(other.immutable());
                    else if(level.getBlockState(other).is(ModBlocks.CORAL_REEF.get()))reefs.add(other.immutable());
                    else if(channelDevice(level,other)){
                        BlockPos endpoint=other.immutable();
                        workstations.add(endpoint);
                        if(freeEndpoint(level,other))
                            freeEndpoints.add(endpoint);
                    }
                }
            }
        }
        int liveSources=0;
        for(BlockPos p:controllers){
            if(level.getBlockEntity(p) instanceof OowooConduitBlockEntity conduit
                    && conduit.hasLiveNoodlePower())liveSources++;
        }
        return new Graph(Map.copyOf(distances),Set.copyOf(reefs),Set.copyOf(workstations),
                Set.copyOf(freeEndpoints),Set.copyOf(controllers),liveSources,truncated);
    }
    /** Find connected Conduits for a cable tile; bounded to loaded chunks. */
    public static Set<BlockPos> controllersForCable(ServerLevel level,BlockPos origin){
        if(!cable(level,origin))return Set.of();
        Set<BlockPos> seen=new HashSet<>(),result=new HashSet<>();
        ArrayDeque<BlockPos> queue=new ArrayDeque<>();
        seen.add(origin.immutable());queue.add(origin.immutable());
        while(!queue.isEmpty() && seen.size()<=MAX_VISITS){
            BlockPos p=queue.removeFirst();
            for(Direction d:Direction.values()){
                BlockPos next=p.relative(d);
                if(!loaded(level,next))continue;
                if(cable(level,next)){
                    if(seen.add(next.immutable()))queue.add(next.immutable());
                }else if(level.getBlockEntity(next) instanceof OowooConduitBlockEntity
                        && accepts(level,next,p))result.add(next.immutable());
            }
        }
        return seen.size()>MAX_VISITS?Set.of():Set.copyOf(result);
    }
    /** Start from a machine, not global loaded block-entity scans. */
    public static Set<BlockPos> controllersFor(ServerLevel level,BlockPos machine){
        ArrayDeque<BlockPos> queue=new ArrayDeque<>();Set<BlockPos> seen=new HashSet<>(),result=new HashSet<>();
        for(Direction direction:Direction.values()){
            BlockPos next=machine.relative(direction);
            if(loaded(level,next)&&freeEndpoint(level,machine)&&level.getBlockEntity(next) instanceof OowooConduitBlockEntity&&port(direction.getOpposite()))result.add(next.immutable());
            if(accepts(level,machine,next) && cable(level,next) && seen.add(next.immutable()))queue.add(next.immutable());
        }
        while(!queue.isEmpty() && seen.size()<=MAX_VISITS){
            BlockPos pos=queue.removeFirst();
            for(Direction d:Direction.values()){
                BlockPos n=pos.relative(d);
                if(!loaded(level,n))continue;
                if(cable(level,n)){
                    if(seen.add(n.immutable()))queue.add(n.immutable());
                }else if(level.getBlockEntity(n) instanceof OowooConduitBlockEntity && accepts(level,n,pos)){
                    result.add(n.immutable());
                }
            }
        }
        return seen.size()>MAX_VISITS ? Set.of() : Set.copyOf(result);
    }
    /** Authenticated, non-overloaded source serving this machine. */
    public static OowooConduitBlockEntity controllerFor(ServerLevel level,BlockPos machine){
        for(BlockPos p:controllersFor(level,machine)){
            if(level.getBlockEntity(p) instanceof OowooConduitBlockEntity c
                    && c.isPowered() && c.network().contains(machine))return c;
        }
        return null;
    }
}
