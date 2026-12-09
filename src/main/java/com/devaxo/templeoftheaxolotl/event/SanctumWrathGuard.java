package com.devaxo.templeoftheaxolotl.event;
import com.devaxo.templeoftheaxolotl.entity.BossWrathEntity;
import com.devaxo.templeoftheaxolotl.maze.TempleDimensionManager;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
@EventBusSubscriber(modid="temple_of_the_axolotl")
public final class SanctumWrathGuard {
 @SubscribeEvent public static void join(EntityJoinLevelEvent e){if(!(e.getLevel() instanceof ServerLevel l)||!l.dimension().equals(TempleDimensionManager.TEMPLE_DIMENSION)||!(e.getEntity() instanceof BossWrathEntity boss))return;var origin=boss.getSanctumTemplateOrigin();if(origin.equals(BlockPos.ZERO))return;for(var entity:l.getAllEntities())if(entity instanceof BossWrathEntity other&&other!=boss&&other.isAlive()&&origin.equals(other.getSanctumTemplateOrigin())){e.setCanceled(true);return;}}
}
