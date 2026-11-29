package erebus.network.data;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record GliderData(boolean powered) {
    public static final GliderData EMPTY = new GliderData(false);

    public static final StreamCodec<ByteBuf, GliderData> STREAM_CODEC =
            ByteBufCodecs.BOOL.map(GliderData::new, GliderData::powered);
}
