package me.nullicorn.hytale.thxmas.silverbells.bell;

import com.hypixel.hytale.component.Component;
import com.hypixel.hytale.component.ComponentType;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import me.nullicorn.hytale.thxmas.silverbells.SilverBellsPlugin;
import me.nullicorn.hytale.thxmas.silverbells.asset.instrument.InstrumentAsset;

import javax.annotation.Nullable;

public final class BellNoteComponent implements Component<EntityStore> {
    public static ComponentType<EntityStore, BellNoteComponent> getComponentType() {
        return SilverBellsPlugin.get().getBellNoteComponentType();
    }

    @Nullable
    private String instrumentAssetKey;
    private boolean hasPlayed = false;

    public BellNoteComponent() {
    }

    public BellNoteComponent(final String instrumentAssetKey) {
        this.instrumentAssetKey = instrumentAssetKey;
    }

    public boolean hasPlayed() {
        return this.hasPlayed;
    }

    public void setHasPlayed(final boolean hasPlayed) {
        this.hasPlayed = hasPlayed;
    }

    @Nullable
    public InstrumentAsset getInstrument() {
        return InstrumentAsset.getAssetMap().getAsset(this.instrumentAssetKey);
    }

    @Override
    public Component<EntityStore> clone() {
        final BellNoteComponent clone = new BellNoteComponent(this.instrumentAssetKey);
        clone.hasPlayed = this.hasPlayed;
        return clone;
    }
}
