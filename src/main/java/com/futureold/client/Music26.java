package com.futureold.client;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.ISound;
import net.minecraft.client.audio.ITickableSound;
import net.minecraft.client.audio.PositionedSound;
import net.minecraft.client.audio.SoundEventAccessorComposite;
import net.minecraft.client.audio.SoundHandler;
import net.minecraft.client.entity.EntityClientPlayerMP;
import net.minecraft.client.gui.GuiDownloadTerrain;
import net.minecraft.client.gui.GuiWinGame;
import net.minecraft.client.renderer.ActiveRenderInfo;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraft.world.WorldProviderEnd;
import net.minecraft.world.WorldProviderHell;

import com.futureold.FutureOld;
import com.futureold.ModConfig;
import com.futureold.advancement.Biomes26;
import com.futureold.worldgen.platform.DataPack;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

/**
 * 26.3's music (MusicManager, Minecraft.getSituationalMusic) in place of 1.7.10's MusicTicker (MixinMusicTicker): the
 * credits' on the credits, the menu's without a player, the dragon's in the End while its bar is up (the bar that
 * makes world fog — WorldFog.dragonFog), else the background music of the biome at the camera (attribute
 * audio/background_music of 26.3's biome data, by 26.3's name of the biome — Biomes26, at the block, without the
 * Gaussian blend: the attribute is not interpolated) or, without one, the dimension's (dimension_type: the overworld's
 * game and creative music — other mods' dimensions as the overworld, as 1.7.10 —, the End's, none in the Nether), its
 * underwater music with the eyes in water, its creative music to a flying creative player. A song plays to its end
 * unless the new music replaces it (replace_current_music: menu, credits, dragon, End); the next one after the
 * music's delay, at most the frequency's (musicFrequency in config/futureold.cfg, 26.3's Music Frequency). The
 * biome's audio/music_volume (0 in the pale garden) fades the music to it, and out when it is 0 (fadePlaying: the
 * music's own volume, read by the sound each tick, for 26.3's gain of the category). Its events are 1.7.10's where
 * 1.7.10 has them (vanilla_pack.py gives them 26.3's sounds), else the mod's of the same name (generate.py). 26.3's
 * "now playing" toast is off by default (musicToast: never): none here.
 */
public final class Music26 {

    /** MusicManager.STARTING_DELAY. */
    private static final int STARTING_DELAY = 100;

    /** 26.3's music events that are 1.7.10's (vanilla_pack.py: SOUNDS). */
    private static final Map<String, String> LEGACY = new HashMap<>();

    static {
        LEGACY.put("music.menu", "music.menu");
        LEGACY.put("music.game", "music.game");
        LEGACY.put("music.creative", "music.game.creative");
        LEGACY.put("music.end", "music.game.end");
        LEGACY.put("music.dragon", "music.game.end.dragon");
        LEGACY.put("music.credits", "music.game.end.credits");
        LEGACY.put("music.nether.nether_wastes", "music.game.nether");
    }

    /** Musics. */
    private static final Music MENU = new Music(event("music.menu"), 20, 600, true);
    private static final Music CREDITS = new Music(event("music.credits"), 0, 0, true);
    private static final Music END_BOSS = new Music(event("music.dragon"), 0, 0, true);

    /** 26.3's EnvironmentAttributes of a biome or dimension for music (null where it sets none). */
    private static final class Attributes {

        final BackgroundMusic music;
        final Float volume;

        Attributes(BackgroundMusic music, Float volume) {
            this.music = music;
            this.volume = volume;
        }
    }

    private static final Attributes NONE = new Attributes(null, null);
    private static final Map<String, Attributes> BIOMES = new HashMap<>();
    private static Attributes overworld, nether, end;

    private static final Random random = new Random();
    private static Track currentMusic;
    private static float currentGain = 1.0F;
    private static int nextSongDelay = STARTING_DELAY;
    /** The music attributes at the camera this tick. */
    private static Attributes here = NONE;

    private Music26() {}

    // ------------------------------------------------------------------ MusicManager

    /** MusicManager.tick (each client tick but paused, where 1.7.10 ticks its MusicTicker). */
    public static void tick(Minecraft mc) {
        here = mc.thePlayer == null ? NONE : attributes(mc);
        float volume = musicVolume(mc);
        if (currentMusic != null && currentGain != volume) {
            boolean stillPlaying = fadePlaying(mc, volume);
            if (!stillPlaying) {
                return;
            }
        }
        Music music = situationalMusic(mc);
        if (music == null) {
            nextSongDelay = Math.max(nextSongDelay, STARTING_DELAY);
            return;
        }
        SoundHandler sounds = mc.getSoundHandler();
        if (currentMusic != null) {
            if (music.replaceCurrentMusic && !music.sound.equals(currentMusic.getPositionedSoundLocation())) {
                sounds.stopSound(currentMusic);
                nextSongDelay = nextInt(0, music.minDelay / 2);
            }
            if (!sounds.isSoundPlaying(currentMusic)) {
                currentMusic = null;
                nextSongDelay = Math.min(nextSongDelay, nextSongDelay(music));
            }
        }
        nextSongDelay = Math.min(nextSongDelay, music.maxDelay);
        if (currentMusic == null && !(mc.currentScreen instanceof GuiDownloadTerrain) && --nextSongDelay <= 0) {
            startPlaying(mc, music);
        }
    }

    private static void startPlaying(Minecraft mc, Music music) {
        currentMusic = new Track(music.sound);
        // 26.3's warped forest has music without sounds: silence (1.7.10 would warn of an empty event each time)
        SoundEventAccessorComposite event = mc.getSoundHandler()
            .getSound(music.sound);
        if (event != null && event.func_148721_a() > 0) {
            mc.getSoundHandler()
                .playSound(currentMusic);
        }
        nextSongDelay = Integer.MAX_VALUE;
    }

    private static void stopPlaying(Minecraft mc) {
        if (currentMusic != null) {
            mc.getSoundHandler()
                .stopSound(currentMusic);
            currentMusic = null;
        }
        nextSongDelay = nextSongDelay(situationalMusic(mc)) + STARTING_DELAY;
    }

    /** MusicManager.fadePlaying: false when the music faded out. */
    private static boolean fadePlaying(Minecraft mc, float volume) {
        if (currentMusic == null) {
            return false;
        }
        if (currentGain == volume) {
            return true;
        }
        if (currentGain < volume) {
            currentGain += MathHelper.clamp_float(currentGain, 5.0E-4F, 0.005F);
            if (currentGain > volume) {
                currentGain = volume;
            }
        } else {
            currentGain = 0.03F * volume + 0.97F * currentGain;
            if (Math.abs(currentGain - volume) < 1.0E-4F || currentGain < volume) {
                currentGain = volume;
            }
        }
        currentGain = MathHelper.clamp_float(currentGain, 0.0F, 1.0F);
        if (currentGain <= 1.0E-4F) {
            stopPlaying(mc);
            return false;
        }
        return true;
    }

    /** MusicManager.MusicFrequency.getNextSongDelay (musicFrequency: minutes at most, 0 constant). */
    private static int nextSongDelay(Music music) {
        int maxFrequency = ModConfig.musicFrequency * 1200;
        if (music == null) {
            return maxFrequency;
        }
        if (maxFrequency == 0) {
            return 100;
        }
        return nextInt(Math.min(music.minDelay, maxFrequency), Math.min(music.maxDelay, maxFrequency));
    }

    /** Mth.nextInt. */
    private static int nextInt(int min, int max) {
        return min >= max ? min : random.nextInt(max - min + 1) + min;
    }

    // ------------------------------------------------------------------ Minecraft

    /** Minecraft.getSituationalMusic. */
    private static Music situationalMusic(Minecraft mc) {
        if (mc.currentScreen instanceof GuiWinGame) {
            return CREDITS;
        }
        EntityClientPlayerMP player = mc.thePlayer;
        if (player == null) {
            return MENU;
        }
        World world = player.worldObj;
        if (world.provider instanceof WorldProviderEnd && WorldFog.dragonFog(world)) {
            return END_BOSS;
        }
        BackgroundMusic music = here.music;
        if (music == null) {
            return null;
        }
        boolean creative = player.capabilities.isCreativeMode && player.capabilities.allowFlying;
        boolean underwater = player.isInsideOfMaterial(Material.water);
        return music.select(creative, underwater);
    }

    /** Minecraft.getMusicVolume: the credits' at full volume. */
    private static float musicVolume(Minecraft mc) {
        if (mc.currentScreen instanceof GuiWinGame || mc.thePlayer == null) {
            return 1.0F;
        }
        Float volume = here.volume;
        return volume == null ? 1.0F : volume;
    }

    /** The music attributes at the camera: the biome's, else its dimension's. */
    private static Attributes attributes(Minecraft mc) {
        World world = mc.thePlayer.worldObj;
        Attributes dimension;
        if (overworld == null) {
            overworld = read("dimension_type/overworld.json");
            nether = read("dimension_type/the_nether.json");
            end = read("dimension_type/the_end.json");
        }
        if (world.provider instanceof WorldProviderHell) {
            dimension = nether;
        } else if (world.provider instanceof WorldProviderEnd) {
            dimension = end;
        } else {
            dimension = overworld;
        }
        EntityLivingBase camera = mc.renderViewEntity != null ? mc.renderViewEntity : mc.thePlayer;
        Vec3 at = ActiveRenderInfo.projectViewFromEntity(camera, 1.0D);
        String name = Biomes26.name(
            world,
            MathHelper.floor_double(at.xCoord),
            MathHelper.floor_double(at.yCoord),
            MathHelper.floor_double(at.zCoord));
        Attributes biome = name == null ? NONE : BIOMES.computeIfAbsent(name, n -> read("worldgen/biome/" + n + ".json"));
        return new Attributes(
            biome.music != null ? biome.music : dimension.music,
            biome.volume != null ? biome.volume : dimension.volume);
    }

    /** The music attributes of 26.3's data (the mod's copy: worldgen/platform/DataPack), none without it. */
    private static Attributes read(String path) {
        JsonElement json = DataPack.read("minecraft", path);
        if (json == null || !json.isJsonObject()
            || !json.getAsJsonObject()
                .has("attributes")) {
            return NONE;
        }
        JsonObject a = json.getAsJsonObject()
            .getAsJsonObject("attributes");
        BackgroundMusic music = null;
        if (a.has("minecraft:audio/background_music")) {
            JsonObject m = a.getAsJsonObject("minecraft:audio/background_music");
            music = new BackgroundMusic(music(m.get("default")), music(m.get("creative")), music(m.get("underwater")));
        }
        Float volume = a.has("minecraft:audio/music_volume") ? a.get("minecraft:audio/music_volume")
            .getAsFloat() : null;
        return new Attributes(music, volume);
    }

    /** Music.CODEC. */
    private static Music music(JsonElement json) {
        if (json == null || !json.isJsonObject()) {
            return null;
        }
        JsonObject o = json.getAsJsonObject();
        JsonElement sound = o.get("sound");
        // a sound event inline: its id
        String id = sound.isJsonObject() ? sound.getAsJsonObject()
            .get("sound_id")
            .getAsString() : sound.getAsString();
        return new Music(
            event(id),
            o.get("min_delay")
                .getAsInt(),
            o.get("max_delay")
                .getAsInt(),
            o.has("replace_current_music") && o.get("replace_current_music")
                .getAsBoolean());
    }

    /** The event that plays 26.3's: 1.7.10's, else the mod's. */
    private static ResourceLocation event(String name26) {
        String name = name26.startsWith("minecraft:") ? name26.substring("minecraft:".length()) : name26;
        String legacy = LEGACY.get(name);
        return legacy != null ? new ResourceLocation("minecraft", legacy) : new ResourceLocation(FutureOld.MOD_ID, name);
    }

    // ------------------------------------------------------------------ 26.3's records

    /** Music. */
    private static final class Music {

        final ResourceLocation sound;
        final int minDelay;
        final int maxDelay;
        final boolean replaceCurrentMusic;

        Music(ResourceLocation sound, int minDelay, int maxDelay, boolean replaceCurrentMusic) {
            this.sound = sound;
            this.minDelay = minDelay;
            this.maxDelay = maxDelay;
            this.replaceCurrentMusic = replaceCurrentMusic;
        }
    }

    /** BackgroundMusic. */
    private static final class BackgroundMusic {

        final Music defaultMusic;
        final Music creativeMusic;
        final Music underwaterMusic;

        BackgroundMusic(Music defaultMusic, Music creativeMusic, Music underwaterMusic) {
            this.defaultMusic = defaultMusic;
            this.creativeMusic = creativeMusic;
            this.underwaterMusic = underwaterMusic;
        }

        Music select(boolean isCreative, boolean isUnderwater) {
            if (isUnderwater && underwaterMusic != null) {
                return underwaterMusic;
            }
            return isCreative && creativeMusic != null ? creativeMusic : defaultMusic;
        }
    }

    /**
     * SimpleSoundInstance.forMusic (1.7.10's PositionedSoundRecord.func_147673_a): everywhere, at the fade's gain —
     * a tickable sound has its volume read each tick (SoundManager.updateAllSounds).
     */
    private static final class Track extends PositionedSound implements ITickableSound {

        Track(ResourceLocation sound) {
            super(sound);
            this.field_147666_i = ISound.AttenuationType.NONE;
        }

        @Override
        public float getVolume() {
            return currentGain;
        }

        @Override
        public boolean isDonePlaying() {
            return false;
        }

        @Override
        public void update() {}
    }
}
