# ESP-IDF compiler setup
.section .text
.global app_main
.type app_main, @function
.literal_position

.Lone:                   # FUNC one:; PARAM a2
MOVI       a3,   2       # a3 := 2
MULL       a2,  a3,   a2 # a2 := a3 * a2
RET                      # RET a2

.Ltwo:                   # FUNC two:; PARAM f0
MOVI       a2,   3       # a2 := 3
TRUNC.S    a3,  f0,    0 # a3 := (FLOAT_TO_INT) f0
MULL       a2,  a2,   a3 # a2 := a2 * a3
RET                      # RET a2

.Lthree:                 # FUNC three:; PARAM b0
RET                      # RET 100

.Lfour:                  # FUNC four:; PARAM a2
CONST.S    f0,   2       # f0 := 2.0
FLOAT.S    f1,  a2,    0 # f1 := (INT_TO_FLOAT) a2
MULL.S     f0,  f0,   f1 # f0 := f0 * f1
RET                      # RET f0

.Lfive:                  # FUNC five:; PARAM f0
MOVI      a15, 1077936128# f1 := 3.0
WFR        f1, a15       
MULL.S     f0,  f1,   f0 # f0 := f1 * f0
RET                      # RET f0

.Lsix:                   # FUNC six:; PARAM b0
RET                      # RET 100.0

.Lseven:                 # FUNC seven:; PARAM a2
RET                      # RET true

.Leight:                 # FUNC eight:; PARAM f0
RET                      # RET true

.Lnine:                  # FUNC nine:; PARAM b0
RET                      # RET true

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
MOVI       a2,   2       # a2 := CALL one, 2
CALL0     .Lone          
MOV        a2,  a2       
MOV        a2,  a2       # a2 := a2
MOVI      a15, 1077936128# a2 := CALL two, 3.0
WFR        f0, a15       
CALL0     .Ltwo          
MOV        a2,  a2       
MOV        a2,  a2       # a2 := a2
ORBC       b0,  b0,   b0 # a2 := CALL three, true
CALL0     .Lthree        
MOVI       a2, 100       
MOV        a2,  a2       # a2 := a2
MOVI       a2,   2       # f0 := CALL four, 2
CALL0     .Lfour         
MOV.S      f0,  f0       
MOV.S      f0,  f0       # f0 := f0
MOVI      a15, 1077936128# f0 := CALL five, 3.0
WFR        f0, a15       
CALL0     .Lfive         
MOV.S      f0,  f0       
MOV.S      f0,  f0       # f0 := f0
ORBC       b0,  b0,   b0 # f0 := CALL six, true
CALL0     .Lsix          
MOVI      a15, 1120403456
WFR        f0, a15       
MOV.S      f0,  f0       # f0 := f0
MOVI       a2,   2       # b0 := CALL seven, 2
CALL0     .Lseven        
ORBC       b0,  b0,   b0 
ORB        b0,  b0,   b0 # b0 := b0
MOVI      a15, 1077936128# b0 := CALL eight, 3.0
WFR        f0, a15       
CALL0     .Leight        
ORBC       b0,  b0,   b0 
ORB        b0,  b0,   b0 # b0 := b0
ORBC       b0,  b0,   b0 # b0 := CALL nine, true
CALL0     .Lnine         
ORBC       b0,  b0,   b0 
ORB        b0,  b0,   b0 # b0 := b0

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
