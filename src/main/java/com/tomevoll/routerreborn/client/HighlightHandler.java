package com.tomevoll.routerreborn.client;

import java.util.ArrayList;
import java.util.List;

import com.tomevoll.routerreborn.items.tool.SuperPickaxe;
import com.tomevoll.routerreborn.tileentity.TileEntityBarrel;
import com.tomevoll.routerreborn.util.ItemNbt;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.ARGB;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.client.event.RenderHighlightEvent;

/**
 * Replaces the old world/Rendering class (an auto-registered event subscriber in 1.16):
 * <ul>
 * <li>the barrel you look at shows its item name/count (with "alternative rendering", text fades out otherwise),</li>
 * <li>the super pickaxe outlines every block its 3x3/5x5 mode will break.</li>
 * </ul>
 */
public final class HighlightHandler {
	private HighlightHandler() {
	}

	private record Outline(BlockPos pos, VoxelShape shape) {
	}

	public static void onHighlightBlock(RenderHighlightEvent.Block event) {
		final Minecraft mc = Minecraft.getInstance();
		final ClientLevel level = mc.level;
		if (level == null || mc.player == null)
			return;
		final BlockPos pos = event.getTarget().getBlockPos();

		if (level.getBlockEntity(pos) instanceof TileEntityBarrel barrel)
			barrel.setTextAlpha(1.0f);

		final ItemStack held = mc.player.getMainHandItem();
		if (!(held.getItem() instanceof SuperPickaxe))
			return;
		final int mode = mc.player.isShiftKeyDown() ? 0 : ItemNbt.getOrEmpty(held).getIntOr("mode", 0);
		final BlockState target = level.getBlockState(pos);
		if (mode <= 0 || target.isAir() || target.getDestroySpeed(level, pos) <= 0)
			return; // vanilla single-block outline

		final Direction side = event.getTarget().getDirection();
		int xr = mode, yr = mode, zr = 0;
		switch (side) {
		case DOWN, UP -> {
			yr = 0;
			zr = mode;
		}
		case WEST, EAST -> {
			xr = 0;
			zr = mode;
		}
		default -> {
		}
		}

		final List<Outline> outlines = new ArrayList<>();
		for (final BlockPos p : BlockPos.betweenClosed(pos.offset(-xr, -yr, -zr), pos.offset(xr, yr, zr))) {
			final BlockState s = level.getBlockState(p);
			if (s.isAir() || s.getDestroySpeed(level, p) < 0)
				continue;
			final VoxelShape shape = s.getShape(level, p);
			if (!shape.isEmpty())
				outlines.add(new Outline(p.immutable(), shape));
		}
		final float width = mc.gameRenderer.gameRenderState().windowRenderState.appropriateLineWidth;

		event.setCustomRenderer((collector, poseStack, state) -> {
			final Vec3 cam = state.cameraRenderState.pos;
			for (final Outline o : outlines) {
				poseStack.pushPose();
				poseStack.translate(o.pos.getX() - cam.x, o.pos.getY() - cam.y, o.pos.getZ() - cam.z);
				collector.submitShapeOutline(poseStack, o.shape, RenderTypes.linesTranslucent(), ARGB.black(102), width, false);
				poseStack.popPose();
			}
		});
	}
}
