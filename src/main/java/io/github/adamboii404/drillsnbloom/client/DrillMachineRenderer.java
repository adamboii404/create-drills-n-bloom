package io.github.adamboii404.drillsnbloom.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.adamboii404.drillsnbloom.machine.DrillMachineBlock;
import io.github.adamboii404.drillsnbloom.machine.DrillMachineBlockEntity;
import io.github.adamboii404.drillsnbloom.machine.DrillMachineTier;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Procedural low-poly 3D boring assembly. Each tier gets different dimensions,
 * cutter geometry, number of heads, and animation speed.
 *
 * The models are assembled from rendered block-model parts, so all geometry is
 * real 3D Minecraft geometry with normal block lighting and resource textures.
 */
public final class DrillMachineRenderer implements BlockEntityRenderer<DrillMachineBlockEntity> {
    private final BlockRenderDispatcher blockRenderer;

    public DrillMachineRenderer(BlockEntityRendererProvider.Context context) {
        this.blockRenderer = context.getBlockRenderDispatcher();
    }

    @Override
    public void render(DrillMachineBlockEntity machine, float partialTick, PoseStack poseStack,
                       MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        Direction facing = machine.getBlockState().getValue(DrillMachineBlock.FACING);
        DrillMachineTier tier = ((DrillMachineBlock) machine.getBlockState().getBlock()).getTier();

        float yaw = switch (facing) {
            case SOUTH -> 180.0F;
            case EAST -> 90.0F;
            case WEST -> -90.0F;
            default -> 0.0F;
        };

        // A paused machine keeps its full 3D assembly visible but stops rotating.
        float spin = machine.isRunning()
                ? (machine.getClientAnimationTicks() + partialTick) * tier.rotationSpeed()
                : 0.0F;

        // Heavy bearing mount and rear drive spindle.
        renderBox(Blocks.POLISHED_BLACKSTONE.defaultBlockState(), yaw, spin * 0.12F,
                0.0F, 0.0F, -0.23F, 0.28F, 0.28F, 0.30F, 0.0F,
                poseStack, bufferSource, packedLight, packedOverlay);
        renderBox(Blocks.IRON_BLOCK.defaultBlockState(), yaw, spin,
                0.0F, 0.0F, -0.43F, 0.17F, 0.17F, 0.62F, 0.0F,
                poseStack, bufferSource, packedLight, packedOverlay);

        // Multi-head tiers receive a structural spider frame behind the cutters.
        if (tier.headCount() >= 3) {
            float spacing = tier.headSpacing();
            renderBox(Blocks.IRON_BLOCK.defaultBlockState(), yaw, 0.0F,
                    0.0F, 0.0F, -0.53F, spacing * 2.35F, 0.10F, 0.16F, 0.0F,
                    poseStack, bufferSource, packedLight, packedOverlay);
            renderBox(Blocks.IRON_BLOCK.defaultBlockState(), yaw, 0.0F,
                    0.0F, 0.0F, -0.53F, 0.10F, spacing * 2.35F, 0.16F, 0.0F,
                    poseStack, bufferSource, packedLight, packedOverlay);
        }

        float[][] heads = headOffsets(tier);
        for (int i = 0; i < heads.length; i++) {
            renderDrillHead(tier, yaw, spin, heads[i][0], heads[i][1],
                    poseStack, bufferSource, packedLight, packedOverlay);
        }

        // A broad armored crown makes the Netherite version read as a single
        // industrial multi-head machine rather than five unrelated drills.
        if (tier == DrillMachineTier.NETHERITE) {
            renderBox(Blocks.NETHERITE_BLOCK.defaultBlockState(), yaw, spin * 0.15F,
                    0.0F, 0.0F, -0.64F, 0.78F, 0.78F, 0.20F, 0.0F,
                    poseStack, bufferSource, packedLight, packedOverlay);
            renderBox(Blocks.POLISHED_BLACKSTONE.defaultBlockState(), yaw, spin * 0.15F,
                    0.0F, 0.0F, -0.76F, 0.62F, 0.62F, 0.09F, 0.0F,
                    poseStack, bufferSource, packedLight, packedOverlay);
        }
    }

    @Override
    public AABB getRenderBoundingBox(DrillMachineBlockEntity machine) {
        // The Netherite multi-head rig extends beyond the normal one-block AABB.
        return new AABB(machine.getBlockPos()).inflate(2.25D);
    }

    private void renderDrillHead(DrillMachineTier tier, float yaw, float spin,
                                 float headX, float headY, PoseStack poseStack,
                                 MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        float radius = tier.headRadius();
        float reach = tier.drillReach();

        // Axle extends from the machine housing to the spinning cutter.
        renderBox(Blocks.IRON_BLOCK.defaultBlockState(), yaw, spin,
                headX, headY, -0.49F - reach * 0.18F,
                radius * 0.78F, radius * 0.78F, reach * 0.66F, 0.0F,
                poseStack, bufferSource, packedLight, packedOverlay);

        // Rear drive collar and front armored cutter ring.
        renderBox(Blocks.CUT_COPPER.defaultBlockState(), yaw, spin,
                headX, headY, -0.73F - reach * 0.30F,
                radius * 1.70F, radius * 1.70F, 0.13F, 0.0F,
                poseStack, bufferSource, packedLight, packedOverlay);
        renderBox(cutterMetal(tier).defaultBlockState(), yaw, spin,
                headX, headY, -0.90F - reach * 0.43F,
                radius * 1.82F, radius * 1.82F, 0.17F, 0.0F,
                poseStack, bufferSource, packedLight, packedOverlay);

        // Tapered nose: three stepped 3D sections create a pointed boring tip.
        renderBox(Blocks.IRON_BLOCK.defaultBlockState(), yaw, spin,
                headX, headY, -1.00F - reach * 0.56F,
                radius * 1.30F, radius * 1.30F, 0.18F, 0.0F,
                poseStack, bufferSource, packedLight, packedOverlay);
        renderBox(Blocks.POLISHED_BLACKSTONE.defaultBlockState(), yaw, spin,
                headX, headY, -1.08F - reach * 0.66F,
                radius * 0.88F, radius * 0.88F, 0.16F, 0.0F,
                poseStack, bufferSource, packedLight, packedOverlay);
        renderBox(Blocks.IRON_BLOCK.defaultBlockState(), yaw, spin,
                headX, headY, -1.16F - reach * 0.75F,
                radius * 0.42F, radius * 0.42F, 0.12F, 0.0F,
                poseStack, bufferSource, packedLight, packedOverlay);

        // Individual radial cutter teeth. More advanced tiers have more blades.
        for (int blade = 0; blade < tier.bladeCount(); blade++) {
            float angle = 360.0F * blade / tier.bladeCount();
            float toothLength = radius * 1.55F;
            renderBox(Blocks.CUT_COPPER.defaultBlockState(), yaw, spin,
                    headX, headY, -0.94F - reach * 0.48F,
                    radius * 0.34F, toothLength, 0.075F, angle,
                    poseStack, bufferSource, packedLight, packedOverlay);
            renderBox(Blocks.IRON_BLOCK.defaultBlockState(), yaw, spin,
                    headX, headY, -1.02F - reach * 0.59F,
                    radius * 0.22F, toothLength * 0.82F, 0.055F, angle + 12.0F,
                    poseStack, bufferSource, packedLight, packedOverlay);
        }

        // Raised side lugs give each bit a recognisable industrial profile.
        for (int side = 0; side < 2; side++) {
            float angle = side * 180.0F + 45.0F;
            renderBox(Blocks.POLISHED_BLACKSTONE.defaultBlockState(), yaw, spin,
                    headX, headY, -0.83F - reach * 0.42F,
                    radius * 0.48F, radius * 0.48F, 0.12F, angle,
                    poseStack, bufferSource, packedLight, packedOverlay);
        }
    }

    private net.minecraft.world.level.block.Block cutterMetal(DrillMachineTier tier) {
        return switch (tier) {
            case COPPER -> Blocks.CUT_COPPER;
            case IRON -> Blocks.IRON_BLOCK;
            case DIAMOND -> Blocks.QUARTZ_BLOCK;
            case NETHERITE -> Blocks.NETHERITE_BLOCK;
        };
    }

    private float[][] headOffsets(DrillMachineTier tier) {
        float spacing = tier.headSpacing();
        return switch (tier.headCount()) {
            case 1 -> new float[][] {{0.0F, 0.0F}};
            case 3 -> new float[][] {
                    {0.0F, spacing * 0.62F},
                    {-spacing * 0.54F, -spacing * 0.31F},
                    {spacing * 0.54F, -spacing * 0.31F}
            };
            default -> new float[][] {
                    {0.0F, 0.0F},
                    {0.0F, spacing},
                    {0.0F, -spacing},
                    {spacing, 0.0F},
                    {-spacing, 0.0F}
            };
        };
    }

    /**
     * Render a scaled block-model primitive in the drill's local coordinate
     * system. The model's local negative Z axis points forward from the machine.
     */
    private void renderBox(BlockState state, float yaw, float spin,
                           float headX, float headY, float centerZ,
                           float width, float height, float length, float bladeAngle,
                           PoseStack poseStack, MultiBufferSource bufferSource,
                           int packedLight, int packedOverlay) {
        poseStack.pushPose();
        poseStack.translate(0.5D, 0.5D, 0.5D);
        poseStack.mulPose(Axis.YP.rotationDegrees(yaw));
        poseStack.translate(headX, headY, 0.0D);
        poseStack.mulPose(Axis.ZP.rotation(spin));
        poseStack.translate(0.0D, 0.0D, centerZ);
        poseStack.mulPose(Axis.ZP.rotationDegrees(bladeAngle));
        poseStack.scale(width, height, length);
        poseStack.translate(-0.5D, -0.5D, -0.5D);
        blockRenderer.renderSingleBlock(state, poseStack, bufferSource, packedLight, packedOverlay);
        poseStack.popPose();
    }
}
