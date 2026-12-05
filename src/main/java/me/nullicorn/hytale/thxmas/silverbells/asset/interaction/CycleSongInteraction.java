package me.nullicorn.hytale.thxmas.silverbells.asset.interaction;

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

public class CycleSongInteraction extends SimpleInstantInteraction {
    private static final String NOTIFICATION_ICON_PATH = "NotificationIcons/SilverBells/SelectSongIcon.png";

    public static final BuilderCodec<CycleSongInteraction> CODEC = BuilderCodec.builder(
            CycleSongInteraction.class,
            CycleSongInteraction::new,
            SimpleInstantInteraction.CODEC)
        .appendInherited(
            new KeyedCodec<>("Entity", InteractionTarget.CODEC, true),
            (asset, value) -> asset.targetType = value,
            (asset) -> asset.targetType,
            (asset, parent) -> asset.targetType = parent.targetType
        ).addValidator(Validators.nonNull()).add()
        .build();

    private InteractionTarget targetType = InteractionTarget.USER;

    private CycleSongInteraction() {
    }

    @Override
    protected void firstRun(
        @Nonnull final InteractionType type,
        @Nonnull final InteractionContext context,
        @Nonnull final CooldownHandler cooldownHandler) {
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
        final int oldIndex = songLibrary.getSelectedSong();
        final int newIndex = songLibrary.cycleSelectedSong();
        if (newIndex == oldIndex || newIndex < 0 || newIndex >= songLibrary.getSongCount()) {
            return;
        }

        final String songAssetKey = songLibrary.getSongAssetKey(newIndex);
        final SongAsset songAsset = SongAsset.getAssetMap().getAsset(songAssetKey);
        if (songAsset == null) {
            return;
        }

        if (packetHandler != null) {
            NotificationUtil.sendNotification(
                packetHandler,
                Message.translation("server.interactions.silverBells.selectSong.primary"),
                Message.translation("server.interactions.silverBells.selectSong.secondary")
                    .param("songTitle", Message.translation(songAsset.getTitle())),
                NOTIFICATION_ICON_PATH,
                /* item: */ null,
                NotificationStyle.Default);
        }
    }
}
