package me.nullicorn.hytale.thxmas.silverbells;

import com.hypixel.hytale.assetstore.AssetPack;
import com.hypixel.hytale.assetstore.AssetUpdateQuery;
import com.hypixel.hytale.assetstore.event.LoadedAssetsEvent;
import com.hypixel.hytale.assetstore.map.DefaultAssetMap;
import com.hypixel.hytale.codec.ExtraInfo;
import com.hypixel.hytale.component.ComponentType;
import com.hypixel.hytale.server.core.asset.AssetModule;
import com.hypixel.hytale.server.core.asset.HytaleAssetStore;
import com.hypixel.hytale.server.core.asset.type.soundevent.config.SoundEvent;
import com.hypixel.hytale.server.core.asset.type.soundevent.config.SoundEventLayer;
import com.hypixel.hytale.server.core.modules.interaction.interaction.config.Interaction;
import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import com.hypixel.hytale.server.core.util.io.FileUtil;
import me.nullicorn.hytale.thxmas.silverbells.asset.instrument.InstrumentAsset;
import me.nullicorn.hytale.thxmas.silverbells.asset.instrument.PianoInstrumentAsset;
import me.nullicorn.hytale.thxmas.silverbells.asset.interaction.CycleSongInteraction;
import me.nullicorn.hytale.thxmas.silverbells.asset.interaction.LaunchBellInteraction;
import me.nullicorn.hytale.thxmas.silverbells.asset.interaction.UnlockSongInteraction;
import me.nullicorn.hytale.thxmas.silverbells.asset.song.MidiSongAsset;
import me.nullicorn.hytale.thxmas.silverbells.asset.song.SongAsset;
import me.nullicorn.hytale.thxmas.silverbells.bell.BellBounceSystem;
import me.nullicorn.hytale.thxmas.silverbells.bell.BellNoteComponent;
import me.nullicorn.hytale.thxmas.silverbells.song.Note;
import me.nullicorn.hytale.thxmas.silverbells.song.PitchClass;
import me.nullicorn.hytale.thxmas.silverbells.song.SongLibraryComponent;

import javax.annotation.Nonnull;
import javax.sound.midi.InvalidMidiDataException;
import javax.sound.midi.MidiSystem;
import javax.sound.midi.Sequence;
import java.io.IOException;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.List;

public class SilverBellsPlugin extends JavaPlugin {
    private static SilverBellsPlugin instance;

    public static SilverBellsPlugin get() {
        return instance;
    }


    private ComponentType<EntityStore, BellNoteComponent> bellNoteComponentType;
    private ComponentType<EntityStore, SongLibraryComponent> songLibraryComponentType;

    public SilverBellsPlugin(@Nonnull final JavaPluginInit init) {
        super(init);
    }

    @Override
    protected void setup() {
        instance = this;

        // Assets

        this.getAssetRegistry()
            .register(HytaleAssetStore.builder(InstrumentAsset.class, new DefaultAssetMap<>())
                .setPath("SilverBells/Instruments")
                .setCodec(InstrumentAsset.CODEC)
                .setKeyFunction(InstrumentAsset::getId)
                .loadsAfter(SoundEvent.class)
                .build());

        this.getAssetRegistry()
            .register(HytaleAssetStore.builder(SongAsset.class, new DefaultAssetMap<>())
                .setPath("SilverBells/Songs")
                .setCodec(SongAsset.CODEC)
                .setKeyFunction(SongAsset::getId)
                .loadsAfter(SoundEvent.class)
                .build());

        this.getEventRegistry()
            .register(LoadedAssetsEvent.class, InstrumentAsset.class, this::onInstrumentAssetsLoaded);

        this.getEventRegistry()
            .register(LoadedAssetsEvent.class, SongAsset.class, this::onSongAssetsLoaded);

        this.getCodecRegistry(InstrumentAsset.CODEC)
            .register("SilverBells.Piano", PianoInstrumentAsset.class, PianoInstrumentAsset.CODEC);

        this.getCodecRegistry(SongAsset.CODEC)
            .register("SilverBells.Midi", MidiSongAsset.class, MidiSongAsset.CODEC);

        this.getCodecRegistry(Interaction.CODEC)
            .register("SilverBells.UnlockSong", UnlockSongInteraction.class, UnlockSongInteraction.CODEC)
            .register("SilverBells.CycleSong", CycleSongInteraction.class, CycleSongInteraction.CODEC)
            .register("SilverBells.LaunchBell", LaunchBellInteraction.class, LaunchBellInteraction.CODEC);

        // ECS

        this.bellNoteComponentType = this.getEntityStoreRegistry()
            .registerComponent(BellNoteComponent.class, BellNoteComponent::new);

        this.songLibraryComponentType = this.getEntityStoreRegistry()
            .registerComponent(SongLibraryComponent.class, "SilverBells.SongLibrary", SongLibraryComponent.CODEC);

        this.getEntityStoreRegistry().registerSystem(new BellBounceSystem());
    }

    private void onSongAssetsLoaded(final LoadedAssetsEvent<String, SongAsset, DefaultAssetMap<String, SongAsset>> event) {
        for (final SongAsset asset : event.getLoadedAssets().values()) {
            if (!(asset instanceof final MidiSongAsset midiAsset)) {
                continue;
            }

            final String packId = event.getAssetMap().getAssetPack(asset.getId());
            final AssetPack pack = AssetModule.get().getAssetPack(packId);
            final Path packServerRoot = pack.getRoot().resolve("Server");
            final Path midiFilePath = packServerRoot.resolve(midiAsset.getMidiFilePath());

            final Sequence sequence;
            try {
                sequence = MidiSystem.getSequence(Files.newInputStream(midiFilePath));
            } catch (final InvalidMidiDataException e) {
                // TODO
                throw new RuntimeException(e);
            } catch (final IOException e) {
                // TODO
                throw new RuntimeException(e);
            }

            midiAsset.load(sequence);
        }
    }

    private void onInstrumentAssetsLoaded(final LoadedAssetsEvent<String, InstrumentAsset, DefaultAssetMap<String, InstrumentAsset>> event) {
        for (final InstrumentAsset asset : event.getLoadedAssets().values()) {
            if (!(asset instanceof final PianoInstrumentAsset pianoAsset)) {
                continue;
            }

            final SoundEvent soundEventTemplate = pianoAsset.getSoundEventTemplate();
            final SoundEventLayer soundEventLayerTemplate = soundEventTemplate.getLayers()[0];
            final List<SoundEvent> soundEvents = new ArrayList<>();

            final String packId = event.getAssetMap().getAssetPack(asset.getId());
            final AssetPack pack = AssetModule.get().getAssetPack(packId);
            final Path packCommonRoot = pack.getRoot().resolve("Common");
            final Path sfxPath = packCommonRoot.resolve(pianoAsset.getSamplePath());

            try {
                Files.walkFileTree(sfxPath, FileUtil.DEFAULT_WALK_TREE_OPTIONS_SET, Integer.MAX_VALUE, new SimpleFileVisitor<>() {
                    @Nonnull
                    @Override
                    public FileVisitResult visitFile(@Nonnull final Path file, @Nonnull final BasicFileAttributes attrs) {
                        if (!Files.isRegularFile(file) || !file.getFileName().toString().endsWith(".ogg")) {
                            return FileVisitResult.CONTINUE;
                        }

                        final String ogg = file.getFileName().toString();
                        final int octave = Integer.parseInt(ogg.substring(0, 1));
                        final String noteName = ogg.substring(1, ogg.indexOf(".ogg"));
                        final PitchClass pitchClass = switch (noteName) {
                            case "C" -> PitchClass.C;
                            case "Cs" -> PitchClass.CSharp;
                            case "D" -> PitchClass.D;
                            case "Ds" -> PitchClass.DSharp;
                            case "E" -> PitchClass.E;
                            case "F" -> PitchClass.F;
                            case "Fs" -> PitchClass.FSharp;
                            case "G" -> PitchClass.G;
                            case "Gs" -> PitchClass.GSharp;
                            case "A" -> PitchClass.A;
                            case "As" -> PitchClass.ASharp;
                            case "B" -> PitchClass.B;
                            default -> null;
                        };
                        if (pitchClass == null) {
                            return FileVisitResult.CONTINUE;
                        }

                        final String soundEventAssetId = ExtraInfo.GENERATED_ID_PREFIX + pianoAsset.getId() + "_*Notes_" + octave + "_" + pitchClass;
                        final SoundEvent soundEvent = new SoundEvent(
                            soundEventAssetId,
                            soundEventTemplate.getVolume(),
                            soundEventTemplate.getPitch(),
                            soundEventTemplate.getStartAttenuationDistance(),
                            soundEventTemplate.getMaxDistance(),
                            soundEventTemplate.getMaxInstance(),
                            soundEventTemplate.getPreventSoundInterruption(),
                            new SoundEventLayer[]{
                                new SoundEventLayer(
                                    soundEventLayerTemplate.getVolume(),
                                    soundEventLayerTemplate.getStartDelay(),
                                    soundEventLayerTemplate.getFadeIn(),
                                    soundEventLayerTemplate.isLooping(),
                                    soundEventLayerTemplate.getProbability(),
                                    soundEventLayerTemplate.getProbabilityRerollDelay(),
                                    soundEventLayerTemplate.getRandomSettings(),
                                    new String[]{packCommonRoot.relativize(file).toString()},
                                    soundEventLayerTemplate.getRoundRobinHistorySize())});

                        pianoAsset.setSoundEvent(new Note(pitchClass, octave), soundEventAssetId);
                        soundEvents.add(soundEvent);

                        return FileVisitResult.CONTINUE;
                    }
                });
            } catch (final IOException e) {
                // TODO
                throw new RuntimeException(e);
            }

            if (!soundEvents.isEmpty()) {
                SoundEvent.getAssetStore().loadAssets(packId, soundEvents, AssetUpdateQuery.DEFAULT_NO_REBUILD);
            }
        }
    }

    public ComponentType<EntityStore, BellNoteComponent> getBellNoteComponentType() {
        return this.bellNoteComponentType;
    }

    public ComponentType<EntityStore, SongLibraryComponent> getSongLibraryComponentType() {
        return this.songLibraryComponentType;
    }
}
