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

class DotVisualizerSwitchTest {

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
    void visualizeSimpleSwitch() {
        ControlFlowPathGenerator pg = new ControlFlowPathGenerator(code, "simpleSwitch");
        List<ControlFlowPath> allPaths = dotUtils.getAllPaths(pg);

        assertEquals(4, allPaths.size());

        {
            String dot = dotUtils.getDotGraph(allPaths, 0);
            assertEquals("""
                            rectangle_1[shape=rectangle label="switch a"]
                            diamond_1[shape=diamond label="case 1" taken=Yes]
                            rectangle_2[shape=rectangle label="return b"]
                            rectangle_1 -> diamond_1
                            diamond_1 -> rectangle_2[label="  Yes"]
                            """,
                    dot
            );
        }

        {
            String dot = dotUtils.getDotGraph(allPaths, 1);
            assertEquals("""
                            rectangle_1[shape=rectangle label="switch a"]
                            diamond_1[shape=diamond label="case 2" taken=Yes]
                            rectangle_2[shape=rectangle label="return c"]
                            rectangle_1 -> diamond_1
                            diamond_1 -> rectangle_2[label="  Yes"]
                            """,
                    dot
            );
        }

        {
            String dot = dotUtils.getDotGraph(allPaths, 2);
            assertEquals("""
                            rectangle_1[shape=rectangle label="switch a"]
                            diamond_1[shape=diamond label="case 3" taken=Yes]
                            rectangle_2[shape=rectangle label="return b + c"]
                            rectangle_1 -> diamond_1
                            diamond_1 -> rectangle_2[label="  Yes"]
                            """,
                    dot
            );
        }

        {
            String dot = dotUtils.getDotGraph(allPaths, 3);
            assertEquals("""
                            rectangle_1[shape=rectangle label="switch a"]
                            diamond_1[shape=diamond label="default" taken=Yes]
                            rectangle_2[shape=rectangle label="return a"]
                            rectangle_1 -> diamond_1
                            diamond_1 -> rectangle_2[label="  Yes"]
                            """,
                    dot
            );
        }
    }

    @Test
    void visualizeSwitchWithBreak() {
        ControlFlowPathGenerator pg = new ControlFlowPathGenerator(code, "switchWithBreak");
        List<ControlFlowPath> allPaths = dotUtils.getAllPaths(pg);

        assertEquals(3, allPaths.size());

        {
            String dot = dotUtils.getDotGraph(allPaths, 0);
            assertEquals("""
                            rectangle_1[shape=rectangle label="int i = 0"]
                            rectangle_2[shape=rectangle label="switch a"]
                            diamond_1[shape=diamond label="case 1" taken=Yes]
                            rectangle_3[shape=rectangle label="i = 1"]
                            rectangle_4[shape=rectangle label="return i"]
                            rectangle_1 -> rectangle_2
                            rectangle_2 -> diamond_1
                            diamond_1 -> rectangle_3[label="  Yes"]
                            rectangle_3 -> rectangle_4
                            """,
                    dot
            );
        }

        {
            String dot = dotUtils.getDotGraph(allPaths, 1);
            assertEquals("""
                            rectangle_1[shape=rectangle label="int i = 0"]
                            rectangle_2[shape=rectangle label="switch a"]
                            diamond_1[shape=diamond label="case 2" taken=Yes]
                            rectangle_3[shape=rectangle label="i = 2"]
                            rectangle_4[shape=rectangle label="return i"]
                            rectangle_1 -> rectangle_2
                            rectangle_2 -> diamond_1
                            diamond_1 -> rectangle_3[label="  Yes"]
                            rectangle_3 -> rectangle_4
                            """,
                    dot
            );
        }

        {
            String dot = dotUtils.getDotGraph(allPaths, 2);
            assertEquals("""
                            rectangle_1[shape=rectangle label="int i = 0"]
                            rectangle_2[shape=rectangle label="switch a"]
                            diamond_1[shape=diamond label="default" taken=Yes]
                            rectangle_3[shape=rectangle label="return b + c"]
                            rectangle_1 -> rectangle_2
                            rectangle_2 -> diamond_1
                            diamond_1 -> rectangle_3[label="  Yes"]
                            """,
                    dot
            );
        }
    }

    @Test
    void visualizeSwitchWithNesting() {
        ControlFlowPathGenerator pg = new ControlFlowPathGenerator(code, "switchWithNesting");
        List<ControlFlowPath> allPaths = dotUtils.getAllPaths(pg);

        assertEquals(5, allPaths.size());

        {
            String dot = dotUtils.getDotGraph(allPaths, 0);
            assertEquals("""
                            rectangle_1[shape=rectangle label="switch a"]
                            diamond_1[shape=diamond label="case 1" taken=Yes]
                            rectangle_2[shape=rectangle label="return c"]
                            rectangle_1 -> diamond_1
                            diamond_1 -> rectangle_2[label="  Yes"]
                            """,
                    dot
            );
        }

        {
            String dot = dotUtils.getDotGraph(allPaths, 1);
            assertEquals("""
                            rectangle_1[shape=rectangle label="switch a"]
                            diamond_1[shape=diamond label="default" taken=Yes]
                            rectangle_2[shape=rectangle label="return a"]
                            rectangle_1 -> diamond_1
                            diamond_1 -> rectangle_2[label="  Yes"]
                            """,
                    dot
            );
        }

        {
            String dot = dotUtils.getDotGraph(allPaths, 2);
            assertEquals("""
                            rectangle_1[shape=rectangle label="switch a"]
                            diamond_1[shape=diamond label="case 2" taken=Yes]
                            rectangle_2[shape=rectangle label="switch c"]
                            diamond_2[shape=diamond label="case 1" taken=Yes]
                            rectangle_3[shape=rectangle label="b = 1"]
                            rectangle_4[shape=rectangle label="return b"]
                            rectangle_1 -> diamond_1
                            diamond_1 -> rectangle_2[label="  Yes"]
                            rectangle_2 -> diamond_2
                            diamond_2 -> rectangle_3[label="  Yes"]
                            rectangle_3 -> rectangle_4
                            """,
                    dot
            );
        }

        {
            String dot = dotUtils.getDotGraph(allPaths, 3);
            assertEquals("""
                            rectangle_1[shape=rectangle label="switch a"]
                            diamond_1[shape=diamond label="case 2" taken=Yes]
                            rectangle_2[shape=rectangle label="switch c"]
                            diamond_2[shape=diamond label="case 2" taken=Yes]
                            rectangle_3[shape=rectangle label="b = 2"]
                            rectangle_4[shape=rectangle label="return b"]
                            rectangle_1 -> diamond_1
                            diamond_1 -> rectangle_2[label="  Yes"]
                            rectangle_2 -> diamond_2
                            diamond_2 -> rectangle_3[label="  Yes"]
                            rectangle_3 -> rectangle_4
                            """,
                    dot
            );
        }

        {
            String dot = dotUtils.getDotGraph(allPaths, 4);
            assertEquals("""
                            rectangle_1[shape=rectangle label="switch a"]
                            diamond_1[shape=diamond label="case 2" taken=Yes]
                            rectangle_2[shape=rectangle label="switch c"]
                            diamond_2[shape=diamond label="default" taken=Yes]
                            rectangle_3[shape=rectangle label="b = 3"]
                            rectangle_4[shape=rectangle label="return b"]
                            rectangle_1 -> diamond_1
                            diamond_1 -> rectangle_2[label="  Yes"]
                            rectangle_2 -> diamond_2
                            diamond_2 -> rectangle_3[label="  Yes"]
                            rectangle_3 -> rectangle_4
                            """,
                    dot
            );
        }
    }

    @Test
    void visualizeSwitchWithFallThrough() {
        ControlFlowPathGenerator pg = new ControlFlowPathGenerator(code, "switchWithFallThrough");
        List<ControlFlowPath> allPaths = dotUtils.getAllPaths(pg);

        assertEquals(4, allPaths.size());

        {
            String dot = dotUtils.getDotGraph(allPaths, 0);
            assertEquals("""
                            rectangle_1[shape=rectangle label="switch a"]
                            diamond_1[shape=diamond label="case 1" taken=Yes]
                            rectangle_2[shape=rectangle label="return c"]
                            rectangle_1 -> diamond_1
                            diamond_1 -> rectangle_2[label="  Yes"]
                            """,
                    dot
            );
        }

        {
            String dot = dotUtils.getDotGraph(allPaths, 1);
            assertEquals("""
                            rectangle_1[shape=rectangle label="switch a"]
                            diamond_1[shape=diamond label="case 2" taken=Yes]
                            rectangle_2[shape=rectangle label="return c"]
                            rectangle_1 -> diamond_1
                            diamond_1 -> rectangle_2[label="  Yes"]
                            """,
                    dot
            );
        }

        {
            String dot = dotUtils.getDotGraph(allPaths, 2);
            assertEquals("""
                            rectangle_1[shape=rectangle label="switch a"]
                            diamond_1[shape=diamond label="case 3" taken=Yes]
                            rectangle_2[shape=rectangle label="return b + c"]
                            rectangle_1 -> diamond_1
                            diamond_1 -> rectangle_2[label="  Yes"]
                            """,
                    dot
            );
        }

        {
            String dot = dotUtils.getDotGraph(allPaths, 3);
            assertEquals("""
                            rectangle_1[shape=rectangle label="switch a"]
                            diamond_1[shape=diamond label="default" taken=Yes]
                            rectangle_2[shape=rectangle label="return a"]
                            rectangle_1 -> diamond_1
                            diamond_1 -> rectangle_2[label="  Yes"]
                            """,
                    dot
            );
        }
    }

    @Test
    void visualizeSwitchWithBlock() {
        ControlFlowPathGenerator pg = new ControlFlowPathGenerator(code, "switchWithBlock");
        List<ControlFlowPath> allPaths = dotUtils.getAllPaths(pg);

        assertEquals(4, allPaths.size());

        {
            String dot = dotUtils.getDotGraph(allPaths, 0);
            assertEquals("""
                            rectangle_1[shape=rectangle label="switch a"]
                            diamond_1[shape=diamond label="case 1" taken=Yes]
                            rectangle_2[shape=rectangle label="return b"]
                            rectangle_1 -> diamond_1
                            diamond_1 -> rectangle_2[label="  Yes"]
                            """,
                    dot
            );
        }

        {
            String dot = dotUtils.getDotGraph(allPaths, 1);
            assertEquals("""
                            rectangle_1[shape=rectangle label="switch a"]
                            diamond_1[shape=diamond label="case 2" taken=Yes]
                            rectangle_2[shape=rectangle label="c++"]
                            rectangle_3[shape=rectangle label="return c"]
                            rectangle_1 -> diamond_1
                            diamond_1 -> rectangle_2[label="  Yes"]
                            rectangle_2 -> rectangle_3
                            """,
                    dot
            );
        }

        {
            String dot = dotUtils.getDotGraph(allPaths, 2);
            assertEquals("""
                            rectangle_1[shape=rectangle label="switch a"]
                            diamond_1[shape=diamond label="case 3" taken=Yes]
                            rectangle_2[shape=rectangle label="return b + c"]
                            rectangle_1 -> diamond_1
                            diamond_1 -> rectangle_2[label="  Yes"]
                            """,
                    dot
            );
        }

        {
            String dot = dotUtils.getDotGraph(allPaths, 3);
            assertEquals("""
                            rectangle_1[shape=rectangle label="switch a"]
                            diamond_1[shape=diamond label="default" taken=Yes]
                            rectangle_2[shape=rectangle label="return a"]
                            rectangle_1 -> diamond_1
                            diamond_1 -> rectangle_2[label="  Yes"]
                            """,
                    dot
            );
        }
    }

    @Test
    void visualizeSwitchWithComplexBreaks() {
        ControlFlowPathGenerator pg = new ControlFlowPathGenerator(code, "switchWithComplexBreaks");
        List<ControlFlowPath> allPaths = dotUtils.getAllPaths(pg);

        assertEquals(3, allPaths.size());

        {
            String dot = dotUtils.getDotGraph(allPaths, 0);
            assertEquals("""
                            rectangle_1[shape=rectangle label="int i = 0"]
                            rectangle_2[shape=rectangle label="switch a"]
                            diamond_1[shape=diamond label="case 1" taken=Yes]
                            rectangle_3[shape=rectangle label="i = 1"]
                            rectangle_4[shape=rectangle label="i = 2"]
                            rectangle_5[shape=rectangle label="return i"]
                            rectangle_1 -> rectangle_2
                            rectangle_2 -> diamond_1
                            diamond_1 -> rectangle_3[label="  Yes"]
                            rectangle_3 -> rectangle_4
                            rectangle_4 -> rectangle_5
                            """,
                    dot
            );
        }

        {
            String dot = dotUtils.getDotGraph(allPaths, 1);
            assertEquals("""
                            rectangle_1[shape=rectangle label="int i = 0"]
                            rectangle_2[shape=rectangle label="switch a"]
                            diamond_1[shape=diamond label="case 2" taken=Yes]
                            rectangle_3[shape=rectangle label="i = 2"]
                            rectangle_4[shape=rectangle label="return i"]
                            rectangle_1 -> rectangle_2
                            rectangle_2 -> diamond_1
                            diamond_1 -> rectangle_3[label="  Yes"]
                            rectangle_3 -> rectangle_4
                            """,
                    dot
            );
        }

        {
            String dot = dotUtils.getDotGraph(allPaths, 2);
            assertEquals("""
                            rectangle_1[shape=rectangle label="int i = 0"]
                            rectangle_2[shape=rectangle label="switch a"]
                            diamond_1[shape=diamond label="default" taken=Yes]
                            rectangle_3[shape=rectangle label="i = b + c"]
                            rectangle_4[shape=rectangle label="return i"]
                            rectangle_1 -> rectangle_2
                            rectangle_2 -> diamond_1
                            diamond_1 -> rectangle_3[label="  Yes"]
                            rectangle_3 -> rectangle_4
                            """,
                    dot
            );
        }
    }

    @Test
    void visualizeSwitchFallThroughToDefault() {
        ControlFlowPathGenerator pg = new ControlFlowPathGenerator(code, "switchFallThroughToDefault");
        List<ControlFlowPath> allPaths = dotUtils.getAllPaths(pg);

        assertEquals(3, allPaths.size());

        {
            String dot = dotUtils.getDotGraph(allPaths, 0);
            assertEquals("""
                            rectangle_1[shape=rectangle label="int i = 0"]
                            rectangle_2[shape=rectangle label="switch a"]
                            diamond_1[shape=diamond label="case 1" taken=Yes]
                            rectangle_3[shape=rectangle label="i = 1"]
                            rectangle_4[shape=rectangle label="i = 2"]
                            rectangle_5[shape=rectangle label="i = b + c"]
                            rectangle_6[shape=rectangle label="return i"]
                            rectangle_1 -> rectangle_2
                            rectangle_2 -> diamond_1
                            diamond_1 -> rectangle_3[label="  Yes"]
                            rectangle_3 -> rectangle_4
                            rectangle_4 -> rectangle_5
                            rectangle_5 -> rectangle_6
                            """,
                    dot
            );
        }

        {
            String dot = dotUtils.getDotGraph(allPaths, 1);
            assertEquals("""
                            rectangle_1[shape=rectangle label="int i = 0"]
                            rectangle_2[shape=rectangle label="switch a"]
                            diamond_1[shape=diamond label="case 2" taken=Yes]
                            rectangle_3[shape=rectangle label="i = 2"]
                            rectangle_4[shape=rectangle label="i = b + c"]
                            rectangle_5[shape=rectangle label="return i"]
                            rectangle_1 -> rectangle_2
                            rectangle_2 -> diamond_1
                            diamond_1 -> rectangle_3[label="  Yes"]
                            rectangle_3 -> rectangle_4
                            rectangle_4 -> rectangle_5
                            """,
                    dot
            );
        }

        {
            String dot = dotUtils.getDotGraph(allPaths, 2);
            assertEquals("""
                            rectangle_1[shape=rectangle label="int i = 0"]
                            rectangle_2[shape=rectangle label="switch a"]
                            diamond_1[shape=diamond label="default" taken=Yes]
                            rectangle_3[shape=rectangle label="i = b + c"]
                            rectangle_4[shape=rectangle label="return i"]
                            rectangle_1 -> rectangle_2
                            rectangle_2 -> diamond_1
                            diamond_1 -> rectangle_3[label="  Yes"]
                            rectangle_3 -> rectangle_4
                            """,
                    dot
            );
        }
    }

}