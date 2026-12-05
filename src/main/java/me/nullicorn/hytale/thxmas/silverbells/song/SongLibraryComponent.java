package me.nullicorn.hytale.thxmas.silverbells.song;

import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.codec.codecs.array.ArrayCodec;
import com.hypixel.hytale.codec.validation.Validators;
import com.hypixel.hytale.component.Component;
import com.hypixel.hytale.component.ComponentType;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import me.nullicorn.hytale.thxmas.silverbells.SilverBellsPlugin;
import me.nullicorn.hytale.thxmas.silverbells.asset.song.SongAsset;

import javax.annotation.Nullable;
import java.util.*;

public final class SongLibraryComponent implements Component<EntityStore> {
    public static final BuilderCodec<SongLibraryComponent> CODEC = BuilderCodec.builder(
            SongLibraryComponent.class,
            SongLibraryComponent::new)
        .append(
            new KeyedCodec<>("Songs", new ArrayCodec<>(Song.CODEC, Song[]::new), true),
            (component, value) -> {
                component.songs.clear();
                component.songs.addAll(Arrays.asList(value));
            },
            (component) -> component.songs.toArray(new Song[0])
        ).addValidator(Validators.nonNull()).add()
        .build();

    public static ComponentType<EntityStore, SongLibraryComponent> getComponentType() {
        return SilverBellsPlugin.get().getSongLibraryComponentType();
    }

    private final List<Song> songs = new ArrayList<>();
    private int selectedSong = 0;
    @Nullable
    private Iterator<Note> notes;

    public int getSongCount() {
        return this.songs.size();
    }

    public String getSongAssetKey(final int index) {
        return this.songs.get(index).getAssetKey();
    }

    public boolean addSong(final String assetKey) {
        // Ensure the same song isn't added more than once.
        for (final Song song : this.songs) {
            if (song.getAssetKey().equalsIgnoreCase(assetKey)) {
                return false;
            }
        }
        this.songs.add(new Song(assetKey));
        return true;
    }

    public void setSelectedSong(final int index) {
        this.selectedSong = index;
        this.notes = null;
    }

    public int getSelectedSong() {
        if (this.songs.isEmpty()) {
            return -1;
        }
        return this.selectedSong;
    }

    public int cycleSelectedSong() {
        if (this.songs.isEmpty()) {
            return -1;
        }
        this.notes = null;
        this.selectedSong++;
        if (this.selectedSong < 0 || this.selectedSong >= this.songs.size()) {
            this.selectedSong = 0;
        }
        return this.selectedSong;
    }

    public Note getNextNote() {
        if (this.notes == null || !this.notes.hasNext()) {
            if (this.selectedSong < 0 || this.selectedSong >= this.songs.size()) {
                return null;
            }

            final String songAssetKey = this.songs.get(this.selectedSong).assetKey;
            final SongAsset song = SongAsset.getAssetMap().getAsset(songAssetKey);
            if (song == null) {
                return null;
            }

            this.notes = song.getNotes();
            if (!this.notes.hasNext()) {
                return null;
            }
        }
        return this.notes.next();
    }

    @Override
    public Component<EntityStore> clone() {
        final var clone = new SongLibraryComponent();
        clone.songs.addAll(this.songs);
        clone.selectedSong = this.selectedSong;
        return clone;
    }

    private static final class Song {
        public static final BuilderCodec<Song> CODEC = BuilderCodec.builder(
                Song.class,
                Song::new)
            .append(
                new KeyedCodec<>("Song", Codec.STRING, true),
                (struct, value) -> struct.assetKey = value,
                (struct) -> struct.assetKey
            ).addValidator(Validators.nonNull()).add()
            .build();

        private String assetKey;

        public Song(final String assetKey) {
            this.assetKey = assetKey;
        }

        public Song() {
        }

        public String getAssetKey() {
            return this.assetKey;
        }
    }
}
