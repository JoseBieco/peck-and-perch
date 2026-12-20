package dev.peckandperch.coop;

import dev.peckandperch.Constants;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

/** Client → server, every 40 ticks while the notebook is open: send the snapshot again. */
public record CoopRefreshPayload(BlockPos pos) implements CustomPacketPayload {

    public static final Type<CoopRefreshPayload> TYPE = new Type<>(Constants.id("coop_refresh"));
    public static final StreamCodec<RegistryFriendlyByteBuf, CoopRefreshPayload> STREAM_CODEC =
            StreamCodec.of((buf, payload) -> buf.writeBlockPos(payload.pos), buf -> new CoopRefreshPayload(buf.readBlockPos()));
    /** How far from the board a player may be and still get updates; a modified client asking for more gets nothing. */
    public static final double MAX_DISTANCE = 8;

    @Override
    public Type<CoopRefreshPayload> type() {
        return TYPE;
    }

    /** Runs on the server thread. */
    public static void handle(CoopRefreshPayload payload, ServerPlayer player) {
        CoopBoardBlock.sendNotebook(player, payload.pos, false);
    }
}
