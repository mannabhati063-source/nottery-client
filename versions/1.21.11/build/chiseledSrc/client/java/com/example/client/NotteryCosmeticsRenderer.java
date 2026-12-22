package com.example.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import org.joml.Matrix4f;
//? if >=1.21.11 {
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
//?} else {
/*import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.entity.player.Player;
*///?}

public class NotteryCosmeticsRenderer {
	//? if >=1.21.11 {
	public static void renderAll(AvatarRenderState state, PoseStack poseStack, SubmitNodeCollector collector) {
		if (!NOtteryClientClient.cosmeticHalo && !NOtteryClientClient.cosmeticCape && !NOtteryClientClient.cosmeticWings) return;
		int primary = NOtteryClientClient.getPrimaryColor();
		int secondary = NOtteryClientClient.getSecondaryColor();
		float time = (System.currentTimeMillis() % 100000L) / 1000.0f;
		boolean sneaking = state.isCrouching;
		collector.submitCustomGeometry(poseStack, RenderTypes.debugQuads(), (pose, vc) -> {
			Matrix4f m = pose.pose();
			renderGeometry(vc, m, primary, secondary, time, sneaking, 0.0);
		});
	}
	//?} else {
	/*public static void renderAll(Player player, PoseStack poseStack, MultiBufferSource bufferSource) {
		Minecraft mc = Minecraft.getInstance();
		if (player == mc.player && mc.options.getCameraType().isFirstPerson()) return;
		if (!NOtteryClientClient.cosmeticHalo && !NOtteryClientClient.cosmeticCape && !NOtteryClientClient.cosmeticWings) return;
		int primary = NOtteryClientClient.getPrimaryColor();
		int secondary = NOtteryClientClient.getSecondaryColor();
		float time = (System.currentTimeMillis() % 100000L) / 1000.0f;
		boolean sneaking = player.isCrouching();
		VertexConsumer vc = bufferSource.getBuffer(RenderType.debugQuads());
		renderGeometry(vc, poseStack.last().pose(), primary, secondary, time, sneaking, player.getDeltaMovement().horizontalDistance());
	}
	*///?}

	private static void renderGeometry(VertexConsumer vc, Matrix4f base, int primary, int secondary, float time, boolean sneaking, double speed) {
		if (NOtteryClientClient.cosmeticHalo) {
			Matrix4f m = new Matrix4f(base).translate(0.0f, (sneaking ? 1.58f : 1.92f) + (float) Math.sin(time * 3.0f) * 0.03f, 0.0f).rotateY((float) Math.toRadians(time * 60.0f));
			float rOut = 0.24f, rIn = 0.17f, thick = 0.025f;
			drawBox(vc, m, -rOut, 0, -rOut, rOut, thick, -rIn, secondary);
			drawBox(vc, m, -rOut, 0, rIn, rOut, thick, rOut, secondary);
			drawBox(vc, m, -rOut, 0, -rIn, -rIn, thick, rIn, primary);
			drawBox(vc, m, rIn, 0, -rIn, rOut, thick, rIn, primary);
		}
		if (NOtteryClientClient.cosmeticCape) {
			float sway = 14.0f + (float) Math.min(50.0, speed * 180.0) + (float) Math.sin(time * 4.0f) * 3.0f + (sneaking ? 22.0f : 0.0f);
			Matrix4f m = new Matrix4f(base).translate(0.0f, sneaking ? 1.22f : 1.44f, -0.15f).rotateX((float) Math.toRadians(-sway));
			drawBox(vc, m, -0.26f, -0.88f, -0.02f, 0.26f, 0.0f, 0.0f, primary);
			drawBox(vc, m, -0.28f, -0.90f, -0.025f, -0.24f, 0.0f, 0.005f, secondary);
			drawBox(vc, m, 0.24f, -0.90f, -0.025f, 0.28f, 0.0f, 0.005f, secondary);
			drawBox(vc, m, -0.28f, -0.92f, -0.025f, 0.28f, -0.87f, 0.005f, secondary);
		}
		if (NOtteryClientClient.cosmeticWings) {
			float flap = 25.0f + (float) Math.sin(time * 5.0f) * 14.0f;
			float wingY = sneaking ? 1.15f : 1.38f;
			Matrix4f mL = new Matrix4f(base).translate(-0.08f, wingY, -0.14f);
			if (sneaking) mL.rotateX((float) Math.toRadians(-25.0f));
			mL.rotateY((float) Math.toRadians(flap));
			drawBox(vc, mL, -0.78f, -0.28f, -0.01f, 0.0f, 0.22f, 0.01f, primary);
			drawBox(vc, mL, -0.82f, 0.16f, -0.015f, 0.0f, 0.24f, 0.015f, secondary);

			Matrix4f mR = new Matrix4f(base).translate(0.08f, wingY, -0.14f);
			if (sneaking) mR.rotateX((float) Math.toRadians(-25.0f));
			mR.rotateY((float) Math.toRadians(-flap));
			drawBox(vc, mR, 0.0f, -0.28f, -0.01f, 0.78f, 0.22f, 0.01f, primary);
			drawBox(vc, mR, 0.0f, 0.16f, -0.015f, 0.82f, 0.24f, 0.015f, secondary);
		}
	}

	private static void drawBox(VertexConsumer vc, Matrix4f m, float x1, float y1, float z1, float x2, float y2, float z2, int argb) {
		float a = ((argb >> 24) & 0xFF) / 255.0f, r = ((argb >> 16) & 0xFF) / 255.0f, g = ((argb >> 8) & 0xFF) / 255.0f, b = (argb & 0xFF) / 255.0f;
		quad(vc, m, x1, y1, z2, x2, y1, z2, x2, y2, z2, x1, y2, z2, r, g, b, a);
		quad(vc, m, x2, y1, z1, x1, y1, z1, x1, y2, z1, x2, y2, z1, r, g, b, a);
		quad(vc, m, x1, y2, z2, x2, y2, z2, x2, y2, z1, x1, y2, z1, r, g, b, a);
		quad(vc, m, x1, y1, z1, x2, y1, z1, x2, y1, z2, x1, y1, z2, r, g, b, a);
		quad(vc, m, x1, y1, z1, x1, y1, z2, x1, y2, z2, x1, y2, z1, r, g, b, a);
		quad(vc, m, x2, y1, z2, x2, y1, z1, x2, y2, z1, x2, y2, z2, r, g, b, a);
	}

	private static void quad(VertexConsumer vc, Matrix4f m, float x1, float y1, float z1, float x2, float y2, float z2, float x3, float y3, float z3, float x4, float y4, float z4, float r, float g, float b, float a) {
		//? if >=1.21.1 {
		vc.addVertex(m, x1, y1, z1).setColor(r, g, b, a);
		vc.addVertex(m, x2, y2, z2).setColor(r, g, b, a);
		vc.addVertex(m, x3, y3, z3).setColor(r, g, b, a);
		vc.addVertex(m, x4, y4, z4).setColor(r, g, b, a);
		//?} else {
		/*vc.vertex(m, x1, y1, z1).color(r, g, b, a).endVertex();
		vc.vertex(m, x2, y2, z2).color(r, g, b, a).endVertex();
		vc.vertex(m, x3, y3, z3).color(r, g, b, a).endVertex();
		vc.vertex(m, x4, y4, z4).color(r, g, b, a).endVertex();*/
		//?}
	}
}
