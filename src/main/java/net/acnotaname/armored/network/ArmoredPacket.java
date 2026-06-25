package net.acnotaname.armored.network;

import net.acnotaname.armored.CreateArmored;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record ArmoredPacket(RootPacket packet) implements CustomPacketPayload
{
    public static final Type<ArmoredPacket> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(CreateArmored.MODID, "packet"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ArmoredPacket> STREAM_CODEC = ArmoredNetwork.PACKET_STREAM_CODEC.map(ArmoredPacket::new, ArmoredPacket::packet);

    public static void handlePacket(ArmoredPacket packet, IPayloadContext context)
    {
        packet.packet.handle(context::enqueueWork, context.listener(), context.player());
    }

    @Override
    public Type<? extends CustomPacketPayload> type()
    {
        return TYPE;
    }
}
