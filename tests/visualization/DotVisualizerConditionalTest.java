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

class DotVisualizerConditionalTest {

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
    void visualizeConditionalAdd() {
        ControlFlowPathGenerator pg = new ControlFlowPathGenerator(code, "conditionalAdd");
        List<ControlFlowPath> allPaths = dotUtils.getAllPaths(pg);

        assertEquals(2, allPaths.size());

        {
            String dot = dotUtils.getDotGraph(allPaths, 0);
            assertEquals("""
                            diamond_1[shape=diamond label="a > 10" taken=Yes]
                            rectangle_1[shape=rectangle label="return a + b"]
                            diamond_1 -> rectangle_1[label="  Yes"]
                            """,
                    dot
            );
        }

        {
            String dot = dotUtils.getDotGraph(allPaths, 1);
            assertEquals("""
                            diamond_1[shape=diamond label="a > 10" taken=No]
                            rectangle_1[shape=rectangle label="return 0"]
                            diamond_1 -> rectangle_1[label="  No"]
                            """,
                    dot
            );
        }
    }

    @Test
    void visualizeFallthroughConditionalAdd() {
        ControlFlowPathGenerator pg = new ControlFlowPathGenerator(code, "fallthroughConditionalAdd");
        List<ControlFlowPath> allPaths = dotUtils.getAllPaths(pg);

        assertEquals(2, allPaths.size());

        {
            String dot = dotUtils.getDotGraph(allPaths, 0);
            assertEquals("""
                            diamond_1[shape=diamond label="x > 0" taken=Yes]
                            rectangle_1[shape=rectangle label="x = x + 1"]
                            rectangle_2[shape=rectangle label="return x"]
                            diamond_1 -> rectangle_1[label="  Yes"]
                            rectangle_1 -> rectangle_2
                            """,
                    dot
            );
        }

        {
            String dot = dotUtils.getDotGraph(allPaths, 1);
            assertEquals("""
                            diamond_1[shape=diamond label="x > 0" taken=No]
                            rectangle_1[shape=rectangle label="return x"]
                            diamond_1 -> rectangle_1[label="  No"]
                            """,
                    dot
            );
        }
    }

    @Test
    void visualizeMultipleConditionalAdd() {
        ControlFlowPathGenerator pg = new ControlFlowPathGenerator(code, "multipleConditionalAdd");
        List<ControlFlowPath> allPaths = dotUtils.getAllPaths(pg);

        assertEquals(4, allPaths.size());

        {
            String dot = dotUtils.getDotGraph(allPaths, 0);
            assertEquals("""
                            diamond_1[shape=diamond label="x > 0" taken=Yes]
                            rectangle_1[shape=rectangle label="x = x + 1"]
                            diamond_2[shape=diamond label="x > 10" taken=Yes]
                            rectangle_2[shape=rectangle label="x = x - 1"]
                            rectangle_3[shape=rectangle label="return x"]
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
            assertEquals("""
                            diamond_1[shape=diamond label="x > 0" taken=Yes]
                            rectangle_1[shape=rectangle label="x = x + 1"]
                            diamond_2[shape=diamond label="x > 10" taken=No]
                            rectangle_2[shape=rectangle label="return x"]
                            diamond_1 -> rectangle_1[label="  Yes"]
                            rectangle_1 -> diamond_2
                            diamond_2 -> rectangle_2[label="  No"]
                            """,
                    dot
            );
        }

        {
            String dot = dotUtils.getDotGraph(allPaths, 3);
            assertEquals("""
                            diamond_1[shape=diamond label="x > 0" taken=No]
                            diamond_2[shape=diamond label="x > 10" taken=No]
                            rectangle_1[shape=rectangle label="return x"]
                            diamond_1 -> diamond_2[label="  No"]
                            diamond_2 -> rectangle_1[label="  No"]
                            """,
                    dot
            );
        }
    }

    @Test
    void visualizeElseConditionalAdd() {
        ControlFlowPathGenerator pg = new ControlFlowPathGenerator(code, "elseConditionalAdd");
        List<ControlFlowPath> allPaths = dotUtils.getAllPaths(pg);

        assertEquals(2, allPaths.size());

        {
            String dot = dotUtils.getDotGraph(allPaths, 0);
            assertEquals("""
                            diamond_1[shape=diamond label="x > 0" taken=Yes]
                            rectangle_1[shape=rectangle label="x = x + 1"]
                            rectangle_2[shape=rectangle label="return x"]
                            diamond_1 -> rectangle_1[label="  Yes"]
                            rectangle_1 -> rectangle_2
                            """,
                    dot
            );
        }

        {
            String dot = dotUtils.getDotGraph(allPaths, 1);
            assertEquals("""
                            diamond_1[shape=diamond label="x > 0" taken=No]
                            rectangle_1[shape=rectangle label="x = x - 1"]
                            rectangle_2[shape=rectangle label="return x"]
                            diamond_1 -> rectangle_1[label="  No"]
                            rectangle_1 -> rectangle_2
                            """,
                    dot
            );
        }
    }

    @Test
    void visualizeElseIfConditionalAdd() {
        ControlFlowPathGenerator pg = new ControlFlowPathGenerator(code, "elseIfConditionalAdd");
        List<ControlFlowPath> allPaths = dotUtils.getAllPaths(pg);

        assertEquals(3, allPaths.size());

        {
            String dot = dotUtils.getDotGraph(allPaths, 0);
            assertEquals("""
                            diamond_1[shape=diamond label="x > 1" taken=Yes]
                            rectangle_1[shape=rectangle label="x = x + 1"]
                            rectangle_2[shape=rectangle label="return x"]
                            diamond_1 -> rectangle_1[label="  Yes"]
                            rectangle_1 -> rectangle_2
                            """,
                    dot
            );
        }

        {
            String dot = dotUtils.getDotGraph(allPaths, 1);
            assertEquals("""
                            diamond_1[shape=diamond label="x > 1" taken=No]
                            diamond_2[shape=diamond label="x < 1" taken=Yes]
                            rectangle_1[shape=rectangle label="x = x - 1"]
                            rectangle_2[shape=rectangle label="return x"]
                            diamond_1 -> diamond_2[label="  No"]
                            diamond_2 -> rectangle_1[label="  Yes"]
                            rectangle_1 -> rectangle_2
                            """,
                    dot
            );
        }

        {
            String dot = dotUtils.getDotGraph(allPaths, 2);
            assertEquals("""
                            diamond_1[shape=diamond label="x > 1" taken=No]
                            diamond_2[shape=diamond label="x < 1" taken=No]
                            rectangle_1[shape=rectangle label="x = x * 10"]
                            rectangle_2[shape=rectangle label="return x"]
                            diamond_1 -> diamond_2[label="  No"]
                            diamond_2 -> rectangle_1[label="  No"]
                            rectangle_1 -> rectangle_2
                            """,
                    dot
            );
        }
    }

    @Test
    void visualizeNestedConditionalAdd() {
        ControlFlowPathGenerator pg = new ControlFlowPathGenerator(code, "nestedConditionalAdd");
        List<ControlFlowPath> allPaths = dotUtils.getAllPaths(pg);

        assertEquals(3, allPaths.size());

        {
            String dot = dotUtils.getDotGraph(allPaths, 0);
            assertEquals("""
                            diamond_1[shape=diamond label="x > 0" taken=No]
                            rectangle_1[shape=rectangle label="return x"]
                            diamond_1 -> rectangle_1[label="  No"]
                            """,
                    dot
            );
        }

        {
            String dot = dotUtils.getDotGraph(allPaths, 1);
            assertEquals("""
                            diamond_1[shape=diamond label="x > 0" taken=Yes]
                            diamond_2[shape=diamond label="x < 10" taken=Yes]
                            rectangle_1[shape=rectangle label="x = x - 3"]
                            rectangle_2[shape=rectangle label="x = x + 1"]
                            rectangle_3[shape=rectangle label="return x"]
                            diamond_1 -> diamond_2[label="  Yes"]
                            diamond_2 -> rectangle_1[label="  Yes"]
                            rectangle_1 -> rectangle_2
                            rectangle_2 -> rectangle_3
                            """,
                    dot
            );
        }

        {
            String dot = dotUtils.getDotGraph(allPaths, 2);
            assertEquals("""
                            diamond_1[shape=diamond label="x > 0" taken=Yes]
                            diamond_2[shape=diamond label="x < 10" taken=No]
                            rectangle_1[shape=rectangle label="x = x + 1"]
                            rectangle_2[shape=rectangle label="return x"]
                            diamond_1 -> diamond_2[label="  Yes"]
                            diamond_2 -> rectangle_1[label="  No"]
                            rectangle_1 -> rectangle_2
                            """,
                    dot
            );
        }
    }

    @Test
    void visualizeNestedElseIfConditionalAdd() {
        ControlFlowPathGenerator pg = new ControlFlowPathGenerator(code, "nestedElseIfConditionalAdd");
        List<ControlFlowPath> allPaths = dotUtils.getAllPaths(pg);

        assertEquals(4, allPaths.size());

        {
            String dot = dotUtils.getDotGraph(allPaths, 0);
            assertEquals("""
                            diamond_1[shape=diamond label="x > 0" taken=No]
                            rectangle_1[shape=rectangle label="return x"]
                            diamond_1 -> rectangle_1[label="  No"]
                            """,
                    dot
            );
        }

        {
            String dot = dotUtils.getDotGraph(allPaths, 1);
            assertEquals("""
                            diamond_1[shape=diamond label="x > 0" taken=Yes]
                            diamond_2[shape=diamond label="x > 100" taken=Yes]
                            rectangle_1[shape=rectangle label="x = x - 3"]
                            rectangle_2[shape=rectangle label="x = x + 1"]
                            rectangle_3[shape=rectangle label="return x"]
                            diamond_1 -> diamond_2[label="  Yes"]
                            diamond_2 -> rectangle_1[label="  Yes"]
                            rectangle_1 -> rectangle_2
                            rectangle_2 -> rectangle_3
                            """,
                    dot
            );
        }

        {
            String dot = dotUtils.getDotGraph(allPaths, 2);
            assertEquals("""
                            diamond_1[shape=diamond label="x > 0" taken=Yes]
                            diamond_2[shape=diamond label="x > 100" taken=No]
                            diamond_3[shape=diamond label="x < 30" taken=Yes]
                            rectangle_1[shape=rectangle label="x = x * 7"]
                            rectangle_2[shape=rectangle label="x = x + 1"]
                            rectangle_3[shape=rectangle label="return x"]
                            diamond_1 -> diamond_2[label="  Yes"]
                            diamond_2 -> diamond_3[label="  No"]
                            diamond_3 -> rectangle_1[label="  Yes"]
                            rectangle_1 -> rectangle_2
                            rectangle_2 -> rectangle_3
                            """,
                    dot
            );
        }
    }

}