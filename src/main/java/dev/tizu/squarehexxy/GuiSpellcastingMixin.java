package dev.tizu.squarehexxy;

import static at.petrak.hexcasting.client.render.RenderLib.drawSpot;

import java.lang.reflect.Field;

import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Redirect;

import at.petrak.hexcasting.api.casting.math.HexCoord;
import at.petrak.hexcasting.client.gui.GuiSpellcasting;
import net.minecraft.util.math.Vec2f;

@Mixin(GuiSpellcasting.class)
public abstract class GuiSpellcastingMixin {

	private static Field drawStateField;

	static {
		try {
			drawStateField = GuiSpellcasting.class.getDeclaredField(
				"drawState"
			);
			drawStateField.setAccessible(true);
		} catch (Exception ignored) {}
	}

	@Redirect(
		method = "render",
		at = @At(
			value = "INVOKE",
			target = "Lat/petrak/hexcasting/client/render/RenderLib;drawSpot(Lorg/joml/Matrix4f;Lnet/minecraft/util/math/Vec2f;FFFFF)V"
		)
	)
	private void hideInvalidDots(
		Matrix4f mat,
		Vec2f point,
		float radius,
		float r,
		float g,
		float b,
		float a
	) {
		GuiSpellcasting self = (GuiSpellcasting) (Object) this;
		HexCoord anchor = null;
		try {
			Object state = drawStateField.get(self);
			if (state != null) {
				// dear god what have i done
				String name = state.getClass().getSimpleName();
				if (name.equals("JustStarted")) {
					Field f = state.getClass().getDeclaredField("start");
					f.setAccessible(true);
					anchor = (HexCoord) f.get(state);
				} else if (name.equals("Drawing")) {
					Field f = state.getClass().getDeclaredField("current");
					f.setAccessible(true);
					anchor = (HexCoord) f.get(state);
				}
			}
		} catch (Exception ignored) {}

		if (anchor != null) {
			HexCoord coord = self.pxToCoord(point);
			int dq = coord.getQ() - anchor.getQ();
			int dr = coord.getR() - anchor.getR();
			// disallows dq 1 && dr 1 as well as dq -1 && dr -1
			if (dq == dr && Math.abs(dr) == 1) a *= 0.25f;
		}

		drawSpot(mat, point, radius, r, g, b, a);
	}

	@ModifyVariable(
		remap = false,
		method = "drawMove",
		at = @At(value = "STORE"),
		name = "angle"
	)
	private float remapAngle(float angle) {
		float degrees = (float) Math.toDegrees(angle) % 360;
		if (degrees < 0) degrees += 360;

		// square -> hex mapping
		float[][] mapping = {
			{ 0, 0 }, // E
			{ 90, 60 }, // SE
			{ 135, 120 }, // SW
			{ 180, 180 }, // W
			{ 270, 240 }, // NW
			{ 315, 300 }, // NE
			{ 360, 0 }, // E (again, too lazy to do it properly)
		};

		int closest = 0;
		float minDist = Math.abs(degrees - mapping[0][0]);
		for (int i = 1; i < mapping.length; i++) {
			float dist = Math.abs(degrees - mapping[i][0]);
			if (dist < minDist) {
				minDist = dist;
				closest = i;
			}
		}

		return (float) Math.toRadians(mapping[closest][1]);
	}
}
