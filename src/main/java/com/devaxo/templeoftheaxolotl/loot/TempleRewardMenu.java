package com.devaxo.templeoftheaxolotl.loot;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.nbt.Tag;
/** Two independent views. Only world-cache withdrawals mutate storage. */
public final class TempleRewardMenu extends AbstractContainerMenu {
 public static final int REWARD_SLOTS=54;
 private final Container snapshot;
 private final ServerPlayer owner;
 // Four 16-bit words per quantity also work with vanilla container sync.
 private final ContainerData data=new SimpleContainerData(2+4*REWARD_SLOTS);
 private Tag lastCache,lastTemple;
 public TempleRewardMenu(int id,Inventory inv){this(id,inv,new SimpleContainer(REWARD_SLOTS));}
 public TempleRewardMenu(int id,Inventory inv,Container snapshot){
  super(TempleRewardMenuTypes.REWARD_VAULT.get(),id);this.snapshot=snapshot;owner=inv.player instanceof ServerPlayer p?p:null;
  for(int i=0;i<REWARD_SLOTS;i++)addSlot(new Slot(snapshot,i,8+(i%9)*18,40+(i/9)*18){
   @Override public boolean mayPickup(Player p){return false;}
   @Override public boolean mayPlace(ItemStack s){return false;}
   @Override public boolean allowModification(Player p){return false;}
  });addDataSlots(data);if(owner!=null)refresh(true);
 }
 public boolean autoDeposit(){return data.get(1+4*REWARD_SLOTS)==1;}
 public boolean worldPage(){return data.get(0)==1;}
 public long quantity(int slot){long n=0;for(int i=0;i<4;i++)n|=(long)(data.get(1+slot*4+i)&65535)<<(16*i);return n;}
 private void setQuantity(int slot,long n){for(int i=0;i<4;i++)data.set(1+slot*4+i,(int)((n>>>(16*i))&65535));}
 private void refresh(boolean force){if(owner==null)return;
  data.set(1+4*REWARD_SLOTS,WorldLoot.autoDeposit(owner)?1:0);
  if(worldPage()){var tag=owner.getPersistentData().get(WorldLoot.CACHE);if(!force&&tag==lastCache)return;lastCache=tag;
   var cache=WorldLoot.readCache(owner);for(int i=0;i<REWARD_SLOTS;i++){var e=cache.get(i);snapshot.setItem(i,e==null?ItemStack.EMPTY:e.sample().copy());setQuantity(i,e==null?0:e.quantity());}
  }else{var tag=owner.getPersistentData().get("tota_dungeon_rewards_v1");lastTemple=tag;
   var stacks=DungeonRewardInventory.read(owner);var sealed=DungeonRewardInventory.sealedGrave(owner);if(!sealed.isEmpty()){int at=REWARD_SLOTS-1;for(int i=0;i<REWARD_SLOTS;i++)if(stacks.get(i).isEmpty()){at=i;break;}stacks.set(at,sealed);}for(int i=0;i<REWARD_SLOTS;i++){snapshot.setItem(i,stacks.get(i).copy());setQuantity(i,0);}
  }
 }
 @Override public void broadcastChanges(){refresh(false);super.broadcastChanges();}
 @Override public boolean clickMenuButton(Player p,int button){
  if(p!=owner)return false;
  if(button==2&&worldPage()){WorldLoot.toggleAutoDeposit(owner);refresh(true);broadcastFullState();return true;}
  if(button==0||button==1){data.set(0,button);refresh(true);broadcastFullState();return true;}
  if(worldPage()&&((button>=100&&button<154)||(button>=200&&button<254))){clicked(button%100,0,button>=200?ClickType.QUICK_MOVE:ClickType.PICKUP,p);return true;}
  return false;
 }
 @Override public void clicked(int slotId,int button,ClickType type,Player player){
  if(owner==null||player!=owner)return;
  if(worldPage()&&slotId>=0&&slotId<REWARD_SLOTS&&(type==ClickType.PICKUP||type==ClickType.QUICK_MOVE)){
   var cache=WorldLoot.readCache(owner);var e=cache.get(slotId);
   // Stale clients may not withdraw a different item from a changed slot.
   if(e!=null&&!snapshot.getItem(slotId).isEmpty()&&ItemStack.isSameItemSameComponents(e.sample(),snapshot.getItem(slotId))){
    if(cache.claim(owner,slotId,1,type==ClickType.QUICK_MOVE)>0){com.devaxo.templeoftheaxolotl.entity.NoodleProgression.discover(owner,e.sample());WorldLoot.saveCache(owner,cache);}
   }refresh(true);
  }broadcastFullState();
 }
 @Override public ItemStack quickMoveStack(Player p,int index){return ItemStack.EMPTY;}
 @Override public boolean canTakeItemForPickAll(ItemStack stack,Slot slot){return false;}
 @Override public boolean stillValid(Player p){return owner==null||p==owner;}
}
