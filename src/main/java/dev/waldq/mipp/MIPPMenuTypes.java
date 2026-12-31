package dev.waldq.mipp;

import dev.waldq.mipp.item.toolbox.gui.ToolboxMenu;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.network.IContainerFactory;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public final class MIPPMenuTypes {
    public static final class Registry {
        public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(BuiltInRegistries.MENU, MIPP.ID);

        private static void init(IEventBus bus) {
            MENUS.register(bus);
        }
    }

    public static void init(IEventBus bus) {
        Registry.init(bus);
    }

    private static <T extends AbstractContainerMenu> DeferredHolder<MenuType<?>, MenuType<T>> register(
            String name, IContainerFactory<T> factory
    ) {
        return Registry.MENUS.register(name, () -> IMenuTypeExtension.create(factory));
    }

    public static final Supplier<MenuType<ToolboxMenu>> TOOLBOX_MENU = register(
            "toolbox_menu", ToolboxMenu::new
    );
}
