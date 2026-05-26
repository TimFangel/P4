package backend.processors;

import frontend.abstract_syntax.component.constants.component_types.DirectionType;
import frontend.abstract_syntax.type.Type;
import ir.IrValue;
import ir.util.IrOperator;
import java.util.HashMap;

import backend.AssemblyGenerator;
import backend.InstructionFormatter;
import backend.util.GPIORegister;
import exception.ConfigurationException;
import exception.InvalidOperatorException;
import exception.NonRegisterArgsException;
import exception.NonRegisterResultException;
import exception.RegisterException;

public class ComponentProcessor {
    private static final HashMap<Integer, DirectionType> PORT_DIRECTIONS = new HashMap<>();
    private static final HashMap<String, String> LITERALS = new HashMap<>();
    private static final HashMap<Integer, Integer> HEAP_ADR = new HashMap<>();
    private static String timeReg = "";
    private static int stackOffset = 0;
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

    public static void reset() {
        PORT_DIRECTIONS.clear();
        LITERALS.clear();
        HEAP_ADR.clear();
        timeReg = "";
        stackOffset = 0;
    }

    public static void setTimeReg(String reg) {
        timeReg = reg;
    }

    /**
     * Creates all literals for GPIO_ENABLE_REG registers (output drivers) and
     * return its setup instructions
     * 
     * @return setup instructions
     */
    public static String handleFinalPortSetup() {
        addLiteral("GPIO_ENABLE_REG", "0x3FF44020");
        addLiteral("GPIO_ENABLE1_REG", "0x3FF4402C");

        int gpioEnableReg = 0; // GPIO 0-31
        int gpioEnable1Reg = 0; // GPIO 32-39

        // Calculate register value
        for (int i = 0; i <= 39; i++) {
            if (!PORT_DIRECTIONS.containsKey(i)) {
                continue;
            }

            int bitValue = PORT_DIRECTIONS.get(i) == DirectionType.OUTPUT ? 1 : 0;

            if (i < 32) {
                gpioEnableReg |= bitValue << i;
            } else {
                gpioEnable1Reg |= bitValue << i - 32;
            }
        }

        addLiteral("GPIO_ENABLE_VALUE", gpioEnableReg);
        addLiteral("GPIO_ENABLE1_VALUE", gpioEnable1Reg);

        // Register value store instructions
        return InstructionFormatter.formatLong("""
                        MOVI a15, GPIO_ENABLE_REG
                        MOVI a14, GPIO_ENABLE_VALUE
                        S32I a14, a15, 0
                        MOVI a15, GPIO_ENABLE1_REG
                        MOVI a14, GPIO_ENABLE1_VALUE
                        S32I a14, a15, 0
                """, "Enable/disable outputs");
    }

    public String handlePortSetup() {
        StringBuilder instructions = new StringBuilder();
        DirectionType direction = DirectionType.valueOf(arg2.getName());
        int ioMuxXRegValue;
        int gpioFuncXOutSelCfg;

        // Add port for final setup
        PORT_DIRECTIONS.put(Integer.parseInt(result.getName()), direction);

        // Set values based on direction
        switch (direction) {
            case INPUT:
                ioMuxXRegValue = ioMuxXRegValueCalculator(DirectionType.INPUT);
                gpioFuncXOutSelCfg = 0;
                break;

            case OUTPUT:
                ioMuxXRegValue = ioMuxXRegValueCalculator(DirectionType.OUTPUT);
                gpioFuncXOutSelCfg = 0x100; // GPIO_OUT_DATA bit x (direct output without queue)
                break;

            default:
                throw new ConfigurationException("Could not find port direction for port " + result.getName());
        }

        // IO_MUX_GPIOx_REG literals (IO MUX)
        addLiteral("IO_MUX_GPIO%s_REG".formatted(result.getName()));
        addLiteral("IO_MUX_GPIO%s_VALUE".formatted(result.getName()), ioMuxXRegValue);

        // Set IO MUX to peripheral port
        instructions.append("""
                MOVI a15, IO_MUX_GPIO%d_REG
                MOVI a14, IO_MUX_GPIO%<d_VALUE
                S32I a14, a15, 0
                """.formatted(Integer.parseInt(result.getName())));

        // GPIO_FUNCx_OUT_SEL literals (GPIO matrix/queue)
        addGpioFuncxOutSelReg(result.getName());
        addLiteral("GPIO_FUNC%s_OUT_SEL_CFG_VALUE".formatted(result.getName()), gpioFuncXOutSelCfg);

        // Set GPIO matrix entry to direct output and therefore no queue, or tur off for
        // input
        instructions.append("""
                MOVI a15, GPIO_FUNC%d_OUT_SEL_CFG_REG
                MOVI a14, GPIO_FUNC%<d_OUT_SEL_CFG_VALUE
                S32I a14, a15, 0
                """.formatted(Integer.parseInt(result.getName())));

        if (direction == DirectionType.OUTPUT) {
            // GPIO_PINx_PAD_DRIVER (default push/pull)
            addGpioPinxReg(result.getName());
            addLiteral("GPIO_PINX_VALUE");

            // Set driver to default configuration
            instructions.append("""
                    MOVI a15, GPIO_PIN%d_REG
                    MOVI a14, GPIO_PINX_VALUE
                    S32I a14, a15, 0
                    """.formatted(Integer.parseInt(result.getName())));
        }

        if (HEAP_ADR.containsKey(Integer.parseInt(result.getName()))) {
            throw new ConfigurationException("Port heap offset already set: " + result.getName());
        }

        // Add stack offset
        HEAP_ADR.put(Integer.parseInt(result.getName()), getNext4Bytes());
        // Set time to 0 in stack
        instructions.append("""
                MOVI a15, 0
                S32I a15, a1, %d
                """.formatted(HEAP_ADR.get(Integer.parseInt(result.getName()))));

        return instructions.toString();
    }

    public String handlePolling() {
        StringBuilder instructions = new StringBuilder();
        int port = Integer.parseInt(arg1.getName());
        String regSuffix = port < 32 ? "" : "1"; // A '1' is added to the register name for ports >31

        if (result.getType() != Type.B_REG) {
            throw new NonRegisterResultException("Cannot do digital R/W on non bool register got: " + result.getType());
        }

        if (arg1.getType() != Type.INT_T || arg2.getType() != Type.INT_T) {
            throw new NonRegisterArgsException(
                    "Cannot use non int for port and interval, got: " + arg1.getType() + ", " + arg2.getType());
        }

        if (timeReg.isBlank()) {
            throw new RegisterException("Time register not found");
        }

        if (!HEAP_ADR.containsKey(port)) {
            throw new ConfigurationException("Could not find Heap offset on port " + port);
        }

        String title = (InstructionFormatter.getCommentCharacter() + " Port %d %s%n"
                .formatted(port, operator == IrOperator.COMPW ? "write" : "read"));
        String trueLabel = AssemblyGenerator.newLabel();
        String endLabel = AssemblyGenerator.newLabel();
        addLiteral("GPIO%d_IN_MASK".formatted(port), 1 << port % 32);

        // Load polling time
        instructions.append("""
                    L32I a15, a1, %d
                """.formatted(HEAP_ADR.get(port)));

        // Branch to end if time has not ran out
        instructions.append("""
                SUB a15, %s, a15
                BLTZ a15, %s
                """.formatted(timeReg, endLabel));

        // Store new polling time if it has ran out (interval + time)
        instructions.append("""
                    MOVI a15, %d
                    ADD a15, a15, %s
                    S32I a15, a1, %d
                """.formatted(Integer.parseInt(arg2.getName()), timeReg, HEAP_ADR.get(port)));

        switch (operator) {
            case COMPR:
                addLiteral("GPIO_IN%s_REG".formatted(regSuffix));

                // Load all input ports
                instructions.append("""
                        MOVI a14, GPIO_IN%s_REG
                        L32I a14, a14, 0
                        """.formatted(regSuffix));

                // Mask specified port and branch if high/true
                instructions.append("""
                        MOVI a15, GPIO%d_IN_MASK
                        BALL a14, a15, %s
                        """.formatted(port, trueLabel));

                // Clear(XORB) or set(ORBC) bit
                instructions.append("""
                        XORB %s, %<s, %<s
                        J %s
                        %s:
                        ORBC %1$s, %<s, %<s
                        """.formatted(result.getName(), endLabel, trueLabel));
                break;

            case COMPW:
                addLiteral("GPIO_OUT%s_W1TC_REG".formatted(regSuffix)); // Clear reg
                addLiteral("GPIO_OUT%s_W1TS_REG".formatted(regSuffix)); // Set reg
                String falseLabel = AssemblyGenerator.newLabel();

                // Determine if the port is high/true or low/false
                instructions.append("""
                        MOVI a14, GPIO%d_IN_MASK
                        BT %s, %s
                        """.formatted(port, result.getName(), trueLabel));

                // Clear or set port value
                instructions.append("""
                        MOVI a15, GPIO_OUT%s_W1TC_REG
                        J %s
                        %s:
                        MOVI a15, GPIO_OUT%1$s_W1TS_REG
                        %2$s:
                        """.formatted(regSuffix, falseLabel, trueLabel));

                // Write to register
                instructions.append("""
                        S32I a14, a15, 0
                        """);
                break;

            default:
                throw new InvalidOperatorException("Could not generate component polling " + operator);
        }

        instructions.append(endLabel + ":");
        return title + InstructionFormatter.formatLong(
                instructions.toString(),
                operator + " " + result.getName() + " " + arg1.getName() + " " + arg2.getName());

    }

    /**
     * Calculates IO_MUX_x_REG value dependent on direction
     * 
     * @param direction of port
     * @return IO_MUX_x_REG value
     */
    private int ioMuxXRegValueCalculator(DirectionType direction) {
        int directionInt = direction == DirectionType.INPUT ? 1 : 0;

        // Register parts values
        final int MCU_SEL = 2 << 12; // Route to GPIO
        final int FUN_DRV = funDrvDefaultValue() << 10; // Default drive strength
        final int FUN_IE = directionInt << 9; // Set as input if 1 otherwise output

        return MCU_SEL | FUN_DRV | FUN_IE;
    }

    /**
     * Returns default value of FUN_DRV register part
     * 
     * @return default value
     */
    private int funDrvDefaultValue() {
        if (Integer.parseInt(result.getName()) > 33) {
            return 0; // 5 mA
        }

        return 2; // 20 mA
    }

    /**
     * Generates list of port related literals
     * 
     * @return list of port literals
     */
    public static String writeLiterals() {
        StringBuilder instructions = new StringBuilder();
        instructions.append(InstructionFormatter.getCommentCharacter() + "GPIO literals\n");

        LITERALS.keySet().stream().sorted().forEach(name -> {
            instructions.append(".set %-20s, %s%n".formatted(name, LITERALS.get(name)));
        });

        return instructions.toString();
    }

    /**
     * Adds literal to list from GPIORegister
     * 
     * @param name GPIORegister key
     */
    private static void addLiteral(String name) {
        try {
            addLiteral(name, GPIORegister.valueOf(name).value);
        } catch (IllegalArgumentException e) {
            throw new ConfigurationException("Cannot find literal value from name: " + name);
        }
    }

    /**
     * Adds literal to list
     * 
     * @param name string
     * @param num  number for its value
     */
    private static void addLiteral(String name, int num) {
        addLiteral(name, "0x%S".formatted(Integer.toHexString(num)));
    }

    /**
     * Adds literal to list
     * 
     * @param name string
     * @param hex  hexadecimal as string for its value
     */
    private static void addLiteral(String name, String hex) {
        if (LITERALS.containsKey(name) && LITERALS.get(name).compareTo(hex) != 0) {
            throw new ConfigurationException("Multiple definition of literal: " + name);
        }

        LITERALS.put(name, hex);
    }

    private static void addGpioFuncxOutSelReg(String numStr) {
        int num = Integer.parseInt(numStr);

        if (num < 0 || num > 33 || num == 20 || num == 24 || num == 28 || num == 29 || num == 30 || num == 31) {
            throw new ConfigurationException("Register out of bounds: " + num);
        }

        // Calculate address
        int address = Integer.decode(GPIORegister.GPIO_FUNCX_OUT_SEL_CFG.value);
        address += 0x4 * num;

        addLiteral("GPIO_FUNC%d_OUT_SEL_CFG_REG".formatted(num), address);
    }

    private static void addGpioPinxReg(String numStr) {
        int num = Integer.parseInt(numStr);

        if (num < 0 || num > 39 || num == 20 || num == 24 || num == 28 || num == 29 || num == 30 || num == 31) {
            throw new ConfigurationException("Register out of bounds: " + num);
        }

        // Calculate address
        int address = Integer.decode(GPIORegister.GPIO_PINX_REG.value);
        address += 0x4 * num;

        addLiteral("GPIO_PIN%d_REG".formatted(num), address);
    }

    private static int getNext4Bytes() {
        int offset = stackOffset;
        stackOffset += 4;

        return offset;
    }
}
