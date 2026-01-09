package pathGeneration;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ControlFlowPathGeneratorSwitchTest {

    private static String code = "";

    @BeforeAll
    static void beforeAll() throws IOException {
        code = Files.readString(Paths.get("tests/SampleCode.java"));
    }

    @Test
    void generateControlFlowPathsSimpleSwitch() {
        ControlFlowPathGenerator pg = new ControlFlowPathGenerator(code, "simpleSwitch");

        List<ControlFlowPath> allPaths = pg.generateControlFlowPaths();
        sortControlFlowPaths(allPaths);

        assertEquals(4, allPaths.size());

        {
            ControlFlowPath path = allPaths.getFirst();

            assertEquals(2, path.statements().size());
            assertEquals("switch(a){case1:returnb;case2:returnc;case3:returnb+c;default:returna;}",
                    getStatementFlatten(path, 0));
            assertEquals("return b;", getStatement(path, 1));

            assertEquals(List.of(false, true, true, true), path.negateIfs());

            assertEquals(3, path.methodArgs().size());
        }

        {
            ControlFlowPath path = allPaths.get(1);

            assertEquals(2, path.statements().size());
            assertEquals("switch(a){case1:returnb;case2:returnc;case3:returnb+c;default:returna;}",
                    getStatementFlatten(path, 0));
            assertEquals("return c;", getStatement(path, 1));

            assertEquals(List.of(true, false, true, true), path.negateIfs());

            assertEquals(3, path.methodArgs().size());
        }

        {
            ControlFlowPath path = allPaths.get(2);

            assertEquals(2, path.statements().size());
            assertEquals("switch(a){case1:returnb;case2:returnc;case3:returnb+c;default:returna;}",
                    getStatementFlatten(path, 0));
            assertEquals("return b + c;", getStatement(path, 1));

            assertEquals(List.of(true, true, false, true), path.negateIfs());

            assertEquals(3, path.methodArgs().size());
        }

        {
            ControlFlowPath path = allPaths.get(3);

            assertEquals(2, path.statements().size());
            assertEquals("switch(a){case1:returnb;case2:returnc;case3:returnb+c;default:returna;}",
                    getStatementFlatten(path, 0));
            assertEquals("return a;", getStatement(path, 1));

            assertEquals(List.of(true, true, true, false), path.negateIfs());

            assertEquals(3, path.methodArgs().size());
        }
    }

    @Test
    void generateControlFlowPathsSwitchWithBreak() {
        ControlFlowPathGenerator pg = new ControlFlowPathGenerator(code, "switchWithBreak");

        List<ControlFlowPath> allPaths = pg.generateControlFlowPaths();
        sortControlFlowPaths(allPaths);

        assertEquals(3, allPaths.size());

        {
            ControlFlowPath path = allPaths.get(0);

            assertEquals(5, path.statements().size());
            assertEquals("int i = 0;", getStatement(path, 0));
            assertEquals("switch(a){case1:i=1;break;case2:i=2;break;default:returnb+c;}",
                    getStatementFlatten(path, 1));
            assertEquals("i = 1;", getStatement(path, 2));
            assertEquals("break;", getStatement(path, 3));
            assertEquals("return i;", getStatement(path, 4));

            assertEquals(List.of(false, true, true), path.negateIfs());

            assertEquals(3, path.methodArgs().size());
        }

        {
            ControlFlowPath path = allPaths.get(1);

            assertEquals(5, path.statements().size());
            assertEquals("int i = 0;", getStatement(path, 0));
            assertEquals("switch(a){case1:i=1;break;case2:i=2;break;default:returnb+c;}",
                    getStatementFlatten(path, 1));
            assertEquals("i = 2;", getStatement(path, 2));
            assertEquals("break;", getStatement(path, 3));
            assertEquals("return i;", getStatement(path, 4));

            assertEquals(List.of(true, false, true), path.negateIfs());

            assertEquals(3, path.methodArgs().size());
        }

        {
            ControlFlowPath path = allPaths.get(2);

            assertEquals(3, path.statements().size());
            assertEquals("int i = 0;", getStatement(path, 0));
            assertEquals("switch(a){case1:i=1;break;case2:i=2;break;default:returnb+c;}",
                    getStatementFlatten(path, 1));
            assertEquals("return b + c;", getStatement(path, 2));

            assertEquals(List.of(true, true, false), path.negateIfs());

            assertEquals(3, path.methodArgs().size());
        }
    }

    @Test
    void generateControlFlowPathsSwitchWithNesting() {
        ControlFlowPathGenerator pg = new ControlFlowPathGenerator(code, "switchWithNesting");

        List<ControlFlowPath> allPaths = pg.generateControlFlowPaths();
        sortControlFlowPaths(allPaths);

        assertEquals(5, allPaths.size());

        {
            ControlFlowPath path = allPaths.getFirst();

            assertEquals(2, path.statements().size());
            assertEquals("switch(a){case1:returnc;case2:switch(c){case1:b=1;break;case2:b=2;break;default:b=3;}returnb;default:returna;}",
                    getStatementFlatten(path, 0));
            assertEquals("return c;", getStatement(path, 1));

            assertEquals(List.of(false, true, true), path.negateIfs());

            assertEquals(3, path.methodArgs().size());
        }

        {
            ControlFlowPath path = allPaths.get(1);

            assertEquals(2, path.statements().size());
            assertEquals("switch(a){case1:returnc;case2:switch(c){case1:b=1;break;case2:b=2;break;default:b=3;}returnb;default:returna;}",
                    getStatementFlatten(path, 0));
            assertEquals("return a;", getStatement(path, 1));

            assertEquals(List.of(true, true, false), path.negateIfs());

            assertEquals(3, path.methodArgs().size());
        }

        {
            ControlFlowPath path = allPaths.get(2);

            assertEquals(5, path.statements().size());
            assertEquals("switch(a){case1:returnc;case2:switch(c){case1:b=1;break;case2:b=2;break;default:b=3;}returnb;default:returna;}",
                    getStatementFlatten(path, 0));
            assertEquals("switch(c){case1:b=1;break;case2:b=2;break;default:b=3;}",
                    getStatementFlatten(path, 1));
            assertEquals("b = 1;", getStatement(path, 2));
            assertEquals("break;", getStatement(path, 3));
            assertEquals("return b;", getStatement(path, 4));

            assertEquals(List.of(true, false, true, false, true, true), path.negateIfs());

            assertEquals(3, path.methodArgs().size());
        }

        {
            ControlFlowPath path = allPaths.get(3);

            assertEquals(5, path.statements().size());
            assertEquals("switch(a){case1:returnc;case2:switch(c){case1:b=1;break;case2:b=2;break;default:b=3;}returnb;default:returna;}",
                    getStatementFlatten(path, 0));
            assertEquals("switch(c){case1:b=1;break;case2:b=2;break;default:b=3;}",
                    getStatementFlatten(path, 1));
            assertEquals("b = 2;", getStatement(path, 2));
            assertEquals("break;", getStatement(path, 3));
            assertEquals("return b;", getStatement(path, 4));

            assertEquals(List.of(true, false, true, true, false, true), path.negateIfs());

            assertEquals(3, path.methodArgs().size());
        }

        {
            ControlFlowPath path = allPaths.get(4);

            assertEquals(4, path.statements().size());
            assertEquals("switch(a){case1:returnc;case2:switch(c){case1:b=1;break;case2:b=2;break;default:b=3;}returnb;default:returna;}",
                    getStatementFlatten(path, 0));
            assertEquals("switch(c){case1:b=1;break;case2:b=2;break;default:b=3;}",
                    getStatementFlatten(path, 1));
            assertEquals("b = 3;", getStatement(path, 2));
            assertEquals("return b;", getStatement(path, 3));

            assertEquals(List.of(true, false, true, true, true, false), path.negateIfs());

            assertEquals(3, path.methodArgs().size());
        }
    }

    @Test
    void generateControlFlowPathsSwitchWithFallThrough() {
        ControlFlowPathGenerator pg = new ControlFlowPathGenerator(code, "switchWithFallThrough");

        List<ControlFlowPath> allPaths = pg.generateControlFlowPaths();
        sortControlFlowPaths(allPaths);

        assertEquals(4, allPaths.size());

        {
            ControlFlowPath path = allPaths.getFirst();

            assertEquals(2, path.statements().size());
            assertEquals("switch(a){case1:case2:returnc;case3:returnb+c;default:returna;}",
                    getStatementFlatten(path, 0));
            assertEquals("return c;", getStatement(path, 1));

            assertEquals(List.of(false, true, true, true), path.negateIfs());

            assertEquals(3, path.methodArgs().size());
        }

        {
            ControlFlowPath path = allPaths.get(1);

            assertEquals(2, path.statements().size());
            assertEquals("switch(a){case1:case2:returnc;case3:returnb+c;default:returna;}",
                    getStatementFlatten(path, 0));
            assertEquals("return c;", getStatement(path, 1));

            assertEquals(List.of(true, false, true, true), path.negateIfs());

            assertEquals(3, path.methodArgs().size());
        }

        {
            ControlFlowPath path = allPaths.get(2);

            assertEquals(2, path.statements().size());
            assertEquals("switch(a){case1:case2:returnc;case3:returnb+c;default:returna;}",
                    getStatementFlatten(path, 0));
            assertEquals("return b + c;", getStatement(path, 1));

            assertEquals(List.of(true, true, false, true), path.negateIfs());

            assertEquals(3, path.methodArgs().size());
        }

        {
            ControlFlowPath path = allPaths.get(3);

            assertEquals(2, path.statements().size());
            assertEquals("switch(a){case1:case2:returnc;case3:returnb+c;default:returna;}",
                    getStatementFlatten(path, 0));
            assertEquals("return a;", getStatement(path, 1));

            assertEquals(List.of(true, true, true, false), path.negateIfs());

            assertEquals(3, path.methodArgs().size());
        }
    }

    @Test
    void generateControlFlowPathsSwitchWithBlock() {
        ControlFlowPathGenerator pg = new ControlFlowPathGenerator(code, "switchWithBlock");

        List<ControlFlowPath> allPaths = pg.generateControlFlowPaths();
        sortControlFlowPaths(allPaths);

        assertEquals(4, allPaths.size());

        {
            ControlFlowPath path = allPaths.getFirst();

            assertEquals(2, path.statements().size());
            assertEquals("switch(a){case1->{returnb;}case2->{c++;returnc;}case3->{returnb+c;}default->{returna;}}",
                    getStatementFlatten(path, 0));
            assertEquals("return b;", getStatement(path, 1));

            assertEquals(List.of(false, true, true, true), path.negateIfs());

            assertEquals(3, path.methodArgs().size());
        }

        {
            ControlFlowPath path = allPaths.get(1);

            assertEquals(3, path.statements().size());
            assertEquals("switch(a){case1->{returnb;}case2->{c++;returnc;}case3->{returnb+c;}default->{returna;}}",
                    getStatementFlatten(path, 0));
            assertEquals("c++;", getStatement(path, 1));
            assertEquals("return c;", getStatement(path, 2));

            assertEquals(List.of(true, false, true, true), path.negateIfs());

            assertEquals(3, path.methodArgs().size());
        }

        {
            ControlFlowPath path = allPaths.get(2);

            assertEquals(2, path.statements().size());
            assertEquals("switch(a){case1->{returnb;}case2->{c++;returnc;}case3->{returnb+c;}default->{returna;}}",
                    getStatementFlatten(path, 0));
            assertEquals("return b + c;", getStatement(path, 1));

            assertEquals(List.of(true, true, false, true), path.negateIfs());

            assertEquals(3, path.methodArgs().size());
        }

        {
            ControlFlowPath path = allPaths.get(3);

            assertEquals(2, path.statements().size());
            assertEquals("switch(a){case1->{returnb;}case2->{c++;returnc;}case3->{returnb+c;}default->{returna;}}",
                    getStatementFlatten(path, 0));
            assertEquals("return a;", getStatement(path, 1));

            assertEquals(List.of(true, true, true, false), path.negateIfs());

            assertEquals(3, path.methodArgs().size());
        }
    }

    @Test
    void generateControlFlowPathsSwitchWithComplexBreaks() {
        ControlFlowPathGenerator pg = new ControlFlowPathGenerator(code, "switchWithComplexBreaks");

        List<ControlFlowPath> allPaths = pg.generateControlFlowPaths();
        sortControlFlowPaths(allPaths);

        assertEquals(3, allPaths.size());

        {
            ControlFlowPath path = allPaths.getFirst();

            assertEquals(6, path.statements().size());
            assertEquals("int i = 0;", getStatement(path, 0));
            assertEquals("switch(a){case1:i=1;case2:i=2;break;default:i=b+c;}",
                    getStatementFlatten(path, 1));
            assertEquals("i = 1;", getStatement(path, 2));
            assertEquals("i = 2;", getStatement(path, 3));
            assertEquals("break;", getStatement(path, 4));
            assertEquals("return i;", getStatement(path, 5));

            assertEquals(List.of(false, true, true), path.negateIfs());

            assertEquals(3, path.methodArgs().size());
        }

        {
            ControlFlowPath path = allPaths.get(1);

            assertEquals(5, path.statements().size());
            assertEquals("int i = 0;", getStatement(path, 0));
            assertEquals("switch(a){case1:i=1;case2:i=2;break;default:i=b+c;}",
                    getStatementFlatten(path, 1));
            assertEquals("i = 2;", getStatement(path, 2));
            assertEquals("break;", getStatement(path, 3));
            assertEquals("return i;", getStatement(path, 4));

            assertEquals(List.of(true, false, true), path.negateIfs());

            assertEquals(3, path.methodArgs().size());
        }

        {
            ControlFlowPath path = allPaths.get(2);

            assertEquals(4, path.statements().size());
            assertEquals("int i = 0;", getStatement(path, 0));
            assertEquals("switch(a){case1:i=1;case2:i=2;break;default:i=b+c;}",
                    getStatementFlatten(path, 1));
            assertEquals("i = b + c;", getStatement(path, 2));
            assertEquals("return i;", getStatement(path, 3));

            assertEquals(List.of(true, true, false), path.negateIfs());

            assertEquals(3, path.methodArgs().size());
        }
    }

    @Test
    void generateControlFlowPathsSwitchFallThroughToDefault() {
        ControlFlowPathGenerator pg = new ControlFlowPathGenerator(code, "switchFallThroughToDefault");

        List<ControlFlowPath> allPaths = pg.generateControlFlowPaths();
        sortControlFlowPaths(allPaths);

        assertEquals(3, allPaths.size());

        {
            ControlFlowPath path = allPaths.getFirst();

            assertEquals(6, path.statements().size());
            assertEquals("int i = 0;", getStatement(path, 0));
            assertEquals("switch(a){case1:i=1;case2:i=2;default:i=b+c;}",
                    getStatementFlatten(path, 1));
            assertEquals("i = 1;", getStatement(path, 2));
            assertEquals("i = 2;", getStatement(path, 3));
            assertEquals("i = b + c;", getStatement(path, 4));
            assertEquals("return i;", getStatement(path, 5));

            assertEquals(List.of(false, true, true), path.negateIfs());

            assertEquals(3, path.methodArgs().size());
        }

        {
            ControlFlowPath path = allPaths.get(1);

            assertEquals(5, path.statements().size());
            assertEquals("int i = 0;", getStatement(path, 0));
            assertEquals("switch(a){case1:i=1;case2:i=2;default:i=b+c;}",
                    getStatementFlatten(path, 1));
            assertEquals("i = 2;", getStatement(path, 2));
            assertEquals("i = b + c;", getStatement(path, 3));
            assertEquals("return i;", getStatement(path, 4));

            assertEquals(List.of(true, false, true), path.negateIfs());

            assertEquals(3, path.methodArgs().size());
        }

        {
            ControlFlowPath path = allPaths.get(2);

            assertEquals(4, path.statements().size());
            assertEquals("int i = 0;", getStatement(path, 0));
            assertEquals("switch(a){case1:i=1;case2:i=2;default:i=b+c;}",
                    getStatementFlatten(path, 1));
            assertEquals("i = b + c;", getStatement(path, 2));
            assertEquals("return i;", getStatement(path, 3));

            assertEquals(List.of(true, true, false), path.negateIfs());

            assertEquals(3, path.methodArgs().size());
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