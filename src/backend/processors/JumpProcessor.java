package backend.processors;

import exception.RegisterException;
import exception.UnknownInstructionException;
import frontend.abstract_syntax.type.Type;
import ir.IrValue;

public class JumpProcessor {
    private IrValue result;

    public JumpProcessor(IrValue result) {
        this.result = result;
    }

    /**
     * Create jump/goto instruction
     * 
     * @return jump instruction
     */
    public String handleJump() {
        // Type check
        if (result.getType() != Type.LABEL) {
            throw new RegisterException("Cannot do jump for non-label:" + result.getType());
        }

        // return jump instruction
        return "J ." + result.getName();
    }

    /**
     * Create label instruction
     * 
     * @return label instruction
     */
    public String handleLabel() {
        // Type check
        if (result.getType() != Type.LABEL) {
            throw new UnknownInstructionException("Expected a label but got: " + result.getType());
        }

        // Return label instruction
        return "." + result.getName() + ":";
    }

    /**
     * Create return instruction
     * 
     * @return return instruction
     */
    public String handleReturn() {
        FunctionProcessor.addReturnVariable(result);
        return "RET";
    }
}
