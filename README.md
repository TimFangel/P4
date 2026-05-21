Skriv kode i _Test.NICE_

Generér parser og scanner når du står i _/my-app/src/frontend/coco_:
`java -jar Coco.jar NICE32.atg -package "frontend.coco"`

Kør `cd ../..` for at hoppe ud i _/my-app_

Kompilér java filer når du står i _/my-app_:
`javac -d out src/frontend/Main.java src/frontend/abstract_syntax/*.java src/frontend/coco/*.java src/frontend/semantic_analysis/*.java src/frontend/symboltable/*.java`

Kør main med input når du står i _/my-app_:
`java -cp out frontend.Main src/Test.NICE`

Nu burde du have fået spyttet et AST ud i tekstform i terminalen.

---

# Flash with ESP-IDF

#### Activating ESP-IDF

In the esp-idf directory e.g. `~/user/esp-idf`

Run: `export.sh` (or its alias)

#### Set target

Run: `idf.py set-target esp32` for ESP32

#### Build

In the projects _output/_ directory

Run: `idf.py build`

#### Upload

Run: `idf.py -p [PORT] flash monitor` e.g. `COM3`or `/dev/ttyUSB0`
