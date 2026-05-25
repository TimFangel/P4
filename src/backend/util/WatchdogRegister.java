package backend.util;

public enum WatchdogRegister {
    // Global values
    WDT_WRITE_KEY_VALUE("0x050D83AA1"),
    WDT_FEED_VALUE("0x1"),

    // MWDT0 register addresses/values
    MWDT0_CONFIG("0x3FF5F048"),
    MWDT0_PRESCALAR("0x3FF5F04C"),
    MWDT0_PRESCALAR_VALUE(0x0001),
    MWDT0_STAGE0_REG("0x3FF5F050"),
    // 10 seconds to timeout
    MWDT0_STAGE0_VALUE(12000),
    MWDT0_FEED("0x3FF5F060"),
    MWDT0_PROTECT("0x3FF5F064"),
    /*
     * Enable and reset system on stage 2
     * 31. for enable
     * 29-30 for reset system on stage 0
     * Flashboot disabled
     * Other values are default
     */
    MWDT0_CONFIG_VALUE(0b1_11_00_00_00_0_0_0001_0001_0_000000000000),

    // MWDT1 register addresses/values
    MWDT1_CONFIG("0x3FF60048"),
    // MWDT1_PRESCALAR("0x3FF6004C"),
    // MWDT1_PRESCALAR_VALUE("0x0001"),
    MWDT1_FEED("0x3FF60060"),
    MWDT1_PROTECT("0x3FF60064"),
    // Disable everything
    MWDT1_CONFIG_VALUE(0b0),

    // RWDT register addresses/values
    RWDT_CONFIG("0x3FF4808C"),
    RWDT_FEED("0x3FF480A0"),
    RWDT_PROTECT("0x3FF480A4"),
    // Disable everything
    RWDT_CONFIG_VALUE(0b0);

    public final String value;

    private WatchdogRegister(String value) {
        this.value = value;
    }

    private WatchdogRegister(int value) {
        this.value = "0x%S".formatted(Integer.toHexString(value));
    }
}
