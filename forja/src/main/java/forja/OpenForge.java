package forja;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record OpenForge() implements CustomPayload {
    public static final OpenForge INSTANCE = new OpenForge();
    public static final CustomPayload.Id<OpenForge> ID = new CustomPayload.Id<>(Identifier.of("forja", "open"));
    public static final PacketCodec<RegistryByteBuf, OpenForge> CODEC = PacketCodec.unit(INSTANCE);

    @Override
    public CustomPayload.Id<? extends CustomPayload> getId() { return ID; }
}
