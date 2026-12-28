package dev.waldq.mipp;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.swedz.tesseract.neoforge.lang.annotation.*;

public interface MIPPText {
    @TextSubSection
    Binds binds();

    @TextSubSection
    General general();

    @TextSubSection
    ProcessConditions processConditions();

    @TextSubSection
    ChunkLoader chunkLoader();

    @TextSubSection
    NetworkAnalyzer networkAnalyzer();

    @TextSubSection
    Prospector prospector();

    @TextSubSection
    Journal journal();

    @TextSubSection
    Toolbox toolbox();

    interface Binds {
        @LangKey(text = "Alt")
        MutableComponent keyAlt();

        @LangKey(text = "Mouse Scroll")
        MutableComponent keyMouseScroll();
    }

    interface General {
        @LangKey(text = "Yes")
        MutableComponent yes();

        @LangKey(text = "No")
        MutableComponent no();

        @LangKey(text = "Other")
        MutableComponent other();
    }

    interface ProcessConditions {
        @LangKey(text = "Generates %s")
        MutableComponent energyGenerationTooltip(@WithStyle("highlighted") Component energy);

        @WithStyle("gray")
        @LangKey(text = "Requires vein below machine: %s")
        MutableComponent veinUnderneathTooltip(@WithStyle("highlighted") Component veinName);
    }

    interface ChunkLoader {
        @WithStyle("red")
        @LangKey(text = "Can't place another loader. You already have %s chunks loaded.")
        MutableComponent tooMuch(@WithStyle("highlighted") int amount);

        @WithStyle("yellow")
        @LangKey(text = "Found chunk loaders:")
        MutableComponent found();

        @WithStyle("green")
        @LangKey(text = "----------- %s -----------")
        MutableComponent line(@WithStyle("highlighted") String nickname);

        @LangKey(text = "Dimension: %s. Coordinates: %s. Tier: %s. Chunks: %s.")
        MutableComponent info(
                @WithStyle("highlighted") ResourceKey<Level> dimension,
                @WithStyle("highlighted") Component coords,
                @WithStyle("highlighted") String tier,
                @WithStyle("highlighted") int amount
        );

        @LangKey(text = "%s doesn't have any loaders.")
        MutableComponent noLoaders(@WithStyle("highlighted") String nickname);

        @LangKey(text = "Click to teleport")
        MutableComponent clickToTp();

        @LangKey(text = "There are no chunk loaders in the world.")
        MutableComponent none();
    }

    interface NetworkAnalyzer {
        @LangKey(text = "Pipe Network Analyzer range: %s blocks")
        MutableComponent range(Component amount);

        @LangKey(text = "- Press %s on an item pipe block to highlight directly connected inventories.")
        @WithStyle("tooltip")
        MutableComponent help1(
                @Parsed("keybind") @WithStyle("highlighted") String keybind1
        );

        @LangKey(text = "- Press %s + %s on an item pipe to highlight all inventories connected to its network.")
        @WithStyle("tooltip")
        MutableComponent help2(
                @Parsed("keybind") @WithStyle("highlighted") String keybind1,
                @Parsed("keybind") @WithStyle("highlighted") String keybind2
        );

        @LangKey(text = "- Use %s + %s to change rendering range.")
        @WithStyle("tooltip")
        MutableComponent help3(
                @Parsed("keybind") @WithStyle("highlighted") String keybind1,
                @Parsed("keybind") @WithStyle("highlighted") String keybind2
        );

        @LangKey(text = "- Reset using %s + %s on air.")
        @WithStyle("tooltip")
        MutableComponent help4(
                @Parsed("keybind") @WithStyle("highlighted") String keybind1,
                @Parsed("keybind") @WithStyle("highlighted") String keybind2
        );

        @LangKey(text = "Viewing connected inventories.")
        MutableComponent viewing();

        @LangKey(text = "Cleared selected inventories.")
        MutableComponent reset();

        @WithStyle("red")
        @LangKey(text = "No inventories are connected to this node.")
        MutableComponent emptyNode();

        @WithStyle("red")
        @LangKey(text = "No inventories are connected to this network.")
        MutableComponent emptyNetwork();
    }

    interface Prospector {
        @LangKey(text = "- Press %s to search for nearby ore veins. Click a chat message to set it as a target.")
        @WithStyle("tooltip")
        MutableComponent help1(
                @Parsed("keybind") @WithStyle("highlighted") String keybind1
        );

        @LangKey(text = "- Press %s + %s to open the ore vein map.")
        @WithStyle("tooltip")
        MutableComponent help2(
                @Parsed("keybind") @WithStyle("highlighted") String keybind1,
                @Parsed("keybind") @WithStyle("highlighted") String keybind2
        );

        @LangKey(text = "- Press %s again to clear selected target.")
        @WithStyle("tooltip")
        MutableComponent help3(
                @Parsed("keybind") @WithStyle("highlighted") String keybind1
        );

        @WithStyle("red")
        @LangKey(text = "Not enough energy. Requires %s to scan.")
        MutableComponent energyNotice(Component energy);

        @WithStyle("yellow")
        @LangKey(text = "=== Searching for nearby ore veins ===")
        MutableComponent searchingLarge();

        @LangKey(text = "Searching for nearby ore veins.")
        MutableComponent searchingLocal();

        @LangKey(text = "Found %s approximately %s blocks away.")
        MutableComponent foundVein(@WithStyle("highlighted") Component veinString, @WithStyle("highlighted") Component distance);

        @WithStyle("red")
        @LangKey(text = "There are no ore veins nearby!")
        MutableComponent noVeins();

        @LangKey(text = "All resources")
        MutableComponent allRes();
    }

    interface Journal {
        @TextSubSection
        State state();

        @TextSubSection
        FilterMode filterMode();

        @TextSubSection
        SortMode sortMode();

        @TextSubSection
        GroupMode groupMode();

        @TextSubSection
        Expanded expanded();

        @TextSubSection
        Highlight highlights();

        @TextSubSection
        Bindings bindings();

        @WithStyle("red")
        @LangKey(text = "Not enough energy. Requires %s to show data.")
        MutableComponent energyNotice(Component energy);

        @WithStyle("red")
        @LangKey(text = "No machines to display.")
        MutableComponent noMachines();

        @LangKey(text = "Total work time: %ss")
        MutableComponent workTime(Component time);

        @LangKey(text = "Machines: %s")
        MutableComponent machinesAmount(int amount);

        interface State {
            @LangKey(text = "Tick-crafting")
            MutableComponent tickCrafting();

            @LangKey(text = "Working")
            MutableComponent working();

            @LangKey(text = "Low energy")
            MutableComponent lowEnergy();

            @LangKey(text = "Idle with overdrive")
            MutableComponent overdriveIdle();

            @LangKey(text = "Redstone")
            MutableComponent redstone();

            @LangKey(text = "Multiple recipes")
            MutableComponent multipleRecipes();

            @LangKey(text = "No energy")
            MutableComponent noEnergy();

            @LangKey(text = "No inputs")
            MutableComponent inputs();

            @LangKey(text = "Output full")
            MutableComponent outputs();

            @LangKey(text = "Condition(s) not met")
            MutableComponent conditions();

            @LangKey(text = "No recipe")
            MutableComponent noRecipe();

            @LangKey(text = "Invalid shape")
            MutableComponent invalidShape();

            @LangKey(text = "Energy output full")
            MutableComponent energyOutput();

            @LangKey(text = "Producing energy")
            MutableComponent producingEnergy();

            @LangKey(text = "No data")
            MutableComponent noData();
        }

        interface FilterMode {
            @LangKey(text = "All machines")
            MutableComponent all();

            @LangKey(text = "Working now")
            MutableComponent working();

            @LangKey(text = "Machines with problems")
            MutableComponent problems();

            @LangKey(text = "Low or no energy")
            MutableComponent energy();

            @LangKey(text = "No data")
            MutableComponent noData();
        }

        interface SortMode {
            @LangKey(text = "None")
            MutableComponent none();

            @LangKey(text = "Problems first")
            MutableComponent problemsFirst();
        }

        interface GroupMode {
            @LangKey(text = "None")
            MutableComponent none();

            @LangKey(text = "Dimension")
            MutableComponent dimension();

            @LangKey(text = "Most frequent state")
            MutableComponent state();

            @LangKey(text = "Machine type")
            MutableComponent block();

            @LangKey(text = "Cable tier")
            MutableComponent cableTier();
        }

        interface Expanded {
            @LangKey(text = "XYZ: %s")
            MutableComponent position(BlockPos position);

            @LangKey(text = "Dimension: %s")
            MutableComponent dimension(ResourceKey<Level> dimension);

            @LangKey(text = "Cable tier: %s")
            MutableComponent cableTier(Component tier);

            @LangKey(text = "Upgrades: ")
            MutableComponent upgrades();

            @LangKey(text = "Overdrive: %s")
            MutableComponent overdrive(Component status);
        }

        interface Highlight {
            @LangKey(text = "Highlight all in the world")
            MutableComponent highlightAll();

            @LangKey(text = "Highlight in the world")
            MutableComponent highlight();
        }

        interface Bindings {
            @WithStyle("green")
            @LangKey(text = "Machine bound at %s in %s.")
            MutableComponent bound(BlockPos pos, ResourceKey<Level> dim);

            @WithStyle("red")
            @LangKey(text = "Machine unbound at %s in %s.")
            MutableComponent unbound(BlockPos pos, ResourceKey<Level> dim);

            @WithStyle("yellow")
            @LangKey(text = "Machine bound at %s in %s. Oldest binding removed.")
            MutableComponent boundAndRemoved(BlockPos pos, ResourceKey<Level> dim);
        }
    }

    interface Toolbox {
        @TextSubSection
        Targets targets();

        @TextSubSection
        Tabs tabs();

        @WithStyle("gray")
        @LangKey(text = "Selected: %s")
        MutableComponent selected(ItemStack stack);

        @WithStyle("tooltip")
        @LangKey(text = "- Press %s while held to open inventory.")
        MutableComponent help1(@Parsed("keybind") @WithStyle("highlighted") String keybind);

        @WithStyle("tooltip")
        @LangKey(text = "- Press %s while held to open priorities screen.")
        MutableComponent help2(@Parsed("keybind") @WithStyle("highlighted") String keybind);

        @WithStyle("tooltip")
        @LangKey(text = "- Press %s while held to open selection wheel.")
        MutableComponent help3(@Parsed("keybind") @WithStyle("highlighted") String keybind);

        interface Targets {
            @LangKey(text = "Block")
            MutableComponent block();

            @LangKey(text = "Machine")
            MutableComponent machine();

            @LangKey(text = "Pipe Connection")
            MutableComponent pipeConnection();

            @LangKey(text = "Pipe Center")
            MutableComponent pipeCenter();
        }

        interface Tabs {
            @LangKey(text = "Inventory")
            MutableComponent inventory();

            @LangKey(text = "Priorities")
            MutableComponent priorities();

            @LangKey(text = "Selection Wheel")
            MutableComponent wheel();
        }


    }
}
