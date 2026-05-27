package backend.processors;

import exception.InvalidRegisterException;
import exception.NonRegisterArgsException;
import exception.NonRegisterResultException;
import frontend.abstract_syntax.type.Type;
import ir.IrValue;

public class BooleanProcessor {
    private final String boolScratchReg;

    private IrValue result;
    private IrValue arg1;

    public BooleanProcessor(String boolScratchReg, IrValue result, IrValue arg1) {
        this.boolScratchReg = boolScratchReg;
        this.result = result;
        this.arg1 = arg1;
    }

    /**
     * Creates boolean not instructions
     * 
     * @return not instructions
     */
    public String handleNot() {
        // Type check
        if (result.getType() != Type.B_REG) {
            throw new NonRegisterResultException("Cannot generate bool expression for non-register result");
        }
        if (arg1.getType() != Type.B_REG) {
            throw new NonRegisterArgsException("Cannot generate bool expression for non-register args");
        }

        // Check scratch register availability
        if (result.getName().compareTo(boolScratchReg) == 0) {
            throw new InvalidRegisterException(
                    "Register " + boolScratchReg + " must be unused for extended immediate assignments");
        }

        // Set bit in scratch register (x OR !x = true)
        String str = "ORBC " + boolScratchReg + ", " + boolScratchReg + ", " + boolScratchReg + " \n";
        // Negate with XOR (x XOR true = !x)
        str += "XORB " + result.getName() + ", " + boolScratchReg + ", " + arg1.getName();

        return str;
    }
}
