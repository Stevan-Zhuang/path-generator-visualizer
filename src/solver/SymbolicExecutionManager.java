package solver;

import com.microsoft.z3.*;

import java.util.*;

public class SymbolicExecutionManager {
    private Map<String, Expr<?>> variableExpressions;
    private List<Boolean> negateIfs;
    private Expr<?> switchSelector;
    private Context z3Context;
    private Solver z3Solver;

    private StringMethodHandler stringMethodHandler;

    public void initializeState(Map<String, String> methodArgs, List<Boolean> negateIfs) {
        this.variableExpressions = new HashMap<>();
        this.negateIfs = new ArrayList<>(negateIfs);
        this.z3Context = new Context();
        this.z3Solver = z3Context.mkSolver();

        for (String argName : methodArgs.keySet()) {
            Expr<?> z3var = switch (methodArgs.get(argName)) {
                case "int", "Integer" -> z3Context.mkIntConst(argName);
                case "int[]" -> z3Context.mkArrayConst(argName, z3Context.getIntSort(), z3Context.getIntSort());
                case "boolean", "Boolean" -> z3Context.mkBoolConst(argName);
                case "char" -> {
                    Expr<?> ch = z3Context.mkConst(argName, z3Context.getStringSort());
                    z3Solver.add(z3Context.mkEq(
                            z3Context.mkLength((Expr<SeqSort<CharSort>>) ch),
                            z3Context.mkInt(1))
                    );
                    yield z3Context.mkConst(argName, z3Context.getStringSort());
                }
                case "String" -> z3Context.mkConst(argName, z3Context.getStringSort());
                default -> throw new IllegalStateException("Unexpected value: " + methodArgs.get(argName));
            };
            this.variableExpressions.put(argName, z3var);
        }
        this.stringMethodHandler = new StringMethodHandler(z3Context);
    }

    public Map<String, String> solve() {
        Map<String, String> modelMap = new HashMap<>();
        if (getZ3Solver().check() == Status.SATISFIABLE) {
            modelMap.put("result", "SATISFIABLE");
            Model model = getZ3Solver().getModel();
            for (FuncDecl<?> decl : model.getDecls()) {
                String name = decl.getName().toString();
                String value = model.getConstInterp(decl).toString();
                modelMap.put(name, value);
            }
        } else {
            modelMap.put("result", "UNSATISFIABLE");
        }
        z3Context.close();
        return modelMap;
    }

    public Expr<?> callMethod(Expr<?> scope, String method, String argTypes, List<Expr<?>> args) {
        String methodSignature = method + "(" +  argTypes + ")";
        return switch (scope.getSort().toString()) {
            case "String" -> stringMethodHandler.invoke(methodSignature, scope, args);
            default -> throw new IllegalStateException("Unexpected scope: " + scope.getSort().toString());
        };
    }

    public boolean checkVariableDefined(String variable) {
        return variableExpressions.containsKey(variable);
    }

    public Expr<?> getVariableExpression(String variable) {
        if (!variableExpressions.containsKey(variable)) {
            throw new IllegalArgumentException("Undefined variable: " + variable);
        }
        return variableExpressions.get(variable);
    }

    public void setVariableExpression(String variable, Expr<?> expr) {
        variableExpressions.put(variable, expr);
    }

    public List<Boolean> getNegateIfs() {
        return negateIfs;
    }

    public void setSwitchSelector(Expr<?> selector) {
        this.switchSelector = selector;
    }

    public Expr<?> getSwitchSelector() {
        return switchSelector;
    }

    public Context getZ3Context() {
        return z3Context;
    }

    public Solver getZ3Solver() {
        return z3Solver;
    }
}
