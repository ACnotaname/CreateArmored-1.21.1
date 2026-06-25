package net.acnotaname.armored.network;

import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public class ArmoredNetwork
{
    private static final Int2ObjectMap<StreamCodec<RegistryFriendlyByteBuf, ? extends RootPacket>> ID_TO_STREAM_CODEC = new Int2ObjectOpenHashMap<>();
    private static final Object2IntMap<Class<? extends RootPacket>> TYPE_TO_ID = new Object2IntOpenHashMap<>();
    public static final String VERSION = "1.0.0";
    public static final StreamCodec<RegistryFriendlyByteBuf, RootPacket> PACKET_STREAM_CODEC = ByteBufCodecs.VAR_INT.<RegistryFriendlyByteBuf>cast().dispatch(ArmoredNetwork::getPacketId, ArmoredNetwork::getStreamCodec);

    public static void register()
    {
        int id = 0;
        addMsg(id++, ClientboundLaserExplodePacket.class, ClientboundLaserExplodePacket.STREAM_CODEC);
    }

    private static <T extends RootPacket> void addMsg(int id, Class<T> clazz, StreamCodec<RegistryFriendlyByteBuf, T> streamCodec)
    {
        TYPE_TO_ID.put(clazz, id);
        ID_TO_STREAM_CODEC.put(id, streamCodec);
    }

    public static int getPacketId(RootPacket pkt)
    {
        int id = TYPE_TO_ID.getOrDefault(pkt.getClass(), -1);
        if (id == -1)
        {
            throw new IllegalStateException("Attempted to serialize packet with illegal id: " + id);
        }
        else
        {
            return id;
        }
    }

    public static StreamCodec<RegistryFriendlyByteBuf, ? extends RootPacket> getStreamCodec(int id)
    {
        if(!ID_TO_STREAM_CODEC.containsKey(id))
        {
            throw new IllegalStateException("Attempted to deserialize packet with illegal id: " + id);
        }
        else
        {
            return ID_TO_STREAM_CODEC.get(id);
        }
    }
}
