package backend.processors;

import java.util.Arrays;
import java.util.List;

import exception.InvalidRegisterException;
import exception.NoValueMatchException;
import exception.NonRegisterArgsException;
import exception.RegisterException;
import exception.UnknownAssArgTypeException;
import frontend.abstract_syntax.type.Type;
import ir.IrValue;

public class AssignmentProcessor {
    final String arithScratchReg;

    private IrValue result;
    private IrValue arg1;

    public AssignmentProcessor(String arithScratchReg, IrValue result, IrValue arg1) {
        this.arithScratchReg = arithScratchReg;
        this.result = result;
        this.arg1 = arg1;
    }

    /**
     * Create register or immediate assignment
     * 
     * @return assignment instructions
     */
    public String handleAssignment() {
        // Type check
        if (result.getType() != Type.A_REG && result.getType() != Type.B_REG && result.getType() != Type.F_REG) {
            throw new RegisterException("Invalid result register type " + result.getType());
        }

        switch (arg1.getType()) {
            case BOOL_T:
                return boolAssignment();
            case INT_T:
                return immediateAssignment();
            case FLOAT_T:
                return floatAssignment();
            case A_REG:
                if (result.getType() != Type.A_REG) {
                    throw new RegisterException("Cannot use register for arithmetic operations " + result);
                }
                // Instruction to copy value to result
                return "MOV " + result.getName() + ", " + arg1.getName();
            case B_REG:
                if (result.getType() != Type.B_REG) {
                    throw new RegisterException("Cannot use register for bool operations " + result);
                }
                // Use binary OR to copy value to result (x | x = x)
                return "ORB " + result.getName() + ", " + arg1.getName() + ", " + arg1.getName();
            case F_REG:
                if (result.getType() != Type.F_REG) {
                    throw new RegisterException("Cannot use register for float operations " + result);
                }
                // Instruction to copy value to result
                return "MOV.S " + result.getName() + ", " + arg1.getName();
            default:
                throw new UnknownAssArgTypeException("Could not generate assignment with args type " + arg1.getType());
        }
    }

    /**
     * Create immediate assignment to arithmetic register
     * 
     * @return assignment instruction
     */
    private String immediateAssignment() {
        return immediateAssignment(Integer.parseInt(arg1.getName()), result.getName());
    }

    /**
     * Create immediate assignment to arithmetic register
     * 
     * @param imm    immediate value
     * @param result resulting arithmetic register
     * @return instruction to move immediate into register
     */
    private String immediateAssignment(int imm, String result) {
        // Register type check
        if (!result.startsWith("a")) {
            throw new RegisterException("Cannot use register for arithmetic operations " + result);
        }

        // Out of bounds check
        if (imm >= -2147483648 && imm <= 2147483647) {
            // Instruction to move immediate into register
            // (can exceed 12b because of binary compiler optimization)
            return "MOVI " + result + ", " + imm;
        } else {
            throw new IllegalArgumentException(
                    "Number out of bounds " + imm + ", must be between -2147483648 and 2147483647");
        }
    }

    /**
     * Creates immediate boolean assignment
     * 
     * @return assignment instruction
     */
    private String boolAssignment() {
        if (result.getType() != Type.B_REG) {
            throw new NonRegisterArgsException("Could not generate bool assignment for " + result.getName());
        }

        // Sets boolean to true (x OR !x = true)
        final String setBit = "ORBC " + result.getName() + ", " + result.getName() + ", " + result.getName();
        // Sets boolean to false (x XOR x = false)
        final String clearBit = "XORB " + result.getName() + ", " + result.getName() + ", " + result.getName();

        // Return correct instruction
        switch (arg1.getName()) {
            case "true":
                return setBit;
            case "false":
                return clearBit;

            default:
                throw new UnknownAssArgTypeException(
                        "Could not generate boolean assignment for value " + arg1.getName());
        }

    }

    /**
     * Create immediate assignment to float register
     * Either from default-value table or as the value's raw bits
     * 
     * @return assignment instructions
     */
    private String floatAssignment() {
        List<Float> defaultValues = Arrays.asList(0.0f, 1.0f, 2.0f, 0.5f, -1.0f, -2.0f, -0.5f);

        // Type check
        if (result.getType() != Type.F_REG) {
            throw new NonRegisterArgsException("Could not generate float assignment for " + result.getName());
        }

        // Check if float value is a default value
        if (defaultValues.contains(Float.parseFloat(arg1.getName()))) {
            float f = Float.parseFloat(arg1.getName());

            // Add opcode and result register
            String returnStr = "CONST.S " + result.getName() + ", ";

            // Select constant from list of possible values
            switch (Float.toString(f)) {
                case "0.0":
                    returnStr += "0";
                    break;
                case "1.0", "-1.0":
                    returnStr += "1";
                    break;
                case "2.0", "-2.0":
                    returnStr += "2";
                    break;
                case "0.5", "-0.5":
                    returnStr += "3";
                    break;

                default:
                    throw new NoValueMatchException("Could not convert value to float, got: " + arg1.getName());
            }

            // Negate for negative value
            if (f < 0f) {
                returnStr += "\nNEG.S " + result.getName() + ", " + result.getName();
            }

            return returnStr;
        }

        // Check that scratch register is available
        if (result.getName().compareTo(arithScratchReg) == 0) {
            throw new InvalidRegisterException("Register " + arithScratchReg + " must be unused for float assignments");
        }

        // Convert float to its bit representation
        int bits = Float.floatToIntBits(Float.parseFloat(arg1.getName()));
        // Insert float as bits in A_REG (scratchReg)
        String str = immediateAssignment(bits, arithScratchReg) + "\n";
        // Transferring bits into F_REG (without type cast)
        str += "WFR " + result.getName() + ", " + arithScratchReg;

        return str;
    }
}
