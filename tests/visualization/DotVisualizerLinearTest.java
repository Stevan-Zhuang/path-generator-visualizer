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

class DotVisualizerLinearTest {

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
    void visualizeSinglePathSimple() {
        ControlFlowPathGenerator pg = new ControlFlowPathGenerator(code, "simpleAdd");
        List<ControlFlowPath> allPaths = dotUtils.getAllPaths(pg);

        assertEquals(1, allPaths.size());

        {
            String dot = dotUtils.getDotGraph(allPaths, 0);
            assertEquals("""
                            rectangle_1[shape=rectangle label="return a + b"]
                            """,
                    dot
            );
        }
    }

    @Test
    void visualizeSinglePathLinearAdd() {
        ControlFlowPathGenerator pg = new ControlFlowPathGenerator(code, "linearAdd");
        List<ControlFlowPath> allPaths = dotUtils.getAllPaths(pg);

        assertEquals(1, allPaths.size());

        {
            String dot = dotUtils.getDotGraph(allPaths, 0);
            assertEquals("""
                            rectangle_1[shape=rectangle label="int x = a + b"]
                            rectangle_2[shape=rectangle label="int y = a - b"]
                            rectangle_3[shape=rectangle label="return x + y"]
                            rectangle_1 -> rectangle_2
                            rectangle_2 -> rectangle_3
                            """,
                    dot
            );
        }
    }

}