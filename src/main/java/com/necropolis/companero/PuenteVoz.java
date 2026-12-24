package com.necropolis.companero;

import de.maxhenkel.voicechat.api.VoicechatPlugin;
import de.maxhenkel.voicechat.api.VoicechatApi;
import de.maxhenkel.voicechat.api.VoicechatServerApi;
import de.maxhenkel.voicechat.api.audiochannel.AudioPlayer;
import de.maxhenkel.voicechat.api.audiochannel.EntityAudioChannel;
import java.util.UUID;

/** Solo se carga si Simple Voice Chat está instalado: la voz sale desde el compañero. */
public class PuenteVoz implements VoicechatPlugin {
    private static VoicechatApi api;

    @Override
    public String getPluginId() {
        return Companero.ID;
    }

    @Override
    public void initialize(VoicechatApi nueva) {
        api = nueva;
    }

    static boolean hablar(Superviviente compa, byte[] pcm24k) {
        if (!(api instanceof VoicechatServerApi servidor)) return false;
        EntityAudioChannel canal = servidor.createEntityAudioChannel(UUID.randomUUID(), servidor.fromEntity(compa));
        if (canal == null) return false;
        canal.setDistance(32.0f);
        short[] salida = new short[pcm24k.length / 2 * 2];
        for (int i = 0; i < pcm24k.length / 2; i++) {
            short muestra = (short) ((pcm24k[i * 2] & 0xff) | (pcm24k[i * 2 + 1] << 8));
            salida[i * 2] = muestra;
            salida[i * 2 + 1] = muestra;
        }
        AudioPlayer reproductor = servidor.createAudioPlayer(canal, servidor.createEncoder(), salida);
        reproductor.startPlaying();
        return true;
    }
}
