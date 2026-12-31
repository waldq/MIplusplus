package dev.waldq.mipp.compat.mi;

import dev.waldq.mipp.MIPPMachines;
import dev.waldq.mipp.MIPPTooltips;

import net.swedz.tesseract.neoforge.compat.mi.hook.MIHookEntrypoint;
import net.swedz.tesseract.neoforge.compat.mi.hook.MIHookListener;
import net.swedz.tesseract.neoforge.compat.mi.hook.context.listener.SingleBlockSpecialMachinesMIHookContext;

@MIHookEntrypoint
public class MIPPMIHookListener implements MIHookListener {
    @Override
    public void singleBlockSpecialMachines(SingleBlockSpecialMachinesMIHookContext hook) {
        MIPPMachines.singleBlockSpecial(hook);
    }

    @Override
    public void tooltips() {
        MIPPTooltips.init();
    }
}
