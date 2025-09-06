package com.almostreliable.summoningRituals.network;

import com.almostreliable.summoningRituals.SummoningRituals;
import com.almostreliable.summoningRituals.altarBlock.AltarBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;

public record AltarProcessPack(BlockPos blockPos, int process, int processTime) implements CustomPacketPayload {
    public static final Type<AltarProcessPack> TYPE = new Type<>(SummoningRituals.id("altar_process"));
    public static final StreamCodec<? super RegistryFriendlyByteBuf, AltarProcessPack> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC,
            AltarProcessPack::blockPos,
            ByteBufCodecs.INT,
            AltarProcessPack::process,
            ByteBufCodecs.INT,
            AltarProcessPack::processTime,
            AltarProcessPack::new
    );

    public static AltarProcessPack create(AltarBlockEntity altarBlockEntity) {
        return new AltarProcessPack(altarBlockEntity.getBlockPos(), altarBlockEntity.getProgress(), altarBlockEntity.getProcessTime());
    }

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public void handler(IPayloadContext context) {
        AltarBlockEntity blockEntity = (AltarBlockEntity) context.player().level().getBlockEntity(blockPos);
        if (blockEntity == null) {
            return;
        }
        blockEntity.setProgress(process);
        blockEntity.setProcessTime(processTime);
    }
}
