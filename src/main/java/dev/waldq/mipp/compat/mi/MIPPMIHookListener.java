package dev.waldq.mipp.compat.mi;

import dev.waldq.mipp.MIPPMachines;
import dev.waldq.mipp.MIPPTooltips;
import net.swedz.tesseract.neoforge.compat.mi.hook.MIHookEntrypoint;
import net.swedz.tesseract.neoforge.compat.mi.hook.MIHookListener;
import net.swedz.tesseract.neoforge.compat.mi.hook.context.listener.MachineRecipeTypesMIHookContext;
import net.swedz.tesseract.neoforge.compat.mi.hook.context.listener.MultiblockMachinesMIHookContext;
import net.swedz.tesseract.neoforge.compat.mi.hook.context.listener.SingleBlockSpecialMachinesMIHookContext;

@MIHookEntrypoint
public class MIPPMIHookListener implements MIHookListener {
    @Override
    public void machineRecipeTypes(MachineRecipeTypesMIHookContext hook) { MIPPMachines.recipeTypes(hook); }

//    @Override
//    public void singleBlockCraftingMachines(SingleBlockCraftingMachinesMIHookContext hook) {
//        MIPPMachines.singleBlockCrafting(hook);
//    }

    @Override
    public void singleBlockSpecialMachines(SingleBlockSpecialMachinesMIHookContext hook) {
        MIPPMachines.singleBlockSpecial(hook);
    }

    @Override
    public void multiblockMachines(MultiblockMachinesMIHookContext hook) {
        MIPPMachines.multiblockMachines(hook);
    }

    @Override
    public void tooltips() { MIPPTooltips.init(); }
}
