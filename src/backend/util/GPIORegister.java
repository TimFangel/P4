package backend.util;

public enum GPIORegister {
    // ----- SETUP -----
    // IO_MUX_GPIOx_REG | IO MUX Registers
    IO_MUX_GPIO36_REG("0x3FF49004"),
    IO_MUX_GPIO37_REG("0x3FF49008"),
    IO_MUX_GPIO38_REG("0x3FF4900C"),
    IO_MUX_GPIO39_REG("0x3FF49010"),
    IO_MUX_GPIO34_REG("0x3FF49014"),
    IO_MUX_GPIO35_REG("0x3FF49018"),
    IO_MUX_GPIO32_REG("0x3FF4901C"),
    IO_MUX_GPIO33_REG("0x3FF49020"),
    IO_MUX_GPIO25_REG("0x3FF49024"),
    IO_MUX_GPIO26_REG("0x3FF49028"),
    IO_MUX_GPIO27_REG("0x3FF4902C"),
    IO_MUX_GPIO14_REG("0x3FF49030"), // IO_MUX_MTMS_REG
    IO_MUX_GPIO12_REG("0x3FF49034"), // IO_MUX_MTDI_REG
    IO_MUX_GPIO13_REG("0x3FF49038"), // IO_MUX_MTCK_REG
    IO_MUX_GPIO15_REG("0x3FF4903C"), // IO_MUX_MTDO_REG
    IO_MUX_GPIO2_REG("0x3FF49040"),
    IO_MUX_GPIO0_REG("0x3FF49044"),
    IO_MUX_GPIO4_REG("0x3FF49048"),
    // Not included: (16, 17, 9, 10, 11, 6, 7, 8)
    // IO_MUX_GPIO16_REG, IO_MUX_GPIO17_REG, IO_MUX_SD_DATA2_REG,
    // IO_MUX_SD_DATA3_REG, IO_MUX_SD_CMD_REG, IO_MUX_SD_CLK_REG,
    // IO_MUX_SD_DATA0_REG, IO_MUX_SD_DATA1_REG
    IO_MUX_GPIO5_REG("0x3FF4906C"),
    IO_MUX_GPIO18_REG("0x3FF49070"),
    IO_MUX_GPIO19_REG("0x3FF49074"),
    IO_MUX_GPIO20_REG("0x3FF49078"),
    IO_MUX_GPIO21_REG("0x3FF4907C"),
    IO_MUX_GPIO22_REG("0x3FF49080"),
    // Not Included: (1, 3) IO_MUX_U0RXD_REG, IO_MUX_U0TXD_REG
    IO_MUX_GPIO23_REG("0x3FF4908C"),

    // GPIO_FUNCx_OUT_SEL base register
    GPIO_FUNCX_OUT_SEL_CFG("0x3FF44530"),

    // GPIO_FUNCx_IN_SEL base register
    GPIO_FUNCX_IN_SEL_CFG("0x3FF44130"),

    // GPIO_PINx_REG base register
    GPIO_PINX_REG("0x3FF44088"),

    // GPIO_PINx_REG default value with pull/push as driver
    GPIO_PINX_VALUE("0x00000000"),

    // ----- READ/WRITE -----
    // GPIO_IN_REG read digital input
    GPIO_IN_REG("0x3FF4403C"),
    GPIO_IN1_REG("0x3FF44040"),

    GPIO_OUT_W1TS_REG("0x3FF44008"),
    GPIO_OUT_W1TC_REG("0x3FF4400C"),
    GPIO_OUT1_W1TS_REG("0x3FF44014"),
    GPIO_OUT1_W1TC_REG("0x3FF44018");

    public final String value;

    private GPIORegister(String value) {
        this.value = value;
    }

    private GPIORegister(int value) {
        this.value = "0x%S".formatted(Integer.toHexString(value));
    }
}
