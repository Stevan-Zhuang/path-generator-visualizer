package pathGeneration;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ControlFlowPathGeneratorLoopsTest {

    private static String code = "";

    @BeforeAll
    static void beforeAll() throws IOException {
        code = Files.readString(Paths.get("tests/SampleCode.java"));
    }

    @Test
    void generateControlFlowPathsSimpleFor() {
        ControlFlowPathGenerator pg = new ControlFlowPathGenerator(code, "simpleFor");

        List<ControlFlowPath> allPaths = pg.generateControlFlowPaths();
        sortControlFlowPaths(allPaths);

        assertEquals(2, allPaths.size());

        {
            ControlFlowPath path = allPaths.getFirst();

            assertEquals(4, path.statements().size());
            assertEquals("for(inti=0;i<10;i++){a++;b++;}", getStatementFlatten(path, 0));
            assertEquals("a++;", getStatement(path, 1));
            assertEquals("b++;", getStatement(path, 2));
            assertEquals("return a + b;", getStatement(path, 3));

            assertEquals(List.of(false), path.negateIfs());

            assertEquals(2, path.methodArgs().size());
        }

        {
            ControlFlowPath path = allPaths.get(1);

            assertEquals(2, path.statements().size());
            assertEquals("for(inti=0;i<10;i++){a++;b++;}", getStatementFlatten(path, 0));
            assertEquals("return a + b;", getStatement(path, 1));

            assertEquals(List.of(true), path.negateIfs());

            assertEquals(2, path.methodArgs().size());
        }
    }

    @Test
    void generateControlFlowPathsMultipleFor() {
        ControlFlowPathGenerator pg = new ControlFlowPathGenerator(code, "multipleFor");

        List<ControlFlowPath> allPaths = pg.generateControlFlowPaths();
        sortControlFlowPaths(allPaths);

        assertEquals(4, allPaths.size());

        {
            ControlFlowPath path = allPaths.getFirst();

            assertEquals(5, path.statements().size());
            assertEquals("for(;a<10;a++){b--;}", getStatementFlatten(path, 0));
            assertEquals("b--;", getStatement(path, 1));
            assertEquals("for(intj=0;j<10;j++){b++;}", getStatementFlatten(path, 2));
            assertEquals("b++;", getStatement(path, 3));
            assertEquals("return a + b;", getStatement(path, 4));

            assertEquals(List.of(false, false), path.negateIfs());

            assertEquals(2, path.methodArgs().size());
        }

        {
            ControlFlowPath path = allPaths.get(1);

            assertEquals(4, path.statements().size());
            assertEquals("for(;a<10;a++){b--;}", getStatementFlatten(path, 0));
            assertEquals("b--;", getStatement(path, 1));
            assertEquals("for(intj=0;j<10;j++){b++;}", getStatementFlatten(path, 2));
            assertEquals("return a + b;", getStatement(path, 3));

            assertEquals(List.of(false, true), path.negateIfs());

            assertEquals(2, path.methodArgs().size());
        }

        {
            ControlFlowPath path = allPaths.get(2);

            assertEquals(4, path.statements().size());
            assertEquals("for(;a<10;a++){b--;}", getStatementFlatten(path, 0));
            assertEquals("for(intj=0;j<10;j++){b++;}", getStatementFlatten(path, 1));
            assertEquals("b++;", getStatement(path, 2));
            assertEquals("return a + b;", getStatement(path, 3));

            assertEquals(List.of(true, false), path.negateIfs());

            assertEquals(2, path.methodArgs().size());
        }

        {
            ControlFlowPath path = allPaths.get(3);

            assertEquals(3, path.statements().size());
            assertEquals("for(;a<10;a++){b--;}", getStatementFlatten(path, 0));
            assertEquals("for(intj=0;j<10;j++){b++;}", getStatementFlatten(path, 1));
            assertEquals("return a + b;", getStatement(path, 2));

            assertEquals(List.of(true, true), path.negateIfs());

            assertEquals(2, path.methodArgs().size());
        }
    }

    @Test
    void generateControlFlowPathsForWithBreak() {
        ControlFlowPathGenerator pg = new ControlFlowPathGenerator(code, "forWithBreak");

        List<ControlFlowPath> allPaths = pg.generateControlFlowPaths();
        sortControlFlowPaths(allPaths);

        assertEquals(2, allPaths.size());

        {
            ControlFlowPath path = allPaths.getFirst();

            assertEquals(4, path.statements().size());
            assertEquals("for(a=0;a<10;a++){b++;break;}", getStatementFlatten(path, 0));
            assertEquals("b++;", getStatement(path, 1));
            assertEquals("break;", getStatement(path, 2));
            assertEquals("return a + b;", getStatement(path, 3));

            assertEquals(List.of(false), path.negateIfs());

            assertEquals(2, path.methodArgs().size());
        }

        {
            ControlFlowPath path = allPaths.get(1);

            assertEquals(2, path.statements().size());
            assertEquals("for(a=0;a<10;a++){b++;break;}", getStatementFlatten(path, 0));
            assertEquals("return a + b;", getStatement(path, 1));

            assertEquals(List.of(true), path.negateIfs());

            assertEquals(2, path.methodArgs().size());
        }
    }

    @Test
    void generateControlFlowPathsForWithContinue() {
        ControlFlowPathGenerator pg = new ControlFlowPathGenerator(code, "forWithContinue");

        List<ControlFlowPath> allPaths = pg.generateControlFlowPaths();
        sortControlFlowPaths(allPaths);

        assertEquals(3, allPaths.size());

        {
            ControlFlowPath path = allPaths.getFirst();

            assertEquals(2, path.statements().size());
            assertEquals("for(inti=0;i<10;i++){if(i%2==0){a++;continue;}b++;}", getStatementFlatten(path, 0));
            assertEquals("return a + b;", getStatement(path, 1));

            assertEquals(List.of(true), path.negateIfs());

            assertEquals(2, path.methodArgs().size());
        }

        {
            ControlFlowPath path = allPaths.get(1);

            assertEquals(5, path.statements().size());
            assertEquals("for(inti=0;i<10;i++){if(i%2==0){a++;continue;}b++;}", getStatementFlatten(path, 0));
            assertEquals("if(i%2==0){a++;continue;}", getStatementFlatten(path, 1));
            assertEquals("a++;", getStatement(path, 2));
            assertEquals("continue;", getStatement(path, 3));
            assertEquals("return a + b;", getStatement(path, 4));

            assertEquals(List.of(false, false), path.negateIfs());

            assertEquals(2, path.methodArgs().size());
        }

        {
            ControlFlowPath path = allPaths.get(2);

            assertEquals(4, path.statements().size());
            assertEquals("for(inti=0;i<10;i++){if(i%2==0){a++;continue;}b++;}", getStatementFlatten(path, 0));
            assertEquals("if(i%2==0){a++;continue;}", getStatementFlatten(path, 1));
            assertEquals("b++;", getStatement(path, 2));
            assertEquals("return a + b;", getStatement(path, 3));

            assertEquals(List.of(false, true), path.negateIfs());

            assertEquals(2, path.methodArgs().size());
        }
    }

    @Test
    void generateControlFlowPathsNestedFors() {
        ControlFlowPathGenerator pg = new ControlFlowPathGenerator(code, "nestedFors");

        List<ControlFlowPath> allPaths = pg.generateControlFlowPaths();
        sortControlFlowPaths(allPaths);

        assertEquals(3, allPaths.size());

        {
            ControlFlowPath path = allPaths.getFirst();

            assertEquals(2, path.statements().size());
            assertEquals("for(inti=0;i<10;i++){for(intj=i;j<10;j++){a++;}}", getStatementFlatten(path, 0));
            assertEquals("return a + b;", getStatement(path, 1));

            assertEquals(List.of(true), path.negateIfs());

            assertEquals(2, path.methodArgs().size());
        }

        {
            ControlFlowPath path = allPaths.get(1);

            assertEquals(4, path.statements().size());
            assertEquals("for(inti=0;i<10;i++){for(intj=i;j<10;j++){a++;}}", getStatementFlatten(path, 0));
            assertEquals("for(intj=i;j<10;j++){a++;}", getStatementFlatten(path, 1));
            assertEquals("a++;", getStatement(path, 2));
            assertEquals("return a + b;", getStatement(path, 3));

            assertEquals(List.of(false, false), path.negateIfs());

            assertEquals(2, path.methodArgs().size());
        }

        {
            ControlFlowPath path = allPaths.get(2);

            assertEquals(3, path.statements().size());
            assertEquals("for(inti=0;i<10;i++){for(intj=i;j<10;j++){a++;}}", getStatementFlatten(path, 0));
            assertEquals("for(intj=i;j<10;j++){a++;}", getStatementFlatten(path, 1));
            assertEquals("return a + b;", getStatement(path, 2));

            assertEquals(List.of(false, true), path.negateIfs());

            assertEquals(2, path.methodArgs().size());
        }
    }

    @Test
    void generateControlFlowPathsForWithSingleStatement() {
        ControlFlowPathGenerator pg = new ControlFlowPathGenerator(code, "forWithSingleStatement");

        List<ControlFlowPath> allPaths = pg.generateControlFlowPaths();
        sortControlFlowPaths(allPaths);

        assertEquals(2, allPaths.size());

        {
            ControlFlowPath path = allPaths.getFirst();

            assertEquals(3, path.statements().size());
            assertEquals("for(inti=0;i<10;i++)a++;", getStatementFlatten(path, 0));
            assertEquals("a++;", getStatement(path, 1));
            assertEquals("return a + b;", getStatement(path, 2));

            assertEquals(List.of(false), path.negateIfs());

            assertEquals(2, path.methodArgs().size());
        }

        {
            ControlFlowPath path = allPaths.get(1);

            assertEquals(2, path.statements().size());
            assertEquals("for(inti=0;i<10;i++)a++;", getStatementFlatten(path, 0));
            assertEquals("return a + b;", getStatement(path, 1));

            assertEquals(List.of(true), path.negateIfs());

            assertEquals(2, path.methodArgs().size());
        }
    }

    @Test
    void generateControlFlowPathsForWithNoCondition() {
        ControlFlowPathGenerator pg = new ControlFlowPathGenerator(code, "forWithNoCondition");

        List<ControlFlowPath> allPaths = pg.generateControlFlowPaths();
        sortControlFlowPaths(allPaths);

        assertEquals(1, allPaths.size());

        {
            ControlFlowPath path = allPaths.getFirst();

            assertEquals(3, path.statements().size());
            assertEquals("for(inti=0;;i++){a++;b++;}", getStatementFlatten(path, 0));
            assertEquals("a++;", getStatement(path, 1));
            assertEquals("b++;", getStatement(path, 2));

            assertEquals(List.of(), path.negateIfs());

            assertEquals(2, path.methodArgs().size());
        }
    }

    @Test
    void generateControlFlowPathsSimpleWhile() {
        ControlFlowPathGenerator pg = new ControlFlowPathGenerator(code, "simpleWhile");

        List<ControlFlowPath> allPaths = pg.generateControlFlowPaths();
        sortControlFlowPaths(allPaths);

        assertEquals(2, allPaths.size());

        {
            ControlFlowPath path = allPaths.getFirst();

            assertEquals(4, path.statements().size());
            assertEquals("while(a<10){a++;b=b*2;}", getStatementFlatten(path, 0));
            assertEquals("a++;", getStatement(path, 1));
            assertEquals("b = b * 2;", getStatement(path, 2));
            assertEquals("return a + b;", getStatement(path, 3));

            assertEquals(List.of(false), path.negateIfs());

            assertEquals(2, path.methodArgs().size());
        }

        {
            ControlFlowPath path = allPaths.get(1);

            assertEquals(2, path.statements().size());
            assertEquals("while(a<10){a++;b=b*2;}", getStatementFlatten(path, 0));
            assertEquals("return a + b;", getStatement(path, 1));

            assertEquals(List.of(true), path.negateIfs());

            assertEquals(2, path.methodArgs().size());
        }
    }

    @Test
    void generateControlFlowPathsMultipleWhile() {
        ControlFlowPathGenerator pg = new ControlFlowPathGenerator(code, "multipleWhile");

        List<ControlFlowPath> allPaths = pg.generateControlFlowPaths();
        sortControlFlowPaths(allPaths);

        assertEquals(4, allPaths.size());

        {
            ControlFlowPath path = allPaths.getFirst();

            assertEquals(7, path.statements().size());
            assertEquals("while(a<10){a++;b=b*2;}", getStatementFlatten(path, 0));
            assertEquals("a++;", getStatement(path, 1));
            assertEquals("b = b * 2;", getStatement(path, 2));
            assertEquals("while(b>0){a--;b=b-5;}", getStatementFlatten(path, 3));
            assertEquals("a--;", getStatement(path, 4));
            assertEquals("b = b - 5;", getStatement(path, 5));
            assertEquals("return a + b;", getStatement(path, 6));

            assertEquals(List.of(false, false), path.negateIfs());

            assertEquals(2, path.methodArgs().size());
        }

        {
            ControlFlowPath path = allPaths.get(1);

            assertEquals(5, path.statements().size());
            assertEquals("while(a<10){a++;b=b*2;}", getStatementFlatten(path, 0));
            assertEquals("a++;", getStatement(path, 1));
            assertEquals("b = b * 2;", getStatement(path, 2));
            assertEquals("while(b>0){a--;b=b-5;}", getStatementFlatten(path, 3));
            assertEquals("return a + b;", getStatement(path, 4));

            assertEquals(List.of(false, true), path.negateIfs());

            assertEquals(2, path.methodArgs().size());
        }

        {
            ControlFlowPath path = allPaths.get(2);

            assertEquals(5, path.statements().size());
            assertEquals("while(a<10){a++;b=b*2;}", getStatementFlatten(path, 0));
            assertEquals("while(b>0){a--;b=b-5;}", getStatementFlatten(path, 1));
            assertEquals("a--;", getStatement(path, 2));
            assertEquals("b = b - 5;", getStatement(path, 3));
            assertEquals("return a + b;", getStatement(path, 4));

            assertEquals(List.of(true, false), path.negateIfs());

            assertEquals(2, path.methodArgs().size());
        }

        {
            ControlFlowPath path = allPaths.get(3);

            assertEquals(3, path.statements().size());
            assertEquals("while(a<10){a++;b=b*2;}", getStatementFlatten(path, 0));
            assertEquals("while(b>0){a--;b=b-5;}", getStatementFlatten(path, 1));
            assertEquals("return a + b;", getStatement(path, 2));

            assertEquals(List.of(true, true), path.negateIfs());

            assertEquals(2, path.methodArgs().size());
        }
    }

    @Test
    void generateControlFlowPathsWhileWithBreak() {
        ControlFlowPathGenerator pg = new ControlFlowPathGenerator(code, "whileWithBreak");

        List<ControlFlowPath> allPaths = pg.generateControlFlowPaths();
        sortControlFlowPaths(allPaths);

        assertEquals(2, allPaths.size());

        {
            ControlFlowPath path = allPaths.getFirst();

            assertEquals(4, path.statements().size());
            assertEquals("while(a<10){a++;break;}", getStatementFlatten(path, 0));
            assertEquals("a++;", getStatement(path, 1));
            assertEquals("break;", getStatement(path, 2));
            assertEquals("return a + b;", getStatement(path, 3));

            assertEquals(List.of(false), path.negateIfs());

            assertEquals(2, path.methodArgs().size());
        }

        {
            ControlFlowPath path = allPaths.get(1);

            assertEquals(2, path.statements().size());
            assertEquals("while(a<10){a++;break;}", getStatementFlatten(path, 0));
            assertEquals("return a + b;", getStatement(path, 1));

            assertEquals(List.of(true), path.negateIfs());

            assertEquals(2, path.methodArgs().size());
        }
    }

    @Test
    void generateControlFlowPathsWhileWithContinue() {
        ControlFlowPathGenerator pg = new ControlFlowPathGenerator(code, "whileWithContinue");

        List<ControlFlowPath> allPaths = pg.generateControlFlowPaths();
        sortControlFlowPaths(allPaths);

        assertEquals(3, allPaths.size());

        {
            ControlFlowPath path = allPaths.getFirst();

            assertEquals(2, path.statements().size());
            assertEquals("while(a<10){if(a%2==0){a++;continue;}b++;}", getStatementFlatten(path, 0));
            assertEquals("return a + b;", getStatement(path, 1));

            assertEquals(List.of(true), path.negateIfs());

            assertEquals(2, path.methodArgs().size());
        }

        {
            ControlFlowPath path = allPaths.get(1);

            assertEquals(5, path.statements().size());
            assertEquals("while(a<10){if(a%2==0){a++;continue;}b++;}", getStatementFlatten(path, 0));
            assertEquals("if(a%2==0){a++;continue;}", getStatementFlatten(path, 1));
            assertEquals("a++;", getStatement(path, 2));
            assertEquals("continue;", getStatement(path, 3));
            assertEquals("return a + b;", getStatement(path, 4));

            assertEquals(List.of(false, false), path.negateIfs());

            assertEquals(2, path.methodArgs().size());
        }

        {
            ControlFlowPath path = allPaths.get(2);

            assertEquals(4, path.statements().size());
            assertEquals("while(a<10){if(a%2==0){a++;continue;}b++;}", getStatementFlatten(path, 0));
            assertEquals("if(a%2==0){a++;continue;}", getStatementFlatten(path, 1));
            assertEquals("b++;", getStatement(path, 2));
            assertEquals("return a + b;", getStatement(path, 3));

            assertEquals(List.of(false, true), path.negateIfs());

            assertEquals(2, path.methodArgs().size());
        }
    }

    @Test
    void generateControlFlowPathsNestedWhiles() {
        ControlFlowPathGenerator pg = new ControlFlowPathGenerator(code, "nestedWhiles");

        List<ControlFlowPath> allPaths = pg.generateControlFlowPaths();
        sortControlFlowPaths(allPaths);

        assertEquals(3, allPaths.size());

        {
            ControlFlowPath path = allPaths.getFirst();

            assertEquals(2, path.statements().size());
            assertEquals("while(a<10){while(b>10){a++;b--;}}", getStatementFlatten(path, 0));
            assertEquals("return a + b;", getStatement(path, 1));

            assertEquals(List.of(true), path.negateIfs());

            assertEquals(2, path.methodArgs().size());
        }

        {
            ControlFlowPath path = allPaths.get(1);

            assertEquals(5, path.statements().size());
            assertEquals("while(a<10){while(b>10){a++;b--;}}", getStatementFlatten(path, 0));
            assertEquals("while(b>10){a++;b--;}", getStatementFlatten(path, 1));
            assertEquals("a++;", getStatement(path, 2));
            assertEquals("b--;", getStatement(path, 3));
            assertEquals("return a + b;", getStatement(path, 4));

            assertEquals(List.of(false, false), path.negateIfs());

            assertEquals(2, path.methodArgs().size());
        }

        {
            ControlFlowPath path = allPaths.get(2);

            assertEquals(3, path.statements().size());
            assertEquals("while(a<10){while(b>10){a++;b--;}}", getStatementFlatten(path, 0));
            assertEquals("while(b>10){a++;b--;}", getStatementFlatten(path, 1));
            assertEquals("return a + b;", getStatement(path, 2));

            assertEquals(List.of(false, true), path.negateIfs());

            assertEquals(2, path.methodArgs().size());
        }
    }

    @Test
    void generateControlFlowPathsWhileWithSingleStatement() {
        ControlFlowPathGenerator pg = new ControlFlowPathGenerator(code, "whileWithSingleStatement");

        List<ControlFlowPath> allPaths = pg.generateControlFlowPaths();
        sortControlFlowPaths(allPaths);

        assertEquals(2, allPaths.size());

        {
            ControlFlowPath path = allPaths.getFirst();

            assertEquals(3, path.statements().size());
            assertEquals("while(a<10)a++;", getStatementFlatten(path, 0));
            assertEquals("a++;", getStatement(path, 1));
            assertEquals("return a + b;", getStatement(path, 2));

            assertEquals(List.of(false), path.negateIfs());

            assertEquals(2, path.methodArgs().size());
        }

        {
            ControlFlowPath path = allPaths.get(1);

            assertEquals(2, path.statements().size());
            assertEquals("while(a<10)a++;", getStatementFlatten(path, 0));
            assertEquals("return a + b;", getStatement(path, 1));

            assertEquals(List.of(true), path.negateIfs());

            assertEquals(2, path.methodArgs().size());
        }
    }

    @Test
    void generateControlFlowPathsForWithMultipleStatements() {
        ControlFlowPathGenerator pg = new ControlFlowPathGenerator(code, "forWithMultipleStatements");

        List<ControlFlowPath> allPaths = pg.generateControlFlowPaths();
        sortControlFlowPaths(allPaths);

        assertEquals(4, allPaths.size());

        {
            ControlFlowPath path = allPaths.getFirst();

            assertEquals(List.of(false, false), path.negateIfs());

            assertEquals(5, path.statements().size());
            assertEquals("int k = 0;", getStatement(path, 0));
            assertEquals("for(inti=0;i<b;i++,k++){a=k;}", getStatementFlatten(path, 1));
            assertEquals("a = k;", getStatement(path, 2));
            assertEquals("if(a>0){return1;}", getStatementFlatten(path, 3));
            assertEquals("return 1;", getStatement(path, 4));

            assertEquals(2, path.methodArgs().size());
        }

        {
            ControlFlowPath path = allPaths.get(1);

            assertEquals(List.of(false, true), path.negateIfs());

            assertEquals(5, path.statements().size());
            assertEquals("int k = 0;", getStatement(path, 0));
            assertEquals("for(inti=0;i<b;i++,k++){a=k;}", getStatementFlatten(path, 1));
            assertEquals("a = k;", getStatement(path, 2));
            assertEquals("if(a>0){return1;}", getStatementFlatten(path, 3));
            assertEquals("return a + b;", getStatement(path, 4));

            assertEquals(2, path.methodArgs().size());
        }

        {
            ControlFlowPath path = allPaths.get(2);

            assertEquals(List.of(true, false), path.negateIfs());

            assertEquals(4, path.statements().size());
            assertEquals("int k = 0;", getStatement(path, 0));
            assertEquals("for(inti=0;i<b;i++,k++){a=k;}", getStatementFlatten(path, 1));
            assertEquals("if(a>0){return1;}", getStatementFlatten(path, 2));
            assertEquals("return 1;", getStatement(path, 3));

            assertEquals(2, path.methodArgs().size());
        }

        {
            ControlFlowPath path = allPaths.get(3);

            assertEquals(List.of(true, true), path.negateIfs());

            assertEquals(4, path.statements().size());
            assertEquals("int k = 0;", getStatement(path, 0));
            assertEquals("for(inti=0;i<b;i++,k++){a=k;}", getStatementFlatten(path, 1));
            assertEquals("if(a>0){return1;}", getStatementFlatten(path, 2));
            assertEquals("return a + b;", getStatement(path, 3));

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