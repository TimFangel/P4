package ir;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import exception.TypeCastException;
import frontend.abstract_syntax.component.Component;
import frontend.abstract_syntax.component.constants.DirectionComp;
import frontend.abstract_syntax.component.constants.ProtocolComp;
import frontend.abstract_syntax.component.constants.component_types.DirectionType;
import frontend.abstract_syntax.component.constants.component_types.ProtocolType;
import frontend.abstract_syntax.expression.Cast;
import frontend.abstract_syntax.expression.Expr;
import frontend.abstract_syntax.expression.FuncCall;
import frontend.abstract_syntax.expression.MemberAccess;
import frontend.abstract_syntax.expression.Operand;
import frontend.abstract_syntax.expression.VarExpr;
import frontend.abstract_syntax.expression.arith_expression.ArithBinaryOpExpr;
import frontend.abstract_syntax.expression.arith_expression.ArithUnaryOpExpr;
import frontend.abstract_syntax.expression.bool_expression.BoolBinaryOpExpr;
import frontend.abstract_syntax.expression.bool_expression.BoolUnaryOpExpr;
import frontend.abstract_syntax.expression.enums.ArithBinaryOp;
import frontend.abstract_syntax.expression.enums.ArithUnaryOp;
import frontend.abstract_syntax.expression.enums.BoolBinaryOp;
import frontend.abstract_syntax.expression.enums.BoolUnaryOp;
import frontend.abstract_syntax.function.FuncDecl;
import frontend.abstract_syntax.program.Program;
import frontend.abstract_syntax.statement.BlockStmt;
import frontend.abstract_syntax.statement.Decl;
import frontend.abstract_syntax.statement.main_statement.AssStmt;
import frontend.abstract_syntax.statement.main_statement.IfStmt;
import frontend.abstract_syntax.statement.main_statement.ReturnStmt;
import frontend.abstract_syntax.statement.main_statement.WhileStmt;
import frontend.abstract_syntax.type.Type;
import frontend.abstract_syntax.value.Bool;
import frontend.abstract_syntax.value.FloatNum;
import frontend.abstract_syntax.value.IntNum;
import frontend.symbol_table.ComponentSymbol;
import frontend.symbol_table.FunctionSymbol;
import frontend.symbol_table.VariableSymbol;

class IrGeneratorTest {
    private IrGenerator irGenerator;

    // Runs this method before each test
    @BeforeEach
    void setup() {
        irGenerator = new IrGenerator();

    }

    // Test counters start at 0
    @Test
    void testCounters() {
        Assertions.assertEquals(0, irGenerator.getTempCounter());
        Assertions.assertEquals(0, irGenerator.getLabelCounter());
    }

    // Test current function is null
    @Test
    void testCurrentFunction() {
        Assertions.assertNull(irGenerator.getCurrentFunction());
    }

    // Test that new labels gets created correctly. Followed medium guide
    @Test
    void testNewLabel() throws Exception {

        // Get the private method by name and parameter types
        Method newLabelMethod = IrGenerator.class.getDeclaredMethod("newLabel");

        // Make the private method accessible
        newLabelMethod.setAccessible(true);

        // Invoke the private method
        String label0 = (String) newLabelMethod.invoke(irGenerator);
        String label1 = (String) newLabelMethod.invoke(irGenerator);

        // Check that first label is named L0, second label is L1 and that they are not
        // the same
        Assertions.assertEquals("L0", label0);
        Assertions.assertEquals("L1", label1);
        Assertions.assertNotEquals("Label0:" + label0, "Label1:" + label1);

    }

    // Connects type to t0, t1.. etc
    @Test
    void testNewTempType() throws Exception {

        // Get the private method by name and parameter types
        Method newTempTypeMethod = IrGenerator.class.getDeclaredMethod("newTemp", Type.class);

        // Make the private method accessible
        newTempTypeMethod.setAccessible(true);

        // Invoke the private method
        IrValue temp0 = (IrValue) newTempTypeMethod.invoke(irGenerator, Type.INT_T);
        IrValue temp1 = (IrValue) newTempTypeMethod.invoke(irGenerator, Type.FLOAT_T);

        // Check that first label is named L0, second label is L1 and that they are not
        // the same
        Assertions.assertEquals("t0", temp0.getName());
        Assertions.assertEquals(Type.INT_T, temp0.getType());
        Assertions.assertNotEquals("t8", temp0.getName());
        Assertions.assertNotEquals(Type.FLOAT_T, temp0.getType());

        Assertions.assertEquals("t1", temp1.getName());
        Assertions.assertEquals(Type.FLOAT_T, temp1.getType());

        Assertions.assertNotEquals(temp0, temp1);

    }

    // Connects t0, t1..., to symbols
    @Test
    void testNewTempSymbol() throws Exception {

        VariableSymbol testVariableSymbol = new VariableSymbol("x", Type.INT_T);

        // Get the private method by name and parameter types
        Method newTempSymbolMethod = IrGenerator.class.getDeclaredMethod("newTemp", VariableSymbol.class);

        // Make the private method accessible
        newTempSymbolMethod.setAccessible(true);

        // Invoke the private method
        IrValue result = (IrValue) newTempSymbolMethod.invoke(irGenerator, testVariableSymbol);

        // Check that the name and type is correct
        Assertions.assertEquals("t0", result.getName());
        Assertions.assertEquals(Type.INT_T, result.getType());

    }

    // Declare function first, then find scope
    // Method uses a private field so it needs reflection
    @Test
    void testCreateIR() throws Exception {

        IrValue paramIrValue = new IrValue("x", Type.INT_T);

        IrFunction newFunction = new IrFunction("funcTest", paramIrValue,
                Type.INT_T);

        // Create field called currentFunctionField with the getDeclaredField method
        // getDeclaredField method makes access to currentFunction private field
        Field currentFunctionField = IrGenerator.class.getDeclaredField("currentFunction");

        // Make private field accessible
        currentFunctionField.setAccessible(true);

        // Sets the newFunction to currentFunctionField in irGenerator
        currentFunctionField.set(irGenerator, newFunction);

        IrInstruction irInstruction = new IrInstruction(null, paramIrValue, paramIrValue, paramIrValue);

        // Creates access to private method CreateIr
        Method createIrMethod = IrGenerator.class.getDeclaredMethod("createIR", IrInstructionInterface.class);

        createIrMethod.setAccessible(true);

        createIrMethod.invoke(irGenerator, irInstruction);

        Assertions.assertTrue(newFunction.getFuncBody().contains(irInstruction));

    }

    // Public method, does not need reflection
    // Valid values: Int, float and bool
    @Test
    void testGenerateValueInt() {
        // Expr. The AST node
        IntNum intNum = new IntNum(10);

        IrValue resultInt = irGenerator.generateValue(intNum);

        Assertions.assertEquals("10", resultInt.getName());
        Assertions.assertEquals(Type.INT_T, resultInt.getType());

    }

    @Test
    void testGenerateValueFloat() {
        FloatNum floatNum = new FloatNum(12.5f);

        IrValue resultFloat = irGenerator.generateValue(floatNum);
        Assertions.assertEquals("12.5", resultFloat.getName());
        Assertions.assertEquals(Type.FLOAT_T, resultFloat.getType());

    }

    @Test
    void testGenerateValueBool() {
        Bool bool = new Bool(true);

        IrValue resultBool = irGenerator.generateValue(bool);
        Assertions.assertEquals("true", resultBool.getName());
        Assertions.assertEquals(Type.BOOL_T, resultBool.getType());

    }

    /*--------------------------TEST FOR GENERATE EXPRESSIONS----------------------------------- */

    @Test
    void testGenerateExprArithBinaryOpExp() {

        int expectedIrSize = 3;

        IntNum leftIntNum = new IntNum(10);
        Operand leftOperand = new Operand(0, leftIntNum);

        IntNum rightIntNum = new IntNum(20);
        Operand rightOperand = new Operand(0, rightIntNum);

        ArithBinaryOpExpr arithBinaryOpExpr = new ArithBinaryOpExpr(0, ArithBinaryOp.ADD, leftOperand, rightOperand);

        // irGenerator generates the expr
        IrValue result = irGenerator.generateExpr(arithBinaryOpExpr);

        Assertions.assertEquals("t2", result.getName()); // t0 = 10 + 20
        Assertions.assertEquals(Type.INT_T, result.getType());

        // Verify that only ONE Ir was added to the code
        Assertions.assertEquals(expectedIrSize, irGenerator.getCode().size());
    }

    @Test
    void testGenerateExprArithUnaryOpExp() {
        int expectedIrSize = 1;

        IntNum intNum = new IntNum(10);

        Operand operand = new Operand(0, intNum);
        ArithUnaryOpExpr arithUnaryOpExpr = new ArithUnaryOpExpr(0, ArithUnaryOp.NEG, operand);

        IrValue result = irGenerator.generateExpr(arithUnaryOpExpr);

        Assertions.assertEquals("-10", result.getName());
        Assertions.assertEquals(Type.INT_T, result.getType());

        // Verify that the code contains 1 ir
        Assertions.assertEquals(expectedIrSize, irGenerator.getCode().size());

    }

    @Test
    void testGenerateExprBoolBinaryOpExpr() {
        int expectedIrSize = 3;

        Bool leftBool = new Bool(true);
        Operand leftOperand = new Operand(0, leftBool);

        Bool rightBool = new Bool(true);
        Operand rightOperand = new Operand(0, rightBool);

        BoolBinaryOpExpr boolBinaryOpExpr = new BoolBinaryOpExpr(0, BoolBinaryOp.AND, leftOperand, rightOperand);

        IrValue result = irGenerator.generateExpr(boolBinaryOpExpr);

        Assertions.assertEquals("t2", result.getName());
        Assertions.assertEquals(Type.BOOL_T, result.getType());

        // Verify that the code contains 1 ir
        Assertions.assertEquals(expectedIrSize, irGenerator.getCode().size());

    }

    @Test
    void testGenerateBoolUnaryOpExpr() {
        int expectedIrSize = 1;
        Bool bool = new Bool(true);
        Operand operand = new Operand(0, bool);

        BoolUnaryOpExpr boolUnaryOpExpr = new BoolUnaryOpExpr(0, BoolUnaryOp.NOT, operand);

        IrValue result = irGenerator.generateExpr(boolUnaryOpExpr);

        Assertions.assertEquals("false", result.getName());
        Assertions.assertEquals(Type.BOOL_T, result.getType());

        // Verify that function body contains 1 ir
        Assertions.assertEquals(expectedIrSize, irGenerator.getCode().size());

    }

    @Test
    void testGenerateExprOperand() {
        IntNum intNum = new IntNum(10);
        Operand operand = new Operand(0, intNum);

        IrValue result = irGenerator.generateExpr(operand);

        Assertions.assertEquals("10", result.getName());
        Assertions.assertEquals(Type.INT_T, result.getType());

    }

    @Test
    void testGenerateExprTypeCast() {
        FloatNum floatNum = new FloatNum(10.5f);
        Operand operand = new Operand(0, floatNum);

        Cast cast = new Cast(0, Type.INT_T, operand);

        IrValue result = irGenerator.generateExpr(cast);

        Assertions.assertEquals(Type.INT_T, result.getType());

    }

    @Test
    void testGenerateFuncCall() {
        IntNum intNum = new IntNum(10);
        Operand operand = new Operand(0, intNum);

        FunctionSymbol functionSymbol = new FunctionSymbol("x", Type.INT_T);

        // Initialize func parameter and connect them to function symbol
        VariableSymbol functionParamVarSymbol = new VariableSymbol("parameterVariable", Type.INT_T);
        functionSymbol.setParameterSymbolRef(functionParamVarSymbol);

        // FuncCall = AST builder for function call
        FuncCall funcCall = new FuncCall(0, "func", operand);

        funcCall.setFunctionSymbolRef(functionSymbol);

        IrValue result = irGenerator.generateExpr(funcCall);

        Assertions.assertEquals("t0", result.getName());
        Assertions.assertEquals(Type.INT_T, result.getType());

    }

    @Test
    void testGenerateExprVarExpr() {
        VariableSymbol variableSymbol = new VariableSymbol("x", Type.INT_T);

        // Set a temp name to verify later
        variableSymbol.setIrName("t0");

        VarExpr varExpr = new VarExpr(0, "x");

        varExpr.setSymbolRef(variableSymbol);

        IrValue result = irGenerator.generateExpr(varExpr);

        Assertions.assertEquals("t0", result.getName());
        Assertions.assertEquals(Type.INT_T, result.getType());
    }

    @Test
    void testGenerateExprMemberAccess() {
        VariableSymbol variableSymbol = new VariableSymbol("x", Type.INT_T);

        variableSymbol.setIrName("t0");
        MemberAccess memberAccess = new MemberAccess(0, "x", "y");

        memberAccess.setSymbolRef(variableSymbol);

        IrValue result = irGenerator.generateExpr(memberAccess);

        Assertions.assertEquals("t0", result.getName());
        Assertions.assertEquals(Type.INT_T, result.getType());
    }

    /*--------------------------TESTS FOR GENERATE STATEMENTS----------------------------------- */

    @Test
    void testGenerateStmtDeclOperandExpr() {
        int expectedIrSize = 1;

        VariableSymbol variableSymbol = new VariableSymbol("operandExpr", Type.INT_T);

        IntNum intNum = new IntNum(10);
        Operand operand = new Operand(0, intNum);

        Decl operandExpr = new Decl(0, Type.INT_T, "operandExpr", operand);

        operandExpr.setSymbolRef(variableSymbol);

        // Method is a void, so it should not be declared as IrValue
        irGenerator.generateStmt(operandExpr);

        // Verify that the code contains 1 ir instruction
        Assertions.assertEquals(expectedIrSize, irGenerator.getCode().size());

    }

    @Test
    void testGenerateDeclArithExpr() {
        int expectedIrSize = 4;
        VariableSymbol variableSymbol = new VariableSymbol("arithExpr", Type.INT_T);

        IntNum leftNum = new IntNum(5);
        IntNum rightNum = new IntNum(4);

        Expr exprLeft = new Operand(0, leftNum);
        Expr exprRight = new Operand(0, rightNum);

        ArithBinaryOpExpr arithBinOpExpr = new ArithBinaryOpExpr(0, ArithBinaryOp.ADD, exprLeft, exprRight);

        Decl arithExpr = new Decl(0, Type.INT_T, "arithExpr", arithBinOpExpr);

        arithExpr.setSymbolRef(variableSymbol);

        // Method is a void, so it should not be declared as IrValue
        irGenerator.generateStmt(arithExpr);

        // Verify that the code contains 2 ir instruction
        Assertions.assertEquals(expectedIrSize, irGenerator.getCode().size());

    }

    @Test
    void testGenerateAssStm() {

        int expectedIrSize = 1;

        VariableSymbol variableSymbol = new VariableSymbol("expr", Type.INT_T);
        variableSymbol.setIrName("t0");

        IntNum intNum = new IntNum(10);
        Operand operand = new Operand(0, intNum);

        AssStmt assStmt = new AssStmt(0, "assStmt", operand);
        assStmt.setSymbolRef(variableSymbol);

        irGenerator.generateStmt(assStmt);

        // Verify that the code contains 1 ir instruction
        Assertions.assertEquals(expectedIrSize, irGenerator.getCode().size());
    }

    @Test
    void testGenerateIfStm() {

        int expectedIrSize = 4;

        Bool bool = new Bool(true);
        Operand condition = new Operand(0, bool);

        IntNum intNum = new IntNum(10);
        Operand operand = new Operand(0, intNum);
        IntNum intNum2 = new IntNum(20);
        Operand operand2 = new Operand(0, intNum2);

        Decl declThen = new Decl(0, Type.INT_T, "decl", operand);
        BlockStmt thensStmt = new BlockStmt(0, declThen);

        Decl declElse = new Decl(0, Type.INT_T, "decl", operand2);
        BlockStmt elseStmt = new BlockStmt(0, declElse);

        IfStmt ifStmt = new IfStmt(0, condition, thensStmt, elseStmt);

        irGenerator.generateStmt(ifStmt);

        // Verify that 4 ir instruction was created
        Assertions.assertEquals(expectedIrSize, irGenerator.getCode().size());
    }

    @Test
    void testGenerateWhileStmt() {

        int expectedIrSize = 4;

        Bool bool = new Bool(true);
        Operand condition = new Operand(0, bool);

        IntNum intNum = new IntNum(10);
        Operand operand = new Operand(0, intNum);

        Decl whileBody = new Decl(0, Type.INT_T, "decl", operand);
        BlockStmt blockStmt = new BlockStmt(0, whileBody);

        WhileStmt whileStmt = new WhileStmt(0, condition, blockStmt);

        irGenerator.generateStmt(whileStmt);

        // Verify that 4 ir instruction was created
        Assertions.assertEquals(expectedIrSize, irGenerator.getCode().size());
    }

    @Test
    void testGenerateStmtBlockStm() {
        int expectedIrSize = 1;

        IntNum intNum = new IntNum(10);
        Operand operand = new Operand(0, intNum);

        Decl decl = new Decl(0, Type.INT_T, "decl", operand);
        VariableSymbol variableSymbol = new VariableSymbol("expr", Type.INT_T);
        variableSymbol.setIrName("t0");
        decl.setSymbolRef(variableSymbol);

        BlockStmt blockStmt = new BlockStmt(0, decl);

        irGenerator.generateStmt(blockStmt);

        // Verify that 1 ir instruction was created
        Assertions.assertEquals(expectedIrSize, irGenerator.getCode().size());

    }

    // Return stm for a func stmt
    @Test
    void testGenerateReturnStm() throws Exception {
        int expectedIrSize = 1;

        // Create a function for the func stmt
        IrValue paramIrValue = new IrValue("x", Type.INT_T);

        IrFunction newFunction = new IrFunction("funcTest", paramIrValue,
                Type.INT_T);

        // Create field called currentFunctionField with the getDeclaredField method
        // getDeclaredField method makes access to currentFunction private field
        Field currentFunctionField = IrGenerator.class.getDeclaredField("currentFunction");

        // Make private field accessible
        currentFunctionField.setAccessible(true);

        // Sets the newFunction to currentFunctionField in irGenerator
        currentFunctionField.set(irGenerator, newFunction);

        // Expr for return stmt
        IntNum intNum = new IntNum(10);
        Operand operand = new Operand(0, intNum);

        // The return stmt
        ReturnStmt returnStmt = new ReturnStmt(0, operand);

        FunctionSymbol functionSymbol = new FunctionSymbol("x", Type.INT_T);
        functionSymbol.setReturnIrName("t0");
        returnStmt.setSymbolRef(functionSymbol);

        irGenerator.generateStmt(returnStmt);

        List<IrInstructionInterface> a = irGenerator.getCode();

        // Verify that 1 ir instruction was created
        Assertions.assertEquals(expectedIrSize, newFunction.getFuncBody().size());

        // Reset the scope
        currentFunctionField.set(irGenerator, null);
    }

    @Test
    void testGenerateFuncDecl() {
        int expectedIrSize = 1;

        // Declaration for statement that will be used in blockStmt
        // Function declaration requires a blockstmt
        IntNum intNum = new IntNum(10);
        Operand operand = new Operand(0, intNum);
        Decl decl = new Decl(0, Type.INT_T, "decl", operand);
        VariableSymbol variableSymbol = new VariableSymbol("expr", Type.INT_T);
        decl.setSymbolRef(variableSymbol);

        // Make a statement for funcDecl
        BlockStmt blockStmt = new BlockStmt(0, decl);

        FuncDecl funcDecl = new FuncDecl(0, Type.INT_T, "x", Type.INT_T, "param", blockStmt);

        FunctionSymbol functionSymbol = new FunctionSymbol("expr", Type.INT_T);
        functionSymbol.setParameterSymbolRef(variableSymbol);
        funcDecl.setSymbolRef(functionSymbol);

        irGenerator.generateStmt(funcDecl);

        // Verify that 1 ir instruction was generated
        Assertions.assertEquals(expectedIrSize, irGenerator.getCode().size());
    }

    // COMP
    @Test
    void testGenerateComponentWithVariables() {

        int expectedIrSize = 1;

        // Component constant variable declaration
        String componentName = "x";
        IntNum porIntNum = new IntNum(2);
        Operand port = new Operand(0, porIntNum);
        ProtocolComp protocol = new ProtocolComp(0, ProtocolType.DIGITAL);
        IntNum intervalIntNum = new IntNum(1000);
        Operand interval = new Operand(0, intervalIntNum);
        DirectionComp direction = new DirectionComp(0, DirectionType.INPUT);

        // Component variable declaration
        IntNum intNum = new IntNum(1);
        Operand expr = new Operand(0, intNum);
        Decl decl = new Decl(0, Type.INT_T, "expr", expr);

        VariableSymbol variableSymbol = new VariableSymbol("variableSymbol", Type.INT_T);
        decl.setSymbolRef(variableSymbol);

        // List of declared variables in component
        List<Decl> variables = new ArrayList<>();

        Component component = new Component(0, componentName, port, protocol, interval, direction, variables);

        ComponentSymbol componentSymbol = new ComponentSymbol(componentName, Type.COMPONENT);
        component.setSymbolRef(componentSymbol);

        irGenerator.generateStmt(component);

        // Verify that one ir instruction was generated when one component is created
        Assertions.assertEquals(expectedIrSize, irGenerator.getCode().size());

    }

    /*--------------------------TEST FOR GENERATE PROGRAM----------------------------------- */

    @Test
    void testGenerateProgram() {

        int expectedIrSize = 7;

        // FUNCTION BLOCK

        // Declare function for the function block
        IntNum funcIntNum = new IntNum(10);
        Operand funcOperand = new Operand(0, funcIntNum);

        Decl funcVarDecl = new Decl(0, Type.INT_T, "decl", funcOperand);

        VariableSymbol funcVariableSymbol = new VariableSymbol("expr", Type.INT_T);
        funcVarDecl.setSymbolRef(funcVariableSymbol);

        // Make a statement for funcDecl
        BlockStmt functionBlock = new BlockStmt(0, funcVarDecl);

        FuncDecl funcDecl = new FuncDecl(0, Type.INT_T, "x", Type.INT_T, "param", functionBlock);

        // SETUP BLOCK WITH COMPONENT
        // Component block declared first

        // Component constant variable declaration
        String componentName = "x";
        IntNum porIntNum = new IntNum(2);
        Operand port = new Operand(0, porIntNum);
        ProtocolComp protocol = new ProtocolComp(0, ProtocolType.DIGITAL);
        IntNum intervalIntNum = new IntNum(1000);
        Operand interval = new Operand(0, intervalIntNum);
        DirectionComp direction = new DirectionComp(0, DirectionType.INPUT);

        // Component variable declaration
        IntNum intNum = new IntNum(1);
        Operand expr = new Operand(0, intNum);

        Decl decl = new Decl(0, Type.INT_T, "expr", expr);

        VariableSymbol variableSymbol = new VariableSymbol("variableSymbol", Type.INT_T);
        decl.setSymbolRef(variableSymbol);

        // List of declared variables in component
        List<Decl> variables = new ArrayList<>();

        Component component = new Component(0, componentName, port, protocol, interval, direction, variables);

        BlockStmt setupBlock = new BlockStmt(0, component);

        // Main block
        IntNum mainIntNum = new IntNum(10);
        Operand mainOperand = new Operand(0, mainIntNum);

        Decl mainDecl = new Decl(0, Type.INT_T, "x", mainOperand);

        BlockStmt main = new BlockStmt(0, mainDecl);

        // Program setup
        Program program = new Program(0, setupBlock, functionBlock, main);

        irGenerator.generateProgram(program);

        // Verify that 7 ir instruction was created
        Assertions.assertEquals(expectedIrSize, irGenerator.getCode().size());
    }

    /*--------------------------TEST FOR TYPE CASTING----------------------------------- */

    // Public method so it does not need reflection
    @Test
    void testTypeCastSameType() {
        IrValue intValue = new IrValue("10", Type.INT_T);

        IrValue result = irGenerator.typeCast(intValue, Type.INT_T);

        Assertions.assertEquals(Type.INT_T, result.getType());

    }

    @Test
    void testTypeCastIntToFloat() {
        IrValue intValue = new IrValue("10", Type.INT_T);

        IrValue result = irGenerator.typeCast(intValue, Type.FLOAT_T);

        Assertions.assertEquals(Type.FLOAT_T, result.getType());
    }

    @Test
    void testTypeCastFloatToInt() {
        IrValue intValue = new IrValue("9.4", Type.FLOAT_T);

        IrValue result = irGenerator.typeCast(intValue, Type.INT_T);

        Assertions.assertEquals(Type.INT_T, result.getType());
    }

    @Test
    void testTypeCastExpectedFail() throws Exception {
        IrValue boolValue = new IrValue("true", Type.BOOL_T);

        Assertions.assertThrows(TypeCastException.class, () -> {
            irGenerator.typeCast(boolValue, Type.INT_T);
        });
    }

}
