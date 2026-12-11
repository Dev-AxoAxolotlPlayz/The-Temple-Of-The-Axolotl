package com.devaxo.templeoftheaxolotl.client;

import com.devaxo.templeoftheaxolotl.TempleOfTheAxolotl;
import com.devaxo.templeoftheaxolotl.sound.CelestialMusicSounds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.SelectMusicEvent;

/**
 * Owns one client-local, non-positional music stream at a time.
 * Unlike vanilla situational MUSIC, this stream is on AMBIENT (Environment slider).
 * No server-side playSound packets: players can enter/exit different dimensions
 * independently, with boss priorities synced explicitly by the server.
 */
@EventBusSubscriber(modid = TempleOfTheAxolotl.MODID, value = Dist.CLIENT)
public final class DimensionMusicController {
    private static final int FADE_TICKS = 14;
    private static final int ELDRITCH_VICTORY_FADE_TICKS = 100; // first five seconds of the 200-tick extraction countdown
    private static final int RETRY_TICKS = 30;
    private static final int BOSS_STATE_TIMEOUT = 70; // heartbeat every ~2 sec from server
    private static LoopSound active;
    private static final java.util.EnumMap<Song,LoopSound> borderStreams=new java.util.EnumMap<>(Song.class);
    private static final java.util.EnumMap<Song,Integer> borderAges=new java.util.EnumMap<>(Song.class);
    private static final Song[] REGIONS={Song.SHORES,Song.ASPHODEL,Song.MOURNING,Song.TARTARUS,Song.ELYSIUM};
    private static void blendRegions(Minecraft mc,boolean enabled){
        float[] gains=new float[5];
        if(enabled){
            double x=mc.player.getX(),z=mc.player.getZ();
            int[] borders=com.devaxo.templeoftheaxolotl.underworld.UnderworldGeography.BORDERS;
            int r=com.devaxo.templeoftheaxolotl.underworld.UnderworldGeography.region(x,z); gains[r]=1;
            for(int i=0;i<4;i++){
                // Distance along the local boundary normal (rather than just the biome ID).
                double start=borders[i]-1,end=borders[i]+2;if(z<start||z>=end)continue;double t=(z-start)/(end-start);
                java.util.Arrays.fill(gains,0);gains[i]=(float)(1-t);gains[i+1]=(float)t;break;
            }
        }
        for(int i=0;i<5;i++){
            Song song=REGIONS[i];LoopSound stream=borderStreams.get(song);
            if(stream!=null){int age=borderAges.merge(song,1,Integer::sum);if(stream.isStopped()||(age>30&&!mc.getSoundManager().isActive(stream))){mc.getSoundManager().stop(stream);borderStreams.remove(song);borderAges.remove(song);stream=null;}}
            if(gains[i]>0){if(stream==null){stream=new LoopSound(song.sound(),.72F,SoundSource.AMBIENT);stream.setSpatialGain(gains[i]);borderStreams.put(song,stream);borderAges.put(song,0);mc.getSoundManager().play(stream);}else stream.setSpatialGain(gains[i]);}
            else if(stream!=null){stream.setSpatialGain(0);mc.getSoundManager().stop(stream);borderStreams.remove(song);borderAges.remove(song);}
        }
    }
    private static void clearBorderStreams(Minecraft mc){for(var stream:borderStreams.values())mc.getSoundManager().stop(stream);borderStreams.clear();borderAges.clear();}
    private static Song activeSong;
    private static int retry;
    private static int bossStateAge = BOSS_STATE_TIMEOUT;
    private static boolean wrathEncounter;
    // Server-confirmed AxoCthulu defeat: keep Dominion silent for the full
    // ten-second victory extraction and for any player left in the cleared arena.
    private static boolean eldritchVictorySilence;
    private static String lastDimension;
    private static Song candidate;
    private static int stableTicks;
    private static boolean regional(Song s){return s==Song.SHORES||s==Song.ASPHODEL||s==Song.MOURNING||s==Song.TARTARUS||s==Song.ELYSIUM||s==Song.REUNION;}

    private DimensionMusicController() { }

    private enum Song {
        ABYSS, ELDRITCH, ORIGIN, TEMPLE, RAGE, SHORES, ASPHODEL, MOURNING, TARTARUS, ELYSIUM, REUNION, SHALLOWS;

        SoundEvent sound() {
            return switch (this) {
                case ABYSS -> CelestialMusicSounds.ETHEREAL_ABYSS.get();
                case ELDRITCH -> CelestialMusicSounds.ELDRITCH_WATERS.get();
                case ORIGIN -> CelestialMusicSounds.FRACTURED_ORIGIN.get();
                case TEMPLE -> CelestialMusicSounds.TEMPLE_DIMENSION.get();
                case RAGE -> CelestialMusicSounds.WRATH_RAGE.get();
                case SHORES -> CelestialMusicSounds.SHORES.get();
                case ASPHODEL -> CelestialMusicSounds.ASPHODEL.get();
                case MOURNING -> CelestialMusicSounds.MOURNING.get();
                case TARTARUS -> CelestialMusicSounds.TARTARUS.get();
                case ELYSIUM -> CelestialMusicSounds.ELYSIUM.get();
                case SHALLOWS -> CelestialMusicSounds.SHALLOWS.get();
                case REUNION -> CelestialMusicSounds.REUNION.get();

            };
        }

        static Song forDimension(Minecraft mc) {
            if (mc.level == null) return null;
            var dimension = mc.level.dimension().location();
            if (!dimension.getNamespace().equals(TempleOfTheAxolotl.MODID)) return null;
            return switch (dimension.getPath()) {
                case "ethereal_abyss" -> ABYSS;
                case "eldritch_waters" -> ELDRITCH;
                case "fractured_origin" -> ORIGIN;
                case "temple_dimension" -> TEMPLE;
                case "the_shallows" -> SHALLOWS;
                case "realm_of_the_cosmic" -> REUNION;
                case "limbo" -> mc.player == null ? null : switch(com.devaxo.templeoftheaxolotl.underworld.UnderworldGeography.region(mc.player.getX(),mc.player.getZ())) {case 0 -> SHORES; case 1 -> ASPHODEL; case 2 -> MOURNING; case 3 -> TARTARUS; default -> ELYSIUM;};
                default -> null;
            };
        }
    }

    private static final class LoopSound extends AbstractTickableSoundInstance {
        private float requested = 0.72F;
        private final float maxVolume;
        private int fadeIn = 0;
        private int fadeOutDuration = FADE_TICKS;
        private int fadeOutElapsed = 0;
        private float fadeOutStartVolume = 0F;
        private float dynamicGain = 1.0F;

        LoopSound(SoundEvent event, float maxVolume, SoundSource source) {
            super(event, source, RandomSource.create());
            this.maxVolume = maxVolume;
            this.volume = 0.015F;
            this.pitch = 1.0F;
            this.relative = true;
            this.attenuation = SoundInstance.Attenuation.NONE;
            this.looping = true; // stream=true in sounds.json: seamless Vorbis loop
        }

        void fadeOut() { fadeOut(FADE_TICKS); }
        void fadeOut(int ticks) {
            // The controller calls this every tick while switching songs. Only the
            // first call may start the fade: repeated victory heartbeat packets
            // must never restart the five-second timer.
            if (requested == 0F) return;
            requested = 0F;
            fadeOutDuration = Math.max(1, ticks);
            fadeOutElapsed = 0;
            fadeOutStartVolume = volume;
        }
        void setDynamicGain(float value) { dynamicGain = Math.max(0F, Math.min(1F, value)); }

        private boolean spatial;
        void setSpatialGain(float gain){spatial=true;setDynamicGain(gain);volume=maxVolume*dynamicGain;}
        @Override public void tick() {
            if(spatial){volume=maxVolume*dynamicGain;return;}
            if (requested == 0F) {
                // Cosine ease, exact endpoint: slow and musical on boss victory,
                // with no never-quite-zero tail and no premature sound stop.
                fadeOutElapsed = Math.min(fadeOutDuration, fadeOutElapsed + 1);
                double t = fadeOutElapsed / (double) fadeOutDuration;
                float gain = (float) (0.5D + 0.5D * Math.cos(Math.PI * t));
                volume = fadeOutStartVolume * gain;
                if (fadeOutElapsed >= fadeOutDuration) {
                    volume = 0F;
                    stop();
                }
            } else {
                fadeIn = Math.min(FADE_TICKS, fadeIn + 1);
                float fadeGain = fadeIn / (float) FADE_TICKS;
                float target = maxVolume * fadeGain * dynamicGain;
                // Smooth the momentary fourth-shield cinematic duck and recovery.
                volume += (target - volume) * 0.18F;
            }
        }
        boolean volumeQuiet(){return volume<.002F;}
        void halt() { stop(); }
    }

    /** Receives authoritative information; never infer Origin/Second-Fall from client tags. */
    public static void receiveWrathState(boolean activeBoss) {
        wrathEncounter = activeBoss;
        bossStateAge = 0;
    }

    public static void receiveEldritchState(boolean silence) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != null && mc.level.dimension().location().getNamespace().equals(TempleOfTheAxolotl.MODID)
                && mc.level.dimension().location().getPath().equals("eldritch_waters")) {
            eldritchVictorySilence = silence;
        }
    }

    private static Song desired(Minecraft mc) {
        if (mc.player == null || mc.level == null) return null;
        // Victory silence wins over all other music, even a stale boss heartbeat.
        if (Song.forDimension(mc) == Song.ELDRITCH && eldritchVictorySilence) return null;
        // Eldritch Waters now plays Dominion even during AxoCthulu's battle.
        // The cinematic only ducks that same stream; no separate boss audio.
        if (wrathEncounter && bossStateAge < BOSS_STATE_TIMEOUT) return Song.RAGE;
        return Song.forDimension(mc);
    }

    /** Cancels only Minecraft's situational MUSIC, not jukeboxes or other sounds. */
    @SubscribeEvent public static void selectMusic(SelectMusicEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null && mc.level != null
                && (Song.forDimension(mc) != null
                    || (wrathEncounter && bossStateAge < BOSS_STATE_TIMEOUT))) {
            event.setMusic(null);
        }
    }

    @SubscribeEvent public static void tick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.isPaused()) return;
        if (mc.level == null || mc.player == null) {
            reset(mc);
            return;
        }
        String nowDimension = mc.level.dimension().location().toString();
        if (!nowDimension.equals(lastDimension)) {
            lastDimension = nowDimension;
            eldritchVictorySilence = false;
            // Prevent stale boss flags from the previous dimension taking priority.
            wrathEncounter = false;
            bossStateAge = BOSS_STATE_TIMEOUT;
        }
        if (bossStateAge < BOSS_STATE_TIMEOUT) bossStateAge++;

        Song next = desired(mc);
        if(next!=candidate){candidate=next;stableTicks=0;}else stableTicks++;
        boolean spatial=nowDimension.equals(TempleOfTheAxolotl.MODID+":limbo")&&next!=Song.RAGE;
        boolean ambientEnabled=mc.options.getSoundSourceVolume(SoundSource.AMBIENT)>0F&&mc.options.getSoundSourceVolume(SoundSource.MASTER)>0F;
        if(!ambientEnabled)clearBorderStreams(mc);else blendRegions(mc,spatial);
        if(spatial)next=null;
        boolean audible = mc.options.getSoundSourceVolume(SoundSource.AMBIENT) > 0F
                && mc.options.getSoundSourceVolume(SoundSource.MASTER) > 0F;
        if (!audible) {
            // Slider at zero: release the stream rather than retrying every tick;
            // a nonzero Ambient slider immediately allows a new instance.
            if (active != null) mc.getSoundManager().stop(active);
            active = null;
            activeSong = null;
            retry = 0;
            return;
        }
        if (retry > 0) retry--;
        if (active != null) {
            if (activeSong != next) {
                // Defeat begins the ten-second evacuation immediately. Dominion
                // fades for seconds 0-5, then remains silent for seconds 5-10.
                // Other song changes keep the original short crossfade timing.
                active.fadeOut(eldritchVictorySilence && activeSong == Song.ELDRITCH
                        ? ELDRITCH_VICTORY_FADE_TICKS : FADE_TICKS);
                // Deliberate changes are not failed stream starts; no retry gap.
                retry = 0;
            } else {
                active.setDynamicGain(next == Song.ELDRITCH
                        ? EldritchCinematicOverlay.dominionCinematicGain(mc) : 1F);
            }
            if (active.isStopped() || (retry == 0 && !mc.getSoundManager().isActive(active))) {
                mc.getSoundManager().stop(active);
                active = null;
                activeSong = null;
            }
        }
        // Sequential fade-out/fade-in: do not layer two soundtracks during a switch.
        if (active == null && next != null && retry == 0) {
            active = new LoopSound(next.sound(), next == Song.RAGE ? 0.84F : 0.72F, SoundSource.AMBIENT);
            activeSong = next;
            active.setDynamicGain(next == Song.ELDRITCH
                    ? EldritchCinematicOverlay.dominionCinematicGain(mc) : 1F);
            mc.getSoundManager().play(active);
            retry = RETRY_TICKS;
        }
    }

    private static void reset(Minecraft mc) {
        clearBorderStreams(mc);
        if (active != null) mc.getSoundManager().stop(active);
        active = null;
        activeSong = null;
        lastDimension = null; candidate=null; stableTicks=0;
        eldritchVictorySilence = false;
        wrathEncounter = false;
        bossStateAge = BOSS_STATE_TIMEOUT;
        retry = 0;
    }

    @SubscribeEvent public static void logout(ClientPlayerNetworkEvent.LoggingOut event) {
        reset(Minecraft.getInstance());
    }
}
