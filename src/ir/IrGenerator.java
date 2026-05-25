package ir;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

import exception.NoExprMatchException;
import exception.NoStmtMatchException;
import exception.NoValueMatchException;
import exception.NonMatchingTypeException;
import exception.ScopeException;
import exception.TypeCastException;
import frontend.abstract_syntax.component.Component;
import frontend.abstract_syntax.expression.Cast;
import frontend.abstract_syntax.expression.Expr;
import frontend.abstract_syntax.expression.FuncCall;
import frontend.abstract_syntax.expression.MemberAccess;
import frontend.abstract_syntax.expression.MemberAssStmt;
import frontend.abstract_syntax.expression.Operand;
import frontend.abstract_syntax.expression.VarExpr;
import frontend.abstract_syntax.expression.arith_expression.ArithBinaryOpExpr;
import frontend.abstract_syntax.expression.arith_expression.ArithUnaryOpExpr;
import frontend.abstract_syntax.expression.bool_expression.BoolBinaryOpExpr;
import frontend.abstract_syntax.expression.bool_expression.BoolUnaryOpExpr;
import frontend.abstract_syntax.function.FuncDecl;
import frontend.abstract_syntax.program.Program;
import frontend.abstract_syntax.statement.BlockStmt;
import frontend.abstract_syntax.statement.Decl;
import frontend.abstract_syntax.statement.Stmt;
import frontend.abstract_syntax.statement.main_statement.AssStmt;
import frontend.abstract_syntax.statement.main_statement.IfStmt;
import frontend.abstract_syntax.statement.main_statement.ReturnStmt;
import frontend.abstract_syntax.statement.main_statement.WhileStmt;
import frontend.abstract_syntax.type.Type;
import frontend.abstract_syntax.value.Bool;
import frontend.abstract_syntax.value.FloatNum;
import frontend.abstract_syntax.value.IntNum;
import frontend.abstract_syntax.value.Value;
import frontend.symbol_table.FunctionSymbol;
import frontend.symbol_table.VariableSymbol;
import ir.util.IrOperator;
import ir.util.OperatorMapper;
import lombok.Getter;

/**
 * Generates IR in TAC form from a NICE32 AST.
 */
@Getter
public class IrGenerator {
    private int tempCounter = 0;
    private int labelCounter = 0;

    // used to scope between function body and not.
    private IrFunction currentFunction = null; // null -> global scope

    // list of all code in TAC IR form.
    private List<IrInstructionInterface> code = new ArrayList<>();

    private OperatorMapper operatorMapper = new OperatorMapper();

    public IrGenerator() {
        // Empty constructor
    }

    /**
     * Creates a new label
     */
    private String newLabel() {
        return "L" + labelCounter++;
    }

    /**
     * Creates a new temporary with the given type.
     * 
     * @param type to give new temporary variable.
     * @return Temporary variable with the input type.
     */
    private IrValue newTemp(Type type) {
        return new IrValue("t" + tempCounter++, type);
    }

    /**
     * Creates a new temporary with the given operand's type and an immutable
     * assignment.
     * 
     * @param op to get the type of.
     * @return Temporary variable with the input operand's type.
     */
    private IrValue generateImmutableAssignment(Operand op) {
        IrValue result;
        IrValue operandValue;

        switch (op.getValue()) {
            case IntNum in:
                operandValue = new IrValue(String.valueOf(in.value()), Type.INT_T);
                result = newTemp(Type.INT_T);
                break;
            case FloatNum ft:
                operandValue = new IrValue(String.valueOf(ft.value()), Type.FLOAT_T);
                result = newTemp(Type.FLOAT_T);
                break;
            case Bool b:
                operandValue = new IrValue(b.value() ? "true" : "false", Type.BOOL_T);
                result = newTemp(Type.BOOL_T);
                break;

            default:
                throw new NoValueMatchException("No matching value found! Value: " + op.toString());
        }

        // Create assignment
        createIR(new IrInstruction(IrOperator.ASS, operandValue, null, result));

        return result;
    }

    /**
     * Creates a new temporary based on given symbol.
     * 
     * @param symbol to get the type of.
     * @return Temporary variable with the symbols type.
     */
    private IrValue newTemp(VariableSymbol symbol) {
        String name = "t" + tempCounter++;
        symbol.setIrName(name);
        return new IrValue(name, symbol.getType());
    }

    /**
     * Creates IR depending on scope.
     * 
     * @param instruction IrInstruction to create.
     */
    private void createIR(IrInstructionInterface instruction) {
        // add code to function body or global scope
        if (currentFunction != null && instruction instanceof IrInstruction instr) { // null -> global scope
            currentFunction.getFuncBody().add(instr);
        } else {
            code.add(instruction);
        }
    }

    /**
     * Converts actual values into IrValues.
     * 
     * @param value actual value object from frontend as input.
     * @return an actual value as an IrValue.
     */
    public IrValue generateValue(Value value) {
        if (value instanceof IntNum num) {
            return new IrValue(String.valueOf(num.value()), Type.INT_T);
        }

        if (value instanceof FloatNum num) {
            return new IrValue(String.valueOf(num.value()), Type.FLOAT_T);
        }

        if (value instanceof Bool bool) {
            return new IrValue(String.valueOf(bool.value()), Type.BOOL_T);
        }

        throw new NoValueMatchException("No matching value found! Value: " + value.toString());
    }

    /**
     * Generates IR instructions recursively AST expressions.
     * 
     * @param expr expression from the AST.
     * @return the temporary variable generated.
     */
    public IrValue generateExpr(Expr expr) {
        if (expr instanceof ArithBinaryOpExpr binOp) {
            IrValue left;
            IrValue right;

            // generate left and right subexpressions or immutable assignment.
            if (binOp.getExprLeft() instanceof Operand o) {
                left = generateImmutableAssignment(o);
            } else {
                left = generateExpr(binOp.getExprLeft());
            }
            if (binOp.getExprRight() instanceof Operand o) {
                right = generateImmutableAssignment(o);
            } else {
                right = generateExpr(binOp.getExprRight());
            }

            // Create temporary value to hold result
            IrValue temp = newTemp(left.getType());

            // add instruction with temp var as result
            createIR(new IrInstruction(operatorMapper.mapArithBin(binOp.getOp()), left, right, temp));

            // return temp to be used in parent expr
            return temp;
        }

        if (expr instanceof ArithUnaryOpExpr unOp) {
            // Generate assignment for immutables
            if (unOp.getExpr() instanceof Operand o) {
                if (o.getValue() instanceof IntNum in) {
                    return new IrValue("-" + String.valueOf(in.value()), Type.INT_T);
                }

                if (o.getValue() instanceof FloatNum fn) {
                    return new IrValue("-" + String.valueOf(fn.value()), Type.FLOAT_T);
                }
            }

            // generate subexpression.
            IrValue arg = generateExpr(unOp.getExpr());

            if (arg.getType() != Type.INT_T && arg.getType() != Type.FLOAT_T) {
                throw new NonMatchingTypeException("Type mismatch! argument: " + arg.getType());
            }

            IrValue temp = newTemp(arg.getType());

            // add instruction with temp var as result, and arg as first argument.
            createIR(new IrInstruction(operatorMapper.mapArithUna(unOp.getOp()), arg, null, temp));

            return temp;
        }

        if (expr instanceof BoolBinaryOpExpr binOp) {
            IrValue left;
            IrValue right;

            // generate left and right subexpressions or immutable assignment.
            if (binOp.getExprLeft() instanceof Operand o) {
                left = generateImmutableAssignment(o);
                generateStmt(new AssStmt(o.getLineNumber(), left.getName(), o));
            } else {
                left = generateExpr(binOp.getExprLeft());
            }
            if (binOp.getExprRight() instanceof Operand o) {
                right = generateImmutableAssignment(o);
                generateStmt(new AssStmt(o.getLineNumber(), right.getName(), o));
            } else {
                right = generateExpr(binOp.getExprRight());
            }

            IrValue temp = newTemp(Type.BOOL_T);

            /*
             * add instruction with temp var as result, and left(1) and right(2) as
             * arguments.
             */
            createIR(new IrInstruction(operatorMapper.mapBoolBin(binOp.getOp()), left, right, temp));

            return temp;
        }

        if (expr instanceof BoolUnaryOpExpr unOp) {
            // Catch invalid immutables expression and just return flipped value
            if (unOp.getExpr() instanceof Operand o && o.getValue() instanceof Bool b) {
                String value = String.valueOf(b.value());
                // Negate value
                value = value.compareTo("true") == 0 ? "false" : "true";

                return new IrValue(value, Type.BOOL_T);
            }

            // generate subexpression.
            IrValue arg = generateExpr(unOp.getExpr());

            if (arg.getType() != Type.BOOL_T) {
                throw new NonMatchingTypeException("Type mismatch! argument: " + arg.getType());
            }

            // new temporary variable to hold result.
            IrValue temp = newTemp(arg.getType());

            // add instruction with temp var as result, and arg as first argument.
            createIR(new IrInstruction(operatorMapper.mapBoolUna(unOp.getOp()), arg, null, temp));

            return temp;
        }

        if (expr instanceof Operand operand) {
            // operands only contain a value.
            return generateValue(operand.getValue());
        }

        if (expr instanceof Cast cast) {
            // get expr, then type cast it
            IrValue value = generateExpr(cast.getExpr());
            return typeCast(value, cast.getTargetType());
        }

        if (expr instanceof FuncCall func) {
            // generate parameter, get name, symbol and return type.
            IrValue parameter = generateExpr(func.getParameter());
            String ident = func.getIdentifier();
            FunctionSymbol funcSymbol = func.getFunctionSymbolRef();
            Type returnType = funcSymbol.getType();

            // make new temp of function return type.
            IrValue temp = newTemp(returnType);
            createIR(new IrInstruction(IrOperator.CALL, parameter, new IrValue(ident, Type.FUNCTION), temp));

            return temp;
        }

        if (expr instanceof VarExpr varExpr) {
            // find symbolRef of variable containing needed information.
            VariableSymbol symbol = varExpr.getSymbolRef();

            return new IrValue(symbol.getIrName(), symbol.getType());
        }

        if (expr instanceof MemberAccess memberAccess) {
            // find needed information of variable.
            VariableSymbol symbol = memberAccess.getSymbolRef();

            return new IrValue(symbol.getIrName(), symbol.getType());
        }

        throw new NoExprMatchException("No matching expression found! Expression: " + expr.toString());
    }

    /**
     * Generates IR instructions from statements.
     * 
     * @param stmt statement to convert to IR
     */
    public void generateStmt(Stmt stmt) {
        if (stmt instanceof Decl decl) {
            try {
                // Create resulting temp and evaluate expression
                VariableSymbol symbol = decl.getSymbolRef();
                IrValue temp = newTemp(symbol);
                IrValue expr = generateExpr(decl.getValue());

                if (expr.getType() != temp.getType()) {
                    throw new NonMatchingTypeException(
                            "Type mismatch! Expr: " + expr.getType() + " Result: " + temp.getType());
                }

                createIR(new IrInstruction(IrOperator.ASS, expr, null, temp));
            } catch (Exception e) {
                e.printStackTrace();
            }

            return;
        }

        if (stmt instanceof AssStmt ass) {
            // get symbol with relevant info and create subexpression.
            VariableSymbol symbol = ass.getSymbolRef();
            IrValue expr = generateExpr(ass.getValue());

            try {
                // create an IrValue for the result.
                IrValue result = new IrValue(symbol.getIrName(), symbol.getType());

                createIR(new IrInstruction(IrOperator.ASS, expr, null, result));
            } catch (Exception e) {
                e.printStackTrace();
            }

            return;
        }

        if (stmt instanceof IfStmt ifStmt) {
            // generate the condition of the if stmt.
            IrValue condition = generateExpr(ifStmt.getCondition());

            String elseLabel = newLabel();
            // only
            String endLabel = (ifStmt.getElseStmt() != null) ? newLabel() : null;

            // add if condition
            createIR(new IrInstruction(IrOperator.IF_FALSE, condition, null, new IrValue(elseLabel, Type.LABEL)));

            // generate then statements
            generateStmt(ifStmt.getThenStmt());

            // jump to end, only relevant if else exists.
            if (ifStmt.getElseStmt() != null) {
                createIR(new IrInstruction(IrOperator.GOTO, null, null, new IrValue(endLabel, Type.LABEL)));
            }

            // else label
            createIR(new IrInstruction(IrOperator.LABEL, null, null, new IrValue(elseLabel, Type.LABEL)));

            // generate else if exists
            if (ifStmt.getElseStmt() != null) {
                generateStmt(ifStmt.getElseStmt());

                // end label only needed on else stmt.
                createIR(new IrInstruction(IrOperator.LABEL, null, null, new IrValue(endLabel, Type.LABEL)));
            }

            return;
        }

        if (stmt instanceof WhileStmt whileStmt) {
            String startLabel = newLabel();
            String exitLabel = newLabel();

            // label before condition check
            createIR(new IrInstruction(IrOperator.LABEL, null, null, new IrValue(startLabel, Type.LABEL)));

            IrValue condition = generateExpr(whileStmt.getCondition());

            // exit if false
            createIR(new IrInstruction(IrOperator.IF_FALSE, condition, null, new IrValue(exitLabel, Type.LABEL)));

            // else do body and return to start
            generateStmt(whileStmt.getWhileBody());

            createIR(new IrInstruction(IrOperator.GOTO, null, null, new IrValue(startLabel, Type.LABEL)));

            createIR(new IrInstruction(IrOperator.LABEL, null, null, new IrValue(exitLabel, Type.LABEL)));

            return;
        }

        if (stmt instanceof BlockStmt block) {
            for (Stmt statement : block.getStatements()) {
                generateStmt(statement);
            }

            return;
        }

        if (stmt instanceof ReturnStmt retStmt) {
            if (currentFunction == null) {
                throw new ScopeException("Return not allowed in setup/main!");
            }

            // Generate RET line
            IrValue returnedExpr = generateExpr(retStmt.getExprReturned());
            createIR(new IrInstruction(IrOperator.RET, null, null, returnedExpr));

            retStmt.getFunctionSymbol().setReturnIrName(returnedExpr.getName());

            return;
        }

        if (stmt instanceof FuncDecl funcDecl) {
            IrValue parameter = newTemp(funcDecl.getParamSymbolRef());

            IrFunction function = new IrFunction(funcDecl.getIdentifier(), parameter, funcDecl.getReturnType());

            createIR(function);
            currentFunction = function; // change scope

            // generate function body
            generateStmt(funcDecl.getStatements());

            currentFunction = null; // reset scope

            return;
        }

        if (stmt instanceof Component compDecl) {
            // generate IrValues for the integer constants.
            IrValue port = generateExpr(compDecl.getPort());
            IrValue interval = generateExpr(compDecl.getInterval());

            IrComponent component = new IrComponent(compDecl.getIdentifier(), compDecl.getProtocol(),
                    compDecl.getDirection(), port, interval);

            // create IrInstructions for all comp variables and add it to the comp.
            for (Decl decl : compDecl.getVariables()) {
                VariableSymbol symbol = decl.getSymbolRef();

                IrValue expr = generateExpr(decl.getValue());
                IrValue result = newTemp(symbol);

                IrInstruction variable = new IrInstruction(IrOperator.ASS, expr, null, result);

                component.addVariable(variable);
            }

            // Add the component to the list of IR.
            createIR(component);

            return;
        }

        if (stmt instanceof MemberAssStmt memAssStmt) {
            try {
                // get symbol with relevant info and create subexpression.
                VariableSymbol symbol = memAssStmt.getSymbolRef();
                IrValue expr = generateExpr(memAssStmt.getValue());

                // create an IrValue for the result.
                IrValue result = new IrValue(symbol.getIrName(), symbol.getType());

                createIR(new IrInstruction(IrOperator.ASS, expr, null, result));
            } catch (Exception e) {
                e.printStackTrace();
            }

            return;
        }

        throw new NoStmtMatchException(
                "No matching statement found! Statement: " + stmt.toString());
    }

    /**
     * Generate IR instructions for a NICE32 program.
     * 
     * @param program NICE32 AST's root node.
     */
    public void generateProgram(Program program) {
        boolean timeSet = false;

        // Generate functions
        generateStmt(program.getFunctions());

        // SEPARATOR to distinguish between functions and setup
        createIR(new IrInstruction(IrOperator.SEPARATOR, null, null, null));

        // Generate setup
        generateStmt(program.getSetup());

        // SEPARATOR to distinguish between main and setup
        createIR(new IrInstruction(IrOperator.SEPARATOR, null, null, null));

        // make loop label at start of main.
        String mainStart = "MAIN";
        createIR(new IrInstruction(IrOperator.LABEL, null, null, new IrValue(mainStart, Type.LABEL)));

        // Generate main
        generateStmt(program.getMain());

        // create polling for components
        List<IrInstructionInterface> temp = new ArrayList<>();
        for (IrInstructionInterface c : code) {
            if (c instanceof IrComponent comp && !comp.getVariables().isEmpty()) {
                // first variable in comp is always the one written/read to/from.
                IrValue startVar = comp.getVariables().get(0).getResult();
                if (startVar == null) {
                    throw new NoSuchElementException("Could not read first variable in '" + comp.getName() + "'");
                }

                // Get time before first polling
                if (!timeSet) {
                    timeSet = true;
                    createIR(new IrInstruction(IrOperator.GET_TIME, null, null, newTemp(Type.INT_T)));
                }

                // create IR depending on component direction
                switch (comp.getDirection().getDirection()) {
                    case INPUT:
                        temp.add(new IrInstruction(IrOperator.COMPR, comp.getPort(), comp.getInterval(), startVar));
                        break;

                    case OUTPUT:
                        temp.add(new IrInstruction(IrOperator.COMPW, comp.getPort(), comp.getInterval(), startVar));
                        break;

                    default:
                        throw new IllegalArgumentException(
                                "Could not create component polling for '" + comp.getName() + "'");
                }
            }
        }
        // add the temp list to code list.
        code.addAll(temp);

        // Add watchdog feed
        createIR(new IrInstruction(IrOperator.FEED_WD, null, null, newTemp(Type.INT_T)));

        // make last instruction of main return to start of main for infinite loop.
        createIR(new IrInstruction(IrOperator.GOTO, null, null, new IrValue(mainStart, Type.LABEL)));
    }

    /**
     * Type casts between integer and float.
     * 
     * @param value      value to type cast.
     * @param targetType type casted to.
     * @return the type casted variable.
     */
    public IrValue typeCast(IrValue value, Type targetType) {
        Type valueType = value.getType();
        if (valueType == targetType) {
            return value;
        }

        // create temp of desired type.
        IrValue temp = newTemp(targetType);

        // create IR depending on type cast to.
        if (valueType == Type.INT_T && targetType == Type.FLOAT_T) {
            createIR(new IrInstruction(IrOperator.INT_TO_FLOAT, value, null, temp));
        } else if (valueType == Type.FLOAT_T && targetType == Type.INT_T) {
            createIR(new IrInstruction(IrOperator.FLOAT_TO_INT, value, null, temp));
        } else {
            throw new TypeCastException("Type cast not possible!");
        }

        return temp;
    }
}
