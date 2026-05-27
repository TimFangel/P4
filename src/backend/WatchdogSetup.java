package backend;

import backend.util.WatchdogName;
import backend.util.WriteProtectionState;
import exception.RegisterException;
import backend.util.WatchdogRegister;
import java.util.Arrays;

public class WatchdogSetup {
    private WatchdogSetup() {
    }

    /**
     * Write watchdog literals (constants)
     * 
     * @return literals as instructions
     */
    public static String writeLiterals() {
        StringBuilder instructions = new StringBuilder();
        instructions.append(InstructionFormatter.getCommentCharacter() + "Watchdog literals\n");

        // For each literal
        for (WatchdogRegister literal : WatchdogRegister.values()) {
            instructions.append(".set %-20s, %s%n".formatted(literal.name(), literal.value));
        }

        return instructions.toString();
    }

    /**
     * Create main 0 watchdog (MWDT0) setup instructions
     * Enabling watchdog for system reset after:
     * 10 seconds (if not fed)
     * 
     * @return setup instructions
     */
    public static String writeMain0WatchdogSetup() {
        StringBuilder instructions = new StringBuilder();
        // Title
        instructions.append(InstructionFormatter.getCommentCharacter() + "Main0 watchdog timer setup\n");

        // Setup instruction sequence
        instructions.append(changeWriteProtection(WriteProtectionState.DISABLE, WatchdogName.MWDT0, "a14"));
        instructions.append(changeWatchdogConfiguration(WatchdogName.MWDT0));
        instructions.append(changeWriteProtection(WriteProtectionState.ENABLE, WatchdogName.MWDT0, "a14"));

        return instructions.toString();
    }

    /**
     * Create main 1 watchdog (MWDT1) setup instructions
     * Disabling watchdog
     * 
     * @return setup instructions
     */
    public static String writeMain1WatchdogSetup() {
        StringBuilder instructions = new StringBuilder();
        // Title
        instructions.append(InstructionFormatter.getCommentCharacter() + "Main1 watchdog timer setup\n");

        // Setup instruction sequence
        instructions.append(changeWriteProtection(WriteProtectionState.DISABLE, WatchdogName.MWDT1, "a14"));
        instructions.append(changeWatchdogConfiguration(WatchdogName.MWDT1));
        instructions.append(changeWriteProtection(WriteProtectionState.ENABLE, WatchdogName.MWDT1, "a14"));

        return instructions.toString();
    }

    /**
     * Create RTC watchdog (RWDT) setup instructions
     * Disabling watchdog
     * 
     * @return setup instructions
     */
    public static String writeRTCWatchdogSetup() {
        StringBuilder instructions = new StringBuilder();
        // Title
        instructions.append(InstructionFormatter.getCommentCharacter() + "RTC watchdog timer setup\n");

        // Setup instruction sequence
        instructions.append(changeWriteProtection(WriteProtectionState.DISABLE, WatchdogName.RWDT, "a14"));
        instructions.append(changeWatchdogConfiguration(WatchdogName.RWDT));
        instructions.append(changeWriteProtection(WriteProtectionState.ENABLE, WatchdogName.RWDT, "a14"));

        return instructions.toString();
    }

    /**
     * 
     * @param register available register (not a15)
     * @return feed instructions
     */
    public static String writeMain0WatchdogFeed(String register) {
        StringBuilder instructions = new StringBuilder();
        // Title
        instructions.append("\n" + InstructionFormatter.getCommentCharacter() + "Main0 watchdog timer feeding\n");

        // Setup instruction sequence
        instructions.append(changeWriteProtection(WriteProtectionState.DISABLE, WatchdogName.MWDT0, "a14"));
        instructions.append(writeWatchdogFeed(WatchdogName.MWDT0, register));
        instructions.append(changeWriteProtection(WriteProtectionState.ENABLE, WatchdogName.MWDT0, "a14"));

        return instructions.toString() + "\n";
    }

    /**
     * Creates instructions for feeding/resetting a watchdog
     * 
     * @param name     watchdog name
     * @param register available register (not a15)
     * @return feed instructions
     */
    public static String writeWatchdogFeed(WatchdogName name, String register) {
        if (register.compareTo("a15") == 0) {
            throw new RegisterException("Cannot use register a15");
        }

        // Feed watchdog by writing to the FEED register
        String instructions = """
                MOVI a15, %s_FEED
                MOVI %s, WDT_FEED_VALUE
                S32I %s, a15, 0
                """.formatted(name, register, register);

        return InstructionFormatter.formatLong(instructions, "Feed watchdog");
    }

    /**
     * Creates instructions for enabling or disabling watchdog write protection
     * 
     * @param setState enable or disable protection
     * @param name     watchdog name
     * @param register available register (not a15)
     * @return write protection change instructions
     */
    private static String changeWriteProtection(WriteProtectionState setState, WatchdogName name, String register) {
        if (register.compareTo("a15") == 0) {
            throw new RegisterException("Cannot use register a15");
        }

        // Write "write key" to disable and 0 to enable protection
        String key = setState == WriteProtectionState.DISABLE ? "WDT_WRITE_KEY_VALUE" : "0";

        // Write key to protection register address
        String instructions = """
                MOVI a15, %s_PROTECT
                MOVI %s, %s
                S32I %s, a15, 0
                """.formatted(name, register, key, register);

        return InstructionFormatter.formatLong(instructions, setState.toString() + " write protection");
    }

    /**
     * Changes watchdog configuration to X_CONFIG_VALUE
     * Also changes prescalar if available
     * 
     * @param name of watchdog
     * @return watchdog configuration update instructions
     */
    private static String changeWatchdogConfiguration(WatchdogName name) {
        StringBuilder instructions = new StringBuilder();
        String comments = "Configure watchdog";

        // Write configuration to register
        instructions.append("""
                MOVI a15, %s_CONFIG
                MOVI a14, %<s_CONFIG_VALUE
                S32I a14, a15, 0
                """.formatted(name));

        // Set prescalar (not available for RWDT)
        if (name != WatchdogName.RWDT
                && Arrays.stream(WatchdogRegister.values())
                        .anyMatch(r -> r.name().equals("%s_PRESCALAR_VALUE".formatted(name)))) {

            instructions.append("""
                    MOVI a15, %s_PRESCALAR
                    MOVI a14, %<s_PRESCALAR_VALUE
                    S32I a14, a15, 0
                    """.formatted(name));
        }

        // Set Stage0 timeout value
        if (Arrays.stream(WatchdogRegister.values())
                .anyMatch(r -> r.name().equals("%s_STAGE0_VALUE".formatted(name)))) {

            instructions.append("""
                    MOVI a15, %s_STAGE0_REG
                    MOVI a14, %<s_STAGE0_VALUE
                    S32I a14, a15, 0
                    """.formatted(name));
        }

        return InstructionFormatter.formatLong(instructions.toString(), comments);
    }
}
