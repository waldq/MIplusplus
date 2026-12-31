package dev.waldq.mipp.item.gui.widgets;

import brachy.modularui.api.widget.IWidget;
import brachy.modularui.widget.ParentWidget;

public class ClearableParentWidget extends ParentWidget<ClearableParentWidget> {
    public boolean clear() {
        boolean result = removeAll();
        scheduleResize();
        return result;
    }

    @Override
    protected void onChildAdd(IWidget child) {
        super.onChildAdd(child);
        scheduleResize();
    }
}
