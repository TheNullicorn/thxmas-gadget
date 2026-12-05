package me.nullicorn.hytale.thxmas.silverbells.asset.instrument;

import com.hypixel.hytale.assetstore.AssetExtraInfo;
import com.hypixel.hytale.assetstore.AssetKeyValidator;
import com.hypixel.hytale.assetstore.AssetRegistry;
import com.hypixel.hytale.assetstore.AssetStore;
import com.hypixel.hytale.assetstore.codec.AssetBuilderCodec;
import com.hypixel.hytale.assetstore.codec.AssetCodecMapCodec;
import com.hypixel.hytale.assetstore.map.DefaultAssetMap;
import com.hypixel.hytale.assetstore.map.JsonAssetWithMap;
import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.codec.validation.ValidatorCache;
import me.nullicorn.hytale.thxmas.silverbells.song.Note;

public abstract class InstrumentAsset implements JsonAssetWithMap<String, DefaultAssetMap<String, InstrumentAsset>> {
    public static final AssetCodecMapCodec<String, InstrumentAsset> CODEC = new AssetCodecMapCodec<>(
        Codec.STRING,
        (asset, id) -> asset.id = id,
        (asset) -> asset.id,
        (asset, data) -> asset.data = data,
        (asset) -> asset.data);

    public static final BuilderCodec<InstrumentAsset> ABSTRACT_CODEC = AssetBuilderCodec
        .abstractBuilder(InstrumentAsset.class)
        .build();

    public static final ValidatorCache<String> VALIDATOR_CACHE = new ValidatorCache<>(new AssetKeyValidator<>(InstrumentAsset::getAssetStore));

    private static AssetStore<String, InstrumentAsset, DefaultAssetMap<String, InstrumentAsset>> assetStore;

    public static AssetStore<String, InstrumentAsset, DefaultAssetMap<String, InstrumentAsset>> getAssetStore() {
        if (assetStore == null) {
            assetStore = AssetRegistry.getAssetStore(InstrumentAsset.class);
        }
        return assetStore;
    }

    public static DefaultAssetMap<String, InstrumentAsset> getAssetMap() {
        return getAssetStore().getAssetMap();
    }

    protected String id;
    protected AssetExtraInfo.Data data;

    @Override
    public String getId() {
        return this.id;
    }

    public AssetExtraInfo.Data getData() {
        return this.data;
    }

    public abstract int getSoundEvent(Note note);
}
