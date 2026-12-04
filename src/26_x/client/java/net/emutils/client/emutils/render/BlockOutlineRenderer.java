package net.emutils.client.emutils.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayList;
import java.util.List;
import net.emutils.client.EMUtilsClient;
import net.emutils.client.emutils.config.EMUtilsConfig;
import net.emutils.client.versioned.VersionedLevelRender;
import net.emutils.client.versioned.VersionedRenderTypes;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import org.joml.Vector3f;

/**
 * Block Outline (#289): replaces vanilla's thin black outline around the block you look at with one in
 * your own color, opacity and thickness, and can shade the block's faces too. It hooks Fabric's
 * before-block-outline event, so it outlines the same block and shape vanilla would, and skips vanilla's.
 * <p>
 * The edges are drawn as quads facing the camera rather than as lines: with a shader pack on, Iris draws
 * every line one pixel wide, which would lose the thickness. Each edge's quad is as wide, in pixels, as
 * Outline Thickness, and is pulled a little toward the camera so the block's own faces don't cover half of it.
 */
public final class BlockOutlineRenderer {
	/** How far the fill sits outside the block's faces, so it doesn't flicker against them. */
	private static final double FILL_INSET = 0.002;
	/** The window width vanilla's line width is made for; wider windows get thicker lines, as vanilla's do. */
	private static final float LINE_WIDTH_WINDOW = 1920.0F;
	/** Full-bright light, for render types that use the lightmap, so it leaves the colors unchanged. */
	private static final int FULL_BRIGHT = 0xF000F0;
	private static final List<double[]> EDGES = new ArrayList<>();
	private static int drawn;

	private BlockOutlineRenderer() {
	}

	public static void register() {
		VersionedLevelRender.beforeBlockOutline(BlockOutlineRenderer::render);
	}

	/** How many outlines were drawn, for UI snapshot checks. */
	public static int drawnForSnapshot() {
		return drawn;
	}

	/** Draws the outline, and returns false to skip vanilla's, or true to leave vanilla's when this is off. */
	private static boolean render(LevelDraw context, BlockOutlineTarget target) {
		EMUtilsConfig config = EMUtilsClient.config();
		if (config == null || !config.blockOutline() || target.shape().isEmpty()) {
			return true;
		}
		CameraRenderState camera = context.levelState().cameraRenderState;
		BlockPos pos = target.pos();
		double offsetX = pos.getX() - camera.pos.x;
		double offsetY = pos.getY() - camera.pos.y;
		double offsetZ = pos.getZ() - camera.pos.z;
		int fillAlpha = Math.round(config.blockOutlineFillOpacity() * 2.55F);
		int fillColor = config.blockOutlineFill() && fillAlpha > 0 ? (fillAlpha << 24) | (config.blockOutlineFillColor() & 0xFFFFFF) : 0;
		List<AABB> boxes = fillColor == 0 ? List.of() : target.shape().toAabbs();
		int lineAlpha = Math.round(config.blockOutlineOpacity() * 2.55F);
		int lineColor = lineAlpha > 0 ? (lineAlpha << 24) | (config.blockOutlineColor() & 0xFFFFFF) : 0;
		EDGES.clear();
		if (lineColor != 0) {
			target.shape().forAllEdges((x1, y1, z1, x2, y2, z2) -> EDGES.add(new double[] {
				x1 + offsetX, y1 + offsetY, z1 + offsetZ, x2 + offsetX, y2 + offsetY, z2 + offsetZ
			}));
		}
		List<double[]> edges = List.copyOf(EDGES);
		float pixelSize = pixelSize();
		float halfWidth = config.blockOutlineThickness() * lineWidthScale() * 0.5F;
		PoseStack matrices = context.poseStack();
		context.submitCustomGeometry(matrices, VersionedRenderTypes.blockOutlineQuads(), (pose, buffer) -> {
			for (AABB box : boxes) {
				fill(pose, buffer, box.inflate(FILL_INSET).move(offsetX, offsetY, offsetZ), fillColor);
			}
			for (double[] edge : edges) {
				edge(pose, buffer, edge, halfWidth * pixelSize, lineColor);
			}
		});
		drawn++;
		return false;
	}

	/** Thicker lines in bigger windows, like vanilla's outline, so the thickness looks the same at any size. */
	private static float lineWidthScale() {
		int windowWidth = Minecraft.getInstance().getWindow().getWidth();
		return Math.max(1.0F, windowWidth / LINE_WIDTH_WINDOW);
	}

	/** How wide one pixel of the window is, in blocks, one block away from the camera. */
	private static float pixelSize() {
		Minecraft client = Minecraft.getInstance();
		double fov = Math.toRadians(client.options.fov().get());
		int windowHeight = Math.max(1, client.getWindow().getHeight());
		return (float) (2.0 * Math.tan(fov / 2.0) / windowHeight);
	}

	/**
	 * One edge, from camera-relative {@code edge[0..2]} to {@code edge[3..5]}, as a quad facing the camera,
	 * {@code halfWidth} pixels wide on each side (in blocks per block of distance). Its ends reach past the
	 * corners by as much, so neighboring edges meet without notches.
	 */
	private static void edge(PoseStack.Pose pose, VertexConsumer buffer, double[] edge, float halfWidth, int color) {
		Vector3f a = new Vector3f((float) edge[0], (float) edge[1], (float) edge[2]);
		Vector3f b = new Vector3f((float) edge[3], (float) edge[4], (float) edge[5]);
		Vector3f direction = new Vector3f(b).sub(a);
		if (direction.lengthSquared() < 1.0E-8F) {
			return;
		}
		direction.normalize();
		float widthA = halfWidth * a.length();
		float widthB = halfWidth * b.length();
		a.fma(-widthA, direction);
		b.fma(widthB, direction);
		Vector3f sideA = new Vector3f(direction).cross(a);
		Vector3f sideB = new Vector3f(direction).cross(b);
		if (sideA.lengthSquared() < 1.0E-8F || sideB.lengthSquared() < 1.0E-8F) {
			return;
		}
		sideA.normalize(widthA);
		sideB.normalize(widthB);
		// Toward the camera along the view ray: the same place on screen, but in front of the block's faces.
		towardCamera(a, widthA * 2.0F + 0.002F);
		towardCamera(b, widthB * 2.0F + 0.002F);
		quad(pose, buffer, color,
			new Vector3f(a).sub(sideA), new Vector3f(a).add(sideA),
			new Vector3f(b).add(sideB), new Vector3f(b).sub(sideB));
	}

	private static void towardCamera(Vector3f point, float distance) {
		float length = point.length();
		if (length > distance * 2.0F) {
			point.mul(1.0F - distance / length);
		}
	}

	/** The six faces of {@code box}, already relative to the camera. */
	private static void fill(PoseStack.Pose pose, VertexConsumer buffer, AABB box, int color) {
		float x1 = (float) box.minX;
		float y1 = (float) box.minY;
		float z1 = (float) box.minZ;
		float x2 = (float) box.maxX;
		float y2 = (float) box.maxY;
		float z2 = (float) box.maxZ;
		quad(pose, buffer, color, new Vector3f(x1, y1, z1), new Vector3f(x2, y1, z1), new Vector3f(x2, y1, z2), new Vector3f(x1, y1, z2));
		quad(pose, buffer, color, new Vector3f(x1, y2, z1), new Vector3f(x2, y2, z1), new Vector3f(x2, y2, z2), new Vector3f(x1, y2, z2));
		quad(pose, buffer, color, new Vector3f(x1, y1, z1), new Vector3f(x2, y1, z1), new Vector3f(x2, y2, z1), new Vector3f(x1, y2, z1));
		quad(pose, buffer, color, new Vector3f(x1, y1, z2), new Vector3f(x2, y1, z2), new Vector3f(x2, y2, z2), new Vector3f(x1, y2, z2));
		quad(pose, buffer, color, new Vector3f(x1, y1, z1), new Vector3f(x1, y1, z2), new Vector3f(x1, y2, z2), new Vector3f(x1, y2, z1));
		quad(pose, buffer, color, new Vector3f(x2, y1, z1), new Vector3f(x2, y1, z2), new Vector3f(x2, y2, z2), new Vector3f(x2, y2, z1));
	}

	/**
	 * A quad, wound so it faces the camera at the origin: the render types some versions use cull back faces,
	 * so the far faces of the fill still show through the near ones, the same on every version.
	 */
	private static void quad(PoseStack.Pose pose, VertexConsumer buffer, int color, Vector3f a, Vector3f b, Vector3f c, Vector3f d) {
		Vector3f normal = new Vector3f(b).sub(a).cross(new Vector3f(c).sub(a));
		if (normal.dot(a) > 0.0F) {
			Vector3f swap = b;
			b = d;
			d = swap;
		}
		vertex(pose, buffer, a, color);
		vertex(pose, buffer, b, color);
		vertex(pose, buffer, c, color);
		vertex(pose, buffer, d, color);
	}

	private static void vertex(PoseStack.Pose pose, VertexConsumer buffer, Vector3f at, int color) {
		buffer.addVertex(pose, at.x, at.y, at.z).setColor(color).setLight(FULL_BRIGHT);
	}
}
