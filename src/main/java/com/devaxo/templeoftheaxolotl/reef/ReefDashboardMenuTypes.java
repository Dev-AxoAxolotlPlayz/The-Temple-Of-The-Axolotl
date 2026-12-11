package com.devaxo.templeoftheaxolotl.reef;

import com.devaxo.templeoftheaxolotl.TempleOfTheAxolotl;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ReefDashboardMenuTypes {
    private ReefDashboardMenuTypes() {}
    private static MenuType<net.minecraft.world.inventory.ChestMenu> conduitType(){return CONDUIT.get();}
    private static MenuType<net.minecraft.world.inventory.ChestMenu> printerType(){return PRINTER.get();}
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, TempleOfTheAxolotl.MODID);
    public static final DeferredHolder<MenuType<?>,MenuType<net.minecraft.world.inventory.ChestMenu>> CONDUIT = MENUS.register("conduit_panel",()->IMenuTypeExtension.create((id,inv,data)->new ReefSelectionClientMenu(conduitType(),id,inv,false)));
    public static final DeferredHolder<MenuType<?>,MenuType<net.minecraft.world.inventory.ChestMenu>> PRINTER = MENUS.register("printer_panel",()->IMenuTypeExtension.create((id,inv,data)->new ReefSelectionClientMenu(printerType(),id,inv,true)));
    public static final DeferredHolder<MenuType<?>,MenuType<CelestialGrindstoneMenu>> GRINDSTONE =
        MENUS.register("celestial_grindstone", () -> IMenuTypeExtension.create((id,inv,data) ->
            new CelestialGrindstoneMenu(id,inv,data.readBlockPos())));
    public static final DeferredHolder<MenuType<?>, MenuType<ReefDriveMenu>> DRIVES =
        MENUS.register("reef_drives", () -> IMenuTypeExtension.create((id, inv, data) ->
            new ReefDriveMenu(id, inv, data.readBlockPos())));
    public static final DeferredHolder<MenuType<?>, MenuType<ReefDashboardMenu>> DASHBOARD =
        MENUS.register("reef_dashboard", () -> IMenuTypeExtension.create((id, inv, data) ->
            new ReefDashboardMenu(id, inv, data.readBlockPos())));
    public static final DeferredHolder<MenuType<?>, MenuType<ReefDashboardMenu>> WIRELESS =
        MENUS.register("reef_wireless", () -> IMenuTypeExtension.create((id,inv,data)->new ReefDashboardMenu(id,inv,data.readBlockPos(),true)));
}