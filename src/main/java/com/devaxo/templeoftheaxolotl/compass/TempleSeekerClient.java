
package com.devaxo.templeoftheaxolotl.compass;

import com.devaxo.templeoftheaxolotl.item.ModItems;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

/** Reuse vanilla compass angle without the obsolete additional 180-degree visual offset. */
public final class TempleSeekerClient {

    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            ResourceLocation angle =
                    ResourceLocation.withDefaultNamespace("angle");

            var vanillaAngle = ItemProperties.getProperty(
                    new ItemStack(Items.COMPASS),
                    angle
            );

            if (vanillaAngle != null) {
                ItemProperties.register(
                        ModItems.TEMPLE_SEEKER.get(),
                        angle,
                        (stack, level, entity, seed) -> {
                            float original =
                                    vanillaAngle.call(stack, level, entity, seed);

                            return original;
                        }
                );
            }
        });
    }
}
