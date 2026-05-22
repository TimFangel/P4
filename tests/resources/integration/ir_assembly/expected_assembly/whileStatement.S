# ESP-IDF compiler setup
.section .text
.global app_main
.literal_position

#Watchdog literals
.set WDT_WRITE_KEY_VALUE 0x050D83AA1
.set WDT_FEED_VALUE 0x800000000
.set WDT_PRESCALAR_VALUE 0x00FF
.set MWDT0_CONFIG 0x3FF5F048
.set MWDT0_PRESCALAR 0x3FF5F04C
.set MWDT0_FEED 0x3FF5F060
.set MWDT0_PROTECT 0x3FF5F064
.set MWDT0_CONFIG_VALUE 0x70011800
.set RWDT_CONFIG 0x3FF4808C
.set RWDT_FEED 0x3FF480A0
.set RWDT_PROTECT 0x3FF480A4
.set RWDT_CONFIG_VALUE 0xCC80

app_main:
#Main0 watchdog timer setup
MOVI      a15,         MWDT0_PROTECT       # DISABLE write protection
MOVI      a14,   WDT_WRITE_KEY_VALUE       
S32I      a15,                   a14       
MOVI      a15,          MWDT0_CONFIG       # Configure watchdog
MOVI      a14,    MWDT0_CONFIG_VALUE       
S32I      a15,                   a14       
MOVI      a15,       MWDT0_PRESCALAR       
MOVI      a14, MWDT0_PRESCALAR_VALUE       
S32I      a15,                   a14       
MOVI      a15,         MWDT0_PROTECT       # ENABLE write protection
MOVI      a14,                     0       
S32I      a15,                   a14       

#RTC watchdog timer setup
MOVI      a15,          RWDT_PROTECT       # DISABLE write protection
MOVI      a14,   WDT_WRITE_KEY_VALUE       
S32I      a15,                   a14       
MOVI      a15,           RWDT_CONFIG       # Configure watchdog
MOVI      a14,     RWDT_CONFIG_VALUE       
S32I      a15,                   a14       
MOVI      a15,          RWDT_PROTECT       # ENABLE write protection
MOVI      a14,                     0       
S32I      a15,                   a14       

# Coprocessor setup
MOVI       a2,   2       # Enable float coprocessor
WSR        a2, CPENABLE  
RSYNC                    

MOVI       a2, 1000      # a2 := 1000

.MAIN:                   # MAIN:

.L0:                     # L0:
MOVI       a3, 100       # a3 := 100
BLT        a3,  a2, .L01 # b0 := a2 > a3
XORB       b0,  b0,   b0 
J         .L02           
.L01:                    
ORBC       b0,  b0,   b0 
.L02:                    
BF         b0, .L1       # IF_FALSE b0 GOTO L1

MOVI       a3,   2       # a3 := 2
SUB        a2,  a2,   a3 # a2 := a2 - a3
MOV        a2,  a2       # a2 := a2
J         .L0            # GOTO L0

.L1:                     # L1:
MOVI       a2, 1000      # a2 := 1000

#Main0 watchdog timer feeding
MOVI      a15,         MWDT0_PROTECT       # DISABLE write protection
MOVI      a14,   WDT_WRITE_KEY_VALUE       
S32I      a15,                   a14       
MOVI      a15,        MWDT0_WDT_FEED       # Feed watchdog
MOVI       a3,        WDT_FEED_VALUE       
S32I      a15,                    a3       
MOVI      a15,         MWDT0_PROTECT       # ENABLE write protection
MOVI      a14,                     0       
S32I      a15,                   a14       

J         .MAIN          # GOTO MAIN

