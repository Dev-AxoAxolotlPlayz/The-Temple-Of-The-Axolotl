package com.devaxo.templeoftheaxolotl.effect;

import com.devaxo.templeoftheaxolotl.TempleOfTheAxolotl;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModEffects {
    public static final DeferredRegister<MobEffect> EFFECTS =
            DeferredRegister.create(Registries.MOB_EFFECT, TempleOfTheAxolotl.MODID);
    public static final DeferredHolder<MobEffect, MobEffect> FREEZING_IMMUNITY =
            EFFECTS.register("freezing_immunity", () ->
                    new FreezingImmunityEffect(MobEffectCategory.BENEFICIAL, 0x88EFFF));
    public static final DeferredHolder<MobEffect, MobEffect> RNGESUS_CURSE =
            EFFECTS.register("rngesus_curse", () ->
                    new RngesusCurseEffect(MobEffectCategory.HARMFUL, 0x292038));
    public static final DeferredHolder<MobEffect, MobEffect> HE_SAYS_LEAVE =
            EFFECTS.register("he_says_leave", () ->
                    new TempleMarkerEffect(MobEffectCategory.NEUTRAL, 0x9D829E));
    public static final DeferredHolder<MobEffect, MobEffect> YOU_SHOULDNT_HAVE =
            EFFECTS.register("you_shouldnt_have", () ->
                    new TempleMarkerEffect(MobEffectCategory.HARMFUL, 0xB54141));
    public static final DeferredHolder<MobEffect, MobEffect> SAVE_ME =
            EFFECTS.register("save_me", () ->
                    new TempleMarkerEffect(MobEffectCategory.BENEFICIAL, 0xE7C96B));
    public static final DeferredHolder<MobEffect, MobEffect> THE_BENDS =
            EFFECTS.register("the_bends", () -> new TempleMarkerEffect(MobEffectCategory.HARMFUL, 0xE7A1B3));
    public static final DeferredHolder<MobEffect, MobEffect> SHELL_SHOCKED =
            EFFECTS.register("shell_shocked", () -> new ShellShockedEffect());
    public static final DeferredHolder<MobEffect,MobEffect> SPIRIT_WALKER=EFFECTS.register("spirit_walker",()->new TempleMarkerEffect(MobEffectCategory.BENEFICIAL,0xE1F8FF));
    public static final DeferredHolder<MobEffect,MobEffect> YOU_ARE_NOT_ALONE=EFFECTS.register("you_are_not_alone",()->new TempleMarkerEffect(MobEffectCategory.NEUTRAL,0x858397));
    private ModEffects() {}
}
