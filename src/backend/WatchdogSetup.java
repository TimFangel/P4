package backend;

import backend.util.WatchdogName;
import backend.util.WatchdogState;
import backend.util.WriteProtectionState;

public class WatchdogSetup {
    static boolean writeGlobalLiterals = false;
    static final String WDT_WRITE_KEY = "0x050D83AA1";
    static final String WDT_FEED_VALUE = "0x800000000";
    static final String WDT_PRESCALAR_MAX = "0xFFFF";

    private WatchdogSetup() {
    }

    /**
     * Create main watchdog (MWD0) setup instructions
     * Enabling watchdog
     * 
     * @return setup instructions
     */
    public static String writeMainWatchdogSetup() {
        String config = "0x3FF5F048";
        String prescalar = "0x3FF5F04C";
        String feed = "0x3FF5F060";
        String wProtect = "0x3FF5F064";

        return writeWatchdogSetup(WatchdogName.MWDT0, wProtect, config, feed, prescalar, WatchdogState.ENABLE);
    }

    /**
     * Create RTC watchdog (RWDT) setup instructions
     * Disabling watchdog
     * 
     * @return setup instructions
     */
    public static String writeRTCWatchdogSetup() {
        String config = "0x3FF4808C";
        String feed = "0x3FF480A0";
        String wProtect = "0x3FF480A4";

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
    private static String writeWatchdogSetup(WatchdogName name, String wProtect, String config, String feed,
            String prescalar, WatchdogState state) {
        StringBuilder string = new StringBuilder();
        StringBuilder comments = new StringBuilder();
        String nameStr = name.toString();

        // Title
        string.append("\n");
        comments.append(name + " watchdog setup\n");

        // Add literals (in memory constants)
        if (!writeGlobalLiterals) {
            writeGlobalLiterals = true;

            string.append(".set WDT_WRITE_KEY " + WDT_WRITE_KEY + "\n"); // Write key (global)
            comments.append("Global write key\n");
            string.append(".set WDT_FEED_VALUE " + WDT_FEED_VALUE + "\n"); // Feed value (global)
            comments.append("Global feed value\n");
            string.append(".set WDT_PRESCALAR_MAX " + WDT_PRESCALAR_MAX + "\n");
        }

        // Local literals
        comments.append("Add literals\n\n\n");
        string.append(".set " + name + "_WDT_PROTECT " + wProtect + "\n"); // Write protection enable/disable
        string.append(".set " + name + "_WDT_CONFIG " + config + "\n"); // Watchdog configuration
        string.append(".set " + name + "_WDT_FEED " + feed + "\n"); // Feed/reset watchdog by write

        if (!prescalar.isBlank()) {
            string.append(".set " + name + "_WDT_PRESCALAR " + prescalar + "\n"); // Prescalar configuration
            comments.append("\n");
        }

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

        return InstructionFormatter.format(string.toString(), comments.toString());
    }

    /**
     * Creates instructions for feeding/resetting a watchdog
     * 
     * @param name     watchdog name
     * @param register available register (not a15)
     * @return feed instructions
     */
    public static String writeWatchdogFeed(String name, String register) {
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
    private static String changeWriteProtection(WriteProtectionState setState, String name, String register) {
        StringBuilder string = new StringBuilder();

        // Write key for disable and 0 for enable
        String key = setState == WriteProtectionState.DISABLE ? "WDT_WRITE_KEY" : "0";

        string.append("MOVI a15, " + name + "_WDT_CONFIG\n"); // Load protection address
        string.append("MOVI " + register + ", " + key + "\n"); // Load key
        string.append("S32I a15, " + register + "\n"); // Write key to register for enabling/disabling write protection

        return string.toString();
    }

    private static String changeWatchdogConfiguration(WatchdogName name, String prescalar,
            WatchdogState state) {
        StringBuilder string = new StringBuilder();

        // Enable or disable watchdog
        int enableBit = state == WatchdogState.ENABLE ? 1 : 0;

        // Calculate configuration and load it
        if (name == WatchdogName.MWDT0) {
            // Set reset system on stage 2
            int msb = enableBit << 15; // bit 31
            msb += 0b00_00_11_00_0_0_0001_000; // bit 16-30
            int lsb = 0b1_1_00000000000000; // bit 15 and 14

            string.append("CONST16 a14, " + msb + "\n"); // Insert configuration msb
            string.append("CONST16 a14, " + lsb + "\n"); // Insert configuration msb
        } else {
            // Set default state (no action on expiration)
            int msb = enableBit << 15; // bit 31
            msb += 0b000_000_000_000_0_0_0; // bit 16-30
            int lsb = 0b01_1_001_1_0_0_1_0000000; // bit 7-15

            string.append("CONST16 a14, " + msb + "\n"); // Insert configuration msb
            string.append("CONST16 a14, " + lsb + "\n"); // Insert configuration msb
        }

        string.append("MOVI a15, " + name + "_WDT_CONFIG\n"); // Load config address
        string.append("S32I a15, a14\n"); // Write configuration to register

        // Set prescalar (not available for RWDT)
        if (name != WatchdogName.RWDT && !prescalar.isBlank()) {
            string.append("MOVI a15, " + name + "_WDT_PRESCALAR\n"); // Load prescalar address
            string.append("MOVI a14, WDT_PRESCALAR_MAX\n"); // Set prescalar to max
            string.append("S32I a15, a14\n"); // Write prescalar configuration to register
        }

        return string.toString();
    }
}
