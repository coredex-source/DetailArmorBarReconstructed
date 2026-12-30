package com.redlimerl.detailab.api.render;

import com.mojang.serialization.Codec;
import net.minecraft.util.ExtraCodecs;
import java.util.List;

/**
 * @deprecated This is part of the v1 API, which will be removed in 6.0.0. Icons can be added with JSON files instead.
 */
@Deprecated(since = "5.5.0", forRemoval = true)
@SuppressWarnings("removal")
public class TextureOffset {
    public static final Codec<TextureOffset> CODEC = ExtraCodecs.NON_NEGATIVE_INT.listOf(2, 2)
            .xmap(ints -> new TextureOffset(ints.get(0), ints.get(1)),
                    texoff -> List.of(texoff.x, texoff.y)
            );

    public final int x;
    public final int y;

    public TextureOffset(int x, int y) {
        this.x = x;
        this.y = y;
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof TextureOffset offset && offset.x == x && offset.y == y;
    }

    @Override
    public int hashCode() {
        return 31 * x + y;
    }
}
