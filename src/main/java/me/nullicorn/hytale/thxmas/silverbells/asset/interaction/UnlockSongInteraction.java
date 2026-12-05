package me.nullicorn.hytale.thxmas.silverbells.asset.interaction;

import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.codec.validation.Validators;
import com.hypixel.hytale.component.CommandBuffer;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.protocol.InteractionType;
import com.hypixel.hytale.protocol.packets.interface_.NotificationStyle;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.entity.InteractionContext;
import com.hypixel.hytale.server.core.io.PacketHandler;
import com.hypixel.hytale.server.core.modules.interaction.interaction.CooldownHandler;
import com.hypixel.hytale.server.core.modules.interaction.interaction.config.SimpleInstantInteraction;
import com.hypixel.hytale.server.core.modules.interaction.interaction.util.InteractionTarget;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import com.hypixel.hytale.server.core.util.NotificationUtil;
import me.nullicorn.hytale.thxmas.silverbells.asset.song.SongAsset;
import me.nullicorn.hytale.thxmas.silverbells.song.SongLibraryComponent;

import javax.annotation.Nonnull;

public class UnlockSongInteraction extends SimpleInstantInteraction {
    private static final String NOTIFICATION_ICON_PATH = "NotificationIcons/SilverBells/UnlockSongIcon.png";

    public static final BuilderCodec<UnlockSongInteraction> CODEC = BuilderCodec.builder(
            UnlockSongInteraction.class,
            UnlockSongInteraction::new,
            SimpleInstantInteraction.CODEC)
        .appendInherited(
            new KeyedCodec<>("Entity", InteractionTarget.CODEC, true),
            (asset, value) -> asset.targetType = value,
            (asset) -> asset.targetType,
            (asset, parent) -> asset.targetType = parent.targetType
        ).addValidator(Validators.nonNull()).add()
        .appendInherited(
            new KeyedCodec<>("Songs", Codec.STRING_ARRAY, true),
            (asset, value) -> asset.songAssetKeys = value,
            (asset) -> asset.songAssetKeys,
            (asset, parent) -> asset.songAssetKeys = parent.songAssetKeys
        )
        .addValidator(Validators.nonNull())
        .addValidator(Validators.nonNullArrayElements())
        .addValidator(SongAsset.VALIDATOR_CACHE.getArrayValidator())
        .add()
        .build();

    private InteractionTarget targetType = InteractionTarget.USER;
    private String[] songAssetKeys = new String[0];

    private UnlockSongInteraction() {
    }

    @Override
    protected void firstRun(
        @Nonnull final InteractionType type,
        @Nonnull final InteractionContext context,
        @Nonnull final CooldownHandler cooldownHandler) {
        if (this.songAssetKeys.length == 0) {
            return;
        }

        final CommandBuffer<EntityStore> commandBuffer = context.getCommandBuffer();
        if (commandBuffer == null) {
            return;
        }

        final Ref<EntityStore> targetRef = this.targetType.getEntity(context, context.getEntity());
        if (targetRef == null || !targetRef.isValid()) {
            return;
        }

        final PlayerRef playerRef = commandBuffer.getComponent(targetRef, PlayerRef.getComponentType());
        final PacketHandler packetHandler = playerRef != null
            ? playerRef.getPacketHandler()
            : null;

        final SongLibraryComponent songLibrary = commandBuffer.ensureAndGetComponent(targetRef, SongLibraryComponent.getComponentType());
        for (final String songAssetKey : this.songAssetKeys) {
            final SongAsset songAsset = SongAsset.getAssetMap().getAsset(songAssetKey);
            if (songAsset == null) {
                continue;
            }

            final boolean isNew = songLibrary.addSong(songAssetKey);
            if (isNew && packetHandler != null) {
                NotificationUtil.sendNotification(
                    packetHandler,
                    Message.translation("server.interactions.silverBells.unlockSong.primary"),
                    Message.translation("server.interactions.silverBells.unlockSong.secondary")
                        .param("songTitle", Message.translation(songAsset.getTitle())),
                    NOTIFICATION_ICON_PATH,
                    /* item: */ null,
                    NotificationStyle.Default);
            }
        }
    }
}
