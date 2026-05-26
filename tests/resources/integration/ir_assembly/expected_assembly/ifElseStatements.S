# ESP-IDF compiler setup
.section .text
.global app_main
.type app_main, @function
.literal_position

app_main:
entry a1, 128
rsil a15, 15
#Main0 watchdog timer setup
MOVI      a15,         MWDT0_PROTECT       # DISABLE write protection
MOVI      a14,   WDT_WRITE_KEY_VALUE       
S32I      a14,                   a15,    0 
MOVI      a15,          MWDT0_CONFIG       # Configure watchdog
MOVI      a14,    MWDT0_CONFIG_VALUE       
S32I      a14,                   a15,    0 
MOVI      a15,       MWDT0_PRESCALAR       
MOVI      a14, MWDT0_PRESCALAR_VALUE       
S32I      a14,                   a15,    0 
MOVI      a15,      MWDT0_STAGE0_REG       
MOVI      a14,    MWDT0_STAGE0_VALUE       
S32I      a14,                   a15,    0 
MOVI      a15,         MWDT0_PROTECT       # ENABLE write protection
MOVI      a14,                     0       
S32I      a14,                   a15,    0 

#Main1 watchdog timer setup
MOVI      a15,         MWDT1_PROTECT       # DISABLE write protection
MOVI      a14,   WDT_WRITE_KEY_VALUE       
S32I      a14,                   a15,    0 
MOVI      a15,          MWDT1_CONFIG       # Configure watchdog
MOVI      a14,    MWDT1_CONFIG_VALUE       
S32I      a14,                   a15,    0 
MOVI      a15,         MWDT1_PROTECT       # ENABLE write protection
MOVI      a14,                     0       
S32I      a14,                   a15,    0 

#RTC watchdog timer setup
MOVI      a15,          RWDT_PROTECT       # DISABLE write protection
MOVI      a14,   WDT_WRITE_KEY_VALUE       
S32I      a14,                   a15,    0 
MOVI      a15,           RWDT_CONFIG       # Configure watchdog
MOVI      a14,     RWDT_CONFIG_VALUE       
S32I      a14,                   a15,    0 
MOVI      a15,          RWDT_PROTECT       # ENABLE write protection
MOVI      a14,                     0       
S32I      a14,                   a15,    0 

# Coprocessor setup
MOVI       a2,   2       # Enable float coprocessor
WSR        a2, CPENABLE  
RSYNC                    

MOVI a15, TIMG0_T0CONFIG_REG
MOVI a14, TIMG0_T0CONFIG_VALUE
S32I a14, a15, 0

MOVI      a15,       GPIO_ENABLE_REG       # Enable/disable outputs
MOVI      a14,     GPIO_ENABLE_VALUE       
S32I      a14,                   a15,    0 
MOVI      a15,      GPIO_ENABLE1_REG       
MOVI      a14,    GPIO_ENABLE1_VALUE       
S32I      a14,                   a15,    0 

.MAIN:                   # MAIN:
MOVI       a2,  10       # a2 := 10
MOVI       a2,   5       # a2 := 5
MOVI       a3,   7       # a3 := 7
BLT        a3,  a2, .L01 # b0 := a2 > a3
XORB       b0,  b0,   b0 
J         .L02           
.L01:                    
ORBC       b0,  b0,   b0 
.L02:                    
ORB        b0,  b0,   b0 # b0 := b0
ORBC      b15, b15,  b15 # b0 := !b0
XORB       b0, b15,   b0 
ORB        b0,  b0,   b0 # b0 := b0
BF         b0, .L0       # IF_FALSE b0 GOTO L0

MOVI       a2, 100       # a2 := 100
J         .L1            # GOTO L1

.L0:                     # L0:
ORBC      b15, b15,  b15 # b0 := !b0
XORB       b0, b15,   b0 
BF         b0, .L2       # IF_FALSE b0 GOTO L2

MOVI       a2, -100      # a2 := -100
J         .L3            # GOTO L3

.L2:                     # L2:
MOVI       a2,  50       # a2 := 50

.L3:                     # L3:

.L1:                     # L1:

#Main0 watchdog timer feeding
MOVI      a15,         MWDT0_PROTECT       # DISABLE write protection
MOVI      a14,   WDT_WRITE_KEY_VALUE       
S32I      a14,                   a15,    0 
MOVI      a15,            MWDT0_FEED       # Feed watchdog
MOVI       a2,        WDT_FEED_VALUE       
S32I       a2,                   a15,    0 
MOVI      a15,         MWDT0_PROTECT       # ENABLE write protection
MOVI      a14,                     0       
S32I      a14,                   a15,    0 

J         .MAIN          # GOTO MAIN

#Watchdog literals
.set WDT_WRITE_KEY_VALUE , 0x050D83AA1
.set WDT_FEED_VALUE      , 0x1
.set MWDT0_CONFIG        , 0x3FF5F048
.set MWDT0_PRESCALAR     , 0x3FF5F04C
.set MWDT0_PRESCALAR_VALUE, 0x1
.set MWDT0_STAGE0_REG    , 0x3FF5F050
.set MWDT0_STAGE0_VALUE  , 0x2FAF
.set MWDT0_FEED          , 0x3FF5F060
.set MWDT0_PROTECT       , 0x3FF5F064
.set MWDT0_CONFIG_VALUE  , 0xE0022000
.set MWDT1_CONFIG        , 0x3FF60048
.set MWDT1_FEED          , 0x3FF60060
.set MWDT1_PROTECT       , 0x3FF60064
.set MWDT1_CONFIG_VALUE  , 0x0
.set RWDT_CONFIG         , 0x3FF4808C
.set RWDT_FEED           , 0x3FF480A0
.set RWDT_PROTECT        , 0x3FF480A4
.set RWDT_CONFIG_VALUE   , 0x0

#GPIO literals
.set GPIO_ENABLE1_REG    , 0x3FF4402C
.set GPIO_ENABLE1_VALUE  , 0x0
.set GPIO_ENABLE_REG     , 0x3FF44020
.set GPIO_ENABLE_VALUE   , 0x0

#Timer literals
.set TIMG0_T0CONFIG_REG  , 0x3FF5F000
.set TIMG0_T0LO_REG      , 0x3FF5F004
.set TIMG0_T0UPDATE_REG  , 0x3FF5F00C
.set TIMG0_T0CONFIG_VALUE, 0xD3880000
.set TIMG0_T0UPDATE_VALUE, 0x1
