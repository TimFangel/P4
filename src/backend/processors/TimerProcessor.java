package backend.processors;

import backend.InstructionFormatter;
import backend.util.WatchdogRegister;
import exception.NonRegisterResultException;
import frontend.abstract_syntax.type.Type;
import ir.IrValue;

public class TimerProcessor {
    private IrValue result;

    public TimerProcessor(IrValue result) {
        this.result = result;
    }

    public static String writeSetup() {
        // Configur Timer 0 in Group 0
        return """
                MOVI a15, TIMG0_T0CONFIG_REG
                MOVI a14, TIMG0_T0CONFIG_VALUE
                S32I a14, a15, 0
                """;
    }

    public static String writeLiterals() {
        StringBuilder instructions = new StringBuilder();
        instructions.append(InstructionFormatter.getCommentCharacter() + "Watchdog literals\n");

        for (WatchdogRegister literal : WatchdogRegister.values()) {
            instructions.append(".set %-20s, %s%n".formatted(literal.name(), literal.value));
        }

        return instructions.toString();
    }

    public String handleTimerRead() {
        if (result.getType() != Type.A_REG) {
            throw new NonRegisterResultException(
                    "Can only write time to arithmetic register but got " + result.getType());
        }

        ComponentProcessor.setTimeReg(result.getName());

        // Update timer value and read it
        return """
                MOVI a15, TIMG0_T0UPDATE_REG
                MOVI %s, TIMG0_T0UPDATE_VALUE
                S32I %<s, a15, 0
                MOVI a15, TIMG0_T0LO_REG
                L32I %<s, a15, 0
                """.formatted(result.getName());
    }
}
