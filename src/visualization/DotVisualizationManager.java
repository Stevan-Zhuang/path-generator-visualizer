package visualization;

import com.github.javaparser.utils.Pair;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

public class DotVisualizationManager {

    private final List<Pair<String, String>> nodes;
    private final Queue<Boolean> negateIfs;

    public DotVisualizationManager() {
        nodes = new ArrayList<>();
        negateIfs = new LinkedList<>();
    }

    public void addNode(Pair<String, String> pair) {
        nodes.add(pair);
    }

    public void addNegateIf(boolean nif) {
        negateIfs.add(nif);
    }

    public boolean getNegateIf() {
        if (negateIfs.isEmpty()) {
            return false;
        }
        return negateIfs.poll();
    }

    public List<Pair<String, String>> getNodes() {
        return nodes;
    }
}
