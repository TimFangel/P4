package ir.analysis;

import java.lang.reflect.Method;
import java.util.ArrayList;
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
import ir.analysis.LivenessAnalyzer;
import ir.cfg.BasicBlock;
import ir.cfg.ControlFlowGraph;
import ir.cfg.ControlFlowGraphGenerator;
import ir.util.IrOperator;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class LivenessAnalyzerTest {
    static ControlFlowGraph cfg;
    static LivenessAnalyzer livenessAnalyzer;

    @BeforeAll
    static void setup() {
        List<IrInstructionInterface> instructions = new ArrayList<>();

        instructions.add(
                new IrInstruction(IrOperator.ASS, new IrValue("2", Type.INT_T), null, new IrValue("t0", Type.INT_T)));
        instructions.add(
                new IrInstruction(IrOperator.LABEL, null, null, new IrValue("L0", Type.LABEL)));
        instructions.add(
                new IrInstruction(IrOperator.ASS, new IrValue("t0", Type.INT_T), null, new IrValue("t1", Type.INT_T)));

        ControlFlowGraphGenerator cfgGenerator = new ControlFlowGraphGenerator();
        cfg = cfgGenerator.generateCFG(instructions);

        livenessAnalyzer = new LivenessAnalyzer();
    }

    @Test
    @Order(1)
    void testBlockGenKill() throws Exception {
        Method blockGenKill = LivenessAnalyzer.class.getDeclaredMethod("blockGenKill", ControlFlowGraph.class);
        blockGenKill.setAccessible(true);

        ControlFlowGraph updatedCfg = (ControlFlowGraph) blockGenKill.invoke(livenessAnalyzer, cfg);

        List<BasicBlock> blocks = updatedCfg.getBlocks();

        Assertions.assertEquals(2, blocks.size());
        Assertions.assertTrue(blocks.getFirst().getKill().contains("t0"));
        Assertions.assertTrue(blocks.getFirst().getGen().isEmpty());
        Assertions.assertTrue(blocks.getLast().getKill().contains("t1"));
        Assertions.assertTrue(blocks.getLast().getGen().contains("t0"));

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

        Assertions.assertTrue(first.getIn().isEmpty());
        Assertions.assertTrue(first.getOut().isEmpty());
        Assertions.assertTrue(last.getIn().isEmpty());
        Assertions.assertTrue(last.getOut().isEmpty());

        ControlFlowGraph updatedCfg = (ControlFlowGraph) fixedPointAnalysis.invoke(livenessAnalyzer, cfg);

        blocks = updatedCfg.getBlocks();

        first = blocks.getFirst();
        last = blocks.getLast();

        Assertions.assertTrue(first.getIn().isEmpty());
        Assertions.assertTrue(first.getOut().contains("t0"));
        Assertions.assertTrue(last.getIn().contains("t0"));
        Assertions.assertTrue(last.getOut().isEmpty());

        cfg = updatedCfg;
    }

    @Test
    @Order(3)
    void testInstructionLevelLiveness() throws Exception {
        Method instructionLevelLiveness = LivenessAnalyzer.class.getDeclaredMethod("instructionLevelLiveness",
                ControlFlowGraph.class);
        instructionLevelLiveness.setAccessible(true);

        List<BasicBlock> blocks = cfg.getBlocks();

        List<IrInstruction> instructions = new ArrayList<>();

        for (BasicBlock b : blocks) {
            instructions.addAll(b.getInstructions());
        }

        for (IrInstruction i : instructions) {
            Assertions.assertTrue(i.getIn().isEmpty());
            Assertions.assertTrue(i.getOut().isEmpty());
        }

        ControlFlowGraph updatedCfg = (ControlFlowGraph) instructionLevelLiveness.invoke(livenessAnalyzer, cfg);

        blocks = updatedCfg.getBlocks();

        for (BasicBlock b : blocks) {
            instructions.addAll(b.getInstructions());
        }

        // WIP

        cfg = updatedCfg;
    }
}