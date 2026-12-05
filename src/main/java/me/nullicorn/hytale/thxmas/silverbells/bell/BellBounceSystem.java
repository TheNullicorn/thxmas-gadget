package me.nullicorn.hytale.thxmas.silverbells.bell;

import com.hypixel.hytale.assetstore.map.AssetMapWithIndexes;
import com.hypixel.hytale.component.*;
import com.hypixel.hytale.component.query.Query;
import com.hypixel.hytale.component.system.RefSystem;
import com.hypixel.hytale.protocol.SoundCategory;
import com.hypixel.hytale.server.core.modules.projectile.config.StandardPhysicsProvider;
import com.hypixel.hytale.server.core.universe.world.SoundUtil;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import me.nullicorn.hytale.thxmas.silverbells.asset.instrument.InstrumentAsset;
import me.nullicorn.hytale.thxmas.silverbells.asset.instrument.PianoInstrumentAsset;
import me.nullicorn.hytale.thxmas.silverbells.song.Note;
import me.nullicorn.hytale.thxmas.silverbells.song.SongLibraryComponent;
import org.joml.Vector3d;
import org.joml.Vector3i;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public class BellBounceSystem extends RefSystem<EntityStore> {
    @Nullable
    @Override
    public Query<EntityStore> getQuery() {
        return StandardPhysicsProvider.getComponentType();
    }

    @Override
    public void onEntityAdded(@Nonnull final Ref<EntityStore> ref, @Nonnull final AddReason addReason, @Nonnull final Store<EntityStore> store, @Nonnull final CommandBuffer<EntityStore> commandBuffer) {
        final var physicsProvider = commandBuffer.getComponent(ref, StandardPhysicsProvider.getComponentType());
        assert physicsProvider != null;

        physicsProvider.setBounceConsumer(BellBounceSystem::onBounce);
        physicsProvider.setImpactConsumer(BellBounceSystem::onImpact);
    }

    @Override
    public void onEntityRemove(@Nonnull final Ref<EntityStore> ref, @Nonnull final RemoveReason removeReason, @Nonnull final Store<EntityStore> store, @Nonnull final CommandBuffer<EntityStore> commandBuffer) {
    }

    private static void onBounce(final Ref<EntityStore> ref, final Vector3d position, final CommandBuffer<EntityStore> commandBuffer) {
        playNextNote(position, ref, commandBuffer);
    }

    private static void onImpact(final Ref<EntityStore> ref,
                                 final Vector3d position,
                                 @Nullable final Vector3i bounceBlockPosition,
                                 @Nullable final Ref<EntityStore> targetRef,
                                 @Nullable final String collisionDetailName,
                                 final CommandBuffer<EntityStore> commandBuffer) {
        playNextNote(position, ref, commandBuffer);
    }

    private static void playNextNote(final Vector3d position, final Ref<EntityStore> projectileRef, final CommandBuffer<EntityStore> commandBuffer) {
        final var physicsProvider = commandBuffer.getComponent(projectileRef, StandardPhysicsProvider.getComponentType());
        assert physicsProvider != null;

        final var creatorUuid = physicsProvider.getCreatorUuid();
        if (creatorUuid == null) {
            return;
        }

        final var creatorRef = commandBuffer.getExternalData().getRefFromUUID(creatorUuid);
        if (creatorRef == null || !creatorRef.isValid()) {
            return;
        }

        final SongLibraryComponent songLibrary = commandBuffer.getComponent(creatorRef, SongLibraryComponent.getComponentType());
        if (songLibrary == null) {
            return;
        }

        final PianoInstrumentAsset instrument = (PianoInstrumentAsset) InstrumentAsset.getAssetMap().getAsset("Bell_Cannon_Piano");
        final Note note = songLibrary.getNextNote();
        if (note == null) {
            return;
        }

        final int soundEventIndex = instrument.getSoundEvent(note);
        if (soundEventIndex == AssetMapWithIndexes.NOT_FOUND) {
            return;
        }

        SoundUtil.playSoundEvent3d(soundEventIndex, SoundCategory.SFX, position, commandBuffer);
    }
}
