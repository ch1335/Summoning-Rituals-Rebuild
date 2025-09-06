package com.almostreliable.summoningRituals.compat.kubejs;

import com.almostreliable.summoningRituals.SummoningRituals;
import com.almostreliable.summoningRituals.common.events.AltarAboutToFinishEvent;
import com.almostreliable.summoningRituals.common.events.AltarPaperToStartEvent;
import com.almostreliable.summoningRituals.recipe.component.EntityOutput;
import com.almostreliable.summoningRituals.recipe.component.ItemOutput;
import dev.latvian.mods.kubejs.item.ItemStackJS;
import dev.latvian.mods.kubejs.plugin.KubeJSPlugin;
import dev.latvian.mods.kubejs.recipe.schema.RecipeFactoryRegistry;
import dev.latvian.mods.kubejs.recipe.schema.RecipeSchemaRegistry;
import dev.latvian.mods.kubejs.script.BindingRegistry;
import dev.latvian.mods.kubejs.script.ConsoleJS;
import dev.latvian.mods.kubejs.script.ScriptType;
import dev.latvian.mods.kubejs.script.TypeWrapperRegistry;
import dev.latvian.mods.kubejs.util.RegistryAccessContainer;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;

public class SRKubejsPlugin implements KubeJSPlugin {


    @Override
    public void registerRecipeFactories(RecipeFactoryRegistry registry) {
        registry.register(AltarRecipeJS.RECIPE_FACTORY);
    }

    @Override
    public void registerRecipeSchemas(RecipeSchemaRegistry registry) {
        registry.register(SummoningRituals.id("altar"), AltarRecipeSchema.SCHEMA);
    }


    @Override
    public void registerTypeWrappers(TypeWrapperRegistry registry) {
        if (registry.scriptType() != ScriptType.SERVER) return;
        registry.register(ItemOutput.class, OutputWrapper::ofItem);
        registry.register(EntityOutput.class, OutputWrapper::ofEntity);
    }


    @Override
    public void registerBindings(BindingRegistry bindings) {
        if (!bindings.type().isClient()) {
            bindings.add("AltarAboutToFinishEvent", AltarAboutToFinishEvent.class);
            bindings.add("AltarPaperToStartEvent", AltarPaperToStartEvent.class);
            bindings.add("EntityOutputBuilder", EntityOutput.Builder.class);
            bindings.add("ItemOutputBuilder", ItemOutput.Builder.class);
        }
    }

    public static final class OutputWrapper {

        private OutputWrapper() {
        }

        private static ItemOutput ofItem(RegistryAccessContainer registries, @Nullable Object o) {
            if (o instanceof ItemOutput.Builder iob) return iob.build();
            if (o instanceof ItemOutput io) return io;

            ItemStack stack = ItemStackJS.wrap(registries, o);
            if (stack.isEmpty()) {
                ConsoleJS.SERVER.error("Empty or null ItemStack specified for SummoningOutput.item");
            }

            return new ItemOutput.Builder(stack).build();
        }

        private static EntityOutput ofEntity(@Nullable Object o) {
            if (o instanceof EntityOutput.Builder mob) return mob.build();
            if (o instanceof EntityOutput entity) return entity;
            if (o instanceof CharSequence || o instanceof ResourceLocation) {
                ResourceLocation id = ResourceLocation.parse(o.toString());
                var mob = BuiltInRegistries.ENTITY_TYPE.getHolder(id).orElseThrow();
                return new EntityOutput.Builder(mob).build();
            }

            ConsoleJS.SERVER.error("Missing or invalid entity specified for SummoningOutput.mob");
            return new EntityOutput.Builder(BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(EntityType.ITEM)).build();
        }

        public static ItemOutput.Builder item(ItemStack item) {
            return new ItemOutput.Builder(item);
        }

        public static ItemOutput.Builder item(ItemOutput item, int count) {
            return new ItemOutput.Builder(item.item().copyWithCount(count));
        }

        public static EntityOutput.Builder entity(Holder<EntityType<?>> entity) {
            return new EntityOutput.Builder(entity);
        }

        public static EntityOutput.Builder entity(Holder<EntityType<?>> entity, int count) {
            return new EntityOutput.Builder(entity, count);
        }
    }
}
