package ir.analysis;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestMethodOrder;

import frontend.abstract_syntax.type.Type;
import ir.IrInstruction;
import ir.IrInstructionInterface;
import ir.IrValue;
import ir.cfg.BasicBlock;
import ir.cfg.ControlFlowGraph;
import ir.cfg.ControlFlowGraphGenerator;
import ir.util.IrOperator;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class LivenessAnalyzerTest {
    static ControlFlowGraph cfg;
    static LivenessAnalyzer livenessAnalyzer;
    static List<IrInstructionInterface> instructions = new ArrayList<>();

    @BeforeAll
    static void setup() {

        instructions.add(
                new IrInstruction(IrOperator.ASS, new IrValue("2", Type.INT_T), null, new IrValue("t0", Type.INT_T)));
        instructions.add(
                new IrInstruction(IrOperator.ASS, new IrValue("3", Type.INT_T), null, new IrValue("t1", Type.INT_T)));
        instructions.add(
                new IrInstruction(IrOperator.LABEL, null, null, new IrValue("L0", Type.LABEL)));
        instructions.add(
                new IrInstruction(IrOperator.ADD, new IrValue("t0", Type.INT_T), new IrValue("t1", Type.INT_T),
                        new IrValue("t2", Type.INT_T)));

        resetCfg();

        livenessAnalyzer = new LivenessAnalyzer();
    }

    static void resetCfg() {
        ControlFlowGraphGenerator cfgGenerator = new ControlFlowGraphGenerator();
        cfg = cfgGenerator.generateCFG(instructions);
    }

    @Test
    @Order(1)
    void testBlockGenKill() throws Exception {
        Method blockGenKill = LivenessAnalyzer.class.getDeclaredMethod("blockGenKill", ControlFlowGraph.class);
        blockGenKill.setAccessible(true);

        ControlFlowGraph updatedCfg = (ControlFlowGraph) blockGenKill.invoke(livenessAnalyzer, cfg);

        List<BasicBlock> blocks = updatedCfg.getBlocks();

        assertEquals(2, blocks.size());
        assertTrue(blocks.getFirst().getKill().containsAll(Set.of("t0", "t1")));
        assertTrue(blocks.getFirst().getGen().isEmpty());
        assertTrue(blocks.getLast().getKill().contains("t2"));
        assertTrue(blocks.getLast().getGen().containsAll(Set.of("t0", "t1")));

        cfg = updatedCfg;
    }

    @Test
    @Order(2)
    void testFixedPointAnalysis() throws Exception {
        Method fixedPointAnalysis = LivenessAnalyzer.class.getDeclaredMethod("fixedPointAnalysis",
                ControlFlowGraph.class);
        fixedPointAnalysis.setAccessible(true);

        List<BasicBlock> blocks = cfg.getBlocks();

        BasicBlock first = blocks.getFirst();
        BasicBlock last = blocks.getLast();

        assertTrue(first.getIn().isEmpty());
        assertTrue(first.getOut().isEmpty());
        assertTrue(last.getIn().isEmpty());
        assertTrue(last.getOut().isEmpty());

        ControlFlowGraph updatedCfg = (ControlFlowGraph) fixedPointAnalysis.invoke(livenessAnalyzer, cfg);

        blocks = updatedCfg.getBlocks();

        first = blocks.getFirst();
        last = blocks.getLast();

        assertTrue(first.getIn().isEmpty());
        assertTrue(first.getOut().containsAll(Set.of("t0", "t1")));
        assertTrue(last.getIn().containsAll(Set.of("t0", "t1")));
        assertTrue(last.getOut().isEmpty());

        cfg = updatedCfg;
    }

    @Test
    @Order(3)
    void testInstructionLevelLiveness() throws Exception {
        Method instructionLevelLiveness = LivenessAnalyzer.class.getDeclaredMethod("instructionLevelLiveness",
                ControlFlowGraph.class);
        instructionLevelLiveness.setAccessible(true);

        List<BasicBlock> blocks = cfg.getBlocks();
        List<IrInstruction> blockInstructions = new ArrayList<>();

        for (BasicBlock b : blocks) {
            blockInstructions.addAll(b.getInstructions());
        }

        for (IrInstruction i : blockInstructions) {
            assertTrue(i.getIn().isEmpty());
            assertTrue(i.getOut().isEmpty());
        }

        ControlFlowGraph updatedCfg = (ControlFlowGraph) instructionLevelLiveness.invoke(livenessAnalyzer, cfg);

        blocks = updatedCfg.getBlocks();
        blockInstructions = new ArrayList<>();

        for (BasicBlock b : blocks) {
            blockInstructions.addAll(b.getInstructions());
        }

        assertEquals(4, blockInstructions.size());
        assertTrue(blockInstructions.get(0).getIn().isEmpty());
        assertTrue(blockInstructions.get(0).getOut().contains("t0"));
        assertTrue(blockInstructions.get(1).getIn().contains("t0"));
        assertTrue(blockInstructions.get(1).getOut().contains("t1"));
        // Skip instruction with index 2 (Label).
        assertTrue(blockInstructions.get(3).getIn().containsAll(Set.of("t0", "t1")));
        assertTrue(blockInstructions.get(3).getOut().isEmpty());

        cfg = updatedCfg;
    }

    @Test
    @Order(4)
    void computeInterference() throws Exception {
        Method computeInterference = LivenessAnalyzer.class.getDeclaredMethod("computeInterference",
                ControlFlowGraph.class);
        computeInterference.setAccessible(true);

        computeInterference.invoke(livenessAnalyzer, cfg);

        assertTrue(livenessAnalyzer.getInterference().get("t0").contains("t1"));
        assertTrue(livenessAnalyzer.getInterference().get("t1").contains("t0"));
        assertFalse(livenessAnalyzer.getInterference().get("t0").contains("t0"));
        assertFalse(livenessAnalyzer.getInterference().get("t1").contains("t1"));
    }

    @Test
    @Order(5)
    void testSymmetricalInterference() {
        for (String v : livenessAnalyzer.getInterference().keySet()) {
            for (String neighbor : livenessAnalyzer.getInterference().get(v)) {
                assertTrue(
                        livenessAnalyzer.getInterference().get(neighbor).contains(v));
            }
        }
    }

    @Test
    @Order(6)
    void testSuccessfullyRunAnalysisTwice() {
        resetCfg();

        ControlFlowGraph emptyCfg = new ControlFlowGraphGenerator().generateCFG(List.of());

        livenessAnalyzer.runAnalysis(cfg);

        assertEquals(Set.of("t1"), livenessAnalyzer.getInterference().get("t0"));
        assertEquals(Set.of("t0"), livenessAnalyzer.getInterference().get("t1"));

        livenessAnalyzer.runAnalysis(emptyCfg);

        assertTrue(livenessAnalyzer.getInterference().isEmpty());
    }

    @Test
    @Order(7)
    void testSuccessfulAnalysisOnBranchingCfg() {
        instructions.clear();

        // B0
        // 0: L0:
        // 1: t0 := 2
        // 2: t1 := t0 > 1
        // 3: IF_FALSE t1 GOTO L1

        // B1
        // 4: t0 := 5
        // 5: GOTO L2

        // B2
        // 6: L1:
        // 7: t0 := 10

        // B3
        // 8: L2:
        // 9: t3 := t0 + 10
        // 10: t2 := t3
        // 11: GOTO L0

        // Block 0
        instructions.add(
                new IrInstruction(IrOperator.LABEL, null, null, new IrValue("L0", Type.LABEL)));
        instructions.add(
                new IrInstruction(IrOperator.ASS, new IrValue("2", Type.INT_T), null, new IrValue("t0", Type.INT_T)));
        instructions.add(
                new IrInstruction(IrOperator.GT, new IrValue("t0", Type.INT_T), new IrValue("1", Type.INT_T),
                        new IrValue("t1", Type.BOOL_T)));
        instructions.add(
                new IrInstruction(IrOperator.IF_FALSE, new IrValue("t1", Type.BOOL_T), null,
                        new IrValue("L1", Type.LABEL)));

        // Block 1
        instructions.add(
                new IrInstruction(IrOperator.ASS, new IrValue("5", Type.INT_T), null, new IrValue("t0", Type.INT_T)));
        instructions.add(
                new IrInstruction(IrOperator.GOTO, null, null, new IrValue("L2", Type.LABEL)));

        // Block 2
        instructions.add(
                new IrInstruction(IrOperator.LABEL, null, null, new IrValue("L1", Type.LABEL)));
        instructions.add(
                new IrInstruction(IrOperator.ASS, new IrValue("10", Type.INT_T), null, new IrValue("t0", Type.INT_T)));

        // Block 3
        instructions.add(
                new IrInstruction(IrOperator.LABEL, null, null, new IrValue("L2", Type.LABEL)));
        instructions.add(
                new IrInstruction(IrOperator.ADD, new IrValue("t0", Type.INT_T), new IrValue("10", Type.INT_T),
                        new IrValue("t3", Type.INT_T)));
        instructions.add(
                new IrInstruction(IrOperator.ASS, new IrValue("t3", Type.INT_T), null, new IrValue("t2", Type.INT_T)));
        instructions.add(
                new IrInstruction(IrOperator.GOTO, null, null, new IrValue("L0", Type.LABEL)));

        // Generate new CFG based on the new instructions.
        resetCfg();

        // Run analysis.
        livenessAnalyzer.runAnalysis(cfg);

        List<BasicBlock> blocks = livenessAnalyzer.getCfg().getBlocks();

        // Get blocks.
        BasicBlock b0 = blocks.get(0);
        BasicBlock b1 = blocks.get(1);
        BasicBlock b2 = blocks.get(2);
        BasicBlock b3 = blocks.get(3);

        Set<String> expectedOut = new HashSet<>();
        expectedOut.addAll(b1.getIn());
        expectedOut.addAll(b2.getIn());

        // Compare parent outs and children ins.
        assertEquals(expectedOut, b0.getOut());
        assertTrue(b1.getOut().contains("t0"));
        assertTrue(b2.getOut().contains("t0"));
        assertTrue(b3.getIn().contains("t0"));
    }

    @Test
    void testSuccessfulPassOnEmptyCfg() {
        ControlFlowGraph emptyCfg = new ControlFlowGraphGenerator().generateCFG(List.of());

        livenessAnalyzer.runAnalysis(emptyCfg);

        assertTrue(livenessAnalyzer.getInterference().isEmpty());
    }
}