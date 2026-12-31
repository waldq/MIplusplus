package dev.waldq.mipp;

import com.mojang.blaze3d.platform.InputConstants;

import dev.waldq.mipp.item.toolbox.gui.screens.ToolboxPriorityScreen;
import dev.waldq.mipp.item.toolbox.gui.screens.ToolboxWheelScreen;
import dev.waldq.mipp.item.toolbox.utils.ToolboxUtils;
import dev.waldq.mipp.network.packet.toolbox.ToolboxOpenInventoryPacket;

import net.minecraft.Util;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.item.ItemStack;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import net.neoforged.neoforge.common.util.Lazy;

import org.lwjgl.glfw.GLFW;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.function.Function;

public final class MIPPKeybinds {
    public static final class Registry {
        private static final Set<Keybind> MAPPINGS = new HashSet<>();

        private static void init(RegisterKeyMappingsEvent event) {
            MAPPINGS.forEach(k -> event.register(k.holder().get()));
        }

        private static void include(Keybind keybind) {
            MAPPINGS.add(keybind);
        }

        public static Set<Keybind> getMappings() {
            return Collections.unmodifiableSet(MAPPINGS);
        }
    }

    public static void init(IEventBus bus) {
        bus.addListener(RegisterKeyMappingsEvent.class, Registry::init);
    }

    public static final String CATEGORY = Util.makeDescriptionId("key.categories", MIPP.id(MIPP.ID));


    public static final Keybind OPEN_TOOLBOX_INVENTORY = create(
            "open_toolbox_inventory",
            "Open Toolbox Inventory",
            id -> new KeyMapping(
                    id,
                    KeyConflictContext.IN_GAME,
                    InputConstants.Type.KEYSYM,
                    GLFW.GLFW_KEY_UNKNOWN,
                    CATEGORY
            ),
            () -> new ToolboxOpenInventoryPacket().sendToServer()
    );

    public static final Keybind OPEN_TOOLBOX_SELECTION_wheel = create(
            "open_toolbox_selection_wheel",
            "Open Toolbox Selection Wheel",
            id -> new KeyMapping(
                    id,
                    KeyConflictContext.IN_GAME,
                    InputConstants.Type.KEYSYM,
                    GLFW.GLFW_KEY_UNKNOWN,
                    CATEGORY
            ),
            openToolboxScreenAction(ToolboxWheelScreen::new)
    );

    public static final Keybind OPEN_TOOLBOX_PRIORITY_SCREEN = create(
            "open_toolbox_priority_screen",
            "Open Toolbox Priority Screen",
            id -> new KeyMapping(
                    id,
                    KeyConflictContext.IN_GAME,
                    InputConstants.Type.KEYSYM,
                    GLFW.GLFW_KEY_UNKNOWN,
                    CATEGORY
            ),
            openToolboxScreenAction(ToolboxPriorityScreen::new)
    );


    private static Keybind create(String id, String englishName, Function<String, KeyMapping> creator, Runnable action) {
        String descriptionId = Util.makeDescriptionId("key", MIPP.id(id));
        Keybind keybind = new Keybind(descriptionId, englishName, Lazy.of(() -> creator.apply(descriptionId)), action);
        Registry.include(keybind);
        return keybind;
    }

    private static Runnable openToolboxScreenAction(Function<ItemStack, Screen> factory) {
        return () -> {
            var player = Minecraft.getInstance().player;
            var toolbox = ToolboxUtils.getHeldToolboxOrEmpty(player);
            if (!toolbox.isEmpty()) {
                Minecraft.getInstance().setScreen(factory.apply(toolbox));
            }
        };
    }

    public record Keybind(String descriptionId, String englishName, Lazy<KeyMapping> holder, Runnable action) {}
}
