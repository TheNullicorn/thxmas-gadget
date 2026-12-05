package me.nullicorn.hytale.thxmas.silverbells.asset.instrument;

import com.hypixel.hytale.assetstore.codec.ContainedAssetCodec;
import com.hypixel.hytale.assetstore.map.AssetMapWithIndexes;
import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.codec.validation.Validators;
import com.hypixel.hytale.server.core.asset.type.soundevent.config.SoundEvent;
import me.nullicorn.hytale.thxmas.silverbells.song.Note;

import java.util.HashMap;
import java.util.Map;

public class PianoInstrumentAsset extends InstrumentAsset {
    public static final BuilderCodec<PianoInstrumentAsset> CODEC = BuilderCodec.builder(
            PianoInstrumentAsset.class,
            PianoInstrumentAsset::new,
            InstrumentAsset.ABSTRACT_CODEC)
        .appendInherited(
            new KeyedCodec<>("SoundEventTemplate", new ContainedAssetCodec<>(SoundEvent.class, SoundEvent.CODEC), true),
            (asset, value) -> asset.soundEventTemplateAssetId = value,
            (asset) -> asset.soundEventTemplateAssetId,
            (asset, parent) -> asset.soundEventTemplateAssetId = parent.soundEventTemplateAssetId
        )
        .addValidator(Validators.nonNull())
        .addValidator(SoundEvent.VALIDATOR_CACHE.getValidator())
        .add()
        .append(
            new KeyedCodec<>("SamplePath", Codec.STRING, true),
            (asset, value) -> asset.samplePath = value,
            (asset) -> asset.samplePath
        ).addValidator(Validators.nonNull()).add()
        .build();

    private String soundEventTemplateAssetId;
    private String samplePath;

    private final Map<Note, String> noteSoundEventAssetIds = new HashMap<>();

    public SoundEvent getSoundEventTemplate() {
        return SoundEvent.getAssetMap().getAsset(this.soundEventTemplateAssetId);
    }

    public String getSamplePath() {
        return this.samplePath;
    }

    public void setSoundEvent(final Note note, final String soundEventKey) {
        this.noteSoundEventAssetIds.put(note, soundEventKey);
    }

    @Override
    public int getSoundEvent(final Note note) {
        final String assetId = this.noteSoundEventAssetIds.get(note);
        return assetId != null
            ? SoundEvent.getAssetMap().getIndex(assetId)
            : AssetMapWithIndexes.NOT_FOUND;
    }
}
