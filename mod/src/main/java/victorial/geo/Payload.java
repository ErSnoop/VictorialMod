package victorial.geo;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/** Bytes en formato DataOutputStream, para que el plugin de Purpur los lea igual. */
public final class Payload {
    private Payload() {}

    public record Send(byte[] data) implements CustomPacketPayload {
        public static final Type<Send> TYPE = new Type<>(Identifier.fromNamespaceAndPath("geopolitico", "ping"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Send> CODEC =
                StreamCodec.of((buf, p) -> buf.writeBytes(p.data()), buf -> new Send(read(buf)));
        @Override public Type<Send> type() { return TYPE; }
    }

    public record Receive(byte[] data) implements CustomPacketPayload {
        public static final Type<Receive> TYPE = new Type<>(Identifier.fromNamespaceAndPath("geopolitico", "aviso"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Receive> CODEC =
                StreamCodec.of((buf, p) -> buf.writeBytes(p.data()), buf -> new Receive(read(buf)));
        @Override public Type<Receive> type() { return TYPE; }
    }

    private static byte[] read(RegistryFriendlyByteBuf buf) {
        byte[] b = new byte[buf.readableBytes()];
        buf.readBytes(b);
        return b;
    }
}
