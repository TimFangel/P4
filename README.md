# Running The Compiler

## Write code in _Test.NICE_

### Generate the parser and scanner.
Run: `java -jar src/frontend/coco/Coco.jar src/frontend/coco/NICE32.atg -package "frontend.coco"`

### Run `main`
Goto `Main.java` and run the code. Some output will only be printed in the terminal.


### Find output files.
Navigate to `/output`.
`.niceir` contains the generated NICEIR before basic blocks and and the CFG has been made.
`.S` contains the generated Xtensa Assembly, which can be made into binaries and flashed to the ESP32, as seen below.

---
# Run your code on the ESP32

## Flash with ESP-IDF

Make sure Python and ESP-IDF is installed and set up on your computer.

### Activating ESP-IDF

In the esp-idf directory e.g. `~/esp-idf`

Run: `. export.sh` (or its alias)

### Set target
In the projects _output/_ directory

Run: `idf.py set-target esp32` for ESP32

### Build

Run: `idf.py build`

### Upload

Run: `idf.py -p [PORT] flash monitor` e.g. `COM3`or `/dev/ttyUSB0`
