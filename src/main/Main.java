package main;

import backend.AssemblyGenerator;
import backend.DirectorySetup;
import frontend.abstract_syntax.program.Program;
import frontend.coco.Parser;
import frontend.coco.Scanner;
import frontend.semantic_analysis.SemanticAnalyzer;
import ir.IrGenerator;
import ir.analysis.LivenessAnalyzer;
import ir.analysis.RegisterAllocator;
import ir.cfg.ControlFlowGraph;
import ir.cfg.ControlFlowGraphGenerator;
import ir.util.IrPrinter;

public class Main {
    private static final String OUTPUT_DIR = "output";
    private static final String MAIN_DIR = "main";

    public static void main(String[] args) {
        if (args.length == 0) {
            System.out.println("Usage: java frontend.Main <file>");
            return;
        }

        String fileName = args[0].replaceAll(".*/|\\.[^.]+$", "");

        // Delete output directory if it exists
        // DirectorySetup.deleteDirectory(OUTPUT_DIR);

        try {
            // --- Directory setup ---
            DirectorySetup.create(OUTPUT_DIR, MAIN_DIR, fileName);

            // --- Parse ---
            Parser parser = new Parser(new Scanner(args[0]));
            parser.Parse();

            if (parser.hasErrors()) {
                System.out.println("Parse errors.");
                return;
            }

            System.out.println("> Successfully parsed input <");

            // --- Semantic Analysis ---
            Program ast = parser.mainNode;

            SemanticAnalyzer semanticAnalyzer = new SemanticAnalyzer();
            semanticAnalyzer.traverse(ast);

            System.out.println(ast);
            System.out.println("> AST passed type checker <");

            // --- IR Generation ---
            IrGenerator irGenerator = new IrGenerator();
            irGenerator.generateProgram(ast);

            IrPrinter irPrinter = new IrPrinter(irGenerator);
            irPrinter.printIR(OUTPUT_DIR, MAIN_DIR, fileName);

            System.out.println("> IR has been successfully generated <");

            // --- ControlFlowGraph ---
            ControlFlowGraphGenerator controlFlowGraphGenerator = new ControlFlowGraphGenerator();
            ControlFlowGraph cfg = controlFlowGraphGenerator.generateCFG(irGenerator.getCode());

            cfg.printCFG();

            // --- Register Allocation ---
            LivenessAnalyzer la = new LivenessAnalyzer();
            la.runAnalysis(cfg);

            RegisterAllocator ra = new RegisterAllocator(la.getInterference(), la.getCfg());
            ra.runRegisterAllocator();

            ra.getCfg().printCFG();

            // --- Assembly Generator ---
            AssemblyGenerator ag = new AssemblyGenerator();
            ag.run(ra.getCfg(), OUTPUT_DIR, MAIN_DIR, fileName);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}