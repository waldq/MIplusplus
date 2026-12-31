package dev.waldq.mipp.item.gui.widgets;

import brachy.modularui.api.widget.IWidget;
import brachy.modularui.drawable.GuiTextures;
import brachy.modularui.widgets.ButtonWidget;
import brachy.modularui.widgets.menu.DropdownWidget;
import brachy.modularui.widgets.menu.Menu;

import dev.waldq.mipp.item.debugjournal.utils.session.ITextHolder;

public class TextEnumDropdownWidget<T extends Enum<T> & ITextHolder, W extends TextEnumDropdownWidget<T, W>> extends DropdownWidget<T, TextEnumDropdownWidget<T, W>> {
    private final Runnable resetExpanded;
    private T currentMode;

    public TextEnumDropdownWidget(Runnable resetExpanded, String panelName, Class<T> modeType) {
        super(panelName, modeType);

        this.resetExpanded = resetExpanded;
    }

    @Override
    protected void setValue(T value, boolean updateValue) {
        boolean changed = currentMode != value;
        currentMode = value;

        if (updateValue && changed) {
            resetExpanded.run();
        }

        super.setValue(value, updateValue);
    }

    @Override
    protected Menu<?> createMenu() {
        Menu<?> menu = super.createMenu()
                .width(120)
                .background(GuiTextures.MC_BACKGROUND)
                .padding(4);
        IWidget list = menu.getChildren().getFirst();

        for (IWidget child : list.getChildren()) {
            if (child instanceof ButtonWidget<?> button) {
                button.background(GuiTextures.MC_BUTTON)
                        .hoverBackground(GuiTextures.MC_BUTTON_HOVERED);
            }
        }
        return menu;
    }
}
