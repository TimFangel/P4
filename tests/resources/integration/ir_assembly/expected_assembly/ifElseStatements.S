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
S32I      a15,                   a14       
MOVI      a15,        MWDT0_WDT_FEED       # Feed watchdog
MOVI       a2,        WDT_FEED_VALUE       
S32I      a15,                    a2       
MOVI      a15,         MWDT0_PROTECT       # ENABLE write protection
MOVI      a14,                     0       
S32I      a15,                   a14       

J         .MAIN          # GOTO MAIN

