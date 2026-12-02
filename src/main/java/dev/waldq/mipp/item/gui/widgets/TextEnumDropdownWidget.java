package dev.waldq.mipp.item.gui.widgets;

import brachy.modularui.drawable.GuiTextures;
import brachy.modularui.widgets.ButtonWidget;
import brachy.modularui.widgets.menu.DropdownWidget;
import brachy.modularui.widgets.menu.Menu;

import dev.waldq.mipp.item.debugjournal.utils.session.ITextHolder;

public class TextEnumDropdownWidget<T extends Enum<T> & ITextHolder, W extends TextEnumDropdownWidget<T, W>> extends DropdownWidget<T, TextEnumDropdownWidget<T, W>> {
    public TextEnumDropdownWidget(String panelName, Class<T> modeType) {
        super(panelName, modeType);
    }

    @Override
    protected Menu<?> createMenu() {
        Menu<?> menu = super.createMenu()
                .width(120)
                .background(GuiTextures.MC_BACKGROUND)
                .padding(4);
        var list = menu.getChildren().getFirst();

        for (var child : list.getChildren()) {
            if (child instanceof ButtonWidget<?> button) {
                button.background(GuiTextures.MC_BUTTON)
                        .hoverBackground(GuiTextures.MC_BUTTON_HOVERED);
            }
        }
        return menu;
    }
}
