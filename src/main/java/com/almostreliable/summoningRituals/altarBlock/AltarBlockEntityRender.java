package com.almostreliable.summoningRituals.altarBlock;

import com.almostreliable.summoningRituals.utils.MathUtils;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class AltarBlockEntityRender implements BlockEntityRenderer<AltarBlockEntity> {
    private static final int MAX_RENDER_DISTANCE = 32;
    private static final int MAX_ITEM_HEIGHT = 2;
    private static final int MAX_RESET = 60;
    private static final float MAX_PROGRESS_HEIGHT = 2.5f;
    private static final float HALF = .5f;
    private static final float ITEM_OFFSET = 1.5f;

    private final Minecraft mc;
    private final ItemRenderer itemRenderer;

    private float resetTimer;
    private double oldCircleOffset;

    public AltarBlockEntityRender(BlockEntityRendererProvider.Context context) {
        itemRenderer = context.getItemRenderer();
        mc = Minecraft.getInstance();
    }

    @Override
    public void render(@NotNull AltarBlockEntity blockEntity, float partialTick, @NotNull PoseStack poseStack, @NotNull MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        if (mc.player == null || blockEntity.getLevel() == null ||
                blockEntity.getBlockPos().distSqr(mc.player.blockPosition()) > Math.pow(MAX_RENDER_DISTANCE, 2)) {
            return;
        }

        poseStack.pushPose();
        {
            poseStack.translate(HALF, 0.8f, HALF);
            poseStack.scale(HALF, HALF, HALF);

            var lightAbove = LevelRenderer.getLightColor(blockEntity.getLevel(), blockEntity.getBlockPos().above());
            var altarPos = MathUtils.shiftToCenter(MathUtils.vectorFromPos(blockEntity.getBlockPos()));
            var cameraPosition = mc.gameRenderer.getMainCamera().getPosition();
            var playerAngle = Math.toDegrees(Math.atan2(altarPos.x - cameraPosition.x, cameraPosition.z - altarPos.z)) + 180;

            var progress = blockEntity.getProgress();
            var processTime = blockEntity.getProcessTime();

            poseStack.translate(0, MAX_PROGRESS_HEIGHT * MathUtils.modifier(progress, processTime, 0), 0);

            if (!blockEntity.getCatalyst().isEmpty()) {
                poseStack.pushPose();
                {
                    poseStack.translate(0, 1 - 0.75f * MathUtils.modifier(progress, processTime, 0), 0);
                    poseStack.scale(0.75f, 0.75f, 0.75f);
                    poseStack.mulPose(Axis.YN.rotationDegrees((float) playerAngle));
                    itemRenderer
                            .renderStatic(
                                    blockEntity.getCatalyst(),
                                    ItemDisplayContext.FIXED,
                                    lightAbove,
                                    packedOverlay,
                                    poseStack,
                                    bufferSource,
                                    blockEntity.getLevel(),
                                    (int) blockEntity.getBlockPos().asLong()
                            );
                }
                poseStack.popPose();
            }

            var axisRotation = MathUtils.singleRotation(blockEntity.getLevel().getGameTime() + partialTick);
            var scale = 1 - MathUtils.modifier(progress, processTime, 0);

            if (progress == 0 && resetTimer > 0) {
                scale = 1 - MathUtils.modifier(resetTimer, MAX_RESET, 0);
                resetTimer = Math.max(0, resetTimer - partialTick);
            }

            poseStack.scale(scale, scale, scale);

            List<ItemStack> inputs = blockEntity.getNoneEmptyItems();
            for (var i = 0; i < inputs.size(); i++) {
                poseStack.pushPose();
                {
                    var itemRotation = MathUtils.flipCircle(i * 360f / inputs.size());
                    var circleOffset = 0.0;
                    if (progress > 0) {
                        circleOffset = MathUtils.modifier(progress + partialTick, processTime, 1) * 360 * 3 + oldCircleOffset;
                    } else {
                        circleOffset = playerAngle;
                        oldCircleOffset = circleOffset;
                    }

                    var rotationDiff = MathUtils.singleRotation(axisRotation + itemRotation - circleOffset);
                    if (rotationDiff > 180) rotationDiff = 360 - rotationDiff;
                    var newHeight = (rotationDiff / 180) * MAX_ITEM_HEIGHT;

                    var playerOffset = Math.max(1 - altarPos.distanceTo(cameraPosition) / 8, 0);
                    newHeight *= (float) playerOffset;

                    poseStack.mulPose(Axis.YN.rotationDegrees(MathUtils.singleRotation(itemRotation + axisRotation)));
                    poseStack.translate(0, newHeight, -ITEM_OFFSET);

                    var item = inputs.get(i);
                    if (!item.isEmpty()) {
                        mc.getItemRenderer()
                                .renderStatic(
                                        item,
                                        ItemDisplayContext.FIXED,
                                        lightAbove,
                                        packedOverlay,
                                        poseStack,
                                        bufferSource,
                                        blockEntity.getLevel(),
                                        (int) blockEntity.getBlockPos().asLong()
                                );
                    }
                }
                poseStack.popPose();
            }

            if (processTime > 0 && progress >= processTime) {
                resetTimer = MAX_RESET;
            }
        }
        poseStack.popPose();
    }


}
