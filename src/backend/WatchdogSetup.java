package backend;

import backend.util.WatchdogName;
import backend.util.WatchdogState;
import backend.util.WriteProtectionState;
import backend.util.WatchdogRegister;

public class WatchdogSetup {
    private WatchdogSetup() {
    }

    public static String writeLiterals() {
        StringBuilder string = new StringBuilder();

        for (WatchdogRegister literal : WatchdogRegister.values()) {
            string.append(".set " + literal.name() + " " + literal.value);
        }

        return string.toString();
    }

    /**
     * Create main watchdog (MWD0) setup instructions
     * Enabling watchdog
     * 
     * @return setup instructions
     */
    public static String writeMainWatchdogSetup() {

        return writeWatchdogSetup(WatchdogName.MWDT0, wProtect, config, feed, prescalar, WatchdogState.ENABLE);
    }

    /**
     * Create RTC watchdog (RWDT) setup instructions
     * Disabling watchdog
     * 
     * @return setup instructions
     */
    public static String writeRTCWatchdogSetup() {

        return writeWatchdogSetup(WatchdogName.RWDT, wProtect, config, feed, "", WatchdogState.DISABLE);
    }

    /**
     * Creates setup instructions for a watchdog
     * 
     * @param name      watchdog name
     * @param wProtect  write protection register address
     * @param config    config0 register address
     * @param feed      feed register address
     * @param prescalar prescalar register address
     * @param state     enable or disable watchdog
     * @return setup instructions
     */
    private static String writeWatchdogSetup(WatchdogName name) {
        StringBuilder string = new StringBuilder();
        string.append(InstructionFormatter.getCommentCharacter() + "" + name + " watchdog setup\n");
        String nameStr = name.toString();

        // Disable write protection
        comments.append("Disable write protection\n\n\n");
        string.append(changeWriteProtection(WriteProtectionState.DISABLE, nameStr, "a2"));

        // Configure watchdog (only possible with write protection disabled)
        if (state == WatchdogState.ENABLE) {
            comments.append("Enable watchdog with prescalar and cpu reset\n\n\n");
        } else {
            comments.append("Disable watchdog\n\n\n");
        }
        string.append(changeWatchdogConfiguration(name, prescalar, state));

        // Enable write protection again
        comments.append("Enable write protection\n\n\n");
        string.append(changeWriteProtection(WriteProtectionState.ENABLE, nameStr, "a2"));

        return string.toString();
    }

    /**
     * Creates instructions for feeding/resetting a watchdog
     * 
     * @param name     watchdog name
     * @param register available register (not a15)
     * @return feed instructions
     */
    public static String writeWatchdogFeed(WatchdogName name, String register) {
        StringBuilder string = new StringBuilder();
        StringBuilder comments = new StringBuilder();

        // Title
        string.append("\n");
        comments.append(name + " watchdog feed\n");

        // Disable write protection
        comments.append("Disable write protection\n\n\n");
        string.append(changeWriteProtection(WriteProtectionState.DISABLE, name, register));

        // Feed watchdog (only possible with write protection disabled)
        comments.append("Feed watchdog\n\n\n");
        string.append("MOVI a15, " + name + "_WDT_FEED\n"); // Load feed address
        string.append("MOVI " + register + ", WDT_FEED_VALUE\n"); // Load feed value
        string.append("S32I a15, " + register + "\n"); // Write value to register to feed/reset watchdog

        // Enable write protection again
        comments.append("Enable write protection\n\n\n");
        string.append(changeWriteProtection(WriteProtectionState.ENABLE, name, register));

        return InstructionFormatter.format(string.toString(), comments.toString());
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
        // Write key for disable and 0 for enable
        String key = setState == WriteProtectionState.DISABLE ? "WDT_WRITE_KEY_VALUE" : "0";

        // Write write key to protection register address
        return """
                MOVI a15, %s_PROTECT
                MOVI %s, %s
                S32I a15, %s
                """.formatted(name, register, key, register);
    }

    private static String changeWatchdogConfiguration(WatchdogName name) {
        StringBuilder string = new StringBuilder();

        // Write configuration to register
        string.append("""
                MOVI a15, %s_CONFIG
                MOVI a14, %s_CONFIG_VALUE
                S32I a15, a14
                """.formatted(name, name));

        // Set prescalar (not available for RWDT)
        if (name != WatchdogName.RWDT) {
            string.append("""
                    MOVI a15, %s_PRESCALAR
                    MOVI a14, %s_PRESCALAR_VALUE
                    S32I a15, a14
                    """.formatted(name, name));
        }

        return string.toString();
    }
}
