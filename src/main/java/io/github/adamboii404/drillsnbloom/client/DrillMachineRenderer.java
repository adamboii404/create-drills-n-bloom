package io.github.adamboii404.drillsnbloom.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.adamboii404.drillsnbloom.machine.DrillMachineBlock;
import io.github.adamboii404.drillsnbloom.machine.DrillMachineBlockEntity;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Draws a rotating steel drill shaft and stepped drill bit in front of the
 * machine housing. The shaft spins around its own axis while the machine runs.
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

        poseStack.pushPose();
        poseStack.translate(0.5D, 0.5D, 0.5D);
        poseStack.mulPose(Axis.YP.rotationDegrees(yaw));
        poseStack.translate(0.0D, 0.0D, -0.5D);
        poseStack.mulPose(Axis.ZP.rotation(spin));
        poseStack.translate(-0.5D, -0.5D, -0.5D);
        poseStack.scale(0.19F, 0.19F, 0.88F);
        renderBlock(Blocks.IRON_BLOCK.defaultBlockState(), poseStack, bufferSource, packedLight, packedOverlay);
        poseStack.popPose();

        // Broad rotating collar at the base of the shaft.
        poseStack.pushPose();
        poseStack.translate(0.5D, 0.5D, 0.5D);
        poseStack.mulPose(Axis.YP.rotationDegrees(yaw));
        poseStack.translate(0.0D, 0.0D, -0.20D);
        poseStack.mulPose(Axis.ZP.rotation(spin));
        poseStack.translate(-0.5D, -0.5D, -0.5D);
        poseStack.scale(0.30F, 0.30F, 0.16F);
        renderBlock(Blocks.CUT_COPPER.defaultBlockState(), poseStack, bufferSource, packedLight, packedOverlay);
        poseStack.popPose();

        // Tapered-looking bit made from progressively smaller rotating metal sections.
        poseStack.pushPose();
        poseStack.translate(0.5D, 0.5D, 0.5D);
        poseStack.mulPose(Axis.YP.rotationDegrees(yaw));
        poseStack.translate(0.0D, 0.0D, -0.94D);
        poseStack.mulPose(Axis.ZP.rotation(spin));
        poseStack.translate(-0.5D, -0.5D, -0.5D);
        poseStack.scale(0.31F, 0.31F, 0.22F);
        renderBlock(Blocks.IRON_BLOCK.defaultBlockState(), poseStack, bufferSource, packedLight, packedOverlay);
        poseStack.popPose();

        poseStack.pushPose();
        poseStack.translate(0.5D, 0.5D, 0.5D);
        poseStack.mulPose(Axis.YP.rotationDegrees(yaw));
        poseStack.translate(0.0D, 0.0D, -1.10D);
        poseStack.mulPose(Axis.ZP.rotation(spin));
        poseStack.translate(-0.5D, -0.5D, -0.5D);
        poseStack.scale(0.18F, 0.18F, 0.18F);
        renderBlock(Blocks.IRON_BLOCK.defaultBlockState(), poseStack, bufferSource, packedLight, packedOverlay);
        poseStack.popPose();
    }

    private void renderBlock(BlockState state, PoseStack poseStack, MultiBufferSource bufferSource,
                             int packedLight, int packedOverlay) {
        blockRenderer.renderSingleBlock(state, poseStack, bufferSource, packedLight, packedOverlay);
    }
}
