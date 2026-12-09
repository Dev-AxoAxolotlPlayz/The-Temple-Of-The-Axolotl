package com.devaxo.templeoftheaxolotl.sound;

import com.devaxo.templeoftheaxolotl.TempleOfTheAxolotl;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class CelestialMusicSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, TempleOfTheAxolotl.MODID);
    public static final DeferredHolder<SoundEvent, SoundEvent> MENU = song("celestial_menu");
    public static final DeferredHolder<SoundEvent, SoundEvent> COSMIC_SEAS = song("disc_cosmic_seas");
    public static final DeferredHolder<SoundEvent, SoundEvent> BENEATH_SURFACE = song("disc_beneath_surface");
    public static final DeferredHolder<SoundEvent, SoundEvent> OUT_OF_REACH = song("disc_out_of_reach");
    // Four dimensional soundtracks, Wrath combat priority, and the Rage music disc.
    public static final DeferredHolder<SoundEvent, SoundEvent> ETHEREAL_ABYSS = song("music_ethereal_abyss");
    public static final DeferredHolder<SoundEvent, SoundEvent> ELDRITCH_WATERS = song("music_eldritch_waters");
    public static final DeferredHolder<SoundEvent, SoundEvent> FRACTURED_ORIGIN = song("music_fractured_origin");
    public static final DeferredHolder<SoundEvent, SoundEvent> TEMPLE_DIMENSION = song("music_temple_dimension");
    public static final DeferredHolder<SoundEvent, SoundEvent> WRATH_RAGE = song("music_wrath_rage");
    public static final DeferredHolder<SoundEvent, SoundEvent> RAGE_DISC = song("disc_rage");
    public static final DeferredHolder<SoundEvent, SoundEvent> DOMINION_DISC = song("disc_dominion");
    public static final DeferredHolder<SoundEvent, SoundEvent> ATLANTEAN_POH = song("atlantean_poh");
    public static final DeferredHolder<SoundEvent, SoundEvent> ATLANTEAN_TRADE = song("atlantean_trade");
    public static final DeferredHolder<SoundEvent, SoundEvent> ATLANTEAN_AGREE = song("atlantean_agree");
    public static final DeferredHolder<SoundEvent, SoundEvent> ATLANTEAN_DISAGREE = song("atlantean_disagree");
    public static final DeferredHolder<SoundEvent, SoundEvent> ATLANTEAN_HURT = song("atlantean_hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> ATLANTEAN_DEATH = song("atlantean_death");
    public static final DeferredHolder<SoundEvent, SoundEvent> SHORES = song("music_shores_of_the_lost");
    public static final DeferredHolder<SoundEvent, SoundEvent> ASPHODEL = song("music_asphodel_meadows");
    public static final DeferredHolder<SoundEvent, SoundEvent> MOURNING = song("music_fields_of_mourning");
    public static final DeferredHolder<SoundEvent, SoundEvent> TARTARUS = song("music_tartarus");
    public static final DeferredHolder<SoundEvent, SoundEvent> ELYSIUM = song("music_elysium");
    public static final DeferredHolder<SoundEvent, SoundEvent> REUNION = song("music_reunion");
    public static final DeferredHolder<SoundEvent, SoundEvent> REUNION_DISC = song("disc_reunion");
    public static final DeferredHolder<SoundEvent, SoundEvent> SHALLOWS = song("music_shallows");
    private static DeferredHolder<SoundEvent, SoundEvent> song(String name) {
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(TempleOfTheAxolotl.MODID, name)));
    }
    private CelestialMusicSounds() {}
}
