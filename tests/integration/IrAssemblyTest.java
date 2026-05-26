package integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;

import backend.AssemblyGenerator;
import integration.util.FileFinder;
import ir.IrInstruction;
import ir.IrInstructionInterface;
import ir.analysis.LivenessAnalyzer;
import ir.analysis.RegisterAllocator;
import ir.cfg.ControlFlowGraph;
import ir.cfg.ControlFlowGraphGenerator;
import resources.integration.ir_assembly.ir.IrCodeExamples;

class IrAssemblyTest {
    IrCodeExamples irCodeExamples;

    // Base path used for files.
    static final Path basePath = Paths.get("tests", "resources", "integration", "ir_assembly");
    static final Path expected = Paths.get("expected_assembly");
    static final Path output = Paths.get("output");

    // Folder to put generated Assembly files.
    private static final String OUTPUT_DIR = Paths.get("tests", "resources", "integration", "ir_assembly", "output")
            .toString();
    private static final String MAIN_DIR = "";

    // List of sets of IR instructions to translate to Assembly.
    List<String> instructionSetsToTest = List.of("emptyProgram", "basicArithmeticInstructions", "ifElseStatements",
            "functionCalls", "whileStatement");

    @TestFactory
    Stream<DynamicTest> main() {
        irCodeExamples = new IrCodeExamples();

        // Generate Assembly for each IR instruction set and compare expected vs.
        // produced Assembly.
        return instructionSetsToTest.stream()
                .map(cf -> DynamicTest.dynamicTest("Test: " + cf,
                        () -> generateAssemblyFromInstructions(cf)));
    }

    void generateAssemblyFromInstructions(String fileName) throws IOException {
        // Get current instruction set.
        List<IrInstructionInterface> instructions = irCodeExamples.getIrInstructionSet(fileName);

        // Make sure it actually got an instruction set.
        assertFalse(instructions.isEmpty());

        // Produce CFG.
        ControlFlowGraphGenerator cfgGenerator = new ControlFlowGraphGenerator();
        ControlFlowGraph cfg = cfgGenerator.generateCFG(instructions);

        // Run liveness analysis.
        LivenessAnalyzer la = new LivenessAnalyzer();
        la.runAnalysis(cfg);

        // Allocate registers.
        RegisterAllocator ra = new RegisterAllocator(la.getInterference(), la.getCfg());
        ra.runRegisterAllocator();

        // Generate Assembly.
        AssemblyGenerator ag = new AssemblyGenerator();
        AssemblyGenerator.setNextLabelNumber(0);
        ag.run(ra.getCfg(), OUTPUT_DIR, MAIN_DIR, fileName);

        BufferedReader br;

        // Get all lines in the expected file and put them in a list.
        List<String> expectedAssembly = new ArrayList<>();

        try {
            br = new BufferedReader(new FileReader(basePath.resolve(expected).resolve(fileName + ".S").toString()));
            String line = br.readLine();

            while (line != null) {
                expectedAssembly.add(line);
                line = br.readLine();
            }

            br.close();
        } catch (IOException e) {
            e.printStackTrace();
        }

        assertFalse(expectedAssembly.isEmpty());

        // Get all lines in the produced file and put them in a list.
        List<String> actualAssembly = new ArrayList<>();

        try {
            br = new BufferedReader(new FileReader(basePath.resolve(output).resolve(fileName + ".S").toString()));
            String line = br.readLine();

            while (line != null) {
                actualAssembly.add(line);
                line = br.readLine();
            }

            br.close();
        } catch (IOException e) {
            e.printStackTrace();
        }

        assertFalse(actualAssembly.isEmpty());

        // Both lists should be the same length/size.
        assertEquals(expectedAssembly.size(), actualAssembly.size());

        // Assembly instructions should be equal.
        for (int i = 0; i < expectedAssembly.size(); i++) {
            assertEquals(expectedAssembly.get(i), actualAssembly.get(i));
        }
    }
}
