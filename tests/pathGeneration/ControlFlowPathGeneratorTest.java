package pathGeneration;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.assertThrows;

class ControlFlowPathGeneratorTest {

    @Test
    void generateControlFlowPathsInvalidCode() {
        ControlFlowPathGenerator pg = new ControlFlowPathGenerator("invalid", "foo");
        assertThrows(NoSuchElementException.class, pg::generateControlFlowPaths);
    }

    @Test
    void generateControlFlowPathsNonexistentMethod() throws IOException {
        String code = Files.readString(Paths.get("tests/SampleCode.java"));
        ControlFlowPathGenerator pg = new ControlFlowPathGenerator(code, "invalid");
        assertThrows(NoSuchElementException.class, pg::generateControlFlowPaths);
    }

    @Test
    void generateControlFlowPathsBlankMethod() throws IOException {
        String code = Files.readString(Paths.get("tests/SampleCode.java"));
        ControlFlowPathGenerator pg = new ControlFlowPathGenerator(code, "blank");
        assertThrows(IllegalArgumentException.class, pg::generateControlFlowPaths);
    }
}