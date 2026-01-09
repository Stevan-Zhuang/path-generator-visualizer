package pathGeneration;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ControlFlowPathGeneratorConditionalTest {

    private static String code = "";

    @BeforeAll
    static void beforeAll() throws IOException {
        code = Files.readString(Paths.get("tests/SampleCode.java"));
    }

    @Test
    void generateControlFlowPathsSimpleConditional() {
        ControlFlowPathGenerator pg = new ControlFlowPathGenerator(code, "conditionalAdd");

        List<ControlFlowPath> allPaths = pg.generateControlFlowPaths();
        sortControlFlowPaths(allPaths);

        assertEquals(2, allPaths.size());

        {
            ControlFlowPath path = allPaths.getFirst();

            assertEquals(2, path.statements().size());
            assertEquals("if(a>10){returna+b;}", getStatementFlatten(path, 0));
            assertEquals("return a + b;", getStatement(path, 1));

            assertEquals(List.of(false), path.negateIfs());

            assertEquals(2, path.methodArgs().size());
        }

        {
            ControlFlowPath path = allPaths.get(1);

            assertEquals(2, path.statements().size());
            assertEquals("if(a>10){returna+b;}", getStatementFlatten(path, 0));
            assertEquals("return 0;", getStatement(path, 1));

            assertEquals(List.of(true), path.negateIfs());

            assertEquals(2, path.methodArgs().size());
        }
    }

    @Test
    void generateControlFlowPathsFallthroughConditional() {
        ControlFlowPathGenerator pg = new ControlFlowPathGenerator(code, "fallthroughConditionalAdd");

        List<ControlFlowPath> paths = pg.generateControlFlowPaths();
        sortControlFlowPaths(paths);

        assertEquals(2, paths.size());

        {
            ControlFlowPath path = paths.getFirst();

            assertEquals(3, path.statements().size());
            assertEquals("if(x>0){x=x+1;}", getStatementFlatten(path, 0));
            assertEquals("x = x + 1;", getStatement(path, 1));
            assertEquals("return x;", getStatement(path, 2));

            assertEquals(List.of(false), path.negateIfs());

            assertEquals(1, path.methodArgs().size());
        }

        {
            ControlFlowPath path = paths.get(1);

            assertEquals(2, path.statements().size());
            assertEquals("if(x>0){x=x+1;}", getStatementFlatten(path, 0));
            assertEquals("return x;", getStatement(path, 1));

            assertEquals(List.of(true), path.negateIfs());

            assertEquals(1, path.methodArgs().size());
        }
    }

    @Test
    void generateControlFlowPathsMultipleConditional() {
        ControlFlowPathGenerator pg = new ControlFlowPathGenerator(code, "multipleConditionalAdd");

        List<ControlFlowPath> paths = pg.generateControlFlowPaths();
        sortControlFlowPaths(paths);

        assertEquals(4, paths.size());

        {
            ControlFlowPath thirdPath = paths.getFirst();

            assertEquals(5, thirdPath.statements().size());
            assertEquals("if(x>0){x=x+1;}", getStatementFlatten(thirdPath, 0));
            assertEquals("x = x + 1;", getStatement(thirdPath, 1));
            assertEquals("if(x>10){x=x-1;}", getStatementFlatten(thirdPath, 2));
            assertEquals("x = x - 1;", getStatement(thirdPath, 3));
            assertEquals("return x;", getStatement(thirdPath, 4));

            assertEquals(List.of(false, false), thirdPath.negateIfs());

            assertEquals(1, thirdPath.methodArgs().size());
        }

        {
            ControlFlowPath secondPath = paths.get(1);

            assertEquals(4, secondPath.statements().size());
            assertEquals("if(x>0){x=x+1;}", getStatementFlatten(secondPath, 0));
            assertEquals("x = x + 1;", getStatement(secondPath, 1));
            assertEquals("if(x>10){x=x-1;}", getStatementFlatten(secondPath, 2));
            assertEquals("return x;", getStatement(secondPath, 3));

            assertEquals(List.of(false, true), secondPath.negateIfs());

            assertEquals(1, secondPath.methodArgs().size());
        }

        {
            ControlFlowPath thirdPath = paths.get(2);

            assertEquals(4, thirdPath.statements().size());
            assertEquals("if(x>0){x=x+1;}", getStatementFlatten(thirdPath, 0));
            assertEquals("if(x>10){x=x-1;}", getStatementFlatten(thirdPath, 1));
            assertEquals("x = x - 1;", getStatement(thirdPath, 2));
            assertEquals("return x;", getStatement(thirdPath, 3));

            assertEquals(List.of(true, false), thirdPath.negateIfs());

            assertEquals(1, thirdPath.methodArgs().size());
        }

        {
            ControlFlowPath firstPath = paths.get(3);

            assertEquals(3, firstPath.statements().size());
            assertEquals("if(x>0){x=x+1;}", getStatementFlatten(firstPath, 0));
            assertEquals("if(x>10){x=x-1;}", getStatementFlatten(firstPath, 1));
            assertEquals("return x;", getStatement(firstPath, 2));

            assertEquals(List.of(true, true), firstPath.negateIfs());

            assertEquals(1, firstPath.methodArgs().size());
        }
    }

    @Test
    void generateControlFlowPathsElseConditional() {
        ControlFlowPathGenerator pg = new ControlFlowPathGenerator(code, "elseConditionalAdd");

        List<ControlFlowPath> paths = pg.generateControlFlowPaths();
        sortControlFlowPaths(paths);

        assertEquals(2, paths.size());

        {
            ControlFlowPath path = paths.getFirst();

            assertEquals(3, path.statements().size());
            assertEquals("if(x>0){x=x+1;}else{x=x-1;}", getStatementFlatten(path, 0));
            assertEquals("x = x + 1;", getStatement(path, 1));
            assertEquals("return x;", getStatement(path, 2));

            assertEquals(List.of(false), path.negateIfs());

            assertEquals(1, path.methodArgs().size());
        }

        {
            ControlFlowPath path = paths.get(1);

            assertEquals(3, path.statements().size());
            assertEquals("if(x>0){x=x+1;}else{x=x-1;}", getStatementFlatten(path, 0));
            assertEquals("x = x - 1;", getStatement(path, 1));
            assertEquals("return x;", getStatement(path, 2));

            assertEquals(List.of(true), path.negateIfs());

            assertEquals(1, path.methodArgs().size());
        }
    }

    @Test
    void generateControlFlowPathsElseIfConditional() {
        ControlFlowPathGenerator pg = new ControlFlowPathGenerator(code, "elseIfConditionalAdd");

        List<ControlFlowPath> paths = pg.generateControlFlowPaths();
        sortControlFlowPaths(paths);

        assertEquals(3, paths.size());

        {
            ControlFlowPath path = paths.getFirst();

            assertEquals(3, path.statements().size());
            assertEquals(
                    "if(x>1){x=x+1;}elseif(x<1){x=x-1;}else{x=x*10;}",
                    getStatementFlatten(path, 0)
            );
            assertEquals("x = x + 1;", getStatement(path, 1));
            assertEquals("return x;", getStatement(path, 2));

            assertEquals(List.of(false), path.negateIfs());

            assertEquals(1, path.methodArgs().size());
        }

        {
            ControlFlowPath path = paths.get(1);

            assertEquals(4, path.statements().size());
            assertEquals(
                    "if(x>1){x=x+1;}elseif(x<1){x=x-1;}else{x=x*10;}",
                    getStatementFlatten(path, 0)
            );
            assertEquals(
                    "if(x<1){x=x-1;}else{x=x*10;}",
                    getStatementFlatten(path, 1)
            );
            assertEquals("x = x - 1;", getStatement(path, 2));
            assertEquals("return x;", getStatement(path, 3));

            assertEquals(List.of(true, false), path.negateIfs());

            assertEquals(1, path.methodArgs().size());
        }

        {
            ControlFlowPath path = paths.get(2);

            assertEquals(4, path.statements().size());
            assertEquals(
                    "if(x>1){x=x+1;}elseif(x<1){x=x-1;}else{x=x*10;}",
                    getStatementFlatten(path, 0)
            );
            assertEquals(
                    "if(x<1){x=x-1;}else{x=x*10;}",
                    getStatementFlatten(path, 1)
            );
            assertEquals("x = x * 10;", getStatement(path, 2));
            assertEquals("return x;", getStatement(path, 3));

            assertEquals(List.of(true, true), path.negateIfs());

            assertEquals(1, path.methodArgs().size());
        }
    }

    @Test
    void generateControlFlowPathsNestedConditional() {
        ControlFlowPathGenerator pg = new ControlFlowPathGenerator(code, "nestedConditionalAdd");

        List<ControlFlowPath> paths = pg.generateControlFlowPaths();
        sortControlFlowPaths(paths);

        assertEquals(3, paths.size());

        {
            ControlFlowPath path = paths.getFirst();

            assertEquals(2, path.statements().size());
            assertEquals(
                    "if(x>0){if(x<10){x=x-3;}x=x+1;}",
                    getStatementFlatten(path, 0)
            );
            assertEquals("return x;", getStatement(path, 1));

            assertEquals(List.of(true), path.negateIfs());

            assertEquals(1, path.methodArgs().size());
        }

        {
            ControlFlowPath path = paths.get(1);

            assertEquals(5, path.statements().size());
            assertEquals(
                    "if(x>0){if(x<10){x=x-3;}x=x+1;}",
                    getStatementFlatten(path, 0)
            );
            assertEquals(
                    "if(x<10){x=x-3;}",
                    getStatementFlatten(path, 1)
            );
            assertEquals("x = x - 3;", getStatement(path, 2));
            assertEquals("x = x + 1;", getStatement(path, 3));
            assertEquals("return x;", getStatement(path, 4));

            assertEquals(List.of(false, false), path.negateIfs());

            assertEquals(1, path.methodArgs().size());
        }

        {
            ControlFlowPath path = paths.get(2);

            assertEquals(4, path.statements().size());
            assertEquals(
                    "if(x>0){if(x<10){x=x-3;}x=x+1;}",
                    getStatementFlatten(path, 0)
            );
            assertEquals(
                    "if(x<10){x=x-3;}",
                    getStatementFlatten(path, 1)
            );
            assertEquals("x = x + 1;", getStatement(path, 2));
            assertEquals("return x;", getStatement(path, 3));

            assertEquals(List.of(false, true), path.negateIfs());

            assertEquals(1, path.methodArgs().size());
        }
    }

    @Test
    void generateControlFlowPathsNestedElseIfConditional() {
        ControlFlowPathGenerator pg = new ControlFlowPathGenerator(code, "nestedElseIfConditionalAdd");

        List<ControlFlowPath> paths = pg.generateControlFlowPaths();
        sortControlFlowPaths(paths);

        assertEquals(4, paths.size());

        {
            ControlFlowPath path = paths.getFirst();

            assertEquals(2, path.statements().size());
            assertEquals(
                    "if(x>0){if(x>100){x=x-3;}elseif(x<30){x=x*7;}x=x+1;}",
                    getStatementFlatten(path, 0)
            );
            assertEquals("return x;", getStatement(path, 1));

            assertEquals(List.of(true), path.negateIfs());

            assertEquals(1, path.methodArgs().size());
        }

        {
            ControlFlowPath path = paths.get(1);

            assertEquals(5, path.statements().size());
            assertEquals(
                    "if(x>0){if(x>100){x=x-3;}elseif(x<30){x=x*7;}x=x+1;}",
                    getStatementFlatten(path, 0)
            );
            assertEquals(
                    "if(x>100){x=x-3;}elseif(x<30){x=x*7;}",
                    getStatementFlatten(path, 1)
            );
            assertEquals("x = x - 3;", getStatement(path, 2));
            assertEquals("x = x + 1;", getStatement(path, 3));
            assertEquals("return x;", getStatement(path, 4));

            assertEquals(List.of(false, false), path.negateIfs());

            assertEquals(1, path.methodArgs().size());
        }

        {
            ControlFlowPath path = paths.get(2);

            assertEquals(6, path.statements().size());
            assertEquals(
                    "if(x>0){if(x>100){x=x-3;}elseif(x<30){x=x*7;}x=x+1;}",
                    getStatementFlatten(path, 0)
            );
            assertEquals(
                    "if(x>100){x=x-3;}elseif(x<30){x=x*7;}",
                    getStatementFlatten(path, 1)
            );
            assertEquals(
                    "if(x<30){x=x*7;}",
                    getStatementFlatten(path, 2)
            );
            assertEquals("x = x * 7;", getStatement(path, 3));
            assertEquals("x = x + 1;", getStatement(path, 4));
            assertEquals("return x;", getStatement(path, 5));

            assertEquals(List.of(false, true, false), path.negateIfs());

            assertEquals(1, path.methodArgs().size());
        }

        {
            ControlFlowPath path = paths.get(3);

            assertEquals(5, path.statements().size());
            assertEquals(
                    "if(x>0){if(x>100){x=x-3;}elseif(x<30){x=x*7;}x=x+1;}",
                    getStatementFlatten(path, 0)
            );
            assertEquals(
                    "if(x>100){x=x-3;}elseif(x<30){x=x*7;}",
                    getStatementFlatten(path, 1)
            );
            assertEquals(
                    "if(x<30){x=x*7;}",
                    getStatementFlatten(path, 2)
            );
            assertEquals("x = x + 1;", getStatement(path, 3));
            assertEquals("return x;", getStatement(path, 4));

            assertEquals(List.of(false, true, true), path.negateIfs());

            assertEquals(1, path.methodArgs().size());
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