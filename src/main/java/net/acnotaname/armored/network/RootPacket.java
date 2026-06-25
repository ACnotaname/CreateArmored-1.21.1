package net.acnotaname.armored.network;

import net.minecraft.network.PacketListener;
import net.minecraft.world.entity.player.Player;

import java.util.concurrent.Executor;

public interface RootPacket
{
    void handle(Executor executor, PacketListener packetListener, Player player);
}
