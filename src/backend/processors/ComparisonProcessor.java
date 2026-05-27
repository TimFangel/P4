package backend.processors;

import backend.AssemblyGenerator;
import exception.InvalidOperatorException;
import exception.InvalidRegisterException;
import exception.NonRegisterArgsException;
import exception.NonRegisterResultException;
import exception.RegisterException;
import frontend.abstract_syntax.type.Type;
import ir.IrValue;
import ir.util.IrOperator;

public class ComparisonProcessor {
    private final String boolScratchReg;

    private IrValue result;
    private IrValue arg1;
    private IrValue arg2;
    private IrOperator operator;

    public ComparisonProcessor(String boolScratchReg, IrValue result, IrValue arg1, IrValue arg2, IrOperator operator) {
        this.boolScratchReg = boolScratchReg;
        this.result = result;
        this.arg1 = arg1;
        this.arg2 = arg2;
        this.operator = operator;
    }

    /**
     * Creates logical (boolean) comparison instruction
     * 
     * @return comparison instruction
     */
    public String handleLogicalComparison() {
        // Type check
        if (result.getType() != Type.B_REG || arg1.getType() != Type.B_REG || arg2.getType() != Type.B_REG) {
            throw new NonRegisterArgsException("Cannot generate logical comparison for non-register args or result");
        }

        // Selects comparison
        switch (operator) {
            case AND:
                // Binary AND
                return "ANDB " + result.getName() + ", " + arg1.getName() + ", " + arg2.getName();
            case OR:
                // Binary OR
                return "ORB " + result.getName() + ", " + arg1.getName() + ", " + arg2.getName();
            default:
                throw new InvalidOperatorException("Could not generate logical comparison for " + operator);
        }
    }

    /**
     * Creates boolean comparison
     * 
     * @return comparison instruction
     */
    public String handleBoolComparison() {
        // Type check
        if (result.getType() != Type.B_REG) {
            throw new NonRegisterResultException("Cannot generate boolean expression for non-register result");
        }
        if (arg1.getType() != Type.B_REG || arg2.getType() != Type.B_REG) {
            throw new NonRegisterArgsException("Cannot generate boolean expression for non-register args");
        }

        // Select comparison
        switch (operator) {
            case EQ:
                // Binary XOR combined with a NOT (!(x XOR y) = true, x = y)
                // see BooleanProcessor.handleNot
                return """
                        XORB %s, %s, %s
                        ORBC %s, %<s, %<s
                        XORB %1$s, %4$s, %1$s
                        """.formatted(result.getName(), arg1.getName(), arg2.getName(), boolScratchReg);
            case NEQ:
                // Binary XOR (x XOR y = true, x != y)
                return """
                        XORB %s, %s, %s
                        """.formatted(result.getName(), arg1.getName(), arg2.getName());
            default:
                throw new RegisterException("Cannot do comparison operation on " + result.getType());
        }
    }

    /**
     * Creates float comparison
     * 
     * @return comparison instructions
     */
    public String handleFloatComparisons() {

        if (result.getType() != Type.B_REG) {
            throw new NonRegisterResultException("Cannot generate boolean expression for non-register result");
        }

        if (arg1.getType() != Type.F_REG || arg2.getType() != Type.F_REG) {
            throw new NonRegisterArgsException("Cannot generate boolean expression for non-register args");
        }

        // Return comparison instruction and flip arguments because of idioms
        switch (operator) {
            case GT:
                // Use idioms (a > b = b < a)
                switchArgs();
            case LT:
                return "OLT.S " + result.getName() + ", " + arg1.getName() + ", " + arg2.getName();
            case GEQ:
                // Use idioms (a >= b = b <= a)
                switchArgs();
            case LEQ:
                return "OLE.S " + result.getName() + ", " + arg1.getName() + ", " + arg2.getName();
            case EQ:
                return "OEQ.S " + result.getName() + ", " + arg1.getName() + ", " + arg2.getName();
            case NEQ:
                if (result.getName().compareTo(boolScratchReg) == 0) {
                    throw new InvalidRegisterException(
                            "Register " + boolScratchReg + " must be unused for extended immediate assignments");
                }

                // Calculate Equal and then not result to get not equal
                StringBuilder str = new StringBuilder();

                // Equal comparison
                str.append("OEQ.S " + result.getName() + ", " + arg1.getName() + ", " + arg2.getName() + "\n");
                // Set bit in scratch register (x OR !x = true)
                str.append("ORBC " + boolScratchReg + ", " + boolScratchReg + ", " + boolScratchReg + "\n");
                // NOT result
                str.append("XORB " + result.getName() + ", " + result.getName() + ", " + boolScratchReg);

                return str.toString();
            default:
                throw new InvalidOperatorException("Could not generate boolean expression for " + operator);
        }

    }

    /**
     * Creates arithmetic comparison using if else branch with else first
     * 
     * @return comparison instructions
     */
    public String handleArithmeticComparison() {
        if (result.getType() != Type.B_REG) {
            throw new NonRegisterResultException("Cannot generate arithmetic expression for non-register result");
        }

        if (arg1.getType() != Type.A_REG || arg2.getType() != Type.A_REG) {
            throw new NonRegisterArgsException("Cannot generate arithmetic expression for non-register args");
        }

        final String trueLabel = AssemblyGenerator.newLabel();
        final String endLabel = AssemblyGenerator.newLabel();
        StringBuilder str = new StringBuilder();

        // Get comparison opcode and flip arguments because of idioms
        switch (operator) {
            case LEQ:
                // Use idioms (a <= b = b >= a)
                switchArgs();
            case GEQ:
                str.append("BGE ");
                break;
            case GT:
                // Use idioms (a > b = b < a)
                switchArgs();
            case LT:
                str.append("BLT ");
                break;
            case EQ:
                str.append("BEQ ");
                break;
            case NEQ:
                str.append("BNE ");
                break;
            default:
                throw new InvalidOperatorException("Could not generate boolean expression for " + operator);
        }

        // Sets boolean to true (x OR !x = true)
        final String setBit = "ORBC " + result.getName() + ", " + result.getName() + ", " + result.getName();
        // Sets boolean to false (x XOR x = false)
        final String clearBit = "XORB " + result.getName() + ", " + result.getName() + ", " + result.getName();

        // Generate if else branch which sets bit (if true) or clears bit (if false)
        // Add arguments to branch to trueLabel if x
        str.append(arg1.getName() + ", " + arg2.getName() + ", " + trueLabel + "\n");
        // Result is false for non-jump on branching
        str.append(clearBit + "\n");
        // Jump to end
        str.append("J " + endLabel + "\n");
        // Jumps to this if result/branching is true
        str.append(trueLabel + ":\n");
        // Set result to true
        str.append(setBit + "\n");
        // End label
        str.append(endLabel + ":\n");

        return str.toString();
    }

    /**
     * Switches arguments (but not result)
     */
    private void switchArgs() {
        IrValue temp = arg1;
        arg1 = arg2;
        arg2 = temp;
    }
}
