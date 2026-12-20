package io.github.adamboii404.drillsnbloom.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.adamboii404.drillsnbloom.machine.DrillMachineBlock;
import io.github.adamboii404.drillsnbloom.machine.DrillMachineBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Adds a rotating, stepped steel drill shaft to the machine's front face.
 * The housing is a baked low-poly model; these parts rotate every client frame.
 */
public final class DrillMachineRenderer implements BlockEntityRenderer<DrillMachineBlockEntity> {
    private final BlockRenderDispatcher blockRenderer;

    public DrillMachineRenderer(BlockEntityRendererProvider.Context context) {
        this.blockRenderer = context.getBlockRenderDispatcher();
    }

    @Override
    public void render(DrillMachineBlockEntity machine, float partialTick, PoseStack poseStack,
                       MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        if (!machine.isRunning()) {
            return;
        }

        Direction facing = machine.getBlockState().getValue(DrillMachineBlock.FACING);
        float yaw = switch (facing) {
            case SOUTH -> 180.0F;
            case EAST -> 90.0F;
            case WEST -> -90.0F;
            default -> 0.0F;
        };
        float spin = (machine.getClientAnimationTicks() + partialTick) * 0.24F;

        // Long central steel shaft.
        renderAxle(Blocks.IRON_BLOCK.defaultBlockState(), -0.38F, 0.88F, 0.18F,
                yaw, spin, poseStack, bufferSource, packedLight, packedOverlay);

        // Thick rotating collar attached to the housing.
        renderAxle(Blocks.CUT_COPPER.defaultBlockState(), -0.48F, 0.15F, 0.30F,
                yaw, spin, poseStack, bufferSource, packedLight, packedOverlay);

        // Three stepped sections give the end of the shaft a drill-bit profile.
        renderAxle(Blocks.IRON_BLOCK.defaultBlockState(), -0.82F, 0.20F, 0.26F,
                yaw, spin, poseStack, bufferSource, packedLight, packedOverlay);
        renderAxle(Blocks.CUT_COPPER.defaultBlockState(), -0.96F, 0.14F, 0.19F,
                yaw, spin, poseStack, bufferSource, packedLight, packedOverlay);
        renderAxle(Blocks.IRON_BLOCK.defaultBlockState(), -1.08F, 0.12F, 0.12F,
                yaw, spin, poseStack, bufferSource, packedLight, packedOverlay);
    }

    private void renderAxle(BlockState state, float centerZ, float length, float width,
                            float yaw, float spin, PoseStack poseStack,
                            MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        poseStack.pushPose();
        poseStack.translate(0.5D, 0.5D, 0.5D);
        poseStack.mulPose(Axis.YP.rotationDegrees(yaw));
        poseStack.mulPose(Axis.ZP.rotation(spin));
        poseStack.translate(0.0D, 0.0D, centerZ);
        poseStack.scale(width, width, length);
        poseStack.translate(-0.5D, -0.5D, -0.5D);
        blockRenderer.renderSingleBlock(state, poseStack, bufferSource, packedLight, packedOverlay);
        poseStack.popPose();
    }
}
