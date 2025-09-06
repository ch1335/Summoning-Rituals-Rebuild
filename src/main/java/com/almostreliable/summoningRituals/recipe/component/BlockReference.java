package com.almostreliable.summoningRituals.recipe.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import org.apache.logging.log4j.util.Cast;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public record BlockReference(Block block, Optional<StateHolder> stateHolder) {

    public static final StreamCodec<RegistryFriendlyByteBuf, BlockReference> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.registry(Registries.BLOCK),
            BlockReference::block,
            ByteBufCodecs.optional(StateHolder.STREAM_CODEC),
            BlockReference::stateHolder,
            BlockReference::new
    );

    public static Codec<BlockReference> CODEC = RecordCodecBuilder.create(i -> i.group(
                    BuiltInRegistries.BLOCK.byNameCodec().fieldOf("block").forGetter(BlockReference::block),
                    StateHolder.CODEC.optionalFieldOf("blockState").forGetter(BlockReference::stateHolder)
            ).apply(i, BlockReference::new)
    );


    public boolean test(Level level, BlockPos pos) {
        if (level.getBlockState(pos).getBlock() != block) {
            return false;
        }


        if (stateHolder.isPresent()) {
            BlockState toTest = level.getBlockState(pos);
            for (Map.Entry<String, String> stringStringEntry : stateHolder.get().states.entrySet()) {
                for (Property<?> property : toTest.getProperties()) {
                    if (property.getName().equals(stringStringEntry.getKey())) {
                        if (!toTest.getValue(property).toString().equals(stringStringEntry.getValue())) {
                            return false;
                        }
                    }
                }
            }
        }
        return true;
    }

    public BlockState getDisplayState() {
        if (stateHolder.isEmpty()) {
            return block.defaultBlockState();
        } else {
            return stateHolder.get().buildState(block);
        }
    }

    public static class StateHolder {
        @Nullable
        public BlockState cachedState = null;

        public static Codec<Map<String, String>> MAP_CODEC = Codec.unboundedMap(Codec.STRING, Codec.STRING);

        public static Codec<StateHolder> CODEC = RecordCodecBuilder.create(i -> i.group(
                        MAP_CODEC.fieldOf("state").forGetter(StateHolder::getStates)
                ).apply(i, StateHolder::new)
        );


        public static StreamCodec<ByteBuf, Map<String, String>> MAP_STREAM_CODEC = ByteBufCodecs.map(
                HashMap::new,
                ByteBufCodecs.STRING_UTF8,
                ByteBufCodecs.STRING_UTF8,
                256
        );

        public static StreamCodec<ByteBuf, StateHolder> STREAM_CODEC = StreamCodec.composite(
                MAP_STREAM_CODEC,
                StateHolder::getStates,
                StateHolder::new
        );

        private final Map<String, String> states;

        public StateHolder(Map<String, String> states) {
            this.states = states;
        }

        public Map<String, String> getStates() {
            return states;
        }

        public BlockState buildState(Block block) {
            if (cachedState == null) {
                cachedState = block.defaultBlockState();
                for (Property<?> property : cachedState.getProperties()) {
                    if (states.containsKey(property.getName())) {
                        cachedState = cachedState.setValue(property, Cast.cast(property.getValue(states.get(property.getName())).orElseThrow()));
                    }
                }
            }
            return cachedState;
        }
    }
}
