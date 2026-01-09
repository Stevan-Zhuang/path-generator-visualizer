package pathGeneration;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ControlFlowPathGeneratorLinearTest {

    private static String code = "";

    @BeforeAll
    static void beforeAll() throws IOException {
        code = Files.readString(Paths.get("tests/SampleCode.java"));
    }

    @Test
    void generateControlFlowPathsSimple() {
        ControlFlowPathGenerator pg = new ControlFlowPathGenerator(code, "simpleAdd");

        List<ControlFlowPath> allPaths = pg.generateControlFlowPaths();

        assertEquals(1, allPaths.size());

        {
            ControlFlowPath path = allPaths.getFirst();
            assertEquals(1, path.statements().size());
            assertEquals("return a + b;", getStatement(path, 0));

            assertEquals(0, path.negateIfs().size());

            assertEquals(2, path.methodArgs().size());
        }
    }

    @Test
    void generateControlFlowPathsSimpleMultiLine() {
        ControlFlowPathGenerator pg = new ControlFlowPathGenerator(code, "linearAdd");

        List<ControlFlowPath> allPaths = pg.generateControlFlowPaths();

        assertEquals(1, allPaths.size());

        {
            ControlFlowPath path = allPaths.getFirst();
            assertEquals(3, path.statements().size());
            assertEquals("int x = a + b;", getStatement(path, 0));
            assertEquals("int y = a - b;", getStatement(path, 1));
            assertEquals("return x + y;", getStatement(path, 2));

            assertEquals(0, path.negateIfs().size());

            assertEquals(2, path.methodArgs().size());
        }
    }


    private String getStatement(ControlFlowPath path, int index) {
        return path.statements().get(index).toString();
    }

    private String getStatementFlatten(ControlFlowPath path, int index) {
        return getStatement(path, index)
                .replaceAll("\n", "")
                .replaceAll("\r", "")
                .replaceAll(" ", "");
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