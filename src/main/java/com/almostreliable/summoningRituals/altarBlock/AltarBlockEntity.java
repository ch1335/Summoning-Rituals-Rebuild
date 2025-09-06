package com.almostreliable.summoningRituals.altarBlock;

import com.almostreliable.summoningRituals.Constants;
import com.almostreliable.summoningRituals.Registration;
import com.almostreliable.summoningRituals.common.EventHooks;
import com.almostreliable.summoningRituals.network.AltarProcessPack;
import com.almostreliable.summoningRituals.recipe.AltarInput;
import com.almostreliable.summoningRituals.recipe.AltarRecipe;
import com.almostreliable.summoningRituals.recipe.component.EntityOutput;
import com.almostreliable.summoningRituals.recipe.component.ItemOutput;
import com.almostreliable.summoningRituals.recipe.component.RecipeSacrifices;
import com.almostreliable.summoningRituals.utils.GameUtils;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class AltarBlockEntity extends BlockEntity {

    private final ItemStackHandler itemStackHandler = new ItemStackHandler(12) {
        @Override
        public @NotNull ItemStack insertItem(int slot, @NotNull ItemStack stack, boolean simulate) {
            AltarBlockEntity altarBlockEntity = AltarBlockEntity.this;

            if (ItemStack.isSameItemSameComponents(stack, altarBlockEntity.catalyst)) {
                return stack;
            }

            if (altarBlockEntity.checkAndStartRecipe(stack, null)) {
                if (!simulate) {
                    altarBlockEntity.catalyst = stack.copyWithCount(1);
                }

                return stack.copyWithCount(stack.getCount() - 1);
            }
            return super.insertItem(slot, stack, simulate);
        }

        @Override
        public @NotNull ItemStack extractItem(int slot, int amount, boolean simulate) {
            AltarBlockEntity altarBlockEntity = AltarBlockEntity.this;
            if (simulate) {
                if (altarBlockEntity.currentRecipe != null) {
                    altarBlockEntity.onRecipeBroken();
                }
            }
            return super.extractItem(slot, amount, simulate);
        }
    };

    protected int progress;
    private int processTime = 0;

    private RecipeHolder<AltarRecipe> currentRecipe = null;

    private ResourceLocation runningRecipe = null;

    private ItemStack catalyst = ItemStack.EMPTY;
    private RecipeSacrifices recipeSacrifices = null;

    public void setCatalyst(ItemStack catalyst) {
        this.catalyst = catalyst;
    }

    public AltarBlockEntity(BlockPos pos, BlockState blockState) {
        super(Registration.ALTAR_BLOCK_ENTITY.value(), pos, blockState);
    }

    public void sendProcessUpdate() {
        if (this.level != null && !level.isClientSide) {
            PacketDistributor.sendToPlayersNear((ServerLevel) this.level, null, this.getBlockPos().getX(), this.getBlockPos().getY(), this.getBlockPos().getZ(), 100, AltarProcessPack.create(this));
        }
    }

    public void sendItemUpdate() {
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(this.getBlockPos(), this.getBlockState(), this.getBlockState(), 3);
        }
    }

    public boolean checkAndStartRecipe(ItemStack catalyst, ServerPlayer serverPlayer) {
        if (this.level != null && this.level.isClientSide) {
            return false;
        }


        Optional<RecipeHolder<AltarRecipe>> recipe = findRecipe(catalyst);
        if (recipe.isEmpty()) {
            return false;
        } else {
            RecipeHolder<AltarRecipe> recipeRecipeHolder = recipe.get();
            AltarRecipe altarRecipe = recipeRecipeHolder.value();
            currentRecipe = recipeRecipeHolder;
            if (
                    !altarRecipe.dayTime().check(level, serverPlayer) ||
                            !altarRecipe.weather().check(level, serverPlayer)
            ) {
                restRecipe();
                return false;
            }
            recipeSacrifices = null;
            altarRecipe.sacrifices().ifPresent(sacrifices -> {
                recipeSacrifices = sacrifices;
            });

            if (EventHooks.onAltarPaperToStart(this, serverPlayer)) {
                restRecipe();
                return false;
            }

            if (recipeSacrifices != null) {
                List<EntitySacrifice> entitySacrifices = checkSacrifices(recipeSacrifices, serverPlayer);
                if (entitySacrifices == null) {
                    restRecipe();
                    return false;
                }
                entitySacrifices.forEach(EntitySacrifice::kill);
            }

            processTime = altarRecipe.recipeTime();
            progress = 0;
            level.setBlock(this.getBlockPos(), this.getBlockState().setValue(AltarBlock.ACTIVE, true), 3);
            GameUtils.playSound(level, worldPosition, SoundEvents.BEACON_ACTIVATE);
            return true;
        }
    }

    public void restRecipe() {
        currentRecipe = null;
        recipeSacrifices = null;
        processTime = 0;
        progress = 0;
    }

    public RecipeHolder<AltarRecipe> getCurrentRecipe() {
        return currentRecipe;
    }

    @Override
    public void onLoad() {
        if (runningRecipe != null) {
            this.level.getRecipeManager().byKey(runningRecipe).ifPresent(recipeHolder -> {
                currentRecipe = (RecipeHolder<AltarRecipe>) recipeHolder;
            });
        }
    }

    private List<EntitySacrifice> checkSacrifices(RecipeSacrifices sacrifices, @Nullable ServerPlayer player) {
        assert level != null && !level.isClientSide;
        if (sacrifices.isEmpty()) return List.of();
        var region = sacrifices.getRegion(worldPosition);
        var entities = level.getEntities(player, region);
        List<EntitySacrifice> toKill = new ArrayList<>();
        var success = sacrifices.test(sacrifice -> {
            var found = entities.stream().filter(sacrifice::test).toList();
            if (found.size() < sacrifice.count()) {
                GameUtils.sendPlayerMessage(player, Constants.SACRIFICES, ChatFormatting.YELLOW);
                return false;
            }
            toKill.add(new EntitySacrifice(found, sacrifice.count()));
            return true;
        });
        return success ? toKill : null;
    }

    public void tick(Level level, BlockPos pos, BlockState blockState, AltarBlockEntity blockEntity) {
        if (level == null) return;
        if (!level.isClientSide) {
            ServerLevel serverLevel = (ServerLevel) level;
            if (currentRecipe != null) {
                progress++;
                sendProcessUpdate();
                if (progress >= processTime) {
                    onRecipeFinish(serverLevel);
                    currentRecipe = null;
                    processTime = 0;
                    progress = 0;
                    sendProcessUpdate();
                } else if (getCatalyst().isEmpty()) {
                    onRecipeBroken();
                }
            }
        }
    }

    public void onRecipeFinish(ServerLevel serverLevel) {
        if (level != null) {
            level.setBlock(this.getBlockPos(), this.getBlockState().setValue(AltarBlock.ACTIVE, false), 3);

            List<Entity> entities = new ArrayList<>();

            List<ItemEntity> itemEntities = new ArrayList<>();
            for (EntityOutput entityOutput : currentRecipe.value().entityOutputs()) {
                entities.addAll(entityOutput.toSpawn(serverLevel, this.getBlockPos()));
            }

            for (ItemOutput itemOutput : currentRecipe.value().itemOutputs()) {
                itemEntities.addAll((List<ItemEntity>) itemOutput.toSpawn(serverLevel, this.getBlockPos()));
            }

            if (EventHooks.onAltarAboutToFinish(this, entities, itemEntities)) {
                restRecipe();
                return;
            }
            entities.forEach(serverLevel::addFreshEntity);
            itemEntities.forEach(serverLevel::addFreshEntity);
            level.playSound(null, worldPosition, SoundEvents.ZOMBIE_VILLAGER_CURE, SoundSource.BLOCKS, 1f, 2f);
            costItems(currentRecipe.value());
            restRecipe();
        }
    }

    public void onRecipeBroken() {
        GameUtils.playSound(level, worldPosition, SoundEvents.BEACON_DEACTIVATE);
        if (level != null) {
            level.setBlock(this.getBlockPos(), this.getBlockState().setValue(AltarBlock.ACTIVE, false), 3);
        }
        sendProcessUpdate();
        restRecipe();
    }

    public void costItems(AltarRecipe currentRecipe) {
        catalyst = ItemStack.EMPTY;
        for (SizedIngredient input : currentRecipe.inputs()) {
            for (int i = 0; i < itemStackHandler.getSlots(); i++) {
                ItemStack itemStack = itemStackHandler.getStackInSlot(i);
                if (input.ingredient().test(itemStack)) {
                    itemStack.shrink(input.count());
                }
            }
        }

        sendItemUpdate();
    }

    public ItemStackHandler getItemStackHandler() {
        return itemStackHandler;
    }

    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public @NotNull CompoundTag getUpdateTag(HolderLookup.@NotNull Provider registries) {
        CompoundTag compoundTag = super.getUpdateTag(registries);
        saveData(compoundTag, registries, false);
        return compoundTag;
    }

    @Override
    public void onDataPacket(@NotNull Connection net, @NotNull ClientboundBlockEntityDataPacket pkt, HolderLookup.@NotNull Provider lookupProvider) {
        super.onDataPacket(net, pkt, lookupProvider);
        this.handleUpdateTag(pkt.getTag(), lookupProvider);
    }

    @Override
    public void handleUpdateTag(@NotNull CompoundTag tag, HolderLookup.@NotNull Provider lookupProvider) {
        super.handleUpdateTag(tag, lookupProvider);
        loadData(tag, lookupProvider, false);
    }

    @Override
    protected void loadAdditional(@NotNull CompoundTag tag, HolderLookup.@NotNull Provider registries) {
        super.loadAdditional(tag, registries);
        loadData(tag, registries, true);
    }

    @Override
    protected void saveAdditional(@NotNull CompoundTag tag, HolderLookup.@NotNull Provider registries) {
        super.saveAdditional(tag, registries);
        saveData(tag, registries, true);
    }


    private void saveData(@NotNull CompoundTag tag, HolderLookup.@NotNull Provider registries, boolean saveAdditional) {
        tag.put("items", itemStackHandler.serializeNBT(registries));
        tag.put("catalyst", catalyst.saveOptional(registries));
        if (saveAdditional) {
            tag.putInt("progress", progress);
            tag.putInt("processTime", processTime);
            if (currentRecipe != null) {
                tag.putString("runningRecipe", currentRecipe.id().toString());
            }
        }
    }

    private void loadData(@NotNull CompoundTag tag, HolderLookup.@NotNull Provider registries, boolean loadAdditional) {
        itemStackHandler.deserializeNBT(registries, tag.getCompound("items"));
        catalyst = ItemStack.parseOptional(registries, tag.getCompound("catalyst"));
        if (loadAdditional) {
            progress = tag.getInt("progress");
            processTime = tag.getInt("processTime");
            if (tag.contains("runningRecipe")) {
                runningRecipe = ResourceLocation.parse(tag.getString("runningRecipe"));
            }
        }
    }

    public int getProgress() {
        return progress;
    }

    public void setProgress(int progress) {
        this.progress = progress;
    }

    public int getProcessTime() {
        return processTime;
    }

    public void setProcessTime(int processTime) {
        this.processTime = processTime;
    }

    public ItemStack getCatalyst() {
        return catalyst;
    }

    public List<ItemStack> getNoneEmptyItems() {
        List<ItemStack> itemStacks = new ArrayList<>();

        for (int i = 0; i < itemStackHandler.getSlots(); i++) {
            if (!itemStackHandler.getStackInSlot(i).isEmpty()) {
                itemStacks.add(itemStackHandler.getStackInSlot(i));
            }
        }
        return itemStacks;
    }


    private Optional<RecipeHolder<AltarRecipe>> findRecipe(ItemStack catalyst) {
        assert level != null && !level.isClientSide;
        var recipeManager = level.getRecipeManager();
        return recipeManager.getRecipeFor(Registration.ALTAR_RECIPE_TYPE.value(), new AltarInput(itemStackHandler, catalyst, this.getBlockPos().below()), level);
    }

    private record EntitySacrifice(List<Entity> entities, int count) {
        private List<BlockPos> kill() {
            List<BlockPos> positions = new ArrayList<>();
            for (var i = 0; i < count; i++) {
                var entity = entities.get(i);
                entity.addTag("summoning_rituals_sacrificed");
                entity.kill();
                positions.add(entity.blockPosition());
            }
            return positions;
        }
    }
}
