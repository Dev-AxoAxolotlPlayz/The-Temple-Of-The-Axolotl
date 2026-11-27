package com.devaxo.templeoftheaxolotl.celestial;

import com.devaxo.templeoftheaxolotl.TempleOfTheAxolotl;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class CelestialTableMenus {
    private CelestialTableMenus() {}
    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(Registries.MENU, TempleOfTheAxolotl.MODID);
    public static final DeferredHolder<MenuType<?>, MenuType<CelestialTableMenu>> TABLE =
            MENUS.register("celestial_table", () -> IMenuTypeExtension.create(
                    (id, inventory, data) -> new CelestialTableMenu(id, inventory,
                            net.minecraft.world.inventory.ContainerLevelAccess.create(
                                    inventory.player.level(), data.readBlockPos()))));
}
