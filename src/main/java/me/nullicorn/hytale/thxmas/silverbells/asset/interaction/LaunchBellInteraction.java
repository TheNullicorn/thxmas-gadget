package me.nullicorn.hytale.thxmas.silverbells.asset.interaction;

import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.codec.validation.Validators;
import com.hypixel.hytale.component.CommandBuffer;
import com.hypixel.hytale.component.ComponentAccessor;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.math.util.HashUtil;
import com.hypixel.hytale.math.vector.Transform;
import com.hypixel.hytale.protocol.InteractionSyncData;
import com.hypixel.hytale.protocol.InteractionType;
import com.hypixel.hytale.server.core.entity.InteractionChain;
import com.hypixel.hytale.server.core.entity.InteractionContext;
import com.hypixel.hytale.server.core.entity.InteractionEntry;
import com.hypixel.hytale.server.core.modules.interaction.interaction.CooldownHandler;
import com.hypixel.hytale.server.core.modules.physics.component.Velocity;
import com.hypixel.hytale.server.core.modules.projectile.ProjectileModule;
import com.hypixel.hytale.server.core.modules.projectile.config.ProjectileConfig;
import com.hypixel.hytale.server.core.modules.projectile.interaction.ProjectileInteraction;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import com.hypixel.hytale.server.core.util.TargetUtil;
import me.nullicorn.hytale.thxmas.silverbells.asset.instrument.InstrumentAsset;
import me.nullicorn.hytale.thxmas.silverbells.bell.BellNoteComponent;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.UUID;

public class LaunchBellInteraction extends ProjectileInteraction {
    /// Maximum assumed timespan when accounting for desync. Copied from [ProjectileInteraction].
    private static final double SPAWN_TRANSFORM_DESYNC_ALLOWANCE_MULTIPLIER = 1.25;
    /// Minimum assumed client velocity (squared) when accounting for desync to decide if server or client state
    /// is more trusted. Copied from [ProjectileInteraction].
    private static final double SPAWN_TRANSFORM_DESYNC_ALLOWANCE_MINIMUM_SQUARED = 0.5;

    public static final BuilderCodec<LaunchBellInteraction> CODEC = BuilderCodec.builder(
            LaunchBellInteraction.class,
            LaunchBellInteraction::new,
            ProjectileInteraction.CODEC)
        .appendInherited(
            new KeyedCodec<>("Instrument", Codec.STRING, true),
            (asset, value) -> asset.instrumentAssetKey = value,
            (asset) -> asset.instrumentAssetKey,
            (asset, parent) -> asset.instrumentAssetKey = parent.instrumentAssetKey
        ).addValidator(Validators.nonNull()).addValidator(InstrumentAsset.VALIDATOR_CACHE.getValidator()).add()
        .build();

    private String instrumentAssetKey;

    @Override
    protected void firstRun(@Nonnull final InteractionType type, @Nonnull final InteractionContext context, @Nonnull final CooldownHandler cooldownHandler) {
        final CommandBuffer<EntityStore> commandBuffer = context.getCommandBuffer();
        if (commandBuffer == null) {
            return;
        }

        final Ref<EntityStore> ownerRef = context.getOwningEntity();
        final Ref<EntityStore> creatorRef =
            ownerRef != null && ownerRef.isValid()
                ? ownerRef
                : context.getEntity();

        final ProjectileConfig config = this.getConfig();
        if (config == null) {
            return;
        }

        final InteractionSyncData clientState = context.getClientState();
        final UUID predictionId =
            clientState != null && clientState.generatedUUID != null
                ? clientState.generatedUUID
                : null;

        final Transform projectileTransform = getProjectileSpawnTransform(clientState, creatorRef, commandBuffer);
        if (this.ignorePitch) {
            projectileTransform.getRotation().setPitch(0);
        }
        if (this.ignoreYaw) {
            projectileTransform.getRotation().setYaw(0);
        }
        if (this.ignoreRoll) {
            projectileTransform.getRotation().setRoll(0);
        }

        final InteractionChain chain = context.getChain();
        final InteractionEntry entry = context.getEntry();
        final Long scaleSeed =
            chain != null && entry != null
                ? HashUtil.hash(chain.getChainId(), entry.getIndex())
                : null;

        final Ref<EntityStore> projectileRef = ProjectileModule.get().spawnProjectile(
            predictionId,
            scaleSeed,
            creatorRef,
            commandBuffer,
            config,
            projectileTransform.getPosition(),
            projectileTransform.getDirection(),
            (long) (this.lifetime * 1000));

        // Behold, the whole reason we had to copy ProjectileInteraction: add a BellNoteComponent.
        commandBuffer.addComponent(projectileRef, BellNoteComponent.getComponentType(), new BellNoteComponent(this.instrumentAssetKey));
    }

    /// Adapted from [ProjectileInteraction].
    private static Transform getProjectileSpawnTransform(
        @Nullable final InteractionSyncData clientData,
        final Ref<EntityStore> creatorRef,
        final ComponentAccessor<EntityStore> componentAccessor
    ) {
        final Transform serverTransform = TargetUtil.getLook(creatorRef, componentAccessor);
        if (clientData == null || clientData.attackerPos == null || clientData.attackerRot == null) {
            return serverTransform;
        }

        final var distanceSq = serverTransform.getPosition().distanceSquared(clientData.attackerPos.x, clientData.attackerPos.y, clientData.attackerPos.z);
        final var creatorVelocity = componentAccessor.getComponent(creatorRef, Velocity.getComponentType());
        final var clientVelocitySq = creatorVelocity != null
            ? creatorVelocity.getClientVelocity().lengthSquared()
            : 0;

        final var desyncAllowanceSq = Math.max(clientVelocitySq, SPAWN_TRANSFORM_DESYNC_ALLOWANCE_MINIMUM_SQUARED);
        if (distanceSq > desyncAllowanceSq * SPAWN_TRANSFORM_DESYNC_ALLOWANCE_MULTIPLIER) {
            return serverTransform;
        }

        return new Transform(
            clientData.attackerPos.x,
            clientData.attackerPos.y,
            clientData.attackerPos.z,
            clientData.attackerRot.pitch,
            clientData.attackerRot.yaw,
            clientData.attackerRot.roll);
    }
}
