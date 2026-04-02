package dev.tizu.squarehexxy;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

import at.petrak.hexcasting.api.casting.math.HexCoord;
import at.petrak.hexcasting.api.utils.HexUtils;
import net.minecraft.util.math.Vec2f;

@Mixin(HexUtils.class)
public class HexUtilsMixin {

	@Overwrite
	public static Vec2f coordToPx(HexCoord coord, float size, Vec2f offset) {
		return new Vec2f(coord.getQ(), coord.getR()).multiply(size).add(offset);
	}

	@Overwrite
	public static HexCoord pxToCoord(Vec2f px, float size, Vec2f offset) {
		Vec2f p = px.add(offset.negate()).multiply(1f / size);
		return new HexCoord(Math.round(p.x), Math.round(p.y));
	}
}
