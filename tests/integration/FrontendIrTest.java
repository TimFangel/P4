package integration;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;

import java.io.File;
import java.io.FileNotFoundException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.stream.Stream;

import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;

import frontend.abstract_syntax.program.Program;
import frontend.coco.Parser;
import frontend.coco.Scanner;
import frontend.semantic_analysis.SemanticAnalyzer;
import integration.util.FileFinder;
import ir.IrGenerator;
import ir.util.IrPrinter;

class FrontendIrTest {
    static final Path basePath = Paths.get("tests", "resources", "integration", "frontend_ir");
    static final String CODE_PATH = "code";
    static final String CODE_FILE_EXTENSION = ".nice";
    static final String EXPECTED_PATH = "ir";
    static final String OUTPUT_PATH = "output";
    static final String IR_FILE_EXTENSION = ".niceir";
    private static final String OUTPUT_DIR = Paths.get("tests", "resources", "integration", "frontend_ir", "output")
            .toString();
    private static final String MAIN_DIR = "";

    // Read all filenames in the directories
    List<String> codeFiles = FileFinder.listFilesForFolder(basePath.resolve(CODE_PATH).toFile(), CODE_FILE_EXTENSION);
    List<String> irFiles = FileFinder.listFilesForFolder(basePath.resolve(EXPECTED_PATH).toFile(), IR_FILE_EXTENSION);

    @TestFactory
    Stream<DynamicTest> main() {
        // run test for each code file
        return codeFiles.stream()
                .map(cf -> DynamicTest.dynamicTest("Test: " + cf,
                        () -> testBody(cf, codeToIrWithTest(cf, irFiles))));
    }

    static void testBody(String codeFile, String irFile) {
        // parse codefile
        Program ast = assertDoesNotThrow(() -> parse(codeFile));

        // generate ir
        IrGenerator ir = new IrGenerator();
        ir.generateProgram(ast);

        // get output file name
        String outputName = Paths.get(codeFile)
                .getFileName()
                .toString()
                .replace(CODE_FILE_EXTENSION, ""); // remove file extension

        // print IR with output name
        IrPrinter printer = new IrPrinter(ir);
        try {
            printer.printIR(OUTPUT_DIR, MAIN_DIR, outputName);
        } catch (Exception e) {
            e.printStackTrace();
        }

        String irOutput = "";
        String irExpected = "";

        // read expected IR and convert to string
        try (java.util.Scanner expectedScanner = new java.util.Scanner(new File(irFile))) {
            // useDelimiter \\Z -> treat entire file as one token.
            irExpected = removeWhiteSpaces(expectedScanner.useDelimiter("\\Z").next());

        } catch (FileNotFoundException e) {
            fail("Could not read expected IR: " + irFile);
        }

        // read output file and convert to string.
        try {
            // find path of output file
            Path outputFile = basePath
                    .resolve(OUTPUT_PATH)
                    .resolve(Paths.get(codeFile).getFileName().toString()
                            .replace(CODE_FILE_EXTENSION, IR_FILE_EXTENSION));

            try (java.util.Scanner outputScanner = new java.util.Scanner(outputFile.toFile())) {
                // useDelimiter \\Z -> treat entire file as one token.
                irOutput = removeWhiteSpaces(
                        outputScanner.useDelimiter("\\Z").next());
            }
        } catch (FileNotFoundException e) {
            fail("Could not read generated IR output");
        }

        assertEquals(irExpected, irOutput);
    }

    static Program parse(String fileName) {
        Program ast = null;
        try {
            // parse the .nice file
            Parser parser = new Parser(new Scanner(fileName));
            parser.Parse();

            if (parser.hasErrors()) {
                fail("Parser errors");
            }

            // save program node
            ast = parser.mainNode;
        } catch (Exception e) {
            e.printStackTrace();
        }

        if (ast == null) {
            fail("AST was not generated for '" + fileName + "'.");
        }

        // analyze ast with semantic analyzer
        SemanticAnalyzer semanticAnalyzer = new SemanticAnalyzer();
        semanticAnalyzer.traverse(ast);

        return ast;
    }

    static String removeWhiteSpaces(String in) {
        return in.replaceAll("\\s+", "");
    }

    static String codeToIrWithTest(String codeFile, List<String> irFiles) {
        // create expected path for the relevant ir file.
        String irFile = codeFile.replace(
                basePath.resolve(CODE_PATH).toString(),
                basePath.resolve(EXPECTED_PATH).toString())
                .replace(CODE_FILE_EXTENSION, IR_FILE_EXTENSION);

        // Check that IR file matching code file exists
        if (!irFiles.contains(irFile)) {
            fail("Could not find IR file: " + irFile + ".");
        }

        return irFile;
    }

}
