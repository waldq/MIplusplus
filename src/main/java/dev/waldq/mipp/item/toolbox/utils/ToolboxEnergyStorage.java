package dev.waldq.mipp.item.toolbox.utils;

import aztech.modern_industrialization.api.energy.EnergyApi;

import dev.technici4n.grandpower.api.ILongEnergyStorage;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;

import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

import net.swedz.tesseract.neoforge.compat.mi.helper.ChargeInventoryHelper;

import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

public final class ToolboxEnergyStorage implements ILongEnergyStorage {
    private final ItemStack toolbox;

    private ToolboxEnergyStorage(ItemStack toolbox) {
        this.toolbox = toolbox;
    }

    public static void create(Item item, RegisterCapabilitiesEvent event) {
        event.registerItem(
                EnergyApi.ITEM,
                (stack, ctx) -> new ToolboxEnergyStorage(stack),
                item
        );
    }

    private Stream<ILongEnergyStorage> getStorages() {
        return toolbox.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY)
                .nonEmptyStream()
                .map(s -> s.getCapability(EnergyApi.ITEM))
                .filter(Objects::nonNull);
    }

    @Override
    public long receive(long maxReceive, boolean simulate) {
        List<ItemStack> stacks = toolbox.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).stream().toList();
        long received = ChargeInventoryHelper.charge(stacks, maxReceive, simulate);

        if (!simulate && received > 0) {
            toolbox.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(stacks));
        }
        return received;
    }

    @Override
    public long extract(long maxExtract, boolean simulate) {
        return 0;
    }

    @Override
    public long getAmount() {
        return getStorages().mapToLong(ILongEnergyStorage::getAmount).sum();
    }

    @Override
    public long getCapacity() {
        return getStorages().mapToLong(ILongEnergyStorage::getCapacity).sum();
    }

    @Override
    public boolean canExtract() {
        return false;
    }

    @Override
    public boolean canReceive() {
        return getStorages().anyMatch(ILongEnergyStorage::canReceive);
    }
}
