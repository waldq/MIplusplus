package dev.waldq.mipp.item.debugjournal;

import aztech.modern_industrialization.MIText;
import aztech.modern_industrialization.api.energy.CableTier;
import aztech.modern_industrialization.machines.MachineBlockEntity;
import aztech.modern_industrialization.util.TextHelper;

import brachy.modularui.api.IUIHolder;
import brachy.modularui.api.drawable.IDrawable;
import brachy.modularui.api.drawable.Text;
import brachy.modularui.drawable.GuiTextures;
import brachy.modularui.drawable.ItemDrawable;
import brachy.modularui.factory.*;
import brachy.modularui.screen.ModularPanel;
import brachy.modularui.screen.ModularScreen;
import brachy.modularui.screen.UISettings;
import brachy.modularui.utils.Alignment;
import brachy.modularui.value.sync.*;
import brachy.modularui.widget.Widget;
import brachy.modularui.widgets.ScrollingTextWidget;
import brachy.modularui.widgets.ToggleButton;
import brachy.modularui.widgets.layout.Flow;
import brachy.modularui.widgets.menu.DropdownWidget;

import dev.waldq.mipp.MIPP;
import dev.waldq.mipp.MIPPComponents;
import dev.waldq.mipp.client.ClientMachineOverlays;
import dev.waldq.mipp.item.ElectricItem;
import dev.waldq.mipp.item.IItemUIHolder;
import dev.waldq.mipp.item.debugjournal.gui.JournalPaletteLoader;
import dev.waldq.mipp.item.debugjournal.gui.JournalWidget;
import dev.waldq.mipp.item.debugjournal.gui.row.HistoryBarDrawable;
import dev.waldq.mipp.item.debugjournal.gui.row.expanded.ExpandedInfoWidget;
import dev.waldq.mipp.item.debugjournal.utils.JournalRef;
import dev.waldq.mipp.item.debugjournal.utils.MachineRow;
import dev.waldq.mipp.item.debugjournal.utils.session.*;
import dev.waldq.mipp.item.gui.GuiUtils;
import dev.waldq.mipp.item.gui.widgets.ClearableParentWidget;
import dev.waldq.mipp.item.gui.widgets.TextEnumDropdownWidget;
import dev.waldq.mipp.saveddata.DebugJournalSavedData;
import dev.waldq.mipp.util.CableTierUtils;
import dev.waldq.mipp.util.GeneralUtils;

import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.UUID;

public class DebugJournalItem extends ElectricItem implements IItemUIHolder {
    private final CableTier tier;
    private final boolean allowAllMine;
    private final int maxBindings;

    public DebugJournalItem(Properties properties, CableTier tier, long capacity, int maxBindings) {
        super(properties, capacity);
        this.tier = tier;
        this.allowAllMine = tier == CableTier.HV;
        this.maxBindings = maxBindings;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand usedHand) {
        ItemStack stack = player.getItemInHand(usedHand);

        if (player.isShiftKeyDown()) {
            if (level.isClientSide()) {
                ClientMachineOverlays.removeAll();
            }
            return InteractionResultHolder.consume(stack);
        }
        long cost = CableTierUtils.CableNumbers.get(tier).cost();

        if (!player.isCreative() && getStoredEnergy(stack) < cost) {
            if (!level.isClientSide()) {
                var amount = TextHelper.getAmount(cost);
                player.displayClientMessage(MIPP.text().journal().energyNotice(MIText.Eu.text(amount.digit(), amount.unit())), true);
            }
            return InteractionResultHolder.fail(stack);
        }
        if (!(level instanceof ServerLevel serverLevel)) {
            return InteractionResultHolder.consume(stack);
        }

        var journalUUID = getItemStackUUID(stack);

        var noRefs = JournalRef.areRefsEmpty(serverLevel, player, journalUUID, allowAllMine);
        if (noRefs) {
            player.displayClientMessage(MIPP.text().journal().noMachines(), true);
            return InteractionResultHolder.pass(stack);
        }

        if (!player.isCreative()) {
            tryUseEnergy(stack, cost);
        }
        PlayerInventoryUIFactory.INSTANCE.openFromHand(player, usedHand);

        return InteractionResultHolder.consume(stack);
    }

    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext ctx) {
        var player = ctx.getPlayer();
        if (player == null) return InteractionResult.PASS;

        var level = ctx.getLevel();
        var pos = ctx.getClickedPos();
        var be = level.getBlockEntity(pos);
        if (be instanceof MachineBlockEntity) {
            if (player.isShiftKeyDown()) {
                if (level instanceof ServerLevel serverLevel) {
                    var data = DebugJournalSavedData.get(serverLevel);
                    var journalUUID = getItemStackUUID(stack);
                    var result = data.bindOrUnbind(
                            journalUUID,
                            new GlobalPos(serverLevel.dimension(), pos),
                            maxBindings
                    );
                    var formattedPos = Component.literal(GeneralUtils.formatBlockPos(pos));
                    var dim = Component.literal(serverLevel.dimension().location().toString());
                    var t = MIPP.text().journal().bindings();

                    switch (result) {
                        case BOUND -> player.displayClientMessage(t.bound(formattedPos, dim), true);
                        case UNBOUND -> player.displayClientMessage(t.unbound(formattedPos, dim), true);
                        case BOUND_AND_REMOVED -> player.displayClientMessage(t.boundAndRemoved(formattedPos, dim), true);
                    }
                }
                return InteractionResult.sidedSuccess(level.isClientSide());
            }
            if (player instanceof ServerPlayer serverPlayer) {
                GuiManager.open(SIMPLE_FACTORY, new PosGuiData(player, pos), serverPlayer);
            }
            return InteractionResult.sidedSuccess(level.isClientSide());
        }
        return InteractionResult.PASS;
    }

    private static UUID getItemStackUUID(ItemStack stack) {
        UUID uuid;
        if (stack.has(MIPPComponents.UUID)) {
            uuid = stack.get(MIPPComponents.UUID);
        } else {
            uuid = UUID.randomUUID();
            stack.set(MIPPComponents.UUID, uuid);
        }
        return uuid;
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        if (!slotChanged && oldStack.is(newStack.getItem())) {
            var oldCopy = oldStack.copy();
            var newCopy = newStack.copy();

            oldCopy.remove(MIPPComponents.JOURNAL_PREFERENCES.get());
            newCopy.remove(MIPPComponents.JOURNAL_PREFERENCES.get());

            if (ItemStack.matches(oldCopy, newCopy)) {
                return false;
            }
        }

        return super.shouldCauseReequipAnimation(oldStack, newStack, slotChanged);
    }

    @Override
    public ModularScreen createScreen(PlayerInventoryGuiData<?> data, ModularPanel<?> panel) {
        return new ModularScreen(MIPP.ID, panel);
    }

    @Override
    public ModularPanel<?> buildUI(PlayerInventoryGuiData<?> data, PanelSyncManager syncManager, UISettings settings) {
        var player = data.getPlayer();
        var stack = data.getUsedItemStack();

        var session = new JournalSession(player, stack.get(MIPPComponents.UUID), stack.get(MIPPComponents.JOURNAL_PREFERENCES), true); // TODO

        if (!syncManager.isClient()) {
            syncManager.addCloseListener(p -> {
                if (data.getUsedItemStack() == stack) {
                    stack.set(MIPPComponents.JOURNAL_PREFERENCES, session.toPreferences());
                }
            });
        }

        EnumSyncValue<FilterMode> filterModeValue = new EnumSyncValue<>(FilterMode.class, session::getFilterMode, session::setFilterMode).allowC2S();
        syncManager.syncValue("filterMode", filterModeValue);

        EnumSyncValue<GroupMode> groupModeValue = new EnumSyncValue<>(GroupMode.class, session::getGroupMode, session::setGroupMode).allowC2S();
        syncManager.syncValue("groupMode", groupModeValue);

        EnumSyncValue<SortMode> sortModeValue = new EnumSyncValue<>(SortMode.class, session::getSortMode, session::setSortMode).allowC2S();
        syncManager.syncValue("sortMode", sortModeValue);

        BooleanSyncValue allMineValue = new BooleanSyncValue(session::isSelectAllMine, session::setSelectAllMine).allowC2S();
        syncManager.syncValue("allMine", allMineValue);

        BooleanSyncValue pausedValue = new BooleanSyncValue(session::isPaused, session::setPaused).allowC2S();
        syncManager.syncValue("paused", pausedValue);

        GenericListSyncHandler<RegistryFriendlyByteBuf, MachineRow> rowHandler = new GenericListSyncHandler<RegistryFriendlyByteBuf, MachineRow>(
                session::getRows,
                null,
                MachineRow.STREAM_CODEC,
                MachineRow.STREAM_CODEC,
                null,
                null
        ) {
            @Override
            protected void sync() {
                var rows = List.copyOf(getValue());
                sync(SYNC_VALUE, buf -> {
                    buf.writeVarInt(rows.size());
                    for (var row : rows) {
                        MachineRow.STREAM_CODEC.encode(buf, row);
                    }
                });
            }
        };
        syncManager.syncValue("rowHandler", rowHandler);

        JournalWidget journalWidget = new JournalWidget(rowHandler, groupModeValue, pausedValue).onUpdateListener(JournalWidget::updateGroupMode);

        return ModularPanel.defaultPanel("electric_debug_journal", 500, 300)
                .padding(4)
                .child(Flow.col()
                        .childPadding(4)
                        .child(Flow.row()
                                .widthRel(1f)
                                .height(18)
                                .child(createModeButtons(
                                        journalWidget::resetExpanded,
                                        filterModeValue,
                                        sortModeValue,
                                        groupModeValue
                                ).left(0))
                                .child(new ToggleButton()
                                        .setEnabledIf(b -> allowAllMine)
                                        .right(0)
                                        .decoration()
                                        .value(allMineValue)))
                        .child(journalWidget
                                .expanded()
                        )
                );
    }

    private Widget<Flow> createModeButtons(
            Runnable resetExpanded,
            EnumSyncValue<FilterMode> filterValue,
            EnumSyncValue<SortMode> sortValue,
            EnumSyncValue<GroupMode> groupModeValue
    ) {
        return Flow.row()
                .childPadding(4)
                .child(createDropDownWidget(FilterMode.class, filterValue, resetExpanded, "filterMenu", GuiTextures.FILTER))
                .child(createDropDownWidget(SortMode.class, sortValue, resetExpanded, "sortMenu", GuiTextures.REVERSE))
                .child(createDropDownWidget(GroupMode.class, groupModeValue, resetExpanded, "groupMenu", GuiTextures.FOLDER));
    }

    private <T extends Enum<T> & ITextHolder> DropdownWidget createDropDownWidget(
            Class<T> e,
            EnumSyncValue<T> syncValue,
            Runnable resetExpanded,
            String name,
            IDrawable icon
    ) {
        return new TextEnumDropdownWidget<>(resetExpanded, name, e)
                .size(18)
                .decoration()
                .options(e.getEnumConstants())
                .optionToWidget((m, b) -> b
                                ? new IDrawable.DrawableWidget(icon) {
                            @Override
                            public boolean canHover() {
                                return false;
                            }
                        }.size(18).center()
                                : new ScrollingTextWidget(m.text())
                                .size(104, 18)
                                .leftRelAnchor(0.5f, 0.5f)
                                .textAlign(Alignment.Center)
                                .verticalCenter()
                )
                .value(syncValue)
                .tooltipDynamic(r -> r.addLine(syncValue.getValue().text()))
                .excludeAreaInRecipeViewer();
    }



    private static final IUIHolder<GuiData> SINGLE_MACHINE_UI_HOLDER = new IUIHolder<>() {
        @Override
        public ModularScreen createScreen(GuiData data, ModularPanel<?> mainPanel) {
            return new ModularScreen(MIPP.ID, mainPanel);
        }

        @Override
        public ModularPanel<?> buildUI(GuiData data, PanelSyncManager syncManager, UISettings settings) {
            var pos = data instanceof PosGuiData pgd ? pgd.getBlockPos() : null;
            var level = data.getLevel();
            var dim = level.dimension();

            var expandedRow = new ExpandedRow();
            var expanded = new ClearableParentWidget()
                    .widthRel(1f)
                    .coverChildrenHeight(0);

            GenericSyncValue<RegistryFriendlyByteBuf, MachineRow> rowValue = GenericSyncValue
                    .<RegistryFriendlyByteBuf, MachineRow>builder(MachineRow.class)
                    .getter(() -> {
                        if (pos == null) {
                            return MachineRow.unavailable(dim, BlockPos.ZERO.asLong());
                        }
                        var machines = GlobalJournal.JOURNAL.get(dim);
                        if (machines == null) return MachineRow.unavailable(dim, pos.asLong());

                        return MachineRow.of(dim, pos.asLong(), machines.get(pos.asLong()));
                    })
                    .serializer(MachineRow.STREAM_CODEC)
                    .deserializer(MachineRow.STREAM_CODEC)
                    .build();
            if (syncManager.isClient()) {
                rowValue.changeListener(() -> {
                    var newRow = rowValue.getValue();
                    if (newRow.state() == MachineState.NO_DATA.byteOrdinal()) {
                        expanded.clear();
                        expandedRow.row = null;
                        return;
                    }
                    if (!newRow.partialEquals(expandedRow.row)) {
                        expanded.clear();
                        expandedRow.row = newRow;
                        expanded.child(new ExpandedInfoWidget(newRow));
                    }
                });
            }
            syncManager.syncValue("row", rowValue);

            ItemDrawable item = new ItemDrawable();
            IDrawable icon = (ctx, x, y, w, h, theme) -> {
                item.item(rowValue.getValue().machine()).draw(ctx, x, y, w, h, theme);
            };

            var name = Text.dynamic(() -> {
                var row = rowValue.getValue();
                return row.state() == MachineState.NO_DATA.byteOrdinal()
                        ? MachineState.NO_DATA.text()
                        : row.machine().getName();
            });

            IDrawable stateSquare = (ctx, x, y, w, h, theme) -> {
                ctx.getGraphics().fill(x, y, x + w, y + h, JournalPaletteLoader.getColorFor(rowValue.getValue().state()));
            };

            var state = Text.dynamic(() -> {
                var row = rowValue.getValue();
                return row.state() == MachineState.NO_DATA.ordinal()
                        ? Component.empty()
                        : MachineState.values[row.state()].text();
            });

            var history = new HistoryBarDrawable(
                    () -> rowValue.getValue().history(),
                    () -> rowValue.getValue().workTicks(),
                    false
            );

            return ModularPanel.defaultPanel("single_machine_journal")
                    .width(400)
                    .coverChildrenHeight()
                    .padding(8)
                    .child(Flow.col()
                            .widthRel(1f)
                            .coverChildrenHeight()
                            .childPadding(4)
                            .child(Flow.row()
                                    .height(20)
                                    .widthRel(1f)
                                    .childPadding(4)
                                    .crossAxisAlignment(Alignment.CrossAxis.CENTER)
                                    .mainAxisAlignment(Alignment.MainAxis.SPACE_AROUND)
                                    .padding(4, 0, 0, 0)
                                    .child(GuiUtils.namedItemLikeWidget(icon, name)
                                            .size(160, 16))
                                    .child(GuiUtils.namedItemLikeWidget(stateSquare, state, 8, 16)
                                            .width(102)))
                            .child(expanded)
                            .child(Flow.row()
                                    .height(20)
                                    .widthRel(1f)
                                    .crossAxisAlignment(Alignment.CrossAxis.CENTER)
                                    .mainAxisAlignment(Alignment.MainAxis.CENTER)
                                    .child(history
                                            .asWidget()
                                            .expanded()
                                            .height(8)
                                            .tooltipAutoUpdate(true)
                                            .tooltipDynamic(history::tooltip)
                                    ))
                    );
        }

        static class ExpandedRow {
            MachineRow row;
        }
    };

    public static SimpleUIFactory SIMPLE_FACTORY = new SimpleUIFactory(MIPP.id("single_machine_journal_factory"), SINGLE_MACHINE_UI_HOLDER);
}
