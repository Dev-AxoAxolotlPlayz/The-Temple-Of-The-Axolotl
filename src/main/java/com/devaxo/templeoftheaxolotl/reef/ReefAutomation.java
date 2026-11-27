package com.devaxo.templeoftheaxolotl.reef;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import com.devaxo.templeoftheaxolotl.repository.RepositoryItemGroups;
import java.util.List;
import java.util.UUID;
import java.util.function.Predicate;

/** Single server-validated transaction gateway used by both celestial automation machines. */
public final class ReefAutomation {
    private ReefAutomation() {}
    public static UUID frequency(ServerLevel server, BlockPos machine) {
        OowooConduitBlockEntity conduit = OowooAquariumNetwork.controllerFor(server,machine);
        return conduit == null ? null : conduit.activeFrequencyId();
    }
    public static List<RepositoryItemGroups.Variant> inventory(ServerLevel server,UUID frequency) {
        return frequency == null ? List.of() : ReefFrequencyStorage.get(server).snapshot(frequency);
    }
    public static ItemStack take(ServerLevel server,UUID frequency,Predicate<ItemStack> test,int quantity){
        if(frequency==null || quantity<=0)return ItemStack.EMPTY;
        for(var entry:inventory(server,frequency)){
            if(!entry.sample().isEmpty() && entry.quantity()>=quantity && test.test(entry.sample())){
                ItemStack stack=ReefFrequencyStorage.get(server).extract(frequency,entry.sample(),quantity);
                if(!stack.isEmpty())return stack;
            }
        }
        return ItemStack.EMPTY;
    }
    public static int deposit(ServerLevel server,UUID frequency,ItemStack stack){
        if(frequency==null || stack.isEmpty())return 0;
        return ReefFrequencyStorage.get(server).insertValidatedBulk(frequency,stack.copyWithCount(1),stack.getCount());
    }
    /** Never consume the machine slot unless the physical drive transaction committed. */
    public static void flush(ServerLevel server,UUID frequency,ItemStack stack){
        if(stack.isEmpty())return;
        int accepted=deposit(server,frequency,stack);
        if(accepted>0)stack.shrink(accepted);
    }
}
