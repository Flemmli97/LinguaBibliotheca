package io.github.flemmli97.linguabib.network;

import io.github.flemmli97.linguabib.LinguaBib;
import io.github.flemmli97.linguabib.lang.LanguageWrapper;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

import java.util.HashMap;
import java.util.Map;

public class S2CLangData implements CustomPacketPayload {

    public static final Type<S2CLangData> TYPE = new Type<>(Identifier.fromNamespaceAndPath(LinguaBib.MODID, "s2c_language_data"));

    public static final StreamCodec<FriendlyByteBuf, S2CLangData> STREAM_CODEC = ByteBufCodecs.<FriendlyByteBuf, String, String, Map<String, String>>map(HashMap::new, ByteBufCodecs.STRING_UTF8, ByteBufCodecs.STRING_UTF8)
            .map(S2CLangData::new, pkt -> pkt.translation);

    private final Map<String, String> translation;

    public S2CLangData(Map<String, String> fallback, Map<String, String> language) {
        this.translation = new HashMap<>(language);
        fallback.forEach(this.translation::putIfAbsent);
    }

    private S2CLangData(Map<String, String> translation) {
        this.translation = translation;
    }

    public static void handle(S2CLangData pkt) {
        LanguageWrapper.updateServerLanguage(pkt.translation);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
