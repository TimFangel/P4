package backend.util;

public enum WatchdogRegister {
    // Global values
    WDT_WRITE_KEY_VALUE("0x050D83AA1"),
    WDT_FEED_VALUE("0x800000000"),
    WDT_PRESCALAR_VALUE("0x00FF"),

    // MWDT0 register addresses/values
    MWDT0_CONFIG("0x3FF5F048"),
    MWDT0_PRESCALAR("0x3FF5F04C"),
    MWDT0_FEED("0x3FF5F060"),
    MWDT0_PROTECT("0x3FF5F064"),
    /*
     * Enable and reset system on stage 2
     * 31. for enable
     * 29-30 for reset system on stage 0
     * Other values are default
     */
    MWDT0_CONFIG_VALUE(0b1_11_00_00_00_0_0_0001_0001_1_00000000000),

    // RWDT register addresses/values
    RWDT_CONFIG("0x3FF4808C"),
    RWDT_FEED("0x3FF480A0"),
    RWDT_PROTECT("0x3FF480A4"),
    // Set default state (no action on expiration)
    RWDT_CONFIG_VALUE(0b000_000_000_000_0_0_001_1_001_1_0_0_1_0000000);

    public final String value;

    private WatchdogRegister(String value) {
        this.value = value;
    }

    private WatchdogRegister(int value) {
        this.value = "0x%S".formatted(Integer.toHexString(value));
    }
}
