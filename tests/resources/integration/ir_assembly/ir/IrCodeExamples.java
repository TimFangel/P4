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
    List<IrInstructionInterface> basicArithmeticInstructions = new ArrayList<>();
    List<IrInstructionInterface> ifElseStatements = new ArrayList<>();
    List<IrInstructionInterface> functionCalls = new ArrayList<>();
    List<IrInstructionInterface> whileStatement = new ArrayList<>();

    public IrCodeExamples() {
        emptyProgram.add(new IrInstruction(IrOperator.SEPARATOR, null, null, null));
        emptyProgram.add(new IrInstruction(IrOperator.LABEL, null, null, new IrValue("MAIN", Type.LABEL)));
        emptyProgram.add(new IrInstruction(IrOperator.FEED_WD, null, null, new IrValue("t0", Type.INT_T)));
        emptyProgram.add(new IrInstruction(IrOperator.GOTO, null, null, new IrValue("MAIN", Type.LABEL)));

        basicArithmeticInstructions.add(new IrInstruction(IrOperator.SEPARATOR, null, null, null));
        basicArithmeticInstructions
                .add(new IrInstruction(IrOperator.LABEL, null, null, new IrValue("MAIN", Type.LABEL)));
        basicArithmeticInstructions.add(
                new IrInstruction(IrOperator.ASS, new IrValue("22", Type.INT_T), null,
                        new IrValue("t0", Type.INT_T)));
        basicArithmeticInstructions.add(
                new IrInstruction(IrOperator.ASS, new IrValue("17", Type.INT_T), null,
                        new IrValue("t2", Type.INT_T)));
        basicArithmeticInstructions.add(new IrInstruction(IrOperator.ADD, new IrValue("t0", Type.INT_T),
                new IrValue("t2", Type.INT_T), new IrValue("t3", Type.INT_T)));
        basicArithmeticInstructions.add(
                new IrInstruction(IrOperator.ASS, new IrValue("t3", Type.INT_T), null,
                        new IrValue("t1", Type.INT_T)));
        basicArithmeticInstructions.add(
                new IrInstruction(IrOperator.ASS, new IrValue("50", Type.INT_T), null,
                        new IrValue("t5", Type.INT_T)));
        basicArithmeticInstructions.add(new IrInstruction(IrOperator.SUB, new IrValue("t1", Type.INT_T),
                new IrValue("t5", Type.INT_T), new IrValue("t6", Type.INT_T)));
        basicArithmeticInstructions.add(
                new IrInstruction(IrOperator.ASS, new IrValue("t6", Type.INT_T), null,
                        new IrValue("t4", Type.INT_T)));
        basicArithmeticInstructions.add(
                new IrInstruction(IrOperator.ASS, new IrValue("4", Type.INT_T), null,
                        new IrValue("t7", Type.INT_T)));
        basicArithmeticInstructions.add(new IrInstruction(IrOperator.MOD, new IrValue("t1", Type.INT_T),
                new IrValue("t7", Type.INT_T), new IrValue("t8", Type.INT_T)));
        basicArithmeticInstructions.add(new IrInstruction(IrOperator.ASS, new IrValue("t8", Type.INT_T), null,
                new IrValue("t0", Type.INT_T)));
        basicArithmeticInstructions
                .add(new IrInstruction(IrOperator.ASS, new IrValue("101.5", Type.FLOAT_T), null,
                        new IrValue("t9", Type.FLOAT_T)));
        basicArithmeticInstructions
                .add(new IrInstruction(IrOperator.ASS, new IrValue("-17.0", Type.FLOAT_T), null,
                        new IrValue("t10", Type.FLOAT_T)));
        basicArithmeticInstructions.add(new IrInstruction(IrOperator.ADD, new IrValue("t9", Type.FLOAT_T),
                new IrValue("t10", Type.FLOAT_T), new IrValue("t12", Type.FLOAT_T)));
        basicArithmeticInstructions
                .add(new IrInstruction(IrOperator.FLOAT_TO_INT, new IrValue("t12", Type.FLOAT_T),
                        null, new IrValue("t13", Type.INT_T)));
        basicArithmeticInstructions.add(
                new IrInstruction(IrOperator.ASS, new IrValue("7", Type.INT_T), null,
                        new IrValue("t14", Type.INT_T)));
        basicArithmeticInstructions.add(new IrInstruction(IrOperator.MOD, new IrValue("t13", Type.INT_T),
                new IrValue("t14", Type.INT_T), new IrValue("t15", Type.INT_T)));
        basicArithmeticInstructions.add(new IrInstruction(IrOperator.ASS, new IrValue("t15", Type.INT_T), null,
                new IrValue("t11", Type.INT_T)));
        basicArithmeticInstructions
                .add(new IrInstruction(IrOperator.FEED_WD, null, null, new IrValue("t16", Type.INT_T)));
        basicArithmeticInstructions
                .add(new IrInstruction(IrOperator.GOTO, null, null, new IrValue("MAIN", Type.LABEL)));

        ifElseStatements.add(new IrInstruction(IrOperator.SEPARATOR, null, null, null));
        ifElseStatements.add(new IrInstruction(IrOperator.LABEL, null, null, new IrValue("MAIN", Type.LABEL)));
        ifElseStatements.add(
                new IrInstruction(IrOperator.ASS, new IrValue("10", Type.INT_T), null,
                        new IrValue("t0", Type.INT_T)));
        ifElseStatements.add(
                new IrInstruction(IrOperator.ASS, new IrValue("5", Type.INT_T), null,
                        new IrValue("t2", Type.INT_T)));
        ifElseStatements.add(
                new IrInstruction(IrOperator.ASS, new IrValue("7", Type.INT_T), null,
                        new IrValue("t3", Type.INT_T)));
        ifElseStatements.add(new IrInstruction(IrOperator.GT, new IrValue("t2", Type.INT_T),
                new IrValue("t3", Type.INT_T), new IrValue("t4", Type.BOOL_T)));
        ifElseStatements.add(new IrInstruction(IrOperator.ASS, new IrValue("t4", Type.BOOL_T), null,
                new IrValue("t1", Type.BOOL_T)));
        ifElseStatements.add(new IrInstruction(IrOperator.NOT, new IrValue("t1", Type.BOOL_T), null,
                new IrValue("t5", Type.BOOL_T)));
        ifElseStatements.add(new IrInstruction(IrOperator.ASS, new IrValue("t5", Type.BOOL_T), null,
                new IrValue("t1", Type.BOOL_T)));
        ifElseStatements.add(new IrInstruction(IrOperator.IF_FALSE, new IrValue("t1", Type.BOOL_T), null,
                new IrValue("L0", Type.LABEL)));
        ifElseStatements.add(
                new IrInstruction(IrOperator.ASS, new IrValue("100", Type.INT_T), null,
                        new IrValue("t0", Type.INT_T)));
        ifElseStatements.add(new IrInstruction(IrOperator.GOTO, null, null, new IrValue("L1", Type.LABEL)));
        ifElseStatements.add(new IrInstruction(IrOperator.LABEL, null, null, new IrValue("L0", Type.LABEL)));
        ifElseStatements.add(new IrInstruction(IrOperator.NOT, new IrValue("t1", Type.BOOL_T), null,
                new IrValue("t6", Type.BOOL_T)));
        ifElseStatements.add(new IrInstruction(IrOperator.IF_FALSE, new IrValue("t6", Type.BOOL_T), null,
                new IrValue("L2", Type.LABEL)));
        ifElseStatements.add(new IrInstruction(IrOperator.ASS, new IrValue("-100", Type.INT_T), null,
                new IrValue("t0", Type.INT_T)));
        ifElseStatements.add(new IrInstruction(IrOperator.GOTO, null, null, new IrValue("L3", Type.LABEL)));
        ifElseStatements.add(new IrInstruction(IrOperator.LABEL, null, null, new IrValue("L2", Type.LABEL)));
        ifElseStatements.add(
                new IrInstruction(IrOperator.ASS, new IrValue("50", Type.INT_T), null,
                        new IrValue("t0", Type.INT_T)));
        ifElseStatements.add(new IrInstruction(IrOperator.LABEL, null, null, new IrValue("L3", Type.LABEL)));
        ifElseStatements.add(new IrInstruction(IrOperator.LABEL, null, null, new IrValue("L1", Type.LABEL)));
        ifElseStatements.add(new IrInstruction(IrOperator.FEED_WD, null, null, new IrValue("t7", Type.INT_T)));
        ifElseStatements.add(new IrInstruction(IrOperator.GOTO, null, null, new IrValue("MAIN", Type.LABEL)));

        // Function "one"
        functionCalls.add(new IrInstruction(IrOperator.FUNC_INFO, new IrValue("one", Type.FUNCTION), null,
                new IrValue("t0", Type.INT_T)));
        functionCalls
                .add(new IrInstruction(IrOperator.ASS, new IrValue("2", Type.INT_T), null,
                        new IrValue("t1", Type.INT_T)));
        functionCalls.add(new IrInstruction(IrOperator.MUL, new IrValue("t1", Type.INT_T),
                new IrValue("t0", Type.INT_T), new IrValue("t2", Type.INT_T)));
        functionCalls.add(new IrInstruction(IrOperator.RET, null, null, new IrValue("t2", Type.INT_T)));

        // Function "two"
        functionCalls.add(new IrInstruction(IrOperator.FUNC_INFO, new IrValue("two", Type.FUNCTION), null,
                new IrValue("t3", Type.FLOAT_T)));
        functionCalls.add(
                new IrInstruction(IrOperator.ASS, new IrValue("3", Type.INT_T), null,
                        new IrValue("t4", Type.INT_T)));
        functionCalls.add(new IrInstruction(IrOperator.FLOAT_TO_INT, new IrValue("t3", Type.FLOAT_T), null,
                new IrValue("t5", Type.INT_T)));
        functionCalls.add(new IrInstruction(IrOperator.MUL, new IrValue("t4", Type.INT_T),
                new IrValue("t5", Type.INT_T), new IrValue("t6", Type.INT_T)));
        functionCalls.add(new IrInstruction(IrOperator.RET, null, null, new IrValue("t6", Type.INT_T)));

        // Function "three"
        functionCalls.add(new IrInstruction(IrOperator.FUNC_INFO, new IrValue("three", Type.FUNCTION), null,
                new IrValue("t7", Type.BOOL_T)));
        functionCalls.add(new IrInstruction(IrOperator.RET, null, null, new IrValue("100", Type.INT_T)));

        // Function "four"
        functionCalls.add(new IrInstruction(IrOperator.FUNC_INFO, new IrValue("four", Type.FUNCTION), null,
                new IrValue("t8", Type.INT_T)));
        functionCalls.add(new IrInstruction(IrOperator.ASS, new IrValue("2.0", Type.FLOAT_T), null,
                new IrValue("t9", Type.FLOAT_T)));
        functionCalls.add(new IrInstruction(IrOperator.INT_TO_FLOAT, new IrValue("t8", Type.INT_T), null,
                new IrValue("t10", Type.FLOAT_T)));
        functionCalls.add(new IrInstruction(IrOperator.MUL, new IrValue("t9", Type.FLOAT_T),
                new IrValue("t10", Type.FLOAT_T), new IrValue("t11", Type.FLOAT_T)));
        functionCalls.add(new IrInstruction(IrOperator.RET, null, null, new IrValue("t11", Type.FLOAT_T)));

        // Function "five"
        functionCalls.add(new IrInstruction(IrOperator.FUNC_INFO, new IrValue("five", Type.FUNCTION), null,
                new IrValue("t12", Type.FLOAT_T)));
        functionCalls.add(new IrInstruction(IrOperator.ASS, new IrValue("3.0", Type.FLOAT_T), null,
                new IrValue("t13", Type.FLOAT_T)));
        functionCalls.add(new IrInstruction(IrOperator.MUL, new IrValue("t13", Type.FLOAT_T),
                new IrValue("t12", Type.FLOAT_T), new IrValue("t14", Type.FLOAT_T)));
        functionCalls.add(new IrInstruction(IrOperator.RET, null, null, new IrValue("t14", Type.FLOAT_T)));

        // Function "six"
        functionCalls.add(new IrInstruction(IrOperator.FUNC_INFO, new IrValue("six", Type.FUNCTION), null,
                new IrValue("t15", Type.BOOL_T)));
        functionCalls.add(new IrInstruction(IrOperator.RET, null, null, new IrValue("100.0", Type.FLOAT_T)));

        // Function "seven"
        functionCalls.add(new IrInstruction(IrOperator.FUNC_INFO, new IrValue("seven", Type.FUNCTION), null,
                new IrValue("t16", Type.INT_T)));
        functionCalls.add(new IrInstruction(IrOperator.RET, null, null, new IrValue("true", Type.BOOL_T)));

        // Function "eight"
        functionCalls.add(new IrInstruction(IrOperator.FUNC_INFO, new IrValue("eight", Type.FUNCTION), null,
                new IrValue("t17", Type.FLOAT_T)));
        functionCalls.add(new IrInstruction(IrOperator.RET, null, null, new IrValue("true", Type.BOOL_T)));

        // Function "nine"
        functionCalls.add(new IrInstruction(IrOperator.FUNC_INFO, new IrValue("nine", Type.FUNCTION), null,
                new IrValue("t18", Type.BOOL_T)));
        functionCalls.add(new IrInstruction(IrOperator.RET, null, null, new IrValue("true", Type.BOOL_T)));

        // Main block begins
        functionCalls.add(new IrInstruction(IrOperator.SEPARATOR, null, null, null));
        functionCalls.add(new IrInstruction(IrOperator.LABEL, null, null, new IrValue("MAIN", Type.LABEL)));

        // Call int functions
        functionCalls.add(new IrInstruction(IrOperator.CALL, new IrValue("2", Type.INT_T),
                new IrValue("one", Type.FUNCTION), new IrValue("t20", Type.INT_T)));
        functionCalls.add(new IrInstruction(IrOperator.ASS, new IrValue("t20", Type.INT_T), null,
                new IrValue("t19", Type.INT_T)));
        functionCalls.add(new IrInstruction(IrOperator.CALL, new IrValue("3.0", Type.FLOAT_T),
                new IrValue("two", Type.FUNCTION), new IrValue("t22", Type.INT_T)));
        functionCalls.add(new IrInstruction(IrOperator.ASS, new IrValue("t22", Type.INT_T), null,
                new IrValue("t21", Type.INT_T)));
        functionCalls.add(new IrInstruction(IrOperator.CALL, new IrValue("true", Type.BOOL_T),
                new IrValue("three", Type.FUNCTION), new IrValue("t24", Type.INT_T)));
        functionCalls.add(new IrInstruction(IrOperator.ASS, new IrValue("t24", Type.INT_T), null,
                new IrValue("t23", Type.INT_T)));

        // Call float functions
        functionCalls.add(new IrInstruction(IrOperator.CALL, new IrValue("2", Type.INT_T),
                new IrValue("four", Type.FUNCTION), new IrValue("t26", Type.FLOAT_T)));
        functionCalls.add(new IrInstruction(IrOperator.ASS, new IrValue("t26", Type.FLOAT_T), null,
                new IrValue("t25", Type.FLOAT_T)));
        functionCalls.add(new IrInstruction(IrOperator.CALL, new IrValue("3.0", Type.FLOAT_T),
                new IrValue("five", Type.FUNCTION), new IrValue("t28", Type.FLOAT_T)));
        functionCalls.add(new IrInstruction(IrOperator.ASS, new IrValue("t28", Type.FLOAT_T), null,
                new IrValue("t27", Type.FLOAT_T)));
        functionCalls.add(new IrInstruction(IrOperator.CALL, new IrValue("true", Type.BOOL_T),
                new IrValue("six", Type.FUNCTION), new IrValue("t30", Type.FLOAT_T)));
        functionCalls.add(new IrInstruction(IrOperator.ASS, new IrValue("t30", Type.FLOAT_T), null,
                new IrValue("t29", Type.FLOAT_T)));

        // Call bool functions
        functionCalls.add(new IrInstruction(IrOperator.CALL, new IrValue("2", Type.INT_T),
                new IrValue("seven", Type.FUNCTION), new IrValue("t32", Type.BOOL_T)));
        functionCalls.add(new IrInstruction(IrOperator.ASS, new IrValue("t32", Type.BOOL_T), null,
                new IrValue("t31", Type.BOOL_T)));
        functionCalls.add(new IrInstruction(IrOperator.CALL, new IrValue("3.0", Type.FLOAT_T),
                new IrValue("eight", Type.FUNCTION), new IrValue("t34", Type.BOOL_T)));
        functionCalls.add(new IrInstruction(IrOperator.ASS, new IrValue("t34", Type.BOOL_T), null,
                new IrValue("t33", Type.BOOL_T)));
        functionCalls.add(new IrInstruction(IrOperator.CALL, new IrValue("true", Type.BOOL_T),
                new IrValue("nine", Type.FUNCTION), new IrValue("t36", Type.BOOL_T)));
        functionCalls.add(new IrInstruction(IrOperator.ASS, new IrValue("t36", Type.BOOL_T), null,
                new IrValue("t35", Type.BOOL_T)));

        functionCalls.add(new IrInstruction(IrOperator.FEED_WD, null, null, new IrValue("t37", Type.INT_T)));
        functionCalls.add(new IrInstruction(IrOperator.GOTO, null, null, new IrValue("MAIN", Type.LABEL)));

        whileStatement.add(new IrInstruction(IrOperator.ASS, new IrValue("1000", Type.INT_T), null,
                new IrValue("t0", Type.INT_T)));
        whileStatement.add(new IrInstruction(IrOperator.SEPARATOR, null, null, null));
        whileStatement.add(new IrInstruction(IrOperator.LABEL, null, null, new IrValue("MAIN", Type.LABEL)));
        whileStatement.add(new IrInstruction(IrOperator.LABEL, null, null, new IrValue("L0", Type.LABEL)));
        whileStatement.add(
                new IrInstruction(IrOperator.ASS, new IrValue("100", Type.INT_T), null,
                        new IrValue("t1", Type.INT_T)));
        whileStatement.add(new IrInstruction(IrOperator.GT, new IrValue("t0", Type.INT_T),
                new IrValue("t1", Type.INT_T), new IrValue("t2", Type.BOOL_T)));
        whileStatement.add(new IrInstruction(IrOperator.IF_FALSE, new IrValue("t2", Type.BOOL_T), null,
                new IrValue("L1", Type.LABEL)));
        whileStatement.add(
                new IrInstruction(IrOperator.ASS, new IrValue("2", Type.INT_T), null,
                        new IrValue("t3", Type.INT_T)));
        whileStatement.add(new IrInstruction(IrOperator.SUB, new IrValue("t0", Type.INT_T),
                new IrValue("t3", Type.INT_T), new IrValue("t4", Type.INT_T)));
        whileStatement.add(
                new IrInstruction(IrOperator.ASS, new IrValue("t4", Type.INT_T), null,
                        new IrValue("t0", Type.INT_T)));
        whileStatement.add(new IrInstruction(IrOperator.GOTO, null, null, new IrValue("L0", Type.LABEL)));
        whileStatement.add(new IrInstruction(IrOperator.LABEL, null, null, new IrValue("L1", Type.LABEL)));
        whileStatement.add(new IrInstruction(IrOperator.ASS, new IrValue("1000", Type.INT_T), null,
                new IrValue("t0", Type.INT_T)));
        whileStatement.add(new IrInstruction(IrOperator.FEED_WD, null, null, new IrValue("t5", Type.INT_T)));
        whileStatement.add(new IrInstruction(IrOperator.GOTO, null, null, new IrValue("MAIN", Type.LABEL)));
    }

    public List<IrInstructionInterface> getIrInstructionSet(String instructionSetName) {
        switch (instructionSetName) {
            case "emptyProgram":
                return emptyProgram;
            case "basicArithmeticInstructions":
                return basicArithmeticInstructions;
            case "ifElseStatements":
                return ifElseStatements;
            case "functionCalls":
                return functionCalls;
            case "whileStatement":
                return whileStatement;
            default:
                return new ArrayList<IrInstructionInterface>();
        }
    }
}
