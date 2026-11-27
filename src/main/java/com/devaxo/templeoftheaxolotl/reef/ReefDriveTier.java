package com.devaxo.templeoftheaxolotl.reef;

import com.devaxo.templeoftheaxolotl.item.ModItems;
import net.minecraft.world.item.ItemStack;

/** Server-side drive capacity classification. Never trust capacity values from a client packet. */
public enum ReefDriveTier {
    TROPICAL(112, 32), JELLYFISH(168, 32), GHOSTFISH(168, 64), ANGLER(224, 128);

    private final int slots;
    private final int multiplier;
    ReefDriveTier(int slots, int multiplier) { this.slots = slots; this.multiplier = multiplier; }
    public int slots() { return slots; }
    public int uniqueTypes() { return slots; }
    public long byteCapacity() { return (long)slots * multiplier * 64L; }
    public int multiplier() { return multiplier; }

    public static ReefDriveTier of(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return null;
        if (stack.is(ModItems.TROPICAL_FISH_DRIVE.get())) return TROPICAL;
        if (stack.is(ModItems.JELLYFISH_DRIVE.get())) return JELLYFISH;
        if (stack.is(ModItems.GHOSTFISH_DRIVE.get())) return GHOSTFISH;
        if (stack.is(ModItems.ANGLER_DRIVE.get())) return ANGLER;
        return null;
    }
}
