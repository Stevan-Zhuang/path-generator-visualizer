package pathGeneration;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ControlFlowPathGeneratorCombinedTest {

    private static String code = "";

    @BeforeAll
    static void beforeAll() throws IOException {
        code = Files.readString(Paths.get("tests/SampleCode.java"));
    }

    @Test
    void generateControlFlowPathsCombinedIfSwitchOuter() {
        ControlFlowPathGenerator pg = new ControlFlowPathGenerator(code, "combinedIfSwitchOuter");

        List<ControlFlowPath> allPaths = pg.generateControlFlowPaths();
        sortControlFlowPaths(allPaths);

        assertEquals(4, allPaths.size());

        {
            ControlFlowPath path = allPaths.getFirst();

            assertEquals(List.of(false, false, true), path.negateIfs());

            assertEquals(4, path.statements().size());
            assertEquals("if(a>10){a=a+10;}", getStatementFlatten(path, 0));
            assertEquals("a = a + 10;", getStatement(path, 1));
            assertEquals(
                    "switch(a){case10->{return0;}default->{return1;}}",
                    getStatementFlatten(path, 2)
            );
            assertEquals("return 0;", getStatement(path, 3));

            assertEquals(1, path.methodArgs().size());
        }

        {
            ControlFlowPath path = allPaths.get(1);

            assertEquals(List.of(false, true, false), path.negateIfs());

            assertEquals(4, path.statements().size());
            assertEquals("if(a>10){a=a+10;}", getStatementFlatten(path, 0));
            assertEquals("a = a + 10;", getStatement(path, 1));
            assertEquals(
                    "switch(a){case10->{return0;}default->{return1;}}",
                    getStatementFlatten(path, 2)
            );
            assertEquals("return 1;", getStatement(path, 3));

            assertEquals(1, path.methodArgs().size());
        }

        {
            ControlFlowPath path = allPaths.get(2);

            assertEquals(List.of(true, false, true), path.negateIfs());

            assertEquals(3, path.statements().size());
            assertEquals("if(a>10){a=a+10;}", getStatementFlatten(path, 0));
            assertEquals(
                    "switch(a){case10->{return0;}default->{return1;}}",
                    getStatementFlatten(path, 1)
            );
            assertEquals("return 0;", getStatement(path, 2));

            assertEquals(1, path.methodArgs().size());
        }

        {
            ControlFlowPath path = allPaths.get(3);

            assertEquals(List.of(true, true, false), path.negateIfs());

            assertEquals(3, path.statements().size());
            assertEquals("if(a>10){a=a+10;}", getStatementFlatten(path, 0));
            assertEquals(
                    "switch(a){case10->{return0;}default->{return1;}}",
                    getStatementFlatten(path, 1)
            );
            assertEquals("return 1;", getStatement(path, 2));

            assertEquals(1, path.methodArgs().size());
        }
    }

    @Test
    void generateControlFlowPathsCombinedIfSwitchNested() {
        ControlFlowPathGenerator pg = new ControlFlowPathGenerator(code, "combinedIfSwitchNested");

        List<ControlFlowPath> allPaths = pg.generateControlFlowPaths();
        sortControlFlowPaths(allPaths);

        assertEquals(4, allPaths.size());

        {
            ControlFlowPath path = allPaths.getFirst();

            assertEquals(List.of(true), path.negateIfs());

            assertEquals(2, path.statements().size());
            assertEquals(
                    "if(a>10){switch(a){case11:a=a+11;case12:a=12;break;}intk=0;}",
                    getStatementFlatten(path, 0)
            );
            assertEquals("return a;", getStatement(path, 1));

            assertEquals(1, path.methodArgs().size());
        }

        {
            ControlFlowPath path = allPaths.get(1);

            assertEquals(List.of(false, false, true), path.negateIfs());

            assertEquals(7, path.statements().size());
            assertEquals(
                    "if(a>10){switch(a){case11:a=a+11;case12:a=12;break;}intk=0;}",
                    getStatementFlatten(path, 0)
            );
            assertEquals(
                    "switch(a){case11:a=a+11;case12:a=12;break;}",
                    getStatementFlatten(path, 1)
            );
            assertEquals("a = a + 11;", getStatement(path, 2));
            assertEquals("a = 12;", getStatement(path, 3));
            assertEquals("break;", getStatement(path, 4));
            assertEquals("int k = 0;", getStatement(path, 5));
            assertEquals("return a;", getStatement(path, 6));

            assertEquals(1, path.methodArgs().size());
        }

        {
            ControlFlowPath path = allPaths.get(2);

            assertEquals(List.of(false, true, false), path.negateIfs());

            assertEquals(6, path.statements().size());
            assertEquals(
                    "if(a>10){switch(a){case11:a=a+11;case12:a=12;break;}intk=0;}",
                    getStatementFlatten(path, 0)
            );
            assertEquals(
                    "switch(a){case11:a=a+11;case12:a=12;break;}",
                    getStatementFlatten(path, 1)
            );
            assertEquals("a = 12;", getStatement(path, 2));
            assertEquals("break;", getStatement(path, 3));
            assertEquals("int k = 0;", getStatement(path, 4));
            assertEquals("return a;", getStatement(path, 5));

            assertEquals(1, path.methodArgs().size());
        }

        {
            ControlFlowPath path = allPaths.get(3);

            assertEquals(List.of(false, true, true), path.negateIfs());

            assertEquals(4, path.statements().size());
            assertEquals(
                    "if(a>10){switch(a){case11:a=a+11;case12:a=12;break;}intk=0;}",
                    getStatementFlatten(path, 0)
            );
            assertEquals(
                    "switch(a){case11:a=a+11;case12:a=12;break;}",
                    getStatementFlatten(path, 1)
            );
            assertEquals("int k = 0;", getStatement(path, 2));
            assertEquals("return a;", getStatement(path, 3));

            assertEquals(1, path.methodArgs().size());
        }

    }

    @Test
    void generateControlFlowPathsCombinedSwitchIfNested() {
        ControlFlowPathGenerator pg = new ControlFlowPathGenerator(code, "combinedSwitchIfNested");

        List<ControlFlowPath> allPaths = pg.generateControlFlowPaths();
        sortControlFlowPaths(allPaths);

        assertEquals(7, allPaths.size());

        {
            ControlFlowPath path = allPaths.getFirst();

            assertEquals(List.of(false, true, true, false), path.negateIfs());

            assertEquals(3, path.statements().size());
            assertEquals(
                    "switch(a){case10->{if(b>10){returna+b;}elseif(b<0){returna-b;}}case1->{if(b==0){returna;}else{return-2;}}default->{if(a+b>0){return42;}return0;}}",
                    getStatementFlatten(path, 0)
            );
            assertEquals(
                    "if(b>10){returna+b;}elseif(b<0){returna-b;}",
                    getStatementFlatten(path, 1)
            );
            assertEquals("return a + b;", getStatement(path, 2));

            assertEquals(2, path.methodArgs().size());
        }

        {
            ControlFlowPath path = allPaths.get(1);

            assertEquals(List.of(true, false, true, false), path.negateIfs());

            assertEquals(3, path.statements().size());
            assertEquals(
                    "switch(a){case10->{if(b>10){returna+b;}elseif(b<0){returna-b;}}case1->{if(b==0){returna;}else{return-2;}}default->{if(a+b>0){return42;}return0;}}",
                    getStatementFlatten(path, 0)
            );
            assertEquals(
                    "if(b==0){returna;}else{return-2;}",
                    getStatementFlatten(path, 1)
            );
            assertEquals("return a;", getStatement(path, 2));

            assertEquals(2, path.methodArgs().size());
        }

        {
            ControlFlowPath path = allPaths.get(2);

            assertEquals(List.of(true, false, true, true), path.negateIfs());

            assertEquals(3, path.statements().size());
            assertEquals(
                    "switch(a){case10->{if(b>10){returna+b;}elseif(b<0){returna-b;}}case1->{if(b==0){returna;}else{return-2;}}default->{if(a+b>0){return42;}return0;}}",
                    getStatementFlatten(path, 0)
            );
            assertEquals(
                    "if(b==0){returna;}else{return-2;}",
                    getStatementFlatten(path, 1)
            );
            assertEquals("return -2;", getStatement(path, 2));

            assertEquals(2, path.methodArgs().size());
        }

        {
            ControlFlowPath path = allPaths.get(3);

            assertEquals(List.of(true, true, false, false), path.negateIfs());

            assertEquals(3, path.statements().size());
            assertEquals(
                    "switch(a){case10->{if(b>10){returna+b;}elseif(b<0){returna-b;}}case1->{if(b==0){returna;}else{return-2;}}default->{if(a+b>0){return42;}return0;}}",
                    getStatementFlatten(path, 0)
            );
            assertEquals(
                    "if(a+b>0){return42;}",
                    getStatementFlatten(path, 1)
            );
            assertEquals("return 42;", getStatement(path, 2));

            assertEquals(2, path.methodArgs().size());
        }

        {
            ControlFlowPath path = allPaths.get(4);

            assertEquals(List.of(true, true, false, true), path.negateIfs());

            assertEquals(3, path.statements().size());
            assertEquals(
                    "switch(a){case10->{if(b>10){returna+b;}elseif(b<0){returna-b;}}case1->{if(b==0){returna;}else{return-2;}}default->{if(a+b>0){return42;}return0;}}",
                    getStatementFlatten(path, 0)
            );
            assertEquals(
                    "if(a+b>0){return42;}",
                    getStatementFlatten(path, 1)
            );
            assertEquals("return 0;", getStatement(path, 2));

            assertEquals(2, path.methodArgs().size());
        }

        {
            ControlFlowPath path = allPaths.get(5);

            assertEquals(List.of(false, true, true, true, false), path.negateIfs());

            assertEquals(4, path.statements().size());
            assertEquals(
                    "switch(a){case10->{if(b>10){returna+b;}elseif(b<0){returna-b;}}case1->{if(b==0){returna;}else{return-2;}}default->{if(a+b>0){return42;}return0;}}",
                    getStatementFlatten(path, 0)
            );
            assertEquals(
                    "if(b>10){returna+b;}elseif(b<0){returna-b;}",
                    getStatementFlatten(path, 1)
            );
            assertEquals(
                    "if(b<0){returna-b;}",
                    getStatementFlatten(path, 2)
            );
            assertEquals("return a - b;", getStatement(path, 3));

            assertEquals(2, path.methodArgs().size());
        }

        {
            ControlFlowPath path = allPaths.get(6);

            assertEquals(List.of(false, true, true, true, true), path.negateIfs());

            assertEquals(4, path.statements().size());
            assertEquals(
                    "switch(a){case10->{if(b>10){returna+b;}elseif(b<0){returna-b;}}case1->{if(b==0){returna;}else{return-2;}}default->{if(a+b>0){return42;}return0;}}",
                    getStatementFlatten(path, 0)
            );
            assertEquals("return -1;", getStatement(path, 3));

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