package com.devaxo.templeoftheaxolotl.compat;

import com.devaxo.templeoftheaxolotl.repository.CelestialRepositoryMenu;
import com.devaxo.templeoftheaxolotl.repository.CelestialRepositoryMenuTypes;
import com.devaxo.templeoftheaxolotl.reef.ReefDashboardMenu;
import com.devaxo.templeoftheaxolotl.reef.ReefDashboardMenuTypes;
import com.devaxo.templeoftheaxolotl.network.RepositoryRecipeFillPayload;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.transfer.IRecipeTransferError;
import mezz.jei.api.recipe.transfer.IRecipeTransferHandler;
import mezz.jei.api.registration.IRecipeTransferRegistration;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.neoforged.neoforge.network.PacketDistributor;
import java.util.Optional;

/** Recipe transfer is performed by the server against the player's persistent bulk storage. */
@JeiPlugin
public final class RepositoryJeiPlugin implements IModPlugin {
    @Override public ResourceLocation getPluginUid() {
        return ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl", "repository_jei");
    }
    @Override public void registerRecipes(mezz.jei.api.registration.IRecipeRegistration registration) {
        ProgressionInfo.entries().forEach((id,info)->treasureInfo(registration,id,info));
        // Source-indexed chest loot; includes craftable items for discovery as well.
        treasureInfo(registration,"abyss_pressure_gauge","Sanctum reward loot table (runtime availability not verified): sanctum_boss_reward\nSanctum reward loot table (runtime availability not verified): sanctum_boss_reward_phase62\nNormal Temple / Fractured Origin treasure chest, layer 4; cracked trap stone tier 4");
        treasureInfo(registration,"abyssal_gills","Sanctum reward loot table (runtime availability not verified): sanctum_boss_reward\nSanctum reward loot table (runtime availability not verified): sanctum_boss_reward_phase62\nNormal Temple / Fractured Origin treasure chest, layer 4; cracked trap stone tier 4");
        treasureInfo(registration,"axolotls_dream_sushi","Sushi barrel loot table: sushi_barrel\nTemple / Fractured Origin / Shallows sushi barrel, loot tier 1\nTemple / Fractured Origin / Shallows sushi barrel, loot tier 2\nTemple / Fractured Origin / Shallows sushi barrel, loot tier 3\nTemple / Fractured Origin / Shallows sushi barrel, loot tier 4");
        treasureInfo(registration,"axolotls_oasis_sushi","Sushi barrel loot table: sushi_barrel\nTemple / Fractured Origin / Shallows sushi barrel, loot tier 1\nTemple / Fractured Origin / Shallows sushi barrel, loot tier 2\nTemple / Fractured Origin / Shallows sushi barrel, loot tier 3\nTemple / Fractured Origin / Shallows sushi barrel, loot tier 4");
        treasureInfo(registration,"celestial_magnet","Sanctum reward loot table (runtime availability not verified): sanctum_boss_reward\nSanctum reward loot table (runtime availability not verified): sanctum_boss_reward_phase62\nNormal Temple / Fractured Origin treasure chest, layer 3; cracked trap stone tier 3\nNormal Temple / Fractured Origin treasure chest, layer 4; cracked trap stone tier 4");
        treasureInfo(registration,"celestial_repository_module","Sanctum reward loot table (runtime availability not verified): sanctum_boss_reward\nSanctum reward loot table (runtime availability not verified): sanctum_boss_reward_phase62\nNormal Temple / Fractured Origin treasure chest, layer 3; cracked trap stone tier 3\nNormal Temple / Fractured Origin treasure chest, layer 4; cracked trap stone tier 4");
        treasureInfo(registration,"cosmic_essence","1% bonus in abandoned mineshaft or buried treasure chest loot.\nMerfolk village treasure, tier 3 (Ethereal Abyss or Pearl Village)\nMerfolk village treasure, tier 4 (rare Ethereal Abyss village)\nSanctum reward loot table (runtime availability not verified): sanctum_boss_reward_phase62\nNormal Temple / Fractured Origin treasure chest, layer 3; cracked trap stone tier 3\nNormal Temple / Fractured Origin treasure chest, layer 4; cracked trap stone tier 4");
        treasureInfo(registration,"disc_beneath_surface","Sanctum reward loot table (runtime availability not verified): sanctum_boss_reward_phase62\nNormal Temple / Fractured Origin treasure chest, layer 1; cracked trap stone tier 1\nNormal Temple / Fractured Origin treasure chest, layer 2; cracked trap stone tier 2\nNormal Temple / Fractured Origin treasure chest, layer 3; cracked trap stone tier 3\nNormal Temple / Fractured Origin treasure chest, layer 4; cracked trap stone tier 4");
        treasureInfo(registration,"disc_cosmic_seas","Sanctum reward loot table (runtime availability not verified): sanctum_boss_reward\nNormal Temple / Fractured Origin treasure chest, layer 3; cracked trap stone tier 3\nNormal Temple / Fractured Origin treasure chest, layer 4; cracked trap stone tier 4");
        treasureInfo(registration,"disc_out_of_reach","Sanctum reward loot table (runtime availability not verified): sanctum_boss_reward_phase62\nNormal Temple / Fractured Origin treasure chest, layer 2; cracked trap stone tier 2\nNormal Temple / Fractured Origin treasure chest, layer 3; cracked trap stone tier 3\nNormal Temple / Fractured Origin treasure chest, layer 4; cracked trap stone tier 4");
        treasureInfo(registration,"golden_tropical_fish_sushi","Sushi barrel loot table: sushi_barrel\nTemple / Fractured Origin / Shallows sushi barrel, loot tier 1\nTemple / Fractured Origin / Shallows sushi barrel, loot tier 2\nTemple / Fractured Origin / Shallows sushi barrel, loot tier 3\nTemple / Fractured Origin / Shallows sushi barrel, loot tier 4");
        treasureInfo(registration,"shard_of_divinity","Merfolk village treasure, tier 4 (rare Ethereal Abyss village)\nSanctum reward loot table (runtime availability not verified): sanctum_boss_reward_phase62\nAny cracked trap stone: independent 0.1% bonus roll.");
        treasureInfo(registration,"tropical_fish_sushi","Sushi barrel loot table: sushi_barrel\nTemple / Fractured Origin / Shallows sushi barrel, loot tier 1\nTemple / Fractured Origin / Shallows sushi barrel, loot tier 2\nTemple / Fractured Origin / Shallows sushi barrel, loot tier 3\nTemple / Fractured Origin / Shallows sushi barrel, loot tier 4");
        // Registered Reef.IO items appear in JEI's ingredient list automatically.
        // Add discoverable instructions for the two Shipyard Crane 9x9-only recipes.
        registration.addIngredientInfo(
                new net.minecraft.world.item.ItemStack(com.devaxo.templeoftheaxolotl.registry.ModBlocks.OOWOO_CONDUIT_ITEM.get()),
                mezz.jei.api.constants.VanillaTypes.ITEM_STACK,
                net.minecraft.network.chat.Component.literal(
                        "Craft in the Shipyard Crane's 9x9 grid. All 81 slots are used. See the Reef.IO guide for the exact pattern."));
        registration.addIngredientInfo(
                new net.minecraft.world.item.ItemStack(com.devaxo.templeoftheaxolotl.registry.ModBlocks.DIVINE_CLUSTER_ITEM.get()),
                mezz.jei.api.constants.VanillaTypes.ITEM_STACK,
                net.minecraft.network.chat.Component.literal(
                        "Craft in the Shipyard Crane's 9x9 grid: 14 Shards of Divinity, 24 Stardust, 3 Hearts of the Sea and 1 Orb of Envy."));
        registration.addIngredientInfo(new net.minecraft.world.item.ItemStack(com.devaxo.templeoftheaxolotl.item.ModItems.NOODLE_TRAINING_MEDAL.get()),
                mezz.jei.api.constants.VanillaTypes.ITEM_STACK,
                net.minecraft.network.chat.Component.literal("Look for Recipes in An Axolotl's Field Guide."));
    }
    private static void treasureInfo(mezz.jei.api.registration.IRecipeRegistration r,String path,String message){
        var id=ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl",path);
        var reg=net.minecraft.core.registries.BuiltInRegistries.ITEM;if(reg.containsKey(id))r.addIngredientInfo(new net.minecraft.world.item.ItemStack(reg.get(id)),mezz.jei.api.constants.VanillaTypes.ITEM_STACK,net.minecraft.network.chat.Component.literal(message));
    }
    @Override public void onRuntimeAvailable(mezz.jei.api.runtime.IJeiRuntime runtime) {
        var legacy=com.devaxo.templeoftheaxolotl.palace.PalaceArchitecture.LEGACY_CHISELED.stream()
                .map(id->new net.minecraft.world.item.ItemStack(com.devaxo.templeoftheaxolotl.palace.PalaceArchitecture.CREATIVE.get(id).get())).toList();
        runtime.getIngredientManager().removeIngredientsAtRuntime(mezz.jei.api.constants.VanillaTypes.ITEM_STACK,legacy);
        var manager = runtime.getRecipeManager();
        var recipes = manager.createRecipeLookup(RecipeTypes.SMITHING).includeHidden().get()
                .filter(recipe -> recipe.id().getNamespace().equals("temple_of_the_axolotl")
                        && recipe.id().getPath().startsWith("training_medal_")
                        && recipe.id().getPath().endsWith("_smithing")).toList();
        manager.hideRecipes(RecipeTypes.SMITHING, recipes);
    }
    @Override public void registerRecipeTransferHandlers(IRecipeTransferRegistration registration) {
        registration.addRecipeTransferHandler(new IRecipeTransferHandler<CelestialRepositoryMenu, RecipeHolder<CraftingRecipe>>() {
            @Override public Class<? extends CelestialRepositoryMenu> getContainerClass() {
                return CelestialRepositoryMenu.class;
            }
            @Override public Optional<MenuType<CelestialRepositoryMenu>> getMenuType() {
                return Optional.of(CelestialRepositoryMenuTypes.REPOSITORY.get());
            }
            @Override public RecipeType<RecipeHolder<CraftingRecipe>> getRecipeType() {
                return RecipeTypes.CRAFTING;
            }
            @Override public IRecipeTransferError transferRecipe(CelestialRepositoryMenu menu,
                    RecipeHolder<CraftingRecipe> recipe, IRecipeSlotsView recipeSlots,
                    Player player, boolean maxTransfer, boolean doTransfer) {
                if (!menu.hasCrafting()) return null;
                if (doTransfer) PacketDistributor.sendToServer(new RepositoryRecipeFillPayload(recipe.id(),maxTransfer));
                return null;
            }
        }, RecipeTypes.CRAFTING);

        // The Reef.IO Dashboard has its own real 3x3 crafting inventory
        // (menu slots 90..98, output slot 99). It is not a vanilla crafting
        // table menu, so JEI needs an explicit transfer handler here too.
        registration.addRecipeTransferHandler(new IRecipeTransferHandler<ReefDashboardMenu, RecipeHolder<CraftingRecipe>>() {
            @Override public Class<? extends ReefDashboardMenu> getContainerClass() {
                return ReefDashboardMenu.class;
            }
            @Override public Optional<MenuType<ReefDashboardMenu>> getMenuType() {
                return Optional.of(ReefDashboardMenuTypes.DASHBOARD.get());
            }
            @Override public RecipeType<RecipeHolder<CraftingRecipe>> getRecipeType() {
                return RecipeTypes.CRAFTING;
            }
            @Override public IRecipeTransferError transferRecipe(ReefDashboardMenu menu,
                    RecipeHolder<CraftingRecipe> recipe, IRecipeSlotsView recipeSlots,
                    Player player, boolean maxTransfer, boolean doTransfer) {
                // Only the server chooses materials/variants and changes slots.
                // Normal transfer and JEI's max-transfer shortcut both insert
                // one recipe at a time (the dashboard grid holds one set).
                if (doTransfer) PacketDistributor.sendToServer(new RepositoryRecipeFillPayload(recipe.id()));
                return null;
            }
        }, RecipeTypes.CRAFTING);
    }
}
