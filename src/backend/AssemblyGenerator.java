package backend;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import backend.processors.ComponentProcessor;
import backend.processors.FunctionProcessor;
import backend.processors.TimerProcessor;
import ir.IrInstruction;
import ir.cfg.BasicBlock;
import ir.cfg.ControlFlowGraph;
import ir.util.IrOperator;
import lombok.Setter;

public class AssemblyGenerator {
    @Setter
    static int nextLabelNumber = 0;
    static final String FLOAT_COPROCESSOR = "2";

    /**
     * Converts each ir instruction to assembly and writes it to a file
     * Also creates assembly setup
     * 
     * For instructions refer to
     * https://www.cadence.com/content/dam/cadence-www/global/en_US/documents/tools/silicon-solutions/compute-ip/isa-summary.pdf
     * And for setup (watchdog, ports, timer) refer to
     * https://documentation.espressif.com/esp32_technical_reference_manual_en.pdf
     * 
     * @param cfg          Control Flow Graph
     * @param outputFolder root folder for output
     * @param mainFolder   folder for program
     * @param filename     name of output file
     * @throws IOException
     */
    public void run(ControlFlowGraph cfg, String outputFolder, String mainFolder, String filename) throws IOException {
        // Reset static class fields
        FunctionProcessor.reset();
        ComponentProcessor.reset();

        // Create path for file
        Path path = Paths.get(outputFolder, mainFolder, filename + ".S");

        if (path.getParent() != null) {
            Files.createDirectories(path.getParent());
        }

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(path.toFile()))) {
            writer.write(writeHeader());
            writer.newLine();

            for (BasicBlock block : cfg.getBlocks()) {
                // Add entry label and setup for: watchdog, coprocessor, and timer
                if (block.getIsEntry()) {
                    writer.write("app_main:"); // Add program entry
                    writer.newLine();
                    writer.write("entry a1, 128"); // Add stack entry 128B
                    writer.newLine();
                    writer.write("rsil a15, 15"); // Disables default interrupts
                    writer.newLine();

                    writer.write(WatchdogSetup.writeMain0WatchdogSetup());
                    writer.newLine();
                    writer.write(WatchdogSetup.writeMain1WatchdogSetup());
                    writer.newLine();
                    writer.write(WatchdogSetup.writeRTCWatchdogSetup());
                    writer.newLine();

                    writer.write(writeCoprocessorSetup());
                    writer.newLine();

                    writer.write(TimerProcessor.writeSetup());
                    writer.newLine();
                }

                // Write instructions
                for (IrInstruction instr : block.getInstructions()) {
                    // Handle final port setup before MAIN
                    if (instr.getOperator() == IrOperator.LABEL
                            && instr.getResult().getName().compareTo("MAIN") == 0) {

                        writer.write(ComponentProcessor.handleFinalPortSetup());
                        writer.newLine();
                    }

                    // Generate assembly for each ir instruction and format it
                    InstructionGenerator ig = new InstructionGenerator(instr);
                    writer.write(InstructionFormatter.format(ig.write(), instr.toString()));
                }

                writer.newLine();
            }

            // Write literals (constants)
            writer.write(WatchdogSetup.writeLiterals());
            writer.newLine();
            writer.write(ComponentProcessor.writeLiterals());
            writer.newLine();
            writer.write(TimerProcessor.writeLiterals());
        }
    }

    /**
     * Generates new label
     * 
     * @return unique label
     */
    public static String newLabel() {
        return ".L0" + ++nextLabelNumber;
    }

    /**
     * Write header with information to the binary compiler (ESP-IDF)
     * 
     * @return header
     */
    private String writeHeader() {
        StringBuilder string = new StringBuilder();

        string.append(InstructionFormatter.getCommentCharacter() + " ESP-IDF compiler setup\n");
        string.append(".section .text\n"); // Set following section (everything) to instructions (text)
        string.append(".global app_main\n"); // Set app_main as a global function so a compiler can see it
        string.append(".type app_main, @function\n");
        string.append(".literal_position\n"); // Set position of large constants to here (move after func if necessary)

        return string.toString();
    }

    /**
     * Setup for enabling the float coprocessor
     * 
     * @return coprocessor setup
     */
    private String writeCoprocessorSetup() {
        StringBuilder string = new StringBuilder();
        String title = InstructionFormatter.getCommentCharacter() + " Coprocessor setup\n";

        // Set up float coprocessor
        string.append("MOVI a2, %s\n".formatted(FLOAT_COPROCESSOR)); // Select float coprocessor
        string.append("WSR a2, CPENABLE\n"); // Enable coprocessors with a2
        string.append("RSYNC"); // Confirm change with synchronization

        return title + InstructionFormatter.format(string.toString(), "Enable float coprocessor");
    }
}
