package backend.processors;

import java.util.HashMap;

import exception.RegisterException;
import frontend.abstract_syntax.type.Type;
import ir.IrValue;

public class FunctionProcessor {
    static final HashMap<String, IrValue[]> FUNCTION_REGISTRY = new HashMap<>();
    static IrValue lastFunctionDefinition;
    private IrValue arg1;
    private IrValue arg2;
    private IrValue result;
    private final String arithScratchReg;

    public FunctionProcessor(String arithScratchReg, IrValue result, IrValue arg1, IrValue arg2) {
        this.arg1 = arg1;
        this.arg2 = arg2;
        this.result = result;
        this.arithScratchReg = arithScratchReg;
    }

    public String handleCall() {
        if (!FUNCTION_REGISTRY.containsKey(arg2.getName())) {
            throw new IllegalArgumentException("Function identifier does not exists: " + arg2.getName());
        }
        // Get function registry values
        IrValue[] reg = FUNCTION_REGISTRY.get(arg2.getName());
        if (reg[1] == null) {
            throw new IllegalStateException("Function '" + arg2.getName() + "' has no registered return value");
        }

        // Create AssignmentProcessors for parameter and return
        AssignmentProcessor parameterAssignmentProcessor = new AssignmentProcessor(arithScratchReg, reg[0], arg1);
        AssignmentProcessor returnAssignmentProcessor = new AssignmentProcessor(arithScratchReg, result, reg[1]);

        if (arg2.getType() != Type.FUNCTION) {
            throw new RegisterException("Expected a function but got: " + arg2.getName());
        }

        // Create instructions
        return """
                %s
                CALL0 .L%s
                %s
                """.formatted(parameterAssignmentProcessor.handleAssignment(), arg2.getName(),
                returnAssignmentProcessor.handleAssignment());
    }

    public String handleDefinition() {
        if (arg1.getType() != Type.INT_T && arg1.getType() != Type.BOOL_T && arg1.getType() != Type.FLOAT_T) {
            throw new RegisterException("Expected a function but got: " + arg1.getName());
        }

        if (FUNCTION_REGISTRY.containsKey(arg1.getName())) {
            throw new IllegalArgumentException("Function identifier already exists: " + arg1.getName());
        }

        // Add parameter to registry
        IrValue[] variables = { result, null };
        FUNCTION_REGISTRY.put(arg1.getName(), variables);

        setLastFunctionDefinition(arg1);

        return ".L" + arg1.getName() + ":";
    }

    public static void addReturnVariable(IrValue returnVar) {
        if (lastFunctionDefinition == null) {
            throw new IllegalArgumentException("No function definition is active when registering a return value");
        }

        String functionName = lastFunctionDefinition.getName();
        if (!FUNCTION_REGISTRY.containsKey(functionName)) {
            throw new IllegalArgumentException("Function identifier does not exist: " + functionName);
        }

        // Add return to registry
        FUNCTION_REGISTRY.get(functionName)[1] = returnVar;
    }

    private static void setLastFunctionDefinition(IrValue function) {
        lastFunctionDefinition = function;
    }
}
