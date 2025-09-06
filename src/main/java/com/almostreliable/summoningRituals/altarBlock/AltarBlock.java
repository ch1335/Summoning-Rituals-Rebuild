package com.almostreliable.summoningRituals.altarBlock;

import com.almostreliable.summoningRituals.utils.MathUtils;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

public class AltarBlock extends BaseEntityBlock {
    public static final MapCodec<AltarBlock> CODEC = simpleCodec(AltarBlock::new);

    public static final BooleanProperty ACTIVE = BooleanProperty.create("active");
    private static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    private static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;

    private static final VoxelShape SHAPE = Stream.of(
            Block.box(3, 0, 3, 13, 2, 13),
            Block.box(5, 2, 5, 11, 9, 11),
            Block.box(2, 9, 2, 14, 13, 14)
    ).reduce((v1, v2) -> Shapes.join(v1, v2, BooleanOp.OR)).get();

    public AltarBlock(Properties properties) {
        super(properties);
        registerDefaultState(
                this.getStateDefinition().any()
                        .setValue(FACING, Direction.NORTH)
                        .setValue(ACTIVE, false)
                        .setValue(WATERLOGGED, false)
        );
    }

    @Override
    protected void onRemove(@NotNull BlockState state, @NotNull Level level, @NotNull BlockPos pos, @NotNull BlockState newState, boolean movedByPiston) {
        if (!level.isClientSide && !state.is(newState.getBlock())) {
            List<ItemEntity> itemEntities = new ArrayList<>();
            AltarBlockEntity altarBlockEntity = (AltarBlockEntity) level.getBlockEntity(pos);
            if (altarBlockEntity == null) {
                return;
            }
            for (int i = 0; i < altarBlockEntity.getItemStackHandler().getSlots(); i++) {
                itemEntities.add(new ItemEntity(level, pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, altarBlockEntity.getItemStackHandler().getStackInSlot(i)));
            }
            if (!altarBlockEntity.getCatalyst().isEmpty()) {
                itemEntities.add(new ItemEntity(level, pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, altarBlockEntity.getCatalyst()));

            }
            for (ItemEntity itemEntity : itemEntities) {
                level.addFreshEntity(itemEntity);
            }
            level.removeBlockEntity(pos);
        }
    }

    @Override
    public void animateTick(BlockState state, @NotNull Level level, BlockPos pos, @NotNull RandomSource random) {
        Vector3f[][] particlePos = MathUtils.getHorizontalVectors(
                new Vector3f(3.5f, 1.5f, 9.5f),
                new Vector3f(9.5f, 3.5f, 12.5f),
                new Vector3f(11.5f, 4.5f, 10.5f)
        );

        var x = pos.getX();
        var y = pos.getY() + 1;
        var z = pos.getZ();
        var vec = particlePos[state.getValue(FACING).ordinal() - 2];
        var active = state.getValue(ACTIVE);

        for (var i = 0; i < 3; i++) {
            if (active) {
                renderCandleActive(level, x, y, z, vec[i]);
            } else {
                renderCandleInactive(level, x, y, z, vec[i]);
            }
        }
    }

    @Override
    protected @NotNull ItemInteractionResult useItemOn(@NotNull ItemStack stack, @NotNull BlockState state, @NotNull Level level, @NotNull BlockPos pos, @NotNull Player player, @NotNull InteractionHand hand, @NotNull BlockHitResult hitResult) {
        if (hand == InteractionHand.MAIN_HAND) {
            AltarBlockEntity altarBlockEntity = Objects.requireNonNull((AltarBlockEntity) level.getBlockEntity(pos));
            ItemStackHandler itemStackHandler = altarBlockEntity.getItemStackHandler();
            if (!stack.isEmpty()) {
                if (!altarBlockEntity.getCatalyst().isEmpty()) {
                    return ItemInteractionResult.SUCCESS;
                } else if (!level.isClientSide) {
                    if (altarBlockEntity.checkAndStartRecipe(stack, (ServerPlayer) player)) {
                        altarBlockEntity.setCatalyst(stack.copyWithCount(1));
                        stack.shrink(1);
                        altarBlockEntity.setChanged();
                    } else {
                        for (int i = 0; i < itemStackHandler.getSlots() - 1; i++) {
                            if (itemStackHandler.getStackInSlot(i).isEmpty()) {
                                itemStackHandler.setStackInSlot(i, stack.copyAndClear());
                                altarBlockEntity.setChanged();
                                break;
                            }
                        }
                    }
                }

            } else {
                if (!altarBlockEntity.getCatalyst().isEmpty()) {
                    player.getInventory().add(altarBlockEntity.getCatalyst());
                    altarBlockEntity.setCatalyst(ItemStack.EMPTY);
                    altarBlockEntity.onRecipeBroken();
                    altarBlockEntity.setChanged();
                    level.playSound(
                            player,
                            player.getX(),
                            player.getY(),
                            player.getZ(),
                            SoundEvents.ITEM_PICKUP,
                            SoundSource.PLAYERS,
                            0.2F,
                            (player.getRandom().nextFloat() - player.getRandom().nextFloat()) * 1.4F + 2.0F
                    );
                } else {
                    for (int i = itemStackHandler.getSlots() - 1; i >= 0; i--) {
                        if (!itemStackHandler.getStackInSlot(i).isEmpty()) {
                            player.getInventory().add(itemStackHandler.getStackInSlot(i));
                            itemStackHandler.setStackInSlot(i, ItemStack.EMPTY);
                            level.playSound(
                                    player,
                                    player.getX(),
                                    player.getY(),
                                    player.getZ(),
                                    SoundEvents.ITEM_PICKUP,
                                    SoundSource.PLAYERS,
                                    0.2F,
                                    (player.getRandom().nextFloat() - player.getRandom().nextFloat()) * 1.4F + 2.0F
                            );
                            altarBlockEntity.setChanged();
                            break;
                        }
                    }
                }
            }
            Objects.requireNonNull(altarBlockEntity.getLevel()).sendBlockUpdated(altarBlockEntity.getBlockPos(), altarBlockEntity.getBlockState(), altarBlockEntity.getBlockState(), 3);

        }


        return ItemInteractionResult.SUCCESS;
    }

    @Override
    protected @NotNull MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.@NotNull Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(FACING, ACTIVE, WATERLOGGED);
    }

    @Override
    protected @NotNull BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }


    @Override
    protected @NotNull BlockState mirror(@NotNull BlockState state, Mirror mirror) {
        return this.rotate(state, mirror.getRotation(state.getValue(FACING)));
    }


    @Override
    protected @NotNull VoxelShape getShape(@NotNull BlockState state, @NotNull BlockGetter level, @NotNull BlockPos pos, @NotNull CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected @NotNull RenderShape getRenderShape(@NotNull BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(@NotNull BlockPos pos, @NotNull BlockState state) {
        return new AltarBlockEntity(pos, state);
    }

    @Override
    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(@NotNull Level level, @NotNull BlockState state, @NotNull BlockEntityType<T> blockEntityType) {
        return level.isClientSide ? null : ((level1, pos, state1, blockEntity) -> ((AltarBlockEntity) blockEntity).tick(level1, pos, state1, (AltarBlockEntity) blockEntity));
    }

    private void renderCandleActive(Level level, int x, int y, int z, Vector3f vec) {
        level.addParticle(
                ParticleTypes.SOUL,
                x + vec.x() / 16f,
                y + (vec.y() + 2) / 16f,
                z + vec.z() / 16f,
                0,
                0,
                0
        );
    }

    private void renderCandleInactive(Level level, int x, int y, int z, Vector3f vec) {
        level.addParticle(ParticleTypes.SMALL_FLAME, x + vec.x() / 16f, y + vec.y() / 16f, z + vec.z() / 16f, 0, 0, 0);
    }
}
