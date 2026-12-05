package me.nullicorn.hytale.thxmas.silverbells.bell;

import com.hypixel.hytale.component.Component;
import com.hypixel.hytale.component.ComponentType;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import me.nullicorn.hytale.thxmas.silverbells.SilverBellsPlugin;
import me.nullicorn.hytale.thxmas.silverbells.asset.song.SongAsset;
import me.nullicorn.hytale.thxmas.silverbells.song.Note;

import javax.annotation.Nullable;
import java.util.Iterator;

public final class BellSongPlayerComponent implements Component<EntityStore> {
    public static ComponentType<EntityStore, BellSongPlayerComponent> getComponentType() {
        return SilverBellsPlugin.get().getBellSongPlayerComponentType();
    }

    @Nullable
    private SongAsset songAsset;
    @Nullable
    private Iterator<Note> notes;

    public void setSong(final String songAssetKey) {
        this.songAsset = SongAsset.getAssetMap().getAsset(songAssetKey);
    }



    @Override
    public Component<EntityStore> clone() {
        return new BellSongPlayerComponent();
    }
}
