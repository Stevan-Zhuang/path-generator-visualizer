package visualization;

import com.github.javaparser.ast.stmt.Statement;
import com.github.javaparser.utils.Pair;
import pathGeneration.ControlFlowPath;

import java.util.Map;
import java.util.stream.Collectors;

public class DotVisualizer {

    public String visualizeSinglePath(Map<String, String> variableAssignment, ControlFlowPath path) {

        // only the UNSATISFIABLE node is available,
        // so skip visualization in this case
        if (variableAssignment.size() == 1 && variableAssignment.containsValue("UNSATISFIABLE")) {
            return "";
        }

        DotVisualizerVisitor visualizer = new DotVisualizerVisitor();
        DotVisualizationManager manager = new DotVisualizationManager();

        for (Boolean nif : path.negateIfs()) {
            manager.addNegateIf(nif);
        }

        for (Statement s : path.statements()) {
            s.accept(visualizer, manager);
        }

        StringBuilder dotGraph = new StringBuilder();
        setupDot(variableAssignment, manager.getNodes().getFirst().a, dotGraph);

        for (Pair<String, String> n : manager.getNodes()) {
            dotGraph.append(n.a).append(n.b).append("\n");
        }

        linkNodes(manager, dotGraph);

        teardownDot(dotGraph, manager.getNodes().getLast().a);

        return dotGraph.toString();
    }

    private void setupDot(Map<String, String> variableAssignment, String firstNode, StringBuilder sb) {
        sb.append("digraph BookingWorkflow {").append("\n");

        String assignments = variableAssignment
                .entrySet()
                .stream()
                .map(e -> String.format("%s = %s", e.getKey(), e.getValue()))
                .collect(Collectors.joining("\\n"));

        sb.append(String.format(
                "variables[shape=house label=\"%s\"]",
                assignments.replace("\"", "'"))
        ).append("\n");

        sb.append("start[shape=circle]").append("\n");

        sb.append("variables -> start").append("\n");
        sb.append(String.format("start -> %s", firstNode)).append("\n");
    }

    private void teardownDot(StringBuilder sb, String lastNode) {
        sb.append("end[shape=doublecircle]").append("\n");
        sb.append(String.format("%s -> end", lastNode)).append("\n");
        sb.append("}").append("\n");
    }

    private void linkNodes(DotVisualizationManager manager, StringBuilder dotGraph) {
        Pair<String, String> prevNode = new Pair<>("", "");

        for (Pair<String, String> n : manager.getNodes()) {

            if (prevNode.a.isBlank()) {
                prevNode = new Pair<>(n.a, n.b);
                continue;
            }

            if (prevNode.a.equals("end")) {
                break;
            }

            String link = String.format("%s -> %s", prevNode.a, n.a);

            if (prevNode.b.contains("taken=Yes]")) {
                link += "[label=\"  Yes\"]";
            } else if (prevNode.b.contains("taken=No]")) {
                link += "[label=\"  No\"]";
            }

            dotGraph.append(link).append("\n");
            prevNode = n;
        }
    }
}
