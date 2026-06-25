package net.acnotaname.armored.network;

import net.createmod.catnip.codecs.stream.CatnipStreamCodecBuilders;
import net.minecraft.core.BlockPos;
import net.minecraft.network.PacketListener;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.player.Player;
import rbasamoyai.createbigcannons.multiloader.EnvExecute;
import rbasamoyai.createbigcannons.network.ClientboundCBCExplodePacket;
import rbasamoyai.createbigcannons.utils.CBCStreamCodecs;

import java.util.List;
import java.util.concurrent.Executor;

public record ClientboundLaserExplodePacket(double x, double y, double z, float blockPower, float entityPower, List<BlockPos> toBlow, float knockbackX, float knockbackY, float knockbackZ, ClientboundLaserExplodePacket.LaserType explosionType) implements RootPacket
{
    public static final StreamCodec<RegistryFriendlyByteBuf, ClientboundLaserExplodePacket> STREAM_CODEC = CBCStreamCodecs.composite(
            ByteBufCodecs.DOUBLE, ClientboundLaserExplodePacket::x,
            ByteBufCodecs.DOUBLE, ClientboundLaserExplodePacket::y,
            ByteBufCodecs.DOUBLE, ClientboundLaserExplodePacket::z,
            ByteBufCodecs.FLOAT, ClientboundLaserExplodePacket::blockPower,
            ByteBufCodecs.FLOAT, ClientboundLaserExplodePacket::entityPower,
            CatnipStreamCodecBuilders.list(BlockPos.STREAM_CODEC), ClientboundLaserExplodePacket::toBlow,
            ByteBufCodecs.FLOAT, ClientboundLaserExplodePacket::knockbackX,
            ByteBufCodecs.FLOAT, ClientboundLaserExplodePacket::knockbackY,
            ByteBufCodecs.FLOAT, ClientboundLaserExplodePacket::knockbackZ,
            CatnipStreamCodecBuilders.ofEnum(LaserType.class), ClientboundLaserExplodePacket::explosionType,
            ClientboundLaserExplodePacket::new);

    @Override
    public void handle(Executor executor, PacketListener packetListener, Player player)
    {
        EnvExecute.executeOnClient(() -> () -> ArmoredClientHandlers.addLaserExplosionFromServer(this));
    }

    public ClientboundCBCExplodePacket asCBCExplodePacket()
    {
        return new ClientboundCBCExplodePacket(this.x, this.y, this.z, this.blockPower, this.entityPower, this.toBlow, this.knockbackX, this.knockbackY, this.knockbackZ, ClientboundCBCExplodePacket.ExplosionType.IMPACT);
    }

    public enum LaserType
    {
        LASER,
        LIGHT_WAVE;
    }
}
