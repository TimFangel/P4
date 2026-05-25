package acceptance;

import java.nio.file.Paths;

import org.junit.jupiter.api.Test;

import backend.AssemblyGenerator;
import exception.NonMatchingTypeException;
import frontend.abstract_syntax.program.Program;
import frontend.coco.Parser;
import frontend.coco.Scanner;
import frontend.semantic_analysis.SemanticAnalyzer;
import ir.IrGenerator;
import ir.analysis.LivenessAnalyzer;
import ir.analysis.RegisterAllocator;
import ir.cfg.ControlFlowGraph;
import ir.cfg.ControlFlowGraphGenerator;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AcceptanceTest {
    private static final String OUTPUT_DIR = Paths.get("tests", "resources", "acceptance", "output").toString();
    private static final String MAIN_DIR = "";

    @Test
    void M1dataTypes() {
        assertDoesNotThrow(() -> {

            String fileName = "M1_dataTypes";

            String path = Paths.get("tests", "resources", "acceptance", fileName + ".nice").toString();

            Parser parser = new Parser(new Scanner(path));
            parser.Parse();

            assertFalse(parser.hasErrors(), "Parse errors.");

            Program ast = parser.mainNode;

            SemanticAnalyzer semanticAnalyzer = new SemanticAnalyzer();
            semanticAnalyzer.traverse(ast);

            IrGenerator irGenerator = new IrGenerator();
            irGenerator.generateProgram(ast);

            ControlFlowGraphGenerator controlFlowGraphGenerator = new ControlFlowGraphGenerator();

            ControlFlowGraph cfg = controlFlowGraphGenerator.generateCFG(irGenerator.getCode());

            LivenessAnalyzer la = new LivenessAnalyzer();
            la.runAnalysis(cfg);

            RegisterAllocator ra = new RegisterAllocator(la.getInterference(), la.getCfg());

            ra.runRegisterAllocator();

            AssemblyGenerator ag = new AssemblyGenerator();
            ag.run(ra.getCfg(), OUTPUT_DIR, MAIN_DIR, fileName);
        });
    }

    @Test
    void M2controlStructures() {
        assertDoesNotThrow(() -> {

            String fileName = "M2_controlStructures";

            String path = Paths.get("tests", "resources", "acceptance", fileName + ".nice").toString();

            Parser parser = new Parser(new Scanner(path));
            parser.Parse();

            assertFalse(parser.hasErrors(), "Parse errors.");

            Program ast = parser.mainNode;

            SemanticAnalyzer semanticAnalyzer = new SemanticAnalyzer();
            semanticAnalyzer.traverse(ast);

            IrGenerator irGenerator = new IrGenerator();
            irGenerator.generateProgram(ast);

            ControlFlowGraphGenerator controlFlowGraphGenerator = new ControlFlowGraphGenerator();

            ControlFlowGraph cfg = controlFlowGraphGenerator.generateCFG(irGenerator.getCode());

            LivenessAnalyzer la = new LivenessAnalyzer();
            la.runAnalysis(cfg);

            RegisterAllocator ra = new RegisterAllocator(la.getInterference(), la.getCfg());

            ra.runRegisterAllocator();

            AssemblyGenerator ag = new AssemblyGenerator();
            ag.run(ra.getCfg(), OUTPUT_DIR, MAIN_DIR, fileName);
        });
    }

    @Test
    void M3boolExpr() {
        assertDoesNotThrow(() -> {

            String fileName = "M3_boolExpr";

            String path = Paths.get("tests", "resources", "acceptance", fileName + ".nice").toString();

            Parser parser = new Parser(new Scanner(path));
            parser.Parse();

            assertFalse(parser.hasErrors(), "Parse errors.");

            Program ast = parser.mainNode;

            SemanticAnalyzer semanticAnalyzer = new SemanticAnalyzer();
            semanticAnalyzer.traverse(ast);

            IrGenerator irGenerator = new IrGenerator();
            irGenerator.generateProgram(ast);

            ControlFlowGraphGenerator controlFlowGraphGenerator = new ControlFlowGraphGenerator();

            ControlFlowGraph cfg = controlFlowGraphGenerator.generateCFG(irGenerator.getCode());

            LivenessAnalyzer la = new LivenessAnalyzer();
            la.runAnalysis(cfg);

            RegisterAllocator ra = new RegisterAllocator(la.getInterference(), la.getCfg());

            ra.runRegisterAllocator();

            AssemblyGenerator ag = new AssemblyGenerator();
            ag.run(ra.getCfg(), OUTPUT_DIR, MAIN_DIR, fileName);
        });
    }

    @Test
    void M4arithExpr() {
        assertDoesNotThrow(() -> {

            String fileName = "M4_arithExpr";

            String path = Paths.get("tests", "resources", "acceptance", fileName + ".nice").toString();

            Parser parser = new Parser(new Scanner(path));
            parser.Parse();

            assertFalse(parser.hasErrors(), "Parse errors.");

            Program ast = parser.mainNode;

            SemanticAnalyzer semanticAnalyzer = new SemanticAnalyzer();
            semanticAnalyzer.traverse(ast);

            IrGenerator irGenerator = new IrGenerator();
            irGenerator.generateProgram(ast);

            ControlFlowGraphGenerator controlFlowGraphGenerator = new ControlFlowGraphGenerator();

            ControlFlowGraph cfg = controlFlowGraphGenerator.generateCFG(irGenerator.getCode());

            LivenessAnalyzer la = new LivenessAnalyzer();
            la.runAnalysis(cfg);

            RegisterAllocator ra = new RegisterAllocator(la.getInterference(), la.getCfg());

            ra.runRegisterAllocator();

            AssemblyGenerator ag = new AssemblyGenerator();
            ag.run(ra.getCfg(), OUTPUT_DIR, MAIN_DIR, fileName);
        });
    }

    @Test
    void M5unaryOp() {
        assertDoesNotThrow(() -> {

            String fileName = "M5_unaryOp";

            String path = Paths.get("tests", "resources", "acceptance", fileName + ".nice").toString();

            Parser parser = new Parser(new Scanner(path));
            parser.Parse();

            assertFalse(parser.hasErrors(), "Parse errors.");

            Program ast = parser.mainNode;

            SemanticAnalyzer semanticAnalyzer = new SemanticAnalyzer();
            semanticAnalyzer.traverse(ast);

            IrGenerator irGenerator = new IrGenerator();
            irGenerator.generateProgram(ast);

            ControlFlowGraphGenerator controlFlowGraphGenerator = new ControlFlowGraphGenerator();

            ControlFlowGraph cfg = controlFlowGraphGenerator.generateCFG(irGenerator.getCode());

            LivenessAnalyzer la = new LivenessAnalyzer();
            la.runAnalysis(cfg);

            RegisterAllocator ra = new RegisterAllocator(la.getInterference(), la.getCfg());

            ra.runRegisterAllocator();

            AssemblyGenerator ag = new AssemblyGenerator();
            ag.run(ra.getCfg(), OUTPUT_DIR, MAIN_DIR, fileName);
        });
    }

    @Test
    void M6assOp() {
        assertDoesNotThrow(() -> {

            String fileName = "M6_assOp";

            String path = Paths.get("tests", "resources", "acceptance", fileName + ".nice").toString();

            Parser parser = new Parser(new Scanner(path));
            parser.Parse();

            assertFalse(parser.hasErrors(), "Parse errors.");

            Program ast = parser.mainNode;

            SemanticAnalyzer semanticAnalyzer = new SemanticAnalyzer();
            semanticAnalyzer.traverse(ast);

            IrGenerator irGenerator = new IrGenerator();
            irGenerator.generateProgram(ast);

            ControlFlowGraphGenerator controlFlowGraphGenerator = new ControlFlowGraphGenerator();

            ControlFlowGraph cfg = controlFlowGraphGenerator.generateCFG(irGenerator.getCode());

            LivenessAnalyzer la = new LivenessAnalyzer();
            la.runAnalysis(cfg);

            RegisterAllocator ra = new RegisterAllocator(la.getInterference(), la.getCfg());

            ra.runRegisterAllocator();

            AssemblyGenerator ag = new AssemblyGenerator();
            ag.run(ra.getCfg(), OUTPUT_DIR, MAIN_DIR, fileName);
        });
    }

    @Test
    void S2explicitType() {
        assertDoesNotThrow(() -> {

            String fileName = "S2_explicitType";

            String path = Paths.get("tests", "resources", "acceptance", fileName + ".nice").toString();

            Parser parser = new Parser(new Scanner(path));
            parser.Parse();

            assertFalse(parser.hasErrors(), "Parse errors.");

            Program ast = parser.mainNode;

            SemanticAnalyzer semanticAnalyzer = new SemanticAnalyzer();
            semanticAnalyzer.traverse(ast);

            IrGenerator irGenerator = new IrGenerator();
            irGenerator.generateProgram(ast);

            ControlFlowGraphGenerator controlFlowGraphGenerator = new ControlFlowGraphGenerator();

            ControlFlowGraph cfg = controlFlowGraphGenerator.generateCFG(irGenerator.getCode());

            LivenessAnalyzer la = new LivenessAnalyzer();
            la.runAnalysis(cfg);

            RegisterAllocator ra = new RegisterAllocator(la.getInterference(), la.getCfg());

            ra.runRegisterAllocator();

            AssemblyGenerator ag = new AssemblyGenerator();
            ag.run(ra.getCfg(), OUTPUT_DIR, MAIN_DIR, fileName);
        });
    }

    @Test
    void S164bit() {
        String fileName = "S1_64int";

        String path = Paths.get("tests", "resources", "acceptance", fileName + ".nice").toString();

        Parser parser = new Parser(new Scanner(path));
        assertThrows(NumberFormatException.class, () -> parser.Parse());
    }

    @Test
    void C1staticArray() {
        String fileName = "C1_staticArray";

        String path = Paths.get("tests", "resources", "acceptance", fileName + ".nice").toString();

        Parser parser = new Parser(new Scanner(path));
        parser.Parse();
        assertTrue(parser.hasErrors());
    }

    @Test
    void C2clockTime() {
        String fileName = "C2_clockTime";

        String path = Paths.get("tests", "resources", "acceptance", fileName + ".nice").toString();

        Parser parser = new Parser(new Scanner(path));
        parser.Parse();
        assertTrue(parser.hasErrors());
    }

    @Test
    void C3implicitType() {
        String fileName = "C3_implicitType";

        String path = Paths.get("tests", "resources", "acceptance", fileName + ".nice").toString();

        Parser parser = new Parser(new Scanner(path));
        parser.Parse();
        assertFalse(parser.hasErrors());

        Program ast = parser.mainNode;

        SemanticAnalyzer semanticAnalyzer = new SemanticAnalyzer();
        assertThrows(NonMatchingTypeException.class, () -> semanticAnalyzer.traverse(ast));
    }

    @Test
    void S3functionsOneParam() {
        assertDoesNotThrow(() -> {

            String fileName = "S3_functionsOneParam";

            String path = Paths.get("tests", "resources", "acceptance", fileName + ".nice").toString();

            Parser parser = new Parser(new Scanner(path));
            parser.Parse();

            assertFalse(parser.hasErrors(), "Parse errors.");

            Program ast = parser.mainNode;

            SemanticAnalyzer semanticAnalyzer = new SemanticAnalyzer();
            semanticAnalyzer.traverse(ast);

            IrGenerator irGenerator = new IrGenerator();
            irGenerator.generateProgram(ast);

            ControlFlowGraphGenerator controlFlowGraphGenerator = new ControlFlowGraphGenerator();

            ControlFlowGraph cfg = controlFlowGraphGenerator.generateCFG(irGenerator.getCode());

            LivenessAnalyzer la = new LivenessAnalyzer();
            la.runAnalysis(cfg);

            RegisterAllocator ra = new RegisterAllocator(la.getInterference(), la.getCfg());

            ra.runRegisterAllocator();

            AssemblyGenerator ag = new AssemblyGenerator();
            ag.run(ra.getCfg(), OUTPUT_DIR, MAIN_DIR, fileName);
        });
    }

    @Test
    void S3functionsTwoParam() {
        String fileName = "S3_functionsTwoParam";

        String path = Paths.get("tests", "resources", "acceptance", fileName + ".nice").toString();

        Parser parser = new Parser(new Scanner(path));
        parser.Parse();
        assertTrue(parser.hasErrors());
    }
}