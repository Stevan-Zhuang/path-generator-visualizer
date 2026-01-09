package visualization;

import com.github.javaparser.ast.Node;
import com.github.javaparser.ast.expr.AssignExpr;
import com.github.javaparser.ast.expr.Expression;
import com.github.javaparser.ast.expr.VariableDeclarationExpr;
import com.github.javaparser.ast.stmt.*;
import com.github.javaparser.ast.visitor.GenericVisitorAdapter;
import com.github.javaparser.utils.Pair;
import pathGeneration.ControlFlowPath;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

public class DotVisualizerVisitor extends GenericVisitorAdapter<ControlFlowPath, DotVisualizationManager> {

    private final String SHAPE_RECTANGLE = "rectangle";
    private final String SHAPE_DIAMOND = "diamond";

    private final Map<String, Integer> shapeCount;

    public DotVisualizerVisitor() {
        this.shapeCount = new HashMap<>();
    }

    @Override
    public ControlFlowPath visit(VariableDeclarationExpr n, DotVisualizationManager arg) {
        arg.addNode(formatNode(n, SHAPE_RECTANGLE));
        return null;
    }

    @Override
    public ControlFlowPath visit(IfStmt n, DotVisualizationManager arg) {
        boolean takeIf = !arg.getNegateIf();
        if (takeIf) {
            arg.addNode(formatNode(n.getCondition(), SHAPE_DIAMOND, "Yes"));
        } else {
            arg.addNode(formatNode(n.getCondition(), SHAPE_DIAMOND, "No"));
        }
        return null;
    }

    @Override
    public ControlFlowPath visit(AssignExpr n, DotVisualizationManager arg) {
        arg.addNode(formatNode(n, SHAPE_RECTANGLE));
        return null;
    }

    @Override
    public ControlFlowPath visit(ExpressionStmt n, DotVisualizationManager arg) {
        arg.addNode(formatNode(n.getExpression(), SHAPE_RECTANGLE));
        return null;
    }

    @Override
    public ControlFlowPath visit(ReturnStmt n, DotVisualizationManager arg) {
        arg.addNode(formatNode(n, SHAPE_RECTANGLE));
        return null;
    }

    @Override
    public ControlFlowPath visit(SwitchStmt n, DotVisualizationManager arg) {
        arg.addNode(formatNode(String.format("switch %s", n.getSelector()), SHAPE_RECTANGLE));
        for (SwitchEntry e : n.getEntries()) {
            e.accept(this, arg);
        }
        return null;
    }

    @Override
    public ControlFlowPath visit(SwitchEntry n, DotVisualizationManager arg) {
        boolean takeCase = !arg.getNegateIf();
        Expression label = n.getLabels().getFirst().orElse(null);
        if (takeCase) {
            if (label == null) {
                arg.addNode(formatNode("default", SHAPE_DIAMOND, "Yes"));
            } else {
                arg.addNode(formatNode(String.format("case %s", label), SHAPE_DIAMOND, "Yes"));
            }
        }
        return null;
    }

    @Override
    public ControlFlowPath visit(WhileStmt n, DotVisualizationManager arg) {
        boolean takeWhile = !arg.getNegateIf();

        String loopHeader = String.format("while %s", n.getCondition());

        if (takeWhile) {
            arg.addNode(formatNode(loopHeader, SHAPE_DIAMOND, "Yes"));
        } else {
            arg.addNode(formatNode(loopHeader, SHAPE_DIAMOND, "No"));
        }

        return null;
    }

    public ControlFlowPath visit(ForStmt n, DotVisualizationManager arg) {
        boolean takeFor = !arg.getNegateIf();

        String initialization =
                n.getInitialization().stream().map(Node::toString).collect(Collectors.joining(", "));

        String condition =
                n.getCompare().map(Expression::toString).orElse("");

        String update =
                n.getUpdate().stream().map(Node::toString).collect(Collectors.joining(", "));

        String loopHeader = String.format("for (%s; %s; %s)", initialization, condition, update);

        if (takeFor) {
            arg.addNode(formatNode(loopHeader, SHAPE_DIAMOND, "Yes"));
        } else {
            arg.addNode(formatNode(loopHeader, SHAPE_DIAMOND, "No"));
        }

        return null;
    }

    private void incrementShapeCount(String shape) {
        Integer count = shapeCount.get(shape);
        if (count == null) {
            shapeCount.put(shape, 1);
            return;
        }
        shapeCount.put(shape, count + 1);
    }

    private Pair<String, String> formatNode(Node node, String shape) {
        String nodeValue = node.toString()
                .replaceAll(";$", "")
                .replace("\"", "'");
        return formatNode(nodeValue, shape);
    }

    private Pair<String, String> formatNode(Node node, String shape, String taken) {
        String nodeValue = node.toString()
                .replaceAll(";$", "")
                .replace("\"", "'");
        return formatNode(nodeValue, shape, taken);
    }

    private Pair<String, String> formatNode(String nodeValue, String shape) {
        incrementShapeCount(shape);

        String nodeName = String.format("%s_%d", shape, shapeCount.get(shape));
        nodeValue = nodeValue.replace("\"", "'");

        return new Pair<>(nodeName, String.format("[shape=%s label=\"%s\"]", shape, nodeValue));
    }

    private Pair<String, String> formatNode(String nodeValue, String shape, String taken) {
        incrementShapeCount(shape);

        String nodeName = String.format("%s_%d", shape, shapeCount.get(shape));
        nodeValue = nodeValue.replace("\"", "'");

        return new Pair<>(nodeName, String.format("[shape=%s label=\"%s\" taken=%s]", shape, nodeValue, taken));
    }

}
