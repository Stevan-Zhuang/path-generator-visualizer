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

class DotVisualizerCombinedTest {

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
    void visualizeCombinedIfSwitchOuter() {
        ControlFlowPathGenerator pg = new ControlFlowPathGenerator(code, "combinedIfSwitchOuter");
        List<ControlFlowPath> allPaths = dotUtils.getAllPaths(pg);

        assertEquals(4, allPaths.size());

        {
            String dot = dotUtils.getDotGraph(allPaths, 0);
            assertEquals("\n", dot);
        }

        {
            String dot = dotUtils.getDotGraph(allPaths, 1);
            assertEquals("""
                            diamond_1[shape=diamond label="a > 10" taken=Yes]
                            rectangle_1[shape=rectangle label="a = a + 10"]
                            rectangle_2[shape=rectangle label="switch a"]
                            diamond_2[shape=diamond label="default" taken=Yes]
                            rectangle_3[shape=rectangle label="return 1"]
                            diamond_1 -> rectangle_1[label="  Yes"]
                            rectangle_1 -> rectangle_2
                            rectangle_2 -> diamond_2
                            diamond_2 -> rectangle_3[label="  Yes"]
                            """,
                    dot
            );
        }

        {
            String dot = dotUtils.getDotGraph(allPaths, 2);
            assertEquals("""
                            diamond_1[shape=diamond label="a > 10" taken=No]
                            rectangle_1[shape=rectangle label="switch a"]
                            diamond_2[shape=diamond label="case 10" taken=Yes]
                            rectangle_2[shape=rectangle label="return 0"]
                            diamond_1 -> rectangle_1[label="  No"]
                            rectangle_1 -> diamond_2
                            diamond_2 -> rectangle_2[label="  Yes"]
                            """,
                    dot
            );
        }

        {
            String dot = dotUtils.getDotGraph(allPaths, 3);
            assertEquals("""
                            diamond_1[shape=diamond label="a > 10" taken=No]
                            rectangle_1[shape=rectangle label="switch a"]
                            diamond_2[shape=diamond label="default" taken=Yes]
                            rectangle_2[shape=rectangle label="return 1"]
                            diamond_1 -> rectangle_1[label="  No"]
                            rectangle_1 -> diamond_2
                            diamond_2 -> rectangle_2[label="  Yes"]
                            """,
                    dot
            );
        }

    }

    @Test
    void visualizeCombinedIfSwitchNested() {
        ControlFlowPathGenerator pg = new ControlFlowPathGenerator(code, "combinedIfSwitchNested");
        List<ControlFlowPath> allPaths = dotUtils.getAllPaths(pg);

        assertEquals(4, allPaths.size());

        {
            String dot = dotUtils.getDotGraph(allPaths, 0);
            assertEquals("""
                            diamond_1[shape=diamond label="a > 10" taken=No]
                            rectangle_1[shape=rectangle label="return a"]
                            diamond_1 -> rectangle_1[label="  No"]
                            """,
                    dot
            );
        }

        {
            String dot = dotUtils.getDotGraph(allPaths, 1);
            assertEquals("""
                            diamond_1[shape=diamond label="a > 10" taken=Yes]
                            rectangle_1[shape=rectangle label="switch a"]
                            diamond_2[shape=diamond label="case 11" taken=Yes]
                            rectangle_2[shape=rectangle label="a = a + 11"]
                            rectangle_3[shape=rectangle label="a = 12"]
                            rectangle_4[shape=rectangle label="int k = 0"]
                            rectangle_5[shape=rectangle label="return a"]
                            diamond_1 -> rectangle_1[label="  Yes"]
                            rectangle_1 -> diamond_2
                            diamond_2 -> rectangle_2[label="  Yes"]
                            rectangle_2 -> rectangle_3
                            rectangle_3 -> rectangle_4
                            rectangle_4 -> rectangle_5
                            """,
                    dot
            );
        }

        {
            String dot = dotUtils.getDotGraph(allPaths, 2);
            assertEquals("""
                            diamond_1[shape=diamond label="a > 10" taken=Yes]
                            rectangle_1[shape=rectangle label="switch a"]
                            diamond_2[shape=diamond label="case 12" taken=Yes]
                            rectangle_2[shape=rectangle label="a = 12"]
                            rectangle_3[shape=rectangle label="int k = 0"]
                            rectangle_4[shape=rectangle label="return a"]
                            diamond_1 -> rectangle_1[label="  Yes"]
                            rectangle_1 -> diamond_2
                            diamond_2 -> rectangle_2[label="  Yes"]
                            rectangle_2 -> rectangle_3
                            rectangle_3 -> rectangle_4
                            """,
                    dot
            );
        }

        {
            String dot = dotUtils.getDotGraph(allPaths, 3);
            assertEquals("""
                            diamond_1[shape=diamond label="a > 10" taken=Yes]
                            rectangle_1[shape=rectangle label="switch a"]
                            rectangle_2[shape=rectangle label="int k = 0"]
                            rectangle_3[shape=rectangle label="return a"]
                            diamond_1 -> rectangle_1[label="  Yes"]
                            rectangle_1 -> rectangle_2
                            rectangle_2 -> rectangle_3
                            """,
                    dot
            );
        }

    }

    @Test
    void visualizeCombinedSwitchIfNested() {
        ControlFlowPathGenerator pg = new ControlFlowPathGenerator(code, "combinedSwitchIfNested");
        List<ControlFlowPath> allPaths = dotUtils.getAllPaths(pg);

        assertEquals(7, allPaths.size());

        {
            String dot = dotUtils.getDotGraph(allPaths, 0);
            assertEquals("""
                            rectangle_1[shape=rectangle label="switch a"]
                            diamond_1[shape=diamond label="case 10" taken=Yes]
                            diamond_2[shape=diamond label="b > 10" taken=Yes]
                            rectangle_2[shape=rectangle label="return a + b"]
                            rectangle_1 -> diamond_1
                            diamond_1 -> diamond_2[label="  Yes"]
                            diamond_2 -> rectangle_2[label="  Yes"]
                            """,
                    dot
            );
        }

        {
            String dot = dotUtils.getDotGraph(allPaths, 1);
            assertEquals("""
                            rectangle_1[shape=rectangle label="switch a"]
                            diamond_1[shape=diamond label="case 1" taken=Yes]
                            diamond_2[shape=diamond label="b == 0" taken=Yes]
                            rectangle_2[shape=rectangle label="return a"]
                            rectangle_1 -> diamond_1
                            diamond_1 -> diamond_2[label="  Yes"]
                            diamond_2 -> rectangle_2[label="  Yes"]
                            """,
                    dot
            );
        }

        {
            String dot = dotUtils.getDotGraph(allPaths, 2);
            assertEquals("""
                            rectangle_1[shape=rectangle label="switch a"]
                            diamond_1[shape=diamond label="case 1" taken=Yes]
                            diamond_2[shape=diamond label="b == 0" taken=No]
                            rectangle_2[shape=rectangle label="return -2"]
                            rectangle_1 -> diamond_1
                            diamond_1 -> diamond_2[label="  Yes"]
                            diamond_2 -> rectangle_2[label="  No"]
                            """,
                    dot
            );
        }

        {
            String dot = dotUtils.getDotGraph(allPaths, 3);
            assertEquals("""
                            rectangle_1[shape=rectangle label="switch a"]
                            diamond_1[shape=diamond label="default" taken=Yes]
                            diamond_2[shape=diamond label="a + b > 0" taken=Yes]
                            rectangle_2[shape=rectangle label="return 42"]
                            rectangle_1 -> diamond_1
                            diamond_1 -> diamond_2[label="  Yes"]
                            diamond_2 -> rectangle_2[label="  Yes"]
                            """,
                    dot
            );
        }

        {
            String dot = dotUtils.getDotGraph(allPaths, 4);
            assertEquals("""
                            rectangle_1[shape=rectangle label="switch a"]
                            diamond_1[shape=diamond label="default" taken=Yes]
                            diamond_2[shape=diamond label="a + b > 0" taken=No]
                            rectangle_2[shape=rectangle label="return 0"]
                            rectangle_1 -> diamond_1
                            diamond_1 -> diamond_2[label="  Yes"]
                            diamond_2 -> rectangle_2[label="  No"]
                            """,
                    dot
            );
        }

        {
            String dot = dotUtils.getDotGraph(allPaths, 5);
            assertEquals("""
                            rectangle_1[shape=rectangle label="switch a"]
                            diamond_1[shape=diamond label="case 10" taken=Yes]
                            diamond_2[shape=diamond label="b > 10" taken=No]
                            diamond_3[shape=diamond label="b < 0" taken=Yes]
                            rectangle_2[shape=rectangle label="return a - b"]
                            rectangle_1 -> diamond_1
                            diamond_1 -> diamond_2[label="  Yes"]
                            diamond_2 -> diamond_3[label="  No"]
                            diamond_3 -> rectangle_2[label="  Yes"]
                            """,
                    dot
            );
        }

        {
            String dot = dotUtils.getDotGraph(allPaths, 6);
            assertEquals("""
                            rectangle_1[shape=rectangle label="switch a"]
                            diamond_1[shape=diamond label="case 10" taken=Yes]
                            diamond_2[shape=diamond label="b > 10" taken=No]
                            diamond_3[shape=diamond label="b < 0" taken=No]
                            rectangle_2[shape=rectangle label="return -1"]
                            rectangle_1 -> diamond_1
                            diamond_1 -> diamond_2[label="  Yes"]
                            diamond_2 -> diamond_3[label="  No"]
                            diamond_3 -> rectangle_2[label="  No"]
                            """,
                    dot
            );
        }

    }
}