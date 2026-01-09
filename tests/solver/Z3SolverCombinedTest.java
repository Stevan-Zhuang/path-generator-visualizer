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

class Z3SolverCombinedTest {

    private static String code = "";
    private ConstraintSolver solver = new ConstraintSolver();

    @BeforeAll
    static void beforeAll() throws IOException {
        code = Files.readString(Paths.get("tests/SampleCode.java"));
    }

    @Test
    void z3SolverCombinedIfSwitchOuter() {
        ControlFlowPathGenerator pg = new ControlFlowPathGenerator(code, "combinedIfSwitchOuter");

        List<ControlFlowPath> allPaths = pg.generateControlFlowPaths();
        sortControlFlowPaths(allPaths);

        assertEquals(4, allPaths.size());

        {
            ControlFlowPath path = allPaths.getFirst();
            assertEquals(List.of(false, false, true), path.negateIfs());
            Map<String, String> result = solver.solveSinglePath(path);

            assertEquals(1, result.size());
            assertEquals("UNSATISFIABLE", result.get("result"));
        }

        {
            ControlFlowPath path = allPaths.get(1);
            assertEquals(List.of(false, true, false), path.negateIfs());
            Map<String, String> result = solver.solveSinglePath(path);

            assertEquals(2, result.size());
            assertEquals("SATISFIABLE", result.get("result"));
            assertEquals("11", result.get("a"));
        }

        {
            ControlFlowPath path = allPaths.get(2);
            assertEquals(List.of(true, false, true), path.negateIfs());
            Map<String, String> result = solver.solveSinglePath(path);

            assertEquals(2, result.size());
            assertEquals("SATISFIABLE", result.get("result"));
            assertEquals("10", result.get("a"));
        }

        {
            ControlFlowPath path = allPaths.get(3);
            assertEquals(List.of(true, true, false), path.negateIfs());
            Map<String, String> result = solver.solveSinglePath(path);

            assertEquals(2, result.size());
            assertEquals("SATISFIABLE", result.get("result"));
            assertEquals("0", result.get("a"));
        }

    }

    @Test
    void z3SolverCombinedIfSwitchNested() {
        ControlFlowPathGenerator pg = new ControlFlowPathGenerator(code, "combinedIfSwitchNested");

        List<ControlFlowPath> allPaths = pg.generateControlFlowPaths();
        sortControlFlowPaths(allPaths);

        assertEquals(4, allPaths.size());

        {
            ControlFlowPath path = allPaths.getFirst();
            assertEquals(List.of(true), path.negateIfs());
            Map<String, String> result = solver.solveSinglePath(path);

            assertEquals(2, result.size());
            assertEquals("SATISFIABLE", result.get("result"));
            assertEquals("10", result.get("a"));
        }

        {
            ControlFlowPath path = allPaths.get(1);
            assertEquals(List.of(false, false, true), path.negateIfs());
            Map<String, String> result = solver.solveSinglePath(path);

            assertEquals(2, result.size());
            assertEquals("SATISFIABLE", result.get("result"));
            assertEquals("11", result.get("a"));
        }

        {
            ControlFlowPath path = allPaths.get(2);
            assertEquals(List.of(false, true, false), path.negateIfs());
            Map<String, String> result = solver.solveSinglePath(path);

            assertEquals(2, result.size());
            assertEquals("SATISFIABLE", result.get("result"));
            assertEquals("12", result.get("a"));
        }

        {
            ControlFlowPath path = allPaths.get(3);
            assertEquals(List.of(false, true, true), path.negateIfs());
            Map<String, String> result = solver.solveSinglePath(path);

            assertEquals(2, result.size());
            assertEquals("SATISFIABLE", result.get("result"));
            assertEquals("13", result.get("a"));
        }

    }

    @Test
    void z3SolverCombinedSwitchIfNested() {
        ControlFlowPathGenerator pg = new ControlFlowPathGenerator(code, "combinedSwitchIfNested");

        List<ControlFlowPath> allPaths = pg.generateControlFlowPaths();
        sortControlFlowPaths(allPaths);

        assertEquals(7, allPaths.size());

        {
            ControlFlowPath path = allPaths.getFirst();
            assertEquals(List.of(false, true, true, false), path.negateIfs());
            Map<String, String> result = solver.solveSinglePath(path);

            assertEquals(3, result.size());
            assertEquals("SATISFIABLE", result.get("result"));
            assertEquals("10", result.get("a"));
            assertEquals("11", result.get("b"));
        }

        {
            ControlFlowPath path = allPaths.get(1);
            assertEquals(List.of(true, false, true, false), path.negateIfs());
            Map<String, String> result = solver.solveSinglePath(path);

            assertEquals(3, result.size());
            assertEquals("SATISFIABLE", result.get("result"));
            assertEquals("1", result.get("a"));
            assertEquals("0", result.get("b"));
        }

        {
            ControlFlowPath path = allPaths.get(2);
            assertEquals(List.of(true, false, true, true), path.negateIfs());
            Map<String, String> result = solver.solveSinglePath(path);

            assertEquals(3, result.size());
            assertEquals("SATISFIABLE", result.get("result"));
            assertEquals("1", result.get("a"));
            assertEquals("1", result.get("b"));
        }

        {
            ControlFlowPath path = allPaths.get(3);
            assertEquals(List.of(true, true, false, false), path.negateIfs());
            Map<String, String> result = solver.solveSinglePath(path);

            assertEquals(3, result.size());
            assertEquals("SATISFIABLE", result.get("result"));
            assertEquals("2", result.get("a"));
            assertEquals("-1", result.get("b"));
        }

        {
            ControlFlowPath path = allPaths.get(4);
            assertEquals(List.of(true, true, false, true), path.negateIfs());
            Map<String, String> result = solver.solveSinglePath(path);

            assertEquals(3, result.size());
            assertEquals("SATISFIABLE", result.get("result"));
            assertEquals("2", result.get("a"));
            assertEquals("-2", result.get("b"));
        }

        {
            ControlFlowPath path = allPaths.get(5);
            assertEquals(List.of(false, true, true, true, false), path.negateIfs());
            Map<String, String> result = solver.solveSinglePath(path);

            assertEquals(3, result.size());
            assertEquals("SATISFIABLE", result.get("result"));
            assertEquals("10", result.get("a"));
            assertEquals("-1", result.get("b"));
        }

        {
            ControlFlowPath path = allPaths.get(6);
            assertEquals(List.of(false, true, true, true, true), path.negateIfs());
            Map<String, String> result = solver.solveSinglePath(path);

            assertEquals(3, result.size());
            assertEquals("SATISFIABLE", result.get("result"));
            assertEquals("10", result.get("a"));
            assertEquals("0", result.get("b"));
        }

    }

    private void sortControlFlowPaths(List<ControlFlowPath> paths) {
        paths.sort((path1, path2) -> {
            if (path1.negateIfs().size() != path2.negateIfs().size()) {
                return Integer.compare(path1.negateIfs().size(), path2.negateIfs().size());
            }
            for (int i = 0; i < path1.negateIfs().size(); i++) {
                if (!path1.negateIfs().get(i).equals(path2.negateIfs().get(i))) {
                    return Boolean.compare(path1.negateIfs().get(i), path2.negateIfs().get(i));
                }
            }
            return 0;
        });
    }
}