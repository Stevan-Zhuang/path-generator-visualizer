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

class Z3SolverSwitchTest {

    private static String code = "";
    private ConstraintSolver solver = new ConstraintSolver();

    @BeforeAll
    static void beforeAll() throws IOException {
        code = Files.readString(Paths.get("tests/SampleCode.java"));
    }

    @Test
    void z3SolverSimpleSwitch() {
        ControlFlowPathGenerator pg = new ControlFlowPathGenerator(code, "simpleSwitch");

        List<ControlFlowPath> allPaths = pg.generateControlFlowPaths();
        sortControlFlowPaths(allPaths);

        assertEquals(4, allPaths.size());

        {
            ControlFlowPath path = allPaths.getFirst();
            assertEquals(List.of(false, true, true, true), path.negateIfs());
            Map<String,String> result = solver.solveSinglePath(path);

            assertEquals(2, result.size());
            assertEquals("SATISFIABLE", result.get("result"));
            assertEquals("1", result.get("a"));
        }

        {
            ControlFlowPath path = allPaths.get(1);
            assertEquals(List.of(true, false, true, true), path.negateIfs());
            Map<String,String> result = solver.solveSinglePath(path);

            assertEquals(2, result.size());
            assertEquals("SATISFIABLE", result.get("result"));
            assertEquals("2", result.get("a"));
        }

        {
            ControlFlowPath path = allPaths.get(2);
            assertEquals(List.of(true, true, false, true), path.negateIfs());
            Map<String,String> result = solver.solveSinglePath(path);

            assertEquals(2, result.size());
            assertEquals("SATISFIABLE", result.get("result"));
            assertEquals("3", result.get("a"));
        }

        {
            ControlFlowPath path = allPaths.get(3);
            assertEquals(List.of(true, true, true, false), path.negateIfs());
            Map<String,String> result = solver.solveSinglePath(path);

            assertEquals(2, result.size());
            assertEquals("SATISFIABLE", result.get("result"));
            assertEquals("4", result.get("a"));
        }
    }

    @Test
    void z3SolverSwitchWithBreak() {
        ControlFlowPathGenerator pg = new ControlFlowPathGenerator(code, "switchWithBreak");

        List<ControlFlowPath> allPaths = pg.generateControlFlowPaths();
        sortControlFlowPaths(allPaths);

        assertEquals(3, allPaths.size());

        {
            ControlFlowPath path = allPaths.get(0);
            assertEquals(List.of(false, true, true), path.negateIfs());
            Map<String,String> result = solver.solveSinglePath(path);

            assertEquals(2, result.size());
            assertEquals("SATISFIABLE", result.get("result"));
            assertEquals("1", result.get("a"));
        }

        {
            ControlFlowPath path = allPaths.get(1);
            assertEquals(List.of(true, false, true), path.negateIfs());
            Map<String,String> result = solver.solveSinglePath(path);

            assertEquals(2, result.size());
            assertEquals("SATISFIABLE", result.get("result"));
            assertEquals("2", result.get("a"));
        }

        {
            ControlFlowPath path = allPaths.get(2);
            assertEquals(List.of(true, true, false), path.negateIfs());
            Map<String,String> result = solver.solveSinglePath(path);

            assertEquals(2, result.size());
            assertEquals("SATISFIABLE", result.get("result"));
            assertEquals("0", result.get("a"));
        }
    }

    @Test
    void z3SolverSwitchWithNesting() {
        ControlFlowPathGenerator pg = new ControlFlowPathGenerator(code, "switchWithNesting");

        List<ControlFlowPath> allPaths = pg.generateControlFlowPaths();
        sortControlFlowPaths(allPaths);

        assertEquals(5, allPaths.size());

        {
            ControlFlowPath path = allPaths.getFirst();
            assertEquals(List.of(false, true, true), path.negateIfs());
            Map<String,String> result = solver.solveSinglePath(path);

            assertEquals(2, result.size());
            assertEquals("SATISFIABLE", result.get("result"));
            assertEquals("1", result.get("a"));
        }

        {
            ControlFlowPath path = allPaths.get(1);
            assertEquals(List.of(true, true, false), path.negateIfs());
            Map<String,String> result = solver.solveSinglePath(path);

            assertEquals(2, result.size());
            assertEquals("SATISFIABLE", result.get("result"));
            assertEquals("0", result.get("a"));
        }

        {
            ControlFlowPath path = allPaths.get(2);
            assertEquals(List.of(true, false, true, false, true, true), path.negateIfs());
            Map<String,String> result = solver.solveSinglePath(path);

            assertEquals(3, result.size());
            assertEquals("SATISFIABLE", result.get("result"));
            assertEquals("2", result.get("a"));
            assertEquals("1", result.get("c"));
        }

        {
            ControlFlowPath path = allPaths.get(3);
            assertEquals(List.of(true, false, true, true, false, true), path.negateIfs());
            Map<String,String> result = solver.solveSinglePath(path);

            assertEquals(3, result.size());
            assertEquals("SATISFIABLE", result.get("result"));
            assertEquals("2", result.get("a"));
            assertEquals("2", result.get("c"));
        }

        {
            ControlFlowPath path = allPaths.get(4);
            assertEquals(List.of(true, false, true, true, true, false), path.negateIfs());
            Map<String,String> result = solver.solveSinglePath(path);

            assertEquals(3, result.size());
            assertEquals("SATISFIABLE", result.get("result"));
            assertEquals("2", result.get("a"));
            assertEquals("0", result.get("c"));
        }
    }

    @Test
    void z3SolverSwitchWithFallThrough() {
        ControlFlowPathGenerator pg = new ControlFlowPathGenerator(code, "switchWithFallThrough");

        List<ControlFlowPath> allPaths = pg.generateControlFlowPaths();
        sortControlFlowPaths(allPaths);

        assertEquals(4, allPaths.size());

        {
            ControlFlowPath path = allPaths.getFirst();
            assertEquals(List.of(false, true, true, true), path.negateIfs());
            Map<String,String> result = solver.solveSinglePath(path);

            assertEquals(2, result.size());
            assertEquals("SATISFIABLE", result.get("result"));
            assertEquals("1", result.get("a"));
        }

        {
            ControlFlowPath path = allPaths.get(1);
            assertEquals(List.of(true, false, true, true), path.negateIfs());
            Map<String,String> result = solver.solveSinglePath(path);

            assertEquals(2, result.size());
            assertEquals("SATISFIABLE", result.get("result"));
            assertEquals("2", result.get("a"));
        }

        {
            ControlFlowPath path = allPaths.get(2);
            assertEquals(List.of(true, true, false, true), path.negateIfs());
            Map<String,String> result = solver.solveSinglePath(path);

            assertEquals(2, result.size());
            assertEquals("SATISFIABLE", result.get("result"));
            assertEquals("3", result.get("a"));
        }

        {
            ControlFlowPath path = allPaths.get(3);
            assertEquals(List.of(true, true, true, false), path.negateIfs());
            Map<String,String> result = solver.solveSinglePath(path);

            assertEquals(2, result.size());
            assertEquals("SATISFIABLE", result.get("result"));
            assertEquals("4", result.get("a"));
        }
    }

    @Test
    void z3SolverSwitchWithBlock() {
        ControlFlowPathGenerator pg = new ControlFlowPathGenerator(code, "switchWithBlock");

        List<ControlFlowPath> allPaths = pg.generateControlFlowPaths();
        sortControlFlowPaths(allPaths);

        assertEquals(4, allPaths.size());

        {
            ControlFlowPath path = allPaths.getFirst();
            assertEquals(List.of(false, true, true, true), path.negateIfs());
            Map<String,String> result = solver.solveSinglePath(path);

            assertEquals(2, result.size());
            assertEquals("SATISFIABLE", result.get("result"));
            assertEquals("1", result.get("a"));
        }

        {
            ControlFlowPath path = allPaths.get(1);
            assertEquals(List.of(true, false, true, true), path.negateIfs());
            Map<String,String> result = solver.solveSinglePath(path);

            assertEquals(2, result.size());
            assertEquals("SATISFIABLE", result.get("result"));
            assertEquals("2", result.get("a"));
        }

        {
            ControlFlowPath path = allPaths.get(2);
            assertEquals(List.of(true, true, false, true), path.negateIfs());
            Map<String,String> result = solver.solveSinglePath(path);

            assertEquals(2, result.size());
            assertEquals("SATISFIABLE", result.get("result"));
            assertEquals("3", result.get("a"));
        }

        {
            ControlFlowPath path = allPaths.get(3);
            assertEquals(List.of(true, true, true, false), path.negateIfs());
            Map<String,String> result = solver.solveSinglePath(path);

            assertEquals(2, result.size());
            assertEquals("SATISFIABLE", result.get("result"));
            assertEquals("4", result.get("a"));
        }
    }

    @Test
    void z3SolverSwitchWithComplexBreaks() {
        ControlFlowPathGenerator pg = new ControlFlowPathGenerator(code, "switchWithComplexBreaks");

        List<ControlFlowPath> allPaths = pg.generateControlFlowPaths();
        sortControlFlowPaths(allPaths);

        assertEquals(3, allPaths.size());

        {
            ControlFlowPath path = allPaths.getFirst();
            assertEquals(List.of(false, true, true), path.negateIfs());
            Map<String,String> result = solver.solveSinglePath(path);

            assertEquals(2, result.size());
            assertEquals("SATISFIABLE", result.get("result"));
            assertEquals("1", result.get("a"));
        }

        {
            ControlFlowPath path = allPaths.get(1);
            assertEquals(List.of(true, false, true), path.negateIfs());
            Map<String,String> result = solver.solveSinglePath(path);

            assertEquals(2, result.size());
            assertEquals("SATISFIABLE", result.get("result"));
            assertEquals("2", result.get("a"));
        }

        {
            ControlFlowPath path = allPaths.get(2);
            assertEquals(List.of(true, true, false), path.negateIfs());
            Map<String,String> result = solver.solveSinglePath(path);

            assertEquals(2, result.size());
            assertEquals("SATISFIABLE", result.get("result"));
            assertEquals("0", result.get("a"));
        }
    }

    @Test
    void z3SolverSwitchFallThroughToDefault() {
        ControlFlowPathGenerator pg = new ControlFlowPathGenerator(code, "switchFallThroughToDefault");

        List<ControlFlowPath> allPaths = pg.generateControlFlowPaths();
        sortControlFlowPaths(allPaths);

        assertEquals(3, allPaths.size());

        {
            ControlFlowPath path = allPaths.getFirst();
            assertEquals(List.of(false, true, true), path.negateIfs());
            Map<String,String> result = solver.solveSinglePath(path);

            assertEquals(2, result.size());
            assertEquals("SATISFIABLE", result.get("result"));
            assertEquals("1", result.get("a"));
        }

        {
            ControlFlowPath path = allPaths.get(1);
            assertEquals(List.of(true, false, true), path.negateIfs());
            Map<String,String> result = solver.solveSinglePath(path);

            assertEquals(2, result.size());
            assertEquals("SATISFIABLE", result.get("result"));
            assertEquals("2", result.get("a"));
        }

        {
            ControlFlowPath path = allPaths.get(2);
            assertEquals(List.of(true, true, false), path.negateIfs());
            Map<String,String> result = solver.solveSinglePath(path);

            assertEquals(2, result.size());
            assertEquals("SATISFIABLE", result.get("result"));
            assertEquals("0", result.get("a"));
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