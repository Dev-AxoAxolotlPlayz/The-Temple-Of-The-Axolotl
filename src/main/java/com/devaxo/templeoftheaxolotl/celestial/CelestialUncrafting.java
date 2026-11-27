package com.devaxo.templeoftheaxolotl.celestial;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.ShapedRecipe;

/**
 * Server-authoritative canonical reverse crafting. This does NOT claim to recover the
 * historical ingredients; tag alternatives normalize (oak is preferred) by design.
 * Recipes with container remainders, special/dynamic results, or ambiguous non-matching
 * substitutions are rejected so the workstation never prints bonus ingredients.
 */
public final class CelestialUncrafting {
    private CelestialUncrafting() {}
    public static final int COST = 500;
    public record Plan(int consume, List<ItemStack> ingredients) {}

    public static Optional<Plan> find(ServerLevel level, ItemStack stack) {
        if (stack.isEmpty()) return Optional.empty();
        // Strictly more than 75% of MAX durability remains.
        if (stack.isDamageableItem() && (long)(stack.getMaxDamage() - stack.getDamageValue()) * 4L
                <= (long)stack.getMaxDamage() * 3L) return Optional.empty();

        Plan bed = standardBed(stack);
        if (bed != null) return Optional.of(bed);

        // Stable recipe selection across reloads, regardless of datapack registration order.
        List<RecipeHolder<CraftingRecipe>> recipes = new ArrayList<>(
                level.getRecipeManager().getAllRecipesFor(RecipeType.CRAFTING));
        recipes.sort(Comparator.comparing(r -> r.id().toString()));
        for (RecipeHolder<CraftingRecipe> holder : recipes) {
            CraftingRecipe recipe = holder.value();
            ItemStack result = recipe.getResultItem(level.registryAccess());
            if (result.isEmpty() || !result.is(stack.getItem()) || result.getCount() <= 0
                    || stack.getCount() < result.getCount()) continue;
            NonNullList<Ingredient> pattern = recipe.getIngredients();
            if (pattern.isEmpty() || pattern.size() > 9 || !recipe.canCraftInDimensions(3, 3)) continue;
            int width = recipe instanceof ShapedRecipe shaped ? shaped.getWidth() : 3;
            int height = recipe instanceof ShapedRecipe shaped ? shaped.getHeight() : 3;
            if (width < 1 || height < 1 || width > 3 || height > 3) continue;
            List<ItemStack> grid = new ArrayList<>();
            for (int i=0;i<9;i++) grid.add(ItemStack.EMPTY);
            List<ItemStack> returns = new ArrayList<>();
            boolean valid = true;
            for (int i=0;i<pattern.size();i++) {
                Ingredient ingredient = pattern.get(i);
                if (ingredient.isEmpty()) continue;
                ItemStack normalized = canonical(ingredient);
                if (normalized.isEmpty()) { valid=false; break; }
                int pos = recipe instanceof ShapedRecipe ? (i/width)*3+(i%width) : i;
                if (pos >= 9) { valid=false; break; }
                grid.set(pos, normalized.copy());
                returns.add(normalized);
            }
            if (!valid || returns.isEmpty()) continue;
            CraftingInput input = CraftingInput.of(3,3,grid);
            if (!recipe.matches(input, level)) continue;
            // Dynamic/special NBT or recipe-byproduct recipes must not be reversed.
            ItemStack assembled = recipe.assemble(input, level.registryAccess());
            if (assembled.isEmpty() || !assembled.is(result.getItem()) || assembled.getCount()!=result.getCount()) continue;
            boolean hasRemainders = false;
            for (ItemStack remaining : recipe.getRemainingItems(input))
                if (!remaining.isEmpty()) { hasRemainders = true; break; }
            if (hasRemainders) continue;
            return Optional.of(new Plan(result.getCount(), List.copyOf(returns)));
        }
        return Optional.empty();
    }

    private static ItemStack canonical(Ingredient ingredient) {
        ItemStack[] options = ingredient.getItems();
        if (options.length==0) return ItemStack.EMPTY;
        ItemStack best = null;
        String bestKey = null;
        for (ItemStack choice : options) {
            if (choice.isEmpty()) continue;
            ResourceLocation name = BuiltInRegistries.ITEM.getKey(choice.getItem());
            String path = name.getPath();
            // Prefer oak variants when wood types are interchangeable; otherwise
            // choose the same lexicographically-stable vanilla-first representative.
            String score = (path.startsWith("oak_") && name.getNamespace().equals("minecraft") ? "0" : "1")
                    + (name.getNamespace().equals("minecraft") ? "0" : "1") + name.toString();
            if (best == null || score.compareTo(bestKey)<0) { best=choice; bestKey=score; }
        }
        return best == null ? ItemStack.EMPTY : best.copyWithCount(1);
    }

    /** Named exception: colored beds canonicalize into oak, white wool and final dye. */
    private static Plan standardBed(ItemStack stack) {
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        if (!id.getNamespace().equals("minecraft") || !id.getPath().endsWith("_bed")) return null;
        String color = id.getPath().substring(0,id.getPath().length()-4);
        // Require a real dye rather than allowing unregistered suffixes.
        boolean valid = switch(color) {
            case "white", "orange", "magenta", "light_blue", "yellow", "lime", "pink",
                 "gray", "light_gray", "cyan", "purple", "blue", "brown", "green", "red", "black" -> true;
            default -> false;
        };
        if (!valid) return null;
        List<ItemStack> items = new ArrayList<>();
        for (int i=0;i<3;i++) items.add(new ItemStack(Items.OAK_PLANKS));
        for (int i=0;i<3;i++) items.add(new ItemStack(Items.WHITE_WOOL));
        if (!color.equals("white")) {
            Item dye = BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("minecraft",color+"_dye"));
            if (dye == Items.AIR) return null;
            items.add(new ItemStack(dye));
        }
        return new Plan(1,List.copyOf(items));
    }
}
