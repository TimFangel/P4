package integration;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.fail;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.stream.Stream;

import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;

import frontend.abstract_syntax.program.Program;
import frontend.coco.Parser;
import frontend.coco.Scanner;
import integration.util.FileFinder;
import ir.IrGenerator;
import ir.util.IrPrinter;

public class FrontendIrTest {
    static final Path basePath = Paths.get("tests", "resources", "integration", "frontend_ir");
    static final String CODE_PATH = "code";
    static final String CODE_FILE_EXTENSION = ".nice";
    private static final String OUTPUT_DIR = Paths.get("tests", "resources", "integration", "frontend_ir").toString();
    private static final String MAIN_DIR = "";

    // Read all filenames in the directories
    List<String> codeFiles = FileFinder.listFilesForFolder(basePath.resolve(CODE_PATH).toFile(), CODE_FILE_EXTENSION);

    @TestFactory
    Stream<DynamicTest> main() {
        // run test for each code file
    }

    static void testBody(String codeFile) {
        // parse codefile
        Program ast = assertDoesNotThrow(() -> parse(codeFile));

        // generate ir
        IrGenerator ir = new IrGenerator();
        ir.generateProgram(ast);

        IrPrinter printer = new IrPrinter(ir);
        try {
            printer.printIR(OUTPUT_DIR, MAIN_DIR, codeFile);
        } catch (Exception e) {
            e.printStackTrace();
        }

        // compare ir output to expected output
    }

    static Program parse(String fileName) {
        Program ast = null;
        try {
            Parser parser = new Parser(new Scanner(fileName));
            parser.Parse();

            if (parser.hasErrors()) {
                fail("Parser errors");
            }

            ast = parser.mainNode;
        } catch (Exception e) {
            e.printStackTrace();
        }

        if (ast == null) {
            fail("AST was not generated for '" + fileName + "'.");
        }

        return ast;
    }
}
