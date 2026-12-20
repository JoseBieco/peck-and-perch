package dev.peckandperch.coop;

import dev.peckandperch.Constants;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import java.util.ArrayList;
import java.util.List;

/** Extras §4.4: the only custom packet. Server → client: what the coop notebook shows; {@code open} opens the book. */
public record CoopNotebookPayload(BlockPos pos, Component title, CoopSnapshot snapshot, boolean open) implements CustomPacketPayload {

    public static final Type<CoopNotebookPayload> TYPE = new Type<>(Constants.id("coop_notebook"));
    private static final int MAX_ENTRIES = 256;

    public static final StreamCodec<RegistryFriendlyByteBuf, CoopNotebookPayload> STREAM_CODEC = StreamCodec.of(
            (buf, payload) -> {
                buf.writeBlockPos(payload.pos);
                ComponentSerialization.TRUSTED_STREAM_CODEC.encode(buf, payload.title);
                writeSnapshot(buf, payload.snapshot);
                buf.writeBoolean(payload.open);
            },
            buf -> new CoopNotebookPayload(buf.readBlockPos(), ComponentSerialization.TRUSTED_STREAM_CODEC.decode(buf), readSnapshot(buf), buf.readBoolean()));

    @Override
    public Type<CoopNotebookPayload> type() {
        return TYPE;
    }

    private static void writeSnapshot(FriendlyByteBuf buf, CoopSnapshot s) {
        for (int value : new int[]{s.hens(), s.roosters(), s.chicks(), s.broody(), s.perchUsed(), s.perchSeats(),
                s.nests(), s.fertile(), s.infertile(), s.rotten(), s.foxes(), s.doors(), s.doorsOpen()}) {
            buf.writeVarInt(value);
        }
        writeInts(buf, s.broods());
        writeInts(buf, s.feeders());
        buf.writeVarInt(Math.min(s.incubators().size(), MAX_ENTRIES));
        s.incubators().stream().limit(MAX_ENTRIES).forEach(incubator -> {
            buf.writeVarInt(incubator.eggs());
            buf.writeVarInt(incubator.percent());
            buf.writeBoolean(incubator.heated());
        });
        buf.writeBoolean(s.roosterRequired());
    }

    private static CoopSnapshot readSnapshot(FriendlyByteBuf buf) {
        int[] v = new int[13];
        for (int i = 0; i < v.length; i++) {
            v[i] = buf.readVarInt();
        }
        List<Integer> broods = readInts(buf);
        List<Integer> feeders = readInts(buf);
        int count = Math.min(buf.readVarInt(), MAX_ENTRIES);
        List<CoopSnapshot.Incubator> incubators = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            incubators.add(new CoopSnapshot.Incubator(buf.readVarInt(), buf.readVarInt(), buf.readBoolean()));
        }
        return new CoopSnapshot(v[0], v[1], v[2], v[3], v[4], v[5], v[6], v[7], v[8], v[9], broods, incubators, feeders, v[10], buf.readBoolean(), v[11], v[12]);
    }

    private static void writeInts(FriendlyByteBuf buf, List<Integer> values) {
        buf.writeVarInt(Math.min(values.size(), MAX_ENTRIES));
        values.stream().limit(MAX_ENTRIES).forEach(buf::writeVarInt);
    }

    private static List<Integer> readInts(FriendlyByteBuf buf) {
        int count = Math.min(buf.readVarInt(), MAX_ENTRIES);
        List<Integer> values = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            values.add(buf.readVarInt());
        }
        return values;
    }
}
