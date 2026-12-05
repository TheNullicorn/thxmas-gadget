package me.nullicorn.hytale.thxmas.silverbells.asset.song;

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
import com.hypixel.hytale.server.core.modules.interaction.interaction.config.Interaction;
import me.nullicorn.hytale.thxmas.silverbells.song.Note;

import java.util.Iterator;

public abstract class SongAsset implements JsonAssetWithMap<String, DefaultAssetMap<String, SongAsset>> {
    public static final AssetCodecMapCodec<String, SongAsset> CODEC = new AssetCodecMapCodec<>(
        Codec.STRING,
        (asset, id) -> asset.id = id,
        (asset) -> asset.id,
        (asset, data) -> asset.data = data,
        (asset) -> asset.data);

    public static final BuilderCodec<SongAsset> ABSTRACT_CODEC = AssetBuilderCodec
        .abstractBuilder(SongAsset.class)
        .build();

    public static final ValidatorCache<String> VALIDATOR_CACHE = new ValidatorCache<>(new AssetKeyValidator<>(SongAsset::getAssetStore));

    private static AssetStore<String, SongAsset, DefaultAssetMap<String, SongAsset>> assetStore;

    public static AssetStore<String, SongAsset, DefaultAssetMap<String, SongAsset>> getAssetStore() {
        if (assetStore == null) {
            assetStore = AssetRegistry.getAssetStore(SongAsset.class);
        }
        return assetStore;
    }

    public static DefaultAssetMap<String, SongAsset> getAssetMap() {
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

    public abstract String getTitle();
    public abstract Iterator<Note> getNotes();
}
