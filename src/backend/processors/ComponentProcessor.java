package backend.processors;

import frontend.abstract_syntax.component.constants.component_types.DirectionType;
import ir.IrValue;
import ir.util.IrOperator;

public class ComponentProcessor {
    private IrValue result;
    private IrValue arg1;
    private IrValue arg2;
    private IrOperator operator;

    public ComponentProcessor(IrValue result, IrValue arg1, IrValue arg2, IrOperator operator) {
        this.result = result;
        this.arg1 = arg1;
        this.arg2 = arg2;
        this.operator = operator;
    }

    public String handlePortSetup() {

        // TODO: # PORT_SETUP DIGITAL INPUT 2
        return "PORT_SETUP " + arg1.getName() + " " + arg2.getName() + " " + result.getName();
    }

    public String handlePolling() {
        // TODO: # COMPR a2 2 1000
        return "COMPR/W " + result.getName() + " " + arg1.getName() + " " + arg2.getName();
    }

    private int ioMuxValue(DirectionType direction) {
        final int MCU_SEL = 2 << 15; // Route to GPIO

        int directionInt = direction == DirectionType.INPUT ? 1 : 0;
        final int FUN_IE = directionInt << 9; // Set as input if 1 otherwise output
    }

    // TODO:
    // input: clear GPIO_ENABLE_REG
    // output: set GPIO_ENABLE_REG
}
