package visualization;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pathGeneration.ControlFlowPath;
import pathGeneration.ControlFlowPathGenerator;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class DotVisualizerLoopTest {
    private DotUtils dotUtils;

    private static String code = "";

    @BeforeAll
    static void beforeAll() throws IOException {
        code = Files.readString(Paths.get("tests/SampleCode.java"));
    }

    @BeforeEach
    void setUp() {
        dotUtils = new DotUtils();
    }

    @Test
    void visualizeSimpleFor() {
        ControlFlowPathGenerator pg = new ControlFlowPathGenerator(code, "simpleFor");
        List<ControlFlowPath> allPaths = dotUtils.getAllPaths(pg);
        assertEquals(2, allPaths.size());

        {
            String dot = dotUtils.getDotGraph(allPaths, 0);
            assertEquals("""
                            diamond_1[shape=diamond label="for (int i = 0; i < 10; i++)" taken=Yes]
                            rectangle_1[shape=rectangle label="a++"]
                            rectangle_2[shape=rectangle label="b++"]
                            rectangle_3[shape=rectangle label="return a + b"]
                            diamond_1 -> rectangle_1[label="  Yes"]
                            rectangle_1 -> rectangle_2
                            rectangle_2 -> rectangle_3
                            """,
                    dot
            );
        }

        {
            String dot = dotUtils.getDotGraph(allPaths, 1);
            assertEquals("\n", dot);
        }
    }

    @Test
    void visualizeMultipleFor() {
        ControlFlowPathGenerator pg = new ControlFlowPathGenerator(code, "multipleFor");
        List<ControlFlowPath> allPaths = dotUtils.getAllPaths(pg);
        assertEquals(4, allPaths.size());

        {
            String dot = dotUtils.getDotGraph(allPaths, 0);
            assertEquals("""
                            diamond_1[shape=diamond label="for (; a < 10; a++)" taken=Yes]
                            rectangle_1[shape=rectangle label="b--"]
                            diamond_2[shape=diamond label="for (int j = 0; j < 10; j++)" taken=Yes]
                            rectangle_2[shape=rectangle label="b++"]
                            rectangle_3[shape=rectangle label="return a + b"]
                            diamond_1 -> rectangle_1[label="  Yes"]
                            rectangle_1 -> diamond_2
                            diamond_2 -> rectangle_2[label="  Yes"]
                            rectangle_2 -> rectangle_3
                            """,
                    dot
            );
        }

        {
            String dot = dotUtils.getDotGraph(allPaths, 1);
            assertEquals("\n", dot);
        }

        {
            String dot = dotUtils.getDotGraph(allPaths, 2);
            assertEquals("""
                    diamond_1[shape=diamond label="for (; a < 10; a++)" taken=No]
                    diamond_2[shape=diamond label="for (int j = 0; j < 10; j++)" taken=Yes]
                    rectangle_1[shape=rectangle label="b++"]
                    rectangle_2[shape=rectangle label="return a + b"]
                    diamond_1 -> diamond_2[label="  No"]
                    diamond_2 -> rectangle_1[label="  Yes"]
                    rectangle_1 -> rectangle_2
                    """, dot);
        }

        {
            String dot = dotUtils.getDotGraph(allPaths, 3);
            assertEquals("\n", dot);
        }
    }

    @Test
    void visualizeForWithBreak() {
        ControlFlowPathGenerator pg = new ControlFlowPathGenerator(code, "forWithBreak");
        List<ControlFlowPath> allPaths = dotUtils.getAllPaths(pg);
        assertEquals(2, allPaths.size());

        {
            String dot = dotUtils.getDotGraph(allPaths, 0);
            assertEquals("""
                    diamond_1[shape=diamond label="for (a = 0; a < 10; a++)" taken=Yes]
                    rectangle_1[shape=rectangle label="b++"]
                    rectangle_2[shape=rectangle label="return a + b"]
                    diamond_1 -> rectangle_1[label="  Yes"]
                    rectangle_1 -> rectangle_2
                    """, dot);
        }

        {
            String dot = dotUtils.getDotGraph(allPaths, 1);
            assertEquals("\n", dot);
        }
    }

    @Test
    void visualizeForWithContinue() {
        ControlFlowPathGenerator pg = new ControlFlowPathGenerator(code, "forWithContinue");
        List<ControlFlowPath> allPaths = dotUtils.getAllPaths(pg);
        assertEquals(3, allPaths.size());

        {
            String dot = dotUtils.getDotGraph(allPaths, 0);
            assertEquals("\n", dot);
        }

        {
            String dot = dotUtils.getDotGraph(allPaths, 1);
            assertEquals("\n", dot);
        }

        {
            String dot = dotUtils.getDotGraph(allPaths, 2);
            assertEquals("""
                    diamond_1[shape=diamond label="for (int i = 0; i < 10; i++)" taken=Yes]
                    diamond_2[shape=diamond label="i % 2 == 0" taken=No]
                    rectangle_1[shape=rectangle label="b++"]
                    rectangle_2[shape=rectangle label="return a + b"]
                    diamond_1 -> diamond_2[label="  Yes"]
                    diamond_2 -> rectangle_1[label="  No"]
                    rectangle_1 -> rectangle_2
                    """, dot);
        }
    }

    @Test
    void visualizeNestedFors() {
        ControlFlowPathGenerator pg = new ControlFlowPathGenerator(code, "nestedFors");
        List<ControlFlowPath> allPaths = dotUtils.getAllPaths(pg);
        assertEquals(3, allPaths.size());

        {
            String dot = dotUtils.getDotGraph(allPaths, 0);
            assertEquals("\n", dot);
        }

        {
            String dot = dotUtils.getDotGraph(allPaths, 1);
            assertEquals("""
                    diamond_1[shape=diamond label="for (int i = 0; i < 10; i++)" taken=Yes]
                    diamond_2[shape=diamond label="for (int j = i; j < 10; j++)" taken=Yes]
                    rectangle_1[shape=rectangle label="a++"]
                    rectangle_2[shape=rectangle label="return a + b"]
                    diamond_1 -> diamond_2[label="  Yes"]
                    diamond_2 -> rectangle_1[label="  Yes"]
                    rectangle_1 -> rectangle_2
                    """, dot);
        }

        {
            String dot = dotUtils.getDotGraph(allPaths, 2);
            assertEquals("\n", dot);
        }
    }

    @Test
    void visualizeForWithSingleStatement() {
        ControlFlowPathGenerator pg = new ControlFlowPathGenerator(code, "forWithSingleStatement");
        List<ControlFlowPath> allPaths = dotUtils.getAllPaths(pg);
        assertEquals(2, allPaths.size());

        {
            String dot = dotUtils.getDotGraph(allPaths, 0);
            assertEquals("""
                    diamond_1[shape=diamond label="for (int i = 0; i < 10; i++)" taken=Yes]
                    rectangle_1[shape=rectangle label="a++"]
                    rectangle_2[shape=rectangle label="return a + b"]
                    diamond_1 -> rectangle_1[label="  Yes"]
                    rectangle_1 -> rectangle_2
                    """, dot);
        }

        {
            String dot = dotUtils.getDotGraph(allPaths, 1);
            assertEquals("\n", dot);
        }
    }

    @Test
    void visualizeForWithNoCondition() {
        ControlFlowPathGenerator pg = new ControlFlowPathGenerator(code, "forWithNoCondition");
        List<ControlFlowPath> allPaths = dotUtils.getAllPaths(pg);
        assertEquals(1, allPaths.size());

        {
            String dot = dotUtils.getDotGraph(allPaths, 0);
            assertEquals("""
                    diamond_1[shape=diamond label="for (int i = 0; ; i++)" taken=Yes]
                    rectangle_1[shape=rectangle label="a++"]
                    rectangle_2[shape=rectangle label="b++"]
                    diamond_1 -> rectangle_1[label="  Yes"]
                    rectangle_1 -> rectangle_2
                    """, dot);
        }
    }

    @Test
    void visualizeSimpleWhile() {
        ControlFlowPathGenerator pg = new ControlFlowPathGenerator(code, "simpleWhile");
        List<ControlFlowPath> allPaths = dotUtils.getAllPaths(pg);
        assertEquals(2, allPaths.size());

        {
            String dot = dotUtils.getDotGraph(allPaths, 0);
            assertEquals("""
                    diamond_1[shape=diamond label="while a < 10" taken=Yes]
                    rectangle_1[shape=rectangle label="a++"]
                    rectangle_2[shape=rectangle label="b = b * 2"]
                    rectangle_3[shape=rectangle label="return a + b"]
                    diamond_1 -> rectangle_1[label="  Yes"]
                    rectangle_1 -> rectangle_2
                    rectangle_2 -> rectangle_3
                    """, dot);
        }

        {
            String dot = dotUtils.getDotGraph(allPaths, 1);
            assertEquals("""
                    diamond_1[shape=diamond label="while a < 10" taken=No]
                    rectangle_1[shape=rectangle label="return a + b"]
                    diamond_1 -> rectangle_1[label="  No"]
                    """, dot);
        }
    }

    @Test
    void visualizeMultipleWhile() {
        ControlFlowPathGenerator pg = new ControlFlowPathGenerator(code, "multipleWhile");
        List<ControlFlowPath> allPaths = dotUtils.getAllPaths(pg);
        assertEquals(4, allPaths.size());

        {
            String dot = dotUtils.getDotGraph(allPaths, 0);
            assertEquals("""
                    diamond_1[shape=diamond label="while a < 10" taken=Yes]
                    rectangle_1[shape=rectangle label="a++"]
                    rectangle_2[shape=rectangle label="b = b * 2"]
                    diamond_2[shape=diamond label="while b > 0" taken=Yes]
                    rectangle_3[shape=rectangle label="a--"]
                    rectangle_4[shape=rectangle label="b = b - 5"]
                    rectangle_5[shape=rectangle label="return a + b"]
                    diamond_1 -> rectangle_1[label="  Yes"]
                    rectangle_1 -> rectangle_2
                    rectangle_2 -> diamond_2
                    diamond_2 -> rectangle_3[label="  Yes"]
                    rectangle_3 -> rectangle_4
                    rectangle_4 -> rectangle_5
                    """, dot);
        }

        {
            String dot = dotUtils.getDotGraph(allPaths, 1);
            assertEquals("""
                    diamond_1[shape=diamond label="while a < 10" taken=Yes]
                    rectangle_1[shape=rectangle label="a++"]
                    rectangle_2[shape=rectangle label="b = b * 2"]
                    diamond_2[shape=diamond label="while b > 0" taken=No]
                    rectangle_3[shape=rectangle label="return a + b"]
                    diamond_1 -> rectangle_1[label="  Yes"]
                    rectangle_1 -> rectangle_2
                    rectangle_2 -> diamond_2
                    diamond_2 -> rectangle_3[label="  No"]
                    """, dot);
        }

        {
            String dot = dotUtils.getDotGraph(allPaths, 2);
            assertEquals("""
                    diamond_1[shape=diamond label="while a < 10" taken=No]
                    diamond_2[shape=diamond label="while b > 0" taken=Yes]
                    rectangle_1[shape=rectangle label="a--"]
                    rectangle_2[shape=rectangle label="b = b - 5"]
                    rectangle_3[shape=rectangle label="return a + b"]
                    diamond_1 -> diamond_2[label="  No"]
                    diamond_2 -> rectangle_1[label="  Yes"]
                    rectangle_1 -> rectangle_2
                    rectangle_2 -> rectangle_3
                    """, dot);
        }

        {
            String dot = dotUtils.getDotGraph(allPaths, 3);
            assertEquals("""
                    diamond_1[shape=diamond label="while a < 10" taken=No]
                    diamond_2[shape=diamond label="while b > 0" taken=No]
                    rectangle_1[shape=rectangle label="return a + b"]
                    diamond_1 -> diamond_2[label="  No"]
                    diamond_2 -> rectangle_1[label="  No"]
                    """, dot);
        }
    }

    @Test
    void visualizeWhileWithBreak() {
        ControlFlowPathGenerator pg = new ControlFlowPathGenerator(code, "whileWithBreak");
        List<ControlFlowPath> allPaths = dotUtils.getAllPaths(pg);
        assertEquals(2, allPaths.size());

        {
            String dot = dotUtils.getDotGraph(allPaths, 0);
            assertEquals("""
                    diamond_1[shape=diamond label="while a < 10" taken=Yes]
                    rectangle_1[shape=rectangle label="a++"]
                    rectangle_2[shape=rectangle label="return a + b"]
                    diamond_1 -> rectangle_1[label="  Yes"]
                    rectangle_1 -> rectangle_2
                    """, dot);
        }

        {
            String dot = dotUtils.getDotGraph(allPaths, 1);
            assertEquals("""
                    diamond_1[shape=diamond label="while a < 10" taken=No]
                    rectangle_1[shape=rectangle label="return a + b"]
                    diamond_1 -> rectangle_1[label="  No"]
                    """, dot);
        }
    }

    @Test
    void visualizeWhileWithContinue() {
        ControlFlowPathGenerator pg = new ControlFlowPathGenerator(code, "whileWithContinue");
        List<ControlFlowPath> allPaths = dotUtils.getAllPaths(pg);
        assertEquals(3, allPaths.size());

        {
            String dot = dotUtils.getDotGraph(allPaths, 0);
            assertEquals("""
                    diamond_1[shape=diamond label="while a < 10" taken=No]
                    rectangle_1[shape=rectangle label="return a + b"]
                    diamond_1 -> rectangle_1[label="  No"]
                    """, dot);
        }

        {
            String dot = dotUtils.getDotGraph(allPaths, 1);
            assertEquals("""
                    diamond_1[shape=diamond label="while a < 10" taken=Yes]
                    diamond_2[shape=diamond label="a % 2 == 0" taken=Yes]
                    rectangle_1[shape=rectangle label="a++"]
                    rectangle_2[shape=rectangle label="return a + b"]
                    diamond_1 -> diamond_2[label="  Yes"]
                    diamond_2 -> rectangle_1[label="  Yes"]
                    rectangle_1 -> rectangle_2
                    """, dot);
        }

        {
            String dot = dotUtils.getDotGraph(allPaths, 2);
            assertEquals("""
                    diamond_1[shape=diamond label="while a < 10" taken=Yes]
                    diamond_2[shape=diamond label="a % 2 == 0" taken=No]
                    rectangle_1[shape=rectangle label="b++"]
                    rectangle_2[shape=rectangle label="return a + b"]
                    diamond_1 -> diamond_2[label="  Yes"]
                    diamond_2 -> rectangle_1[label="  No"]
                    rectangle_1 -> rectangle_2
                    """, dot);
        }
    }

    @Test
    void visualizeNestedWhiles() {
        ControlFlowPathGenerator pg = new ControlFlowPathGenerator(code, "nestedWhiles");
        List<ControlFlowPath> allPaths = dotUtils.getAllPaths(pg);
        assertEquals(3, allPaths.size());

        {
            String dot = dotUtils.getDotGraph(allPaths, 0);
            assertEquals("""
                    diamond_1[shape=diamond label="while a < 10" taken=No]
                    rectangle_1[shape=rectangle label="return a + b"]
                    diamond_1 -> rectangle_1[label="  No"]
                    """, dot);
        }

        {
            String dot = dotUtils.getDotGraph(allPaths, 1);
            assertEquals("""
                    diamond_1[shape=diamond label="while a < 10" taken=Yes]
                    diamond_2[shape=diamond label="while b > 10" taken=Yes]
                    rectangle_1[shape=rectangle label="a++"]
                    rectangle_2[shape=rectangle label="b--"]
                    rectangle_3[shape=rectangle label="return a + b"]
                    diamond_1 -> diamond_2[label="  Yes"]
                    diamond_2 -> rectangle_1[label="  Yes"]
                    rectangle_1 -> rectangle_2
                    rectangle_2 -> rectangle_3
                    """, dot);
        }

        {
            String dot = dotUtils.getDotGraph(allPaths, 2);
            assertEquals("""
                    diamond_1[shape=diamond label="while a < 10" taken=Yes]
                    diamond_2[shape=diamond label="while b > 10" taken=No]
                    rectangle_1[shape=rectangle label="return a + b"]
                    diamond_1 -> diamond_2[label="  Yes"]
                    diamond_2 -> rectangle_1[label="  No"]
                    """, dot);
        }
    }

    @Test
    void visualizeWhileWithSingleStatement() {
        ControlFlowPathGenerator pg = new ControlFlowPathGenerator(code, "whileWithSingleStatement");
        List<ControlFlowPath> allPaths = dotUtils.getAllPaths(pg);
        assertEquals(2, allPaths.size());

        {
            String dot = dotUtils.getDotGraph(allPaths, 0);
            assertEquals("""
                    diamond_1[shape=diamond label="while a < 10" taken=Yes]
                    rectangle_1[shape=rectangle label="a++"]
                    rectangle_2[shape=rectangle label="return a + b"]
                    diamond_1 -> rectangle_1[label="  Yes"]
                    rectangle_1 -> rectangle_2
                    """, dot);
        }

        {
            String dot = dotUtils.getDotGraph(allPaths, 1);
            assertEquals("""
                    diamond_1[shape=diamond label="while a < 10" taken=No]
                    rectangle_1[shape=rectangle label="return a + b"]
                    diamond_1 -> rectangle_1[label="  No"]
                    """, dot);
        }
    }

    @Test
    void visualizeForWithMultipleStatements() {
        ControlFlowPathGenerator pg = new ControlFlowPathGenerator(code, "forWithMultipleStatements");
        List<ControlFlowPath> allPaths = dotUtils.getAllPaths(pg);
        assertEquals(4, allPaths.size());

        {
            String dot = dotUtils.getDotGraph(allPaths, 0);
            assertEquals("""
                    rectangle_1[shape=rectangle label="int k = 0"]
                    diamond_1[shape=diamond label="for (int i = 0; i < b; i++, k++)" taken=Yes]
                    rectangle_2[shape=rectangle label="a = k"]
                    diamond_2[shape=diamond label="a > 0" taken=Yes]
                    rectangle_3[shape=rectangle label="return 1"]
                    rectangle_1 -> diamond_1
                    diamond_1 -> rectangle_2[label="  Yes"]
                    rectangle_2 -> diamond_2
                    diamond_2 -> rectangle_3[label="  Yes"]
                    """, dot);
        }

        {
            String dot = dotUtils.getDotGraph(allPaths, 1);
            assertEquals("\n", dot);
        }

        {
            String dot = dotUtils.getDotGraph(allPaths, 2);
            assertEquals("""
                    rectangle_1[shape=rectangle label="int k = 0"]
                    diamond_1[shape=diamond label="for (int i = 0; i < b; i++, k++)" taken=No]
                    diamond_2[shape=diamond label="a > 0" taken=Yes]
                    rectangle_2[shape=rectangle label="return 1"]
                    rectangle_1 -> diamond_1
                    diamond_1 -> diamond_2[label="  No"]
                    diamond_2 -> rectangle_2[label="  Yes"]
                    """, dot);
        }

        {
            String dot = dotUtils.getDotGraph(allPaths, 3);
            assertEquals("""
                    rectangle_1[shape=rectangle label="int k = 0"]
                    diamond_1[shape=diamond label="for (int i = 0; i < b; i++, k++)" taken=No]
                    diamond_2[shape=diamond label="a > 0" taken=No]
                    rectangle_2[shape=rectangle label="return a + b"]
                    rectangle_1 -> diamond_1
                    diamond_1 -> diamond_2[label="  No"]
                    diamond_2 -> rectangle_2[label="  No"]
                    """, dot);
        }
    }

}
