package solver;

import com.github.javaparser.ast.body.Parameter;
import com.github.javaparser.ast.stmt.Statement;
import pathGeneration.ControlFlowPath;

import java.util.HashMap;
import java.util.Map;

public class ConstraintSolver {

    public Map<String,String> solveSinglePath(ControlFlowPath cfg) {
        Z3SolverVisitor solver = new Z3SolverVisitor();
        SymbolicExecutionManager manager = new SymbolicExecutionManager();

        Map<String, String> methodArgs = new HashMap<>();
        for (Parameter parameter : cfg.methodArgs()) {
            methodArgs.put(parameter.getNameAsString(), parameter.getTypeAsString());
        }
        manager.initializeState(methodArgs, cfg.negateIfs());
        for (Statement statement : cfg.statements()) {
            statement.accept(solver, manager);
        }
        return manager.solve();
    }
}