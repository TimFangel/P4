package backend.util;

public enum TimerRegister {
    // Group 0 Timer 0 registers
    TIMG0_T0CONFIG_REG("0x3FF5F000"),
    TIMG0_T0LO_REG("0x3FF5F004"), // LSB
    TIMG0_T0UPDATE_REG("0x3FF5F00C"),

    // Group 0 Timer 0 values
    /*
     * Enable: true
     * Increase: true
     * Auto reload: false
     * Divider:
     * All alarm func...: false
     * Reserved
     */
    TIMG0_T0CONFIG_VALUE(0b1_1_0_0000000001010000_0_0_0_0000000000),
    TIMG0_T0UPDATE_VALUE(1); // Any value

    public final String value;

    private TimerRegister(String value) {
        this.value = value;
    }

    private TimerRegister(int value) {
        this.value = "0x%S".formatted(Integer.toHexString(value));
    }
}
