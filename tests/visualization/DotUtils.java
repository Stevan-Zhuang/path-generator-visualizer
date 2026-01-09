package visualization;

import pathGeneration.ControlFlowPath;
import pathGeneration.ControlFlowPathGenerator;
import solver.ConstraintSolver;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class DotUtils {

    public void sortControlFlowPaths(List<ControlFlowPath> paths) {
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

    public List<ControlFlowPath> getAllPaths(ControlFlowPathGenerator pg) {
        List<ControlFlowPath> allPaths = pg.generateControlFlowPaths();
        sortControlFlowPaths(allPaths);
        return allPaths;
    }

    public String getDotGraph(List<ControlFlowPath> allPaths, int pathIndex) {
        ControlFlowPath p = allPaths.get(pathIndex);
        ConstraintSolver s = new ConstraintSolver();
        Map<String, String> solution = s.solveSinglePath(p);

        DotVisualizer v = new DotVisualizer();
        String dot = v.visualizeSinglePath(solution, p);
        return removeExtraNode(dot);
    }

    public String removeExtraNode(String dot) {
        String removeExtra = dot
                .lines()
                .filter(l -> !l.contains("digraph BookingWorkflow {")
                             && !l.contains("variables[shape=house")
                             && !l.contains("start[shape=circle")
                             && !l.contains("variables -> start")
                             && !l.contains("start -> ")
                             && !l.contains("end[shape=doublecircle]")
                             && !l.contains(" -> end")
                             && !l.contains("}")
                )
                .collect(Collectors.joining("\n"));
        return removeExtra + "\n";
    }

}
