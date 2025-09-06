package com.almostreliable.summoningRituals.compat.viewer.jei.ingredient.mob;


import com.almostreliable.summoningRituals.compat.viewer.common.EntityIngredient;
import com.almostreliable.summoningRituals.compat.viewer.jei.AlmostJEI;
import mezz.jei.api.ingredients.IIngredientHelper;
import mezz.jei.api.ingredients.IIngredientType;
import mezz.jei.api.ingredients.subtypes.UidContext;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;

public class MobHelper implements IIngredientHelper<EntityIngredient> {

    @Override
    public @NotNull IIngredientType<EntityIngredient> getIngredientType() {
        return AlmostJEI.MOB;
    }

    @Override
    public @NotNull String getDisplayName(EntityIngredient mob) {
        return mob.getDisplayName().getString();
    }

    @SuppressWarnings("removal")
    @Override
    public @NotNull String getUniqueId(EntityIngredient mob, @NotNull UidContext context) {
        return BuiltInRegistries.ENTITY_TYPE.getKey(mob.getEntityType().value()).toString();
    }

    @Override
    public @NotNull ResourceLocation getResourceLocation(EntityIngredient mob) {
        return BuiltInRegistries.ENTITY_TYPE.getKey(mob.getEntityType().value());
    }

    @Override
    public @NotNull EntityIngredient copyIngredient(EntityIngredient mob) {
        return new EntityIngredient(mob.getEntityType(), mob.getCount(), mob.getTag());
    }

    @Override
    public @NotNull String getErrorInfo(@Nullable EntityIngredient mob) {
        if (mob == null) {
            return "Null entity";
        }
        return "Entity: " + BuiltInRegistries.ENTITY_TYPE.getKey(mob.getEntityType().value());
    }
}
