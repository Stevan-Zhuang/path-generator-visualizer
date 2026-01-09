package solver;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import pathGeneration.ControlFlowPath;
import pathGeneration.ControlFlowPathGenerator;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class Z3SolverLinearTest {

    private static String code = "";
    private ConstraintSolver solver = new ConstraintSolver();

    @BeforeAll
    static void beforeAll() throws IOException {
        code = Files.readString(Paths.get("tests/SampleCode.java"));
    }

    @Test
    void z3SolverSimple() {
        ControlFlowPathGenerator pg = new ControlFlowPathGenerator(code, "simpleAdd");

        List<ControlFlowPath> allPaths = pg.generateControlFlowPaths();

        assertEquals(1, allPaths.size());

        {
            ControlFlowPath path = allPaths.getFirst();
            Map<String,String> result = solver.solveSinglePath(path);

            assertEquals(1, result.size());
            assertEquals("SATISFIABLE", result.get("result"));
        }
    }

    @Test
    void z3SolverSimpleMultiLine() {
        ControlFlowPathGenerator pg = new ControlFlowPathGenerator(code, "linearAdd");

        List<ControlFlowPath> allPaths = pg.generateControlFlowPaths();

        assertEquals(1, allPaths.size());

        {
            ControlFlowPath path = allPaths.getFirst();
            Map<String,String> result = solver.solveSinglePath(path);

            assertEquals(1, result.size());
            assertEquals("SATISFIABLE", result.get("result"));
        }
    }
}
