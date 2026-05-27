package backend.processors;

import backend.InstructionFormatter;
import backend.util.TimerRegister;
import exception.NonRegisterResultException;
import frontend.abstract_syntax.type.Type;
import ir.IrValue;

public class TimerProcessor {
    private IrValue result;

    public TimerProcessor(IrValue result) {
        this.result = result;
    }

    /**
     * Create Timer 0 in Group 0 setup instructions
     * 
     * @return setup instructions
     */
    public static String writeSetup() {
        // Configure Timer 0 in Group 0 by writing to its register
        return """
                MOVI a15, TIMG0_T0CONFIG_REG
                MOVI a14, TIMG0_T0CONFIG_VALUE
                S32I a14, a15, 0
                """;
    }

    /**
     * Write timer literals (constants)
     * 
     * @return literals as instructions
     */
    public static String writeLiterals() {
        StringBuilder instructions = new StringBuilder();
        // Title
        instructions.append(InstructionFormatter.getCommentCharacter() + "Timer literals\n");

        // For each literal
        for (TimerRegister literal : TimerRegister.values()) {
            instructions.append(".set %-20s, %s%n".formatted(literal.name(), literal.value));
        }

        return instructions.toString();
    }

    /**
     * Create instructions to read timer value
     * 
     * @return read instructions
     */
    public String handleTimerRead() {
        // Type check
        if (result.getType() != Type.A_REG) {
            throw new NonRegisterResultException(
                    "Can only write time to arithmetic register but got " + result.getType());
        }

        // Add register to component processor
        ComponentProcessor.setTimeReg(result.getName());

        // Instructions for updating timer value and reading it
        return """
                MOVI a15, TIMG0_T0UPDATE_REG
                MOVI %s, TIMG0_T0UPDATE_VALUE
                S32I %<s, a15, 0
                MOVI a15, TIMG0_T0LO_REG
                L32I %<s, a15, 0
                """.formatted(result.getName());
    }
}
