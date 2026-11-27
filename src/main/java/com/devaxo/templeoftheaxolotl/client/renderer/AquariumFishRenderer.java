package com.devaxo.templeoftheaxolotl.client.renderer;

import com.devaxo.templeoftheaxolotl.reef.AquariumBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Bucketable;
import net.minecraft.world.entity.animal.Cod;
import net.minecraft.world.entity.animal.Pufferfish;
import net.minecraft.world.entity.animal.Salmon;
import net.minecraft.world.entity.animal.TropicalFish;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * Decorative fish are rendered with their vanilla models, but their original bucket data
 * belongs to the aquarium block entity. Each aquarium needs its own client-only render state
 * for smooth turning; a single global fish instance causes tanks to interfere with each other.
 */
public final class AquariumFishRenderer implements BlockEntityRenderer<AquariumBlockEntity> {
    private static final float TURN_RESPONSE = 0.24f; // per tick; smooth but keeps up with 55-tick swim legs
    private static final float MAX_PITCH = 65.0f;
    private final Map<AquariumBlockEntity, FishVisual> visuals = new WeakHashMap<>();

    private static final class FishVisual {
        Entity fish;
        ItemStack bucket = ItemStack.EMPTY;
        float yaw;
        float pitch;
        float lastRenderTime;
        boolean initialized;
    }

    public AquariumFishRenderer(BlockEntityRendererProvider.Context context) {}

    private static Entity createUnderwaterFish(ItemStack bucket, Level level) {
        // The aquarium itself is not a vanilla water source. Its visual-only fish must report
        // being in water, otherwise vanilla fish renderers rotate them into the flopping-on-land pose.
        if (bucket.is(Items.AXOLOTL_BUCKET)) {
            return new net.minecraft.world.entity.animal.axolotl.Axolotl(EntityType.AXOLOTL,level) {
                @Override public boolean isInWater(){return true;}
            };
        }
        if (bucket.is(Items.COD_BUCKET)) {
            return new Cod(EntityType.COD, level) {
                @Override public boolean isInWater() { return true; }
            };
        }
        if (bucket.is(Items.SALMON_BUCKET)) {
            return new Salmon(EntityType.SALMON, level) {
                @Override public boolean isInWater() { return true; }
            };
        }
        if (bucket.is(Items.PUFFERFISH_BUCKET)) {
            return new Pufferfish(EntityType.PUFFERFISH, level) {
                @Override public boolean isInWater() { return true; }
            };
        }
        if (bucket.is(Items.TROPICAL_FISH_BUCKET)) {
            return new TropicalFish(EntityType.TROPICAL_FISH, level) {
                @Override public boolean isInWater() { return true; }
            };
        }
        return null;
    }

    private static Entity fishFor(AquariumBlockEntity tank, ItemStack bucket, FishVisual visual) {
        Level level = tank.getLevel();
        if (level == null) return null;
        if (visual.fish != null && visual.fish.level() == level
                && ItemStack.isSameItemSameComponents(bucket, visual.bucket)) {
            return visual.fish;
        }
        visual.bucket = bucket.copy();
        visual.fish = createUnderwaterFish(bucket, level);
        visual.initialized = false;
        if (visual.fish instanceof Bucketable bucketable) {
            CustomData data = bucket.get(DataComponents.BUCKET_ENTITY_DATA);
            if (data != null) bucketable.loadFromBucketTag(data.copyTag());
        }
        return visual.fish;
    }

    @Override
    public void render(AquariumBlockEntity tank, float partial, PoseStack pose,
                       MultiBufferSource buffers, int light, int overlay) {
        ItemStack bucket = tank.fishBucket();
        if (bucket.isEmpty() || tank.getLevel() == null) {
            visuals.remove(tank);
            return;
        }
        FishVisual visual = visuals.computeIfAbsent(tank, key -> new FishVisual());
        Entity fish = fishFor(tank, bucket, visual);
        if (fish == null) return;

        float swimTime = tank.getLevel().getGameTime() + partial;
        float t = Mth.clamp((swimTime - tank.swimStarted()) / tank.swimDuration(), 0f, 1f);
        t = t * t * (3f - 2f * t);
        BlockPos origin = tank.getBlockPos();
        BlockPos a = tank.swimFrom();
        BlockPos b = tank.swimTo();
        double x = .5 + (a.getX() - origin.getX()) * (1-t) + (b.getX() - origin.getX()) * t;
        double y = .5 + (a.getY() - origin.getY()) * (1-t) + (b.getY() - origin.getY()) * t;
        double z = .5 + (a.getZ() - origin.getZ()) * (1-t) + (b.getZ() - origin.getZ()) * t;
        x += .13 * Math.sin(swimTime * .035 + origin.getX());
        y += .10 * Math.sin(swimTime * .065 + origin.getY());
        z += .13 * Math.cos(swimTime * .031 + origin.getZ());

        // Minecraft yaw 0 points south (+Z), -90 east (+X). Positive visual pitch looks up.
        double dx = b.getX()-a.getX();
        double dy = b.getY()-a.getY();
        double dz = b.getZ()-a.getZ();
        double horizontal = Math.hypot(dx, dz);
        boolean moving = horizontal > 0.001 || Math.abs(dy) > 0.001;
        float targetYaw = moving && horizontal > 0.001
                ? (float) Math.toDegrees(Math.atan2(-dx, dz))
                : (visual.initialized ? visual.yaw : 0f);
        float targetPitch = moving
                ? Mth.clamp((float)Math.toDegrees(Math.atan2(dy, horizontal)), -MAX_PITCH, MAX_PITCH)
                : 0f;

        if (!visual.initialized || swimTime < visual.lastRenderTime) {
            visual.yaw = targetYaw;
            visual.pitch = targetPitch;
            visual.initialized = true;
        } else {
            float elapsed = Mth.clamp(swimTime - visual.lastRenderTime, 0f, 10f);
            float blend = 1f - (float)Math.exp(-TURN_RESPONSE * elapsed);
            visual.yaw = Mth.rotLerp(blend, visual.yaw, targetYaw);
            visual.pitch = Mth.lerp(blend, visual.pitch, targetPitch);
        }
        visual.lastRenderTime = swimTime;

        fish.tickCount = (int)swimTime; // vanilla tail and fin animations still advance
        fish.yRotO = visual.yaw;
        fish.setYRot(visual.yaw);
        fish.xRotO = -visual.pitch;
        fish.setXRot(-visual.pitch);
        if (fish instanceof LivingEntity living) {
            living.yBodyRotO = visual.yaw;
            living.yBodyRot = visual.yaw;
            living.yHeadRotO = visual.yaw;
            living.setYHeadRot(visual.yaw);
        }

        pose.pushPose();
        pose.translate(x, y, z);
        // Vanilla renderers apply their own yaw. Conjugate the pitch into the fish's
        // local X axis so upward/downward swimming tilts correctly even when heading E/W.
        pose.mulPose(Axis.YP.rotationDegrees(180.0f - visual.yaw));
        pose.mulPose(Axis.XP.rotationDegrees(visual.pitch));
        pose.mulPose(Axis.YP.rotationDegrees(visual.yaw - 180.0f));
        pose.scale(.65f, .65f, .65f);
        Minecraft.getInstance().getEntityRenderDispatcher()
                .render(fish, 0, 0, 0, visual.yaw, partial, pose, buffers, light);
        pose.popPose();
    }

    @Override
    public AABB getRenderBoundingBox(AquariumBlockEntity tank) {
        return new AABB(tank.getBlockPos()).inflate(36);
    }
}
