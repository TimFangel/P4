package ir;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import frontend.abstract_syntax.type.Type;
import ir.analysis.RegisterAllocator;
import ir.cfg.BasicBlock;
import ir.cfg.ControlFlowGraph;
import ir.util.IrOperator;

public class RegisterAllocatorTest {

    @Test
    public void getTemporariesPopulatesListOfTempsTest() throws IllegalAccessException, InvocationTargetException, NoSuchMethodException {

        // Create IR
        IrValue arg1 = new IrValue("5",Type.INT_T);
        IrValue arg2 = new IrValue("4",Type.INT_T);
        IrValue result = new IrValue("t1",Type.INT_T);

        IrInstruction ii = new IrInstruction(IrOperator.ADD, arg1, arg2, result);
        
        // Create BasicBlock
        BasicBlock bb = new BasicBlock(1);
        bb.addInstruction(ii);
        bb.setEntry(true);

        // Create list of BasicBlocks
        List<BasicBlock> blocks = new ArrayList<>();
        blocks.add(bb);

        // Create interference (Should be ok being empty, since we have no interference)
        HashMap<String, Set<String>> interference = new HashMap<>();

        // Create CFG
        ControlFlowGraph cfg = new ControlFlowGraph();
        cfg.setBlocks(blocks);

        // Create registerAllocator
        RegisterAllocator ra = new RegisterAllocator(interference,cfg);

        // Invocation
        Method method = ra.getClass().getDeclaredMethod("getTemporaries");
        method.setAccessible(true);
        method.invoke(ra);

        int sizeOfTemps = ra.getTemps().size();
        Type tempType = ra.getTemporaryTypes().get("t1");

        int expectedTempSize = 1;
        Type expectedType = Type.INT_T;

        Assertions.assertEquals(expectedTempSize,sizeOfTemps);
        Assertions.assertEquals(expectedType,tempType);

    }

    @Test
    public void allocateRegistersReturnsCorrectAllocateListTest() throws NoSuchMethodException, IllegalAccessException, InvocationTargetException{
        
        // Create IR
        IrValue arg1 = new IrValue("5",Type.INT_T);
        IrValue arg2 = new IrValue("4",Type.INT_T);
        IrValue result = new IrValue("t1",Type.INT_T);

        IrInstruction ii = new IrInstruction(IrOperator.ADD, arg1, arg2, result);
        
        // Create BasicBlock
        BasicBlock bb = new BasicBlock(1);
        bb.addInstruction(ii);
        bb.setEntry(true);

        // Create list of BasicBlocks
        List<BasicBlock> blocks = new ArrayList<>();
        blocks.add(bb);

        // Create interference (Should be ok being empty, since we have no interference)
        HashMap<String, Set<String>> interference = new HashMap<>();

        // Create CFG
        ControlFlowGraph cfg = new ControlFlowGraph();
        cfg.setBlocks(blocks);

        // Create registerAllocator
        RegisterAllocator ra = new RegisterAllocator(interference,cfg);

        // Invocation 
        Method GetTemps = ra.getClass().getDeclaredMethod("getTemporaries");
        GetTemps.setAccessible(true);
        GetTemps.invoke(ra);

        // Invocation 
        Method GetRegsAndTemps = ra.getClass().getDeclaredMethod("allocateRegisters");
        GetRegsAndTemps.setAccessible(true);
        
        Map<String, String> actual = (Map<String, String>)GetRegsAndTemps.invoke(ra);
        
        // Expected
        Map<String, String> expected = new HashMap<>();
        expected.put("t1", "a2");

        Assertions.assertTrue(expected.get("t1").equals(actual.get("t1")));
        
    }

    @Test
    public void updateCfgUpdatesNameOfInstructionResultTest() throws NoSuchMethodException, IllegalAccessException, InvocationTargetException {

        /* ----- Get temps ----------------------------------------------------------------- */
        // Create IR
        IrValue arg1 = new IrValue("5",Type.INT_T);
        IrValue arg2 = new IrValue("4",Type.INT_T);
        IrValue result = new IrValue("t1",Type.INT_T);

        IrInstruction ii = new IrInstruction(IrOperator.ADD, arg1, arg2, result);
        
        // Create BasicBlock
        BasicBlock bb = new BasicBlock(1);
        bb.addInstruction(ii);
        bb.setEntry(true);

        // Create list of BasicBlocks
        List<BasicBlock> blocks = new ArrayList<>();
        blocks.add(bb);

        // Create interference (Should be ok being empty, since we have no interference)
        HashMap<String, Set<String>> interference = new HashMap<>();

        // Create CFG
        ControlFlowGraph cfg = new ControlFlowGraph();
        cfg.setBlocks(blocks);

        // Create registerAllocator
        RegisterAllocator ra = new RegisterAllocator(interference,cfg);

        // Invocation for getTemps
        Method GetTemps = ra.getClass().getDeclaredMethod("getTemporaries");
        GetTemps.setAccessible(true);
        GetTemps.invoke(ra);

        /* ----- Get temps ------------------------------------------------------------------ */

        /* ----- Get RegsAndTemps ----------------------------------------------------------- */
        // Invocation 
        Method GetRegsAndTemps = ra.getClass().getDeclaredMethod("allocateRegisters");
        GetRegsAndTemps.setAccessible(true);
        
        Map<String, String> allocatedRegisters = (Map<String, String>)GetRegsAndTemps.invoke(ra);

        /* ----- Get RegsAndTemps ----------------------------------------------------------- */
        
        /* ----- Updated CFG ----------------------------------------------------------------- */
        // Invocation 
        Method updateCFG = ra.getClass().getDeclaredMethod("updateCfg",Map.class);
        updateCFG.setAccessible(true);
        updateCFG.invoke(ra, allocatedRegisters);

        // Get updated result name (from t1 -> a2)
        String updatedIrResultName = ra.getCfg().getBlocks().getFirst().getInstructions().get(0).getResult().getName();
        Assertions.assertTrue(updatedIrResultName == "a2");
    }

}


