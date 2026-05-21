package resources.integration.ir_assembly.ir;

import java.util.ArrayList;
import java.util.List;

import frontend.abstract_syntax.type.Type;
import ir.IrInstruction;
import ir.IrInstructionInterface;
import ir.IrValue;
import ir.util.IrOperator;

public class IrCodeExamples {
    List<IrInstructionInterface> emptyProgram = new ArrayList<>();

    public IrCodeExamples() {
        emptyProgram.add(new IrInstruction(IrOperator.SEPARATOR, null, null, null));
        emptyProgram.add(new IrInstruction(IrOperator.LABEL, null, null, new IrValue("Lloop", Type.LABEL)));
        emptyProgram.add(new IrInstruction(IrOperator.FEED_WD, null, null, new IrValue("t0", Type.INT_T)));
        emptyProgram.add(new IrInstruction(IrOperator.GOTO, null, null, new IrValue("Lloop", Type.LABEL)));
    }

    public List<IrInstructionInterface> getIrInstructionSet(String instructionSetName) {
        switch (instructionSetName) {
            case "emptyProgram":
                return emptyProgram;
            default:
                return new ArrayList<IrInstructionInterface>();
        }
    }
}
