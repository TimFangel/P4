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

.Lloop:                  # Lloop:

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

J         .Lloop         # GOTO Lloop

