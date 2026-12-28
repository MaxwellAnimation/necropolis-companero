package com.necropolis.mundo;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/** Lo que el servidor le cuenta al cliente para dibujar la barra de sed. -1 = no mostrarla. */
public record Sed(int valor, int energia) implements CustomPacketPayload {
    public static final Type<Sed> TIPO = new Type<>(Identifier.fromNamespaceAndPath("necropolis", "sed"));
    public static final StreamCodec<RegistryFriendlyByteBuf, Sed> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Sed::valor, ByteBufCodecs.VAR_INT, Sed::energia, Sed::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TIPO;
    }
}
