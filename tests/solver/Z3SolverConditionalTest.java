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

class Z3SolverConditionalTest {

    private static String code = "";
    private ConstraintSolver solver = new ConstraintSolver();

    @BeforeAll
    static void beforeAll() throws IOException {
        code = Files.readString(Paths.get("tests/SampleCode.java"));
    }

    @Test
    void z3SolverSimpleConditional() {
        ControlFlowPathGenerator pg = new ControlFlowPathGenerator(code, "conditionalAdd");

        List<ControlFlowPath> allPaths = pg.generateControlFlowPaths();
        sortControlFlowPaths(allPaths);

        assertEquals(2, allPaths.size());

        {
            ControlFlowPath path = allPaths.getFirst();
            assertEquals(List.of(false), path.negateIfs());
            Map<String,String> result = solver.solveSinglePath(path);

            assertEquals(2, result.size());
            assertEquals("SATISFIABLE", result.get("result"));
            assertEquals("11", result.get("a"));
        }

        {
            ControlFlowPath path = allPaths.get(1);
            assertEquals(List.of(true), path.negateIfs());
            Map<String,String> result = solver.solveSinglePath(path);

            assertEquals(2, result.size());
            assertEquals("SATISFIABLE", result.get("result"));
            assertEquals("10", result.get("a"));
        }
    }

    @Test
    void z3SolverFallthroughConditional() {
        ControlFlowPathGenerator pg = new ControlFlowPathGenerator(code, "fallthroughConditionalAdd");

        List<ControlFlowPath> paths = pg.generateControlFlowPaths();
        sortControlFlowPaths(paths);

        assertEquals(2, paths.size());

        {
            ControlFlowPath path = paths.getFirst();
            assertEquals(List.of(false), path.negateIfs());
            Map<String,String> result = solver.solveSinglePath(path);

            assertEquals(2, result.size());
            assertEquals("SATISFIABLE", result.get("result"));
            assertEquals("1", result.get("x"));
        }

        {
            ControlFlowPath path = paths.get(1);
            assertEquals(List.of(true), path.negateIfs());
            Map<String,String> result = solver.solveSinglePath(path);

            assertEquals(2, result.size());
            assertEquals("SATISFIABLE", result.get("result"));
            assertEquals("0", result.get("x"));
        }
    }

    @Test
    void z3SolverMultipleConditional() {
        ControlFlowPathGenerator pg = new ControlFlowPathGenerator(code, "multipleConditionalAdd");

        List<ControlFlowPath> paths = pg.generateControlFlowPaths();
        sortControlFlowPaths(paths);

        assertEquals(4, paths.size());

        {
            ControlFlowPath path = paths.getFirst();
            assertEquals(List.of(false, false), path.negateIfs());
            Map<String,String> result = solver.solveSinglePath(path);

            assertEquals(2, result.size());
            assertEquals("SATISFIABLE", result.get("result"));
            assertEquals("10", result.get("x"));
        }

        {
            ControlFlowPath path = paths.get(1);
            assertEquals(List.of(false, true), path.negateIfs());
            Map<String,String> result = solver.solveSinglePath(path);

            assertEquals(2, result.size());
            assertEquals("SATISFIABLE", result.get("result"));
            assertEquals("1", result.get("x"));
        }

        {
            ControlFlowPath path = paths.get(2);
            assertEquals(List.of(true, false), path.negateIfs());
            Map<String,String> result = solver.solveSinglePath(path);

            assertEquals(1, result.size());
            assertEquals("UNSATISFIABLE", result.get("result"));
        }

        {
            ControlFlowPath path = paths.get(3);
            assertEquals(List.of(true, true), path.negateIfs());
            Map<String,String> result = solver.solveSinglePath(path);

            assertEquals(2, result.size());
            assertEquals("SATISFIABLE", result.get("result"));
            assertEquals("0", result.get("x"));
        }
    }

    @Test
    void z3SolverElseConditional() {
        ControlFlowPathGenerator pg = new ControlFlowPathGenerator(code, "elseConditionalAdd");

        List<ControlFlowPath> paths = pg.generateControlFlowPaths();
        sortControlFlowPaths(paths);

        assertEquals(2, paths.size());

        {
            ControlFlowPath path = paths.getFirst();
            assertEquals(List.of(false), path.negateIfs());
            Map<String,String> result = solver.solveSinglePath(path);

            assertEquals(2, result.size());
            assertEquals("SATISFIABLE", result.get("result"));
            assertEquals("1", result.get("x"));
        }

        {
            ControlFlowPath path = paths.get(1);
            assertEquals(List.of(true), path.negateIfs());
            Map<String,String> result = solver.solveSinglePath(path);

            assertEquals(2, result.size());
            assertEquals("SATISFIABLE", result.get("result"));
            assertEquals("0", result.get("x"));
        }
    }

    @Test
    void z3SolverElseIfConditional() {
        ControlFlowPathGenerator pg = new ControlFlowPathGenerator(code, "elseIfConditionalAdd");

        List<ControlFlowPath> paths = pg.generateControlFlowPaths();
        sortControlFlowPaths(paths);

        assertEquals(3, paths.size());

        {
            ControlFlowPath path = paths.getFirst();
            assertEquals(List.of(false), path.negateIfs());
            Map<String,String> result = solver.solveSinglePath(path);

            assertEquals(2, result.size());
            assertEquals("SATISFIABLE", result.get("result"));
            assertEquals("2", result.get("x"));
        }

        {
            ControlFlowPath path = paths.get(1);
            assertEquals(List.of(true, false), path.negateIfs());
            Map<String,String> result = solver.solveSinglePath(path);

            assertEquals(2, result.size());
            assertEquals("SATISFIABLE", result.get("result"));
            assertEquals("0", result.get("x"));
        }

        {
            ControlFlowPath path = paths.get(2);
            assertEquals(List.of(true, true), path.negateIfs());
            Map<String,String> result = solver.solveSinglePath(path);

            assertEquals(2, result.size());
            assertEquals("SATISFIABLE", result.get("result"));
            assertEquals("1", result.get("x"));
        }
    }

    @Test
    void z3SolverNestedConditional() {
        ControlFlowPathGenerator pg = new ControlFlowPathGenerator(code, "nestedConditionalAdd");

        List<ControlFlowPath> paths = pg.generateControlFlowPaths();
        sortControlFlowPaths(paths);

        assertEquals(3, paths.size());

        {
            ControlFlowPath path = paths.getFirst();
            assertEquals(List.of(true), path.negateIfs());
            Map<String,String> result = solver.solveSinglePath(path);

            assertEquals(2, result.size());
            assertEquals("SATISFIABLE", result.get("result"));
            assertEquals("0", result.get("x"));
        }

        {
            ControlFlowPath path = paths.get(1);
            assertEquals(List.of(false, false), path.negateIfs());
            Map<String,String> result = solver.solveSinglePath(path);

            assertEquals(2, result.size());
            assertEquals("SATISFIABLE", result.get("result"));
            assertEquals("1", result.get("x"));
        }

        {
            ControlFlowPath path = paths.get(2);
            assertEquals(List.of(false, true), path.negateIfs());
            Map<String,String> result = solver.solveSinglePath(path);

            assertEquals(2, result.size());
            assertEquals("SATISFIABLE", result.get("result"));
            assertEquals("10", result.get("x"));
        }
    }

    @Test
    void z3SolverNestedElseIfConditional() {
        ControlFlowPathGenerator pg = new ControlFlowPathGenerator(code, "nestedElseIfConditionalAdd");

        List<ControlFlowPath> paths = pg.generateControlFlowPaths();
        sortControlFlowPaths(paths);

        assertEquals(4, paths.size());

        {
            ControlFlowPath path = paths.getFirst();
            assertEquals(List.of(true), path.negateIfs());
            Map<String,String> result = solver.solveSinglePath(path);

            assertEquals(2, result.size());
            assertEquals("SATISFIABLE", result.get("result"));
            assertEquals("0", result.get("x"));
        }

        {
            ControlFlowPath path = paths.get(1);
            assertEquals(List.of(false, false), path.negateIfs());
            Map<String,String> result = solver.solveSinglePath(path);

            assertEquals(2, result.size());
            assertEquals("SATISFIABLE", result.get("result"));
            assertEquals("101", result.get("x"));
        }

        {
            ControlFlowPath path = paths.get(2);
            assertEquals(List.of(false, true, false), path.negateIfs());
            Map<String,String> result = solver.solveSinglePath(path);

            assertEquals(2, result.size());
            assertEquals("SATISFIABLE", result.get("result"));
            assertEquals("1", result.get("x"));
        }

        {
            ControlFlowPath path = paths.get(3);
            assertEquals(List.of(false, true, true), path.negateIfs());
            Map<String,String> result = solver.solveSinglePath(path);

            assertEquals(2, result.size());
            assertEquals("SATISFIABLE", result.get("result"));
            assertEquals("30", result.get("x"));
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