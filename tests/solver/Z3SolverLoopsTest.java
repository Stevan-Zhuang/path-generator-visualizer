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

class Z3SolverLoopsTest {

    private static String code = "";
    private ConstraintSolver solver = new ConstraintSolver();

    @BeforeAll
    static void beforeAll() throws IOException {
        code = Files.readString(Paths.get("tests/SampleCode.java"));
    }

    @Test
    void z3SolverSimpleFor() {
        ControlFlowPathGenerator pg = new ControlFlowPathGenerator(code, "simpleFor");

        List<ControlFlowPath> allPaths = pg.generateControlFlowPaths();
        sortControlFlowPaths(allPaths);

        assertEquals(2, allPaths.size());

        {
            ControlFlowPath path = allPaths.getFirst();
            assertEquals(List.of(false), path.negateIfs());
            Map<String, String> result = solver.solveSinglePath(path);

            assertEquals(1, result.size());
            assertEquals("SATISFIABLE", result.get("result"));
        }

        {
            ControlFlowPath path = allPaths.get(1);
            assertEquals(List.of(true), path.negateIfs());
            Map<String, String> result = solver.solveSinglePath(path);

            assertEquals(1, result.size());
            assertEquals("UNSATISFIABLE", result.get("result"));
        }
    }

    @Test
    void z3SolverMultipleFor() {
        ControlFlowPathGenerator pg = new ControlFlowPathGenerator(code, "multipleFor");

        List<ControlFlowPath> allPaths = pg.generateControlFlowPaths();
        sortControlFlowPaths(allPaths);

        assertEquals(4, allPaths.size());

        {
            ControlFlowPath path = allPaths.getFirst();
            assertEquals(List.of(false, false), path.negateIfs());
            Map<String, String> result = solver.solveSinglePath(path);

            assertEquals(2, result.size());
            assertEquals("SATISFIABLE", result.get("result"));
            assertEquals("9", result.get("a"));
        }

        {
            ControlFlowPath path = allPaths.get(1);
            assertEquals(List.of(false, true), path.negateIfs());
            Map<String, String> result = solver.solveSinglePath(path);

            assertEquals(1, result.size());
            assertEquals("UNSATISFIABLE", result.get("result"));
        }

        {
            ControlFlowPath path = allPaths.get(2);
            assertEquals(List.of(true, false), path.negateIfs());
            Map<String, String> result = solver.solveSinglePath(path);

            assertEquals(2, result.size());
            assertEquals("SATISFIABLE", result.get("result"));
            assertEquals("10", result.get("a"));
        }

        {
            ControlFlowPath path = allPaths.get(3);
            assertEquals(List.of(true, true), path.negateIfs());
            Map<String, String> result = solver.solveSinglePath(path);

            assertEquals(1, result.size());
            assertEquals("UNSATISFIABLE", result.get("result"));
        }
    }

    @Test
    void z3SolverForWithBreak() {
        ControlFlowPathGenerator pg = new ControlFlowPathGenerator(code, "forWithBreak");

        List<ControlFlowPath> allPaths = pg.generateControlFlowPaths();
        sortControlFlowPaths(allPaths);

        assertEquals(2, allPaths.size());

        {
            ControlFlowPath path = allPaths.getFirst();
            assertEquals(List.of(false), path.negateIfs());
            Map<String, String> result = solver.solveSinglePath(path);

            assertEquals(1, result.size());
            assertEquals("SATISFIABLE", result.get("result"));
        }

        {
            ControlFlowPath path = allPaths.get(1);
            assertEquals(List.of(true), path.negateIfs());
            Map<String, String> result = solver.solveSinglePath(path);

            assertEquals(1, result.size());
            assertEquals("UNSATISFIABLE", result.get("result"));
        }
    }

    @Test
    void z3SolverForWithContinue() {
        ControlFlowPathGenerator pg = new ControlFlowPathGenerator(code, "forWithContinue");

        List<ControlFlowPath> allPaths = pg.generateControlFlowPaths();
        sortControlFlowPaths(allPaths);

        assertEquals(3, allPaths.size());

        {
            ControlFlowPath path = allPaths.getFirst();
            assertEquals(List.of(true), path.negateIfs());
            Map<String, String> result = solver.solveSinglePath(path);

            assertEquals(1, result.size());
            assertEquals("UNSATISFIABLE", result.get("result"));
        }

        {
            ControlFlowPath path = allPaths.get(1);
            assertEquals(List.of(false, false), path.negateIfs());
            Map<String, String> result = solver.solveSinglePath(path);

            assertEquals(1, result.size());
            // Technically wrong answer, limitation of our loops handling
            assertEquals("UNSATISFIABLE", result.get("result"));
        }

        {
            ControlFlowPath path = allPaths.get(2);
            assertEquals(List.of(false, true), path.negateIfs());
            Map<String, String> result = solver.solveSinglePath(path);

            assertEquals(1, result.size());
            // Technically wrong answer, limitation of our loops handling
            assertEquals("SATISFIABLE", result.get("result"));
        }
    }

    @Test
    void z3SolverNestedFors() {
        ControlFlowPathGenerator pg = new ControlFlowPathGenerator(code, "nestedFors");

        List<ControlFlowPath> allPaths = pg.generateControlFlowPaths();
        sortControlFlowPaths(allPaths);

        assertEquals(3, allPaths.size());

        {
            ControlFlowPath path = allPaths.getFirst();
            assertEquals(List.of(true), path.negateIfs());
            Map<String, String> result = solver.solveSinglePath(path);

            assertEquals(1, result.size());
            assertEquals("UNSATISFIABLE", result.get("result"));
        }

        {
            ControlFlowPath path = allPaths.get(1);
            assertEquals(List.of(false, false), path.negateIfs());
            Map<String, String> result = solver.solveSinglePath(path);

            assertEquals(1, result.size());
            assertEquals("SATISFIABLE", result.get("result"));
        }

        {
            ControlFlowPath path = allPaths.get(2);
            assertEquals(List.of(false, true), path.negateIfs());
            Map<String, String> result = solver.solveSinglePath(path);

            assertEquals(1, result.size());
            assertEquals("UNSATISFIABLE", result.get("result"));
        }
    }

    @Test
    void z3SolverForWithSingleStatement() {
        ControlFlowPathGenerator pg = new ControlFlowPathGenerator(code, "forWithSingleStatement");

        List<ControlFlowPath> allPaths = pg.generateControlFlowPaths();
        sortControlFlowPaths(allPaths);

        assertEquals(2, allPaths.size());

        {
            ControlFlowPath path = allPaths.getFirst();
            assertEquals(List.of(false), path.negateIfs());
            Map<String, String> result = solver.solveSinglePath(path);

            assertEquals(1, result.size());
            assertEquals("SATISFIABLE", result.get("result"));
        }

        {
            ControlFlowPath path = allPaths.get(1);
            assertEquals(List.of(true), path.negateIfs());
            Map<String, String> result = solver.solveSinglePath(path);

            assertEquals(1, result.size());
            assertEquals("UNSATISFIABLE", result.get("result"));
        }
    }

    @Test
    void z3SolverForWithNoCondition() {
        ControlFlowPathGenerator pg = new ControlFlowPathGenerator(code, "forWithNoCondition");

        List<ControlFlowPath> allPaths = pg.generateControlFlowPaths();
        sortControlFlowPaths(allPaths);

        assertEquals(1, allPaths.size());

        {
            ControlFlowPath path = allPaths.getFirst();
            assertEquals(List.of(), path.negateIfs());
            Map<String, String> result = solver.solveSinglePath(path);

            assertEquals(1, result.size());
            assertEquals("SATISFIABLE", result.get("result"));
        }
    }

    @Test
    void z3SolverSimpleWhile() {
        ControlFlowPathGenerator pg = new ControlFlowPathGenerator(code, "simpleWhile");

        List<ControlFlowPath> allPaths = pg.generateControlFlowPaths();
        sortControlFlowPaths(allPaths);

        assertEquals(2, allPaths.size());

        {
            ControlFlowPath path = allPaths.getFirst();
            assertEquals(List.of(false), path.negateIfs());
            Map<String, String> result = solver.solveSinglePath(path);

            assertEquals(2, result.size());
            assertEquals("SATISFIABLE", result.get("result"));
            assertEquals("9", result.get("a"));
        }

        {
            ControlFlowPath path = allPaths.get(1);
            assertEquals(List.of(true), path.negateIfs());
            Map<String, String> result = solver.solveSinglePath(path);

            assertEquals(2, result.size());
            assertEquals("SATISFIABLE", result.get("result"));
            assertEquals("10", result.get("a"));
        }
    }

    @Test
    void z3SolverMultipleWhile() {
        ControlFlowPathGenerator pg = new ControlFlowPathGenerator(code, "multipleWhile");

        List<ControlFlowPath> allPaths = pg.generateControlFlowPaths();
        sortControlFlowPaths(allPaths);

        assertEquals(4, allPaths.size());

        {
            ControlFlowPath path = allPaths.getFirst();
            assertEquals(List.of(false, false), path.negateIfs());
            Map<String, String> result = solver.solveSinglePath(path);

            assertEquals(3, result.size());
            assertEquals("SATISFIABLE", result.get("result"));
            assertEquals("9", result.get("a"));
            assertEquals("1", result.get("b"));
        }

        {
            ControlFlowPath path = allPaths.get(1);
            assertEquals(List.of(false, true), path.negateIfs());
            Map<String, String> result = solver.solveSinglePath(path);

            assertEquals(3, result.size());
            assertEquals("SATISFIABLE", result.get("result"));
            assertEquals("9", result.get("a"));
            assertEquals("0", result.get("b"));
        }

        {
            ControlFlowPath path = allPaths.get(2);
            assertEquals(List.of(true, false), path.negateIfs());
            Map<String, String> result = solver.solveSinglePath(path);

            assertEquals(3, result.size());
            assertEquals("SATISFIABLE", result.get("result"));
            assertEquals("10", result.get("a"));
            assertEquals("1", result.get("b"));
        }

        {
            ControlFlowPath path = allPaths.get(3);
            assertEquals(List.of(true, true), path.negateIfs());
            Map<String, String> result = solver.solveSinglePath(path);

            assertEquals(3, result.size());
            assertEquals("SATISFIABLE", result.get("result"));
            assertEquals("10", result.get("a"));
            assertEquals("0", result.get("b"));
        }
    }

    @Test
    void z3SolverWhileWithBreak() {
        ControlFlowPathGenerator pg = new ControlFlowPathGenerator(code, "whileWithBreak");

        List<ControlFlowPath> allPaths = pg.generateControlFlowPaths();
        sortControlFlowPaths(allPaths);

        assertEquals(2, allPaths.size());

        {
            ControlFlowPath path = allPaths.getFirst();
            assertEquals(List.of(false), path.negateIfs());
            Map<String, String> result = solver.solveSinglePath(path);

            assertEquals(2, result.size());
            assertEquals("SATISFIABLE", result.get("result"));
            assertEquals("9", result.get("a"));
        }

        {
            ControlFlowPath path = allPaths.get(1);
            assertEquals(List.of(true), path.negateIfs());
            Map<String, String> result = solver.solveSinglePath(path);

            assertEquals(2, result.size());
            assertEquals("SATISFIABLE", result.get("result"));
            assertEquals("10", result.get("a"));
        }
    }

    @Test
    void z3SolverWhileWithContinue() {
        ControlFlowPathGenerator pg = new ControlFlowPathGenerator(code, "whileWithContinue");

        List<ControlFlowPath> allPaths = pg.generateControlFlowPaths();
        sortControlFlowPaths(allPaths);

        assertEquals(3, allPaths.size());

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
            assertEquals(List.of(false, false), path.negateIfs());
            Map<String, String> result = solver.solveSinglePath(path);

            assertEquals(2, result.size());
            assertEquals("SATISFIABLE", result.get("result"));
            assertEquals("8", result.get("a"));
        }

        {
            ControlFlowPath path = allPaths.get(2);
            assertEquals(List.of(false, true), path.negateIfs());
            Map<String, String> result = solver.solveSinglePath(path);

            assertEquals(2, result.size());
            assertEquals("SATISFIABLE", result.get("result"));
            assertEquals("1", result.get("a"));
        }
    }

    @Test
    void z3SolverNestedWhiles() {
        ControlFlowPathGenerator pg = new ControlFlowPathGenerator(code, "nestedWhiles");

        List<ControlFlowPath> allPaths = pg.generateControlFlowPaths();
        sortControlFlowPaths(allPaths);

        assertEquals(3, allPaths.size());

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
            assertEquals(List.of(false, false), path.negateIfs());
            Map<String, String> result = solver.solveSinglePath(path);

            assertEquals(3, result.size());
            assertEquals("SATISFIABLE", result.get("result"));
            assertEquals("9", result.get("a"));
            assertEquals("11", result.get("b"));
        }

        {
            ControlFlowPath path = allPaths.get(2);
            assertEquals(List.of(false, true), path.negateIfs());
            Map<String, String> result = solver.solveSinglePath(path);

            assertEquals(3, result.size());
            assertEquals("SATISFIABLE", result.get("result"));
            assertEquals("9", result.get("a"));
            assertEquals("10", result.get("b"));
        }
    }

    @Test
    void z3SolverWhileWithSingleStatement() {
        ControlFlowPathGenerator pg = new ControlFlowPathGenerator(code, "whileWithSingleStatement");

        List<ControlFlowPath> allPaths = pg.generateControlFlowPaths();
        sortControlFlowPaths(allPaths);

        assertEquals(2, allPaths.size());

        {
            ControlFlowPath path = allPaths.getFirst();
            assertEquals(List.of(false), path.negateIfs());
            Map<String, String> result = solver.solveSinglePath(path);

            assertEquals(2, result.size());
            assertEquals("SATISFIABLE", result.get("result"));
            assertEquals("9", result.get("a"));
        }

        {
            ControlFlowPath path = allPaths.get(1);
            assertEquals(List.of(true), path.negateIfs());
            Map<String, String> result = solver.solveSinglePath(path);

            assertEquals(2, result.size());
            assertEquals("SATISFIABLE", result.get("result"));
            assertEquals("10", result.get("a"));
        }
    }

    @Test
    void z3SolverForWithMultipleStatements() {
        ControlFlowPathGenerator pg = new ControlFlowPathGenerator(code, "forWithMultipleStatements");

        List<ControlFlowPath> allPaths = pg.generateControlFlowPaths();
        sortControlFlowPaths(allPaths);

        assertEquals(4, allPaths.size());

        {
            ControlFlowPath path = allPaths.getFirst();
            assertEquals(List.of(false, false), path.negateIfs());
            Map<String, String> result = solver.solveSinglePath(path);

            assertEquals(2, result.size());
            assertEquals("SATISFIABLE", result.get("result"));
            assertEquals("1", result.get("b"));
        }

        {
            ControlFlowPath path = allPaths.get(1);
            assertEquals(List.of(false, true), path.negateIfs());
            Map<String, String> result = solver.solveSinglePath(path);

            assertEquals(1, result.size());
            assertEquals("UNSATISFIABLE", result.get("result"));
        }

        {
            ControlFlowPath path = allPaths.get(2);
            assertEquals(List.of(true, false), path.negateIfs());
            Map<String, String> result = solver.solveSinglePath(path);

            assertEquals(3, result.size());
            assertEquals("SATISFIABLE", result.get("result"));
            assertEquals("1", result.get("a"));
            assertEquals("0", result.get("b"));
        }

        {
            ControlFlowPath path = allPaths.get(3);
            assertEquals(List.of(true, true), path.negateIfs());
            Map<String, String> result = solver.solveSinglePath(path);

            assertEquals(3, result.size());
            assertEquals("SATISFIABLE", result.get("result"));
            assertEquals("0", result.get("a"));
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