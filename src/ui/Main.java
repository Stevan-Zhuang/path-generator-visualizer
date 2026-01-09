package ui;

import guru.nidi.graphviz.engine.Format;
import guru.nidi.graphviz.engine.Graphviz;
import org.apache.commons.io.FileUtils;
import pathGeneration.ControlFlowPath;
import pathGeneration.ControlFlowPathGenerator;
import solver.ConstraintSolver;
import visualization.DotVisualizer;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;

public class Main {

    private static final String DOT_TEXT_DIR = "dot-text-files/";
    private static final String DOT_IMAGE_DIR = "dot-images/";

    public static void main(String[] args) {

        if (args.length != 2 || args[0].isBlank() || args[1].isBlank()) {
            System.err.println("""
                    usage:
                    <java-file-name> <method-name>
                    """);
            System.exit(1);
        }

        setupDirs();

        try {
            String code = Files.readString(Paths.get(args[0]));
            String method = args[1];

            ControlFlowPathGenerator pg = new ControlFlowPathGenerator(code, method);
            List<ControlFlowPath> paths = pg.generateControlFlowPaths();

            ConstraintSolver solver = new ConstraintSolver();
            DotVisualizer visualizer = new DotVisualizer();

            for (int i = 0; i < paths.size(); i++) {
                ControlFlowPath p = paths.get(i);

                Map<String, String> solution = solver.solveSinglePath(p);
                String dot = visualizer.visualizeSinglePath(solution, p);

                if (dot.isBlank()) {
                    continue;
                }

                writeDotFiles(dot, i);
            }

        } catch (IOException e) {
            throw new RuntimeException(e.getMessage());
        }

    }

    private static void setupDirs() {

        File dotText = new File(DOT_TEXT_DIR);
        File dotImage = new File(DOT_IMAGE_DIR);

        try {
            FileUtils.deleteDirectory(dotText);
            FileUtils.deleteDirectory(dotImage);

            if (!dotText.mkdir()) {
                System.err.printf("error: cannot create directory %s\n", dotText);
                System.exit(1);
            }

            if (!dotImage.mkdir()) {
                System.err.printf("error: cannot create directory %s\n", dotImage);
                System.exit(1);
            }
        } catch (IOException e) {
            throw new RuntimeException(e.getMessage());
        }

    }

    private static void writeDotFiles(String dotPayload, int index) {

        File dotText = new File(String.format("%s/%d.dot", DOT_TEXT_DIR, index));
        File dotImage = new File(String.format("%s/%d.png", DOT_IMAGE_DIR, index));

        try {
            if (!dotText.createNewFile()) {
                System.err.printf("error: cannot create file %s\n", dotText);
                System.exit(1);
            }

            if (!dotImage.createNewFile()) {
                System.err.printf("error: cannot create file %s\n", dotImage);
                System.exit(1);
            }

            System.out.printf("generating file [%s]\n", dotText.getPath());
            Files.writeString(dotText.toPath(), dotPayload);

            System.out.printf("generating file [%s]\n", dotImage.getPath());
            Graphviz.fromFile(dotText).width(700).render(Format.PNG).toFile(dotImage);

            System.out.println();

        } catch (IOException e) {
            throw new RuntimeException(e.getMessage());
        }

    }

}
