package backend;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

import ir.IrInstruction;
import ir.cfg.BasicBlock;
import ir.cfg.ControlFlowGraph;

// TODO:
// TIMG0_WDT_WKEY_REG
// ComponentProcessor

public class AssemblyGenerator {
    static int nextLabelNumber = 0;
    static boolean writeKeyWritten = false;
    static final String WRITE_KEY = "0x050D83AA1";

    /**
     * Converts each ir instruction to assembly and writes it to a file
     * Also creates assembly setup
     * 
     * @param cfg
     * @param outputFolder root folder for output
     * @param mainFolder folder for program
     * @param filename name of output file
     * @throws IOException
     */
    public void run(ControlFlowGraph cfg, String outputFolder, String mainFolder, String filename) throws IOException {
        // Create path for file
        Path path = Paths.get(outputFolder, mainFolder, filename + ".S");

        if (path.getParent() != null) {
            Files.createDirectories(path.getParent());
        }

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(path.toFile()))) {
            writer.write(writeHeader());
            writer.newLine();
            writer.newLine();

            for (BasicBlock block : cfg.getBlocks()) {
                // Add entry label and coprocessor, and watchdog setup
                if (cfg.getEntry().equals(block)) {
                    writer.write("app_main:");
                    writer.newLine();

                    writer.write(writeMainWatchdogSetup());
                    writer.newLine();
                    writer.write(writeRTCWatchdogSetup());
                    writer.newLine();

                    writer.write(writeCoprocessorSetup());
                    writer.newLine();
                }

                // Write instructions
                for (IrInstruction instr : block.getInstructions()) {
                    InstructionGenerator ig = new InstructionGenerator(instr);
                    writer.write(InstructionFormatter.format(ig.write(), instr.toString()));
                }

                writer.newLine();
            }
        }
    }

    public static String newLabel() {
        return ".L0" + ++nextLabelNumber;
    }

    private String writeHeader() {
        StringBuilder string = new StringBuilder();

        string.append(InstructionFormatter.getCommentCharacter() + " ESP-IDF compiler setup\n");
        string.append(".section .text\n"); // Set following section (everything) to instructions (text)
        string.append(".global app_main\n"); // Set app_main as a global function so a compiler can see it
        string.append(".literal_position\n"); // Set position of large constants to here (move after func if necessary)

        return string.toString();
    }

    private String writeCoprocessorSetup() {
        StringBuilder string = new StringBuilder();
        string.append("\n");

        // Set up float coprocessor
        string.append("MOVI a2, 2\n"); // Select coprocessor 1 (zero indexed)
        string.append("WSR a2, CPENABLE\n"); // Enable coprocessors with a2
        string.append("RSYNC"); // Confirm change with synchronization

        return InstructionFormatter.format(string.toString(), "Coprocessor setup\nEnable float coprocessor");
    }

    private String writeMainWatchdogSetup() {
        String config = "0x3FF5F048";
        String prescalar = "0x3FF5F04C";
        String feed = "0x3FF5F060";
        String wProtect = "0x3FF5F064";

        return writeWatchdogSetup("MWDT0", wProtect, config, feed);
    }

    private String writeRTCWatchdogSetup() {
        String config = "0x3FF4808C";
        String feed = "0x3FF480A0";
        String wProtect = "0x3FF480A4";

        return writeWatchdogSetup("RWDT", wProtect, config, feed);
    }

    private static String writeWatchdogSetup(String name, String wProtect, String config, String feed) {
        StringBuilder string = new StringBuilder();
        StringBuilder comments = new StringBuilder();

        // Title
        string.append("\n");
        comments.append(name + " watchdog setup\n");

        // Add literals (in memory constants)
        comments.append("Add literals\n\n\n");
        string.append(".set " + name + "_PROTECT " + wProtect + "\n"); // Set write key to enable write
        string.append(".set " + name + "_CONFIG " + config + "\n"); // Set watchdog configuration
        string.append(".set " + name + "_FEED " + feed + "\n"); // Feed/reset watchdog
        
        if (!writeKeyWritten) {
            writeKeyWritten = true;
            string.append(".set " + name + "_WRITE_KEY " + WRITE_KEY + "\n"); // Write key (global)
            comments.append("Write key\n");
        }

        // Disable write protection

        return InstructionFormatter.format(string.toString(), comments.toString());
    }

    private static String writeWatchdogFeed() {

    }
}
