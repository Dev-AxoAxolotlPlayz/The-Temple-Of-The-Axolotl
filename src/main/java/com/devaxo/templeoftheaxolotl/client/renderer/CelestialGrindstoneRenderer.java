package com.devaxo.templeoftheaxolotl.client.renderer;
import com.devaxo.templeoftheaxolotl.reef.CelestialGrindstoneEntity;
import com.devaxo.templeoftheaxolotl.client.model.CelestialWorkstationModel;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.core.Direction;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.phys.AABB;
import software.bernie.geckolib.renderer.GeoBlockRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;
/** The authored animated mesh is upright for UP; rotate about the center of the block. */
public final class CelestialGrindstoneRenderer extends GeoBlockRenderer<CelestialGrindstoneEntity> {
 public CelestialGrindstoneRenderer(BlockEntityRendererProvider.Context ctx){super(new CelestialWorkstationModel<>("celestial_grindstone"));addRenderLayer(new AutoGlowingGeoLayer<>(this));}
 @Override protected void rotateBlock(Direction facing,PoseStack pose){
  pose.translate(0,.5,0);
  switch(facing){case UP -> {} case DOWN -> pose.mulPose(Axis.XP.rotationDegrees(180));case NORTH -> pose.mulPose(Axis.XP.rotationDegrees(-90));case SOUTH -> pose.mulPose(Axis.XP.rotationDegrees(90));case EAST -> pose.mulPose(Axis.ZP.rotationDegrees(-90));case WEST -> pose.mulPose(Axis.ZP.rotationDegrees(90));}
  pose.translate(0,-.5,0);
 }
 @Override public AABB getRenderBoundingBox(CelestialGrindstoneEntity entity){return new AABB(entity.getBlockPos()).inflate(1);}
}
