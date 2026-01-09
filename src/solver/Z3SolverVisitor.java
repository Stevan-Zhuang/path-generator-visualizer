package solver;

import com.github.javaparser.ast.NodeList;
import com.github.javaparser.ast.expr.*;
import com.github.javaparser.ast.body.VariableDeclarator;
import com.github.javaparser.ast.stmt.*;
import com.github.javaparser.ast.visitor.GenericVisitorAdapter;

import com.microsoft.z3.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class Z3SolverVisitor extends GenericVisitorAdapter<Expr<?>, SymbolicExecutionManager> {

    private Expr<?> binaryOperation(Expr<?> left, Expr<?> right, String op, SymbolicExecutionManager manager) {
        return switch (op) {
            // Arithmetic operators
            case "+" -> manager.getZ3Context().mkAdd((ArithExpr<?>) left, (ArithExpr<?>) right);
            case "-" -> manager.getZ3Context().mkSub((ArithExpr<?>) left, (ArithExpr<?>) right);
            case "*" -> manager.getZ3Context().mkMul((ArithExpr<?>) left, (ArithExpr<?>) right);
            case "/" -> manager.getZ3Context().mkDiv((ArithExpr<?>) left, (ArithExpr<?>) right);
            case "%" -> manager.getZ3Context().mkMod((IntExpr) left, (IntExpr) right);
            // Logical operators
            case "&&" -> manager.getZ3Context().mkAnd((BoolExpr) left, (BoolExpr) right);
            case "||" -> manager.getZ3Context().mkOr((BoolExpr) left, (BoolExpr) right);
            // Bitwise operators
            case "&" -> manager.getZ3Context().mkBVAND((BitVecExpr) left, (BitVecExpr) right);
            case "|" -> manager.getZ3Context().mkBVOR((BitVecExpr) left, (BitVecExpr) right);
            case "^" -> manager.getZ3Context().mkBVXOR((BitVecExpr) left, (BitVecExpr) right);
            // Comparison operators
            case "==" -> manager.getZ3Context().mkEq(left, right);
            case "!=" -> manager.getZ3Context().mkDistinct(left, right);
            case "<" -> manager.getZ3Context().mkLt((ArithExpr<?>) left, (ArithExpr<?>) right);
            case ">" -> manager.getZ3Context().mkGt((ArithExpr<?>) left, (ArithExpr<?>) right);
            case "<=" -> manager.getZ3Context().mkLe((ArithExpr<?>) left, (ArithExpr<?>) right);
            case ">=" -> manager.getZ3Context().mkGe((ArithExpr<?>) left, (ArithExpr<?>) right);
            // Shift operators
            case "<<=" -> manager.getZ3Context().mkBVSHL((BitVecExpr) left, (BitVecExpr) right);
            case ">>=" -> manager.getZ3Context().mkBVASHR((BitVecExpr) left, (BitVecExpr) right);
            case ">>>=" -> manager.getZ3Context().mkBVLSHR((BitVecExpr) left, (BitVecExpr) right);
            default -> throw new IllegalStateException("Unexpected operator: " + op);
        };
    }

    @Override
    public Expr<?> visit(VariableDeclarator variable, SymbolicExecutionManager manager) {
        Expr<?> expression = variable.getInitializer().isPresent()
                ? variable.getInitializer().get().accept(this, manager)
                : null;
        manager.setVariableExpression(variable.getNameAsString(), expression);
        return null;
    }

    @Override
    public Expr<?> visit(AssignExpr assign, SymbolicExecutionManager manager) {
        Expr<?> expression = assign.getValue().accept(this, manager);
        String varName;
        if (assign.getTarget() instanceof ArrayAccessExpr arrayAccessExpr) {
            varName = arrayAccessExpr.getName().toString();
        } else {
            varName = assign.getTarget().toString();
        }
        Expr<?> varExpression = manager.getVariableExpression(varName);
        String op = assign.getOperator().asString();
        Expr<?> fullExpression = op.equals("=")
                ? expression
                : binaryOperation(varExpression, expression, op.replace("=", ""), manager);
        if (assign.getTarget() instanceof ArrayAccessExpr arrayAccessExpr) {
            fullExpression = manager.getZ3Context().mkStore(
                    (Expr<ArraySort<IntSort, IntSort>>) manager.getVariableExpression(varName),
                    (Expr<IntSort>) arrayAccessExpr.getIndex().accept(this, manager),
                    (Expr<IntSort>) fullExpression
            );
        }
        manager.setVariableExpression(varName, fullExpression);
        return null;
    }

    public Expr<?> visit(IfStmt ifStmt, SymbolicExecutionManager manager) {
        Expr<BoolSort> constraint = (BoolExpr) ifStmt.getCondition().accept(this, manager);
        Boolean negate = manager.getNegateIfs().remove(0);
        if (negate) {
            constraint = manager.getZ3Context().mkNot(constraint);
        }
        manager.getZ3Solver().add(constraint);
        return null;
    }

    public Expr<?> visit(SwitchStmt switchStmt, SymbolicExecutionManager manager) {
        Expr<?> selector = switchStmt.getSelector().accept(this, manager);
        manager.setSwitchSelector(selector);
        List<SwitchEntry> entries = switchStmt.getEntries();
        int entryIndex = manager.getNegateIfs().subList(0, entries.size()).indexOf(false);
        if (entryIndex == -1) {
            for (SwitchEntry entry : entries) {
                Expr<BoolSort> constraint = (Expr<BoolSort>) entry.accept(this, manager);
                manager.getZ3Solver().add(manager.getZ3Context().mkNot(constraint));
            }
        } else {
            for (SwitchEntry entry : entries) {
                Boolean negate = manager.getNegateIfs().remove(0);
                if (entries.get(entryIndex).getLabels().isEmpty()) {
                    if (negate) {
                        Expr<BoolSort> constraint = (Expr<BoolSort>) entry.accept(this, manager);
                        manager.getZ3Solver().add(manager.getZ3Context().mkNot(constraint));
                    }
                } else {
                    if (!negate) {
                        Expr<BoolSort> constraint = (Expr<BoolSort>) entry.accept(this, manager);
                        manager.getZ3Solver().add(constraint);
                    }
                }
            }
        }

        return null;
    }

    public Expr<?> visit(SwitchEntry switchEntry, SymbolicExecutionManager manager) {
        List<Expression> labels = new ArrayList(switchEntry.getLabels());
        Expr<?> firstLabel = labels.remove(0).accept(this, manager);
        Expr<?> selector = manager.getSwitchSelector();
        Expr<BoolSort> constraint = manager.getZ3Context().mkEq(selector, firstLabel);
        for (Expression label : labels) {
            Expr<?> otherLabel = label.accept(this, manager);
            constraint = manager.getZ3Context().mkOr(manager.getZ3Context().mkEq(selector, otherLabel));
        }
        return constraint;
    }

    public Expr<?> visit(WhileStmt whileStmt, SymbolicExecutionManager manager) {
        Expr<BoolSort> constraint = (BoolExpr) whileStmt.getCondition().accept(this, manager);
        Boolean negate = manager.getNegateIfs().remove(0);
        if (negate) {
            constraint = manager.getZ3Context().mkNot(constraint);
        }
        manager.getZ3Solver().add(constraint);
        return null;
    }

    public Expr<?> visit(ForStmt forStmt, SymbolicExecutionManager manager) {
        NodeList<Expression> inits = forStmt.getInitialization();
        for (Expression init : inits) {
            init.accept(this, manager);
        }
        Expr<BoolSort> constraint;
        Optional<Expression> compare = forStmt.getCompare();

        // Compare must be present because otherwise we don't check the path
        if (compare.isPresent()) {
            constraint = (BoolExpr) compare.get().accept(this, manager);
        } else {
            return null;
        }
        Boolean negate = manager.getNegateIfs().remove(0);
        if (negate) {
            constraint = manager.getZ3Context().mkNot(constraint);
        }
        manager.getZ3Solver().add(constraint);
        if (!negate && forStmt.getUpdate() != null && !forStmt.getUpdate().isEmpty()) {
            for (Expression update : forStmt.getUpdate()) {
                update.accept(this, manager);
            }
        }
        return null;
    }

    @Override
    public Expr<?> visit(BinaryExpr operation, SymbolicExecutionManager manager) {
        Expr<?> left = operation.getLeft().accept(this, manager);
        Expr<?> right = operation.getRight().accept(this, manager);
        String op = operation.getOperator().asString();
        return binaryOperation(left, right, op, manager);
    }

    @Override
    public Expr<?> visit(UnaryExpr operation, SymbolicExecutionManager manager) {
        Expr<?> expression = operation.getExpression().accept(this, manager);
        return switch (operation.getOperator()) {
            case PLUS -> expression;
            case MINUS -> manager.getZ3Context().mkUnaryMinus((Expr<ArithSort>) expression);
            case PREFIX_INCREMENT, PREFIX_DECREMENT, POSTFIX_INCREMENT, POSTFIX_DECREMENT -> {
                String varName = operation.getExpression().asNameExpr().getNameAsString();
                String op = (operation.getOperator() == UnaryExpr.Operator.PREFIX_INCREMENT
                        || operation.getOperator() == UnaryExpr.Operator.POSTFIX_INCREMENT)
                        ? "+"
                        : "-";
                Expr<?> newExpr = binaryOperation(expression, manager.getZ3Context().mkInt(1), op, manager);
                manager.setVariableExpression(varName, newExpr);
                yield (operation.getOperator() == UnaryExpr.Operator.PREFIX_INCREMENT
                        || operation.getOperator() == UnaryExpr.Operator.PREFIX_DECREMENT)
                        ? newExpr
                        : expression;
            }
            case LOGICAL_COMPLEMENT -> manager.getZ3Context().mkNot((BoolExpr) expression);
            case BITWISE_COMPLEMENT -> manager.getZ3Context().mkBVNot((BitVecExpr) expression);
        };
    }

    @Override
    public Expr<?> visit(MethodCallExpr methodCallExpr, SymbolicExecutionManager manager) {
        if (methodCallExpr.getScope().isEmpty()
                || !manager.checkVariableDefined(methodCallExpr.getScope().get().toString())) {
            return null;
        }
        Expr<?> scope = methodCallExpr.getScope().get().accept(this, manager);
        String method = methodCallExpr.getNameAsString();
        List<Expr<?>> args = new ArrayList<>();
        List<String> argTypes = new ArrayList<>();
        for (Expression e : methodCallExpr.getArguments()) {
            Expr<?> arg = e.accept(this, manager);
            args.add(arg);
            argTypes.add(arg.getSort().toString());
        }
        return manager.callMethod(scope, method, String.join(",", argTypes), args);
    }

    @Override
    public Expr<?> visit(NameExpr name, SymbolicExecutionManager manager) {
        return manager.getVariableExpression(name.getNameAsString());
    }

    @Override
    public IntExpr visit(IntegerLiteralExpr integer, SymbolicExecutionManager manager) {
        return manager.getZ3Context().mkInt(Integer.parseInt(integer.getValue()));
    }

    @Override
    public BoolExpr visit(BooleanLiteralExpr booleanLiteral, SymbolicExecutionManager manager) {
        return manager.getZ3Context().mkBool(booleanLiteral.getValue());
    }

    @Override
    public Expr<?> visit(CharLiteralExpr ch, SymbolicExecutionManager manager) {
        return manager.getZ3Context().mkString(ch.getValue());
    }

    @Override
    public SeqExpr<CharSort> visit(StringLiteralExpr string, SymbolicExecutionManager manager) {
        return manager.getZ3Context().mkString(string.getValue());
    }

    @Override
    public Expr<?> visit(ArrayAccessExpr arrayAccessExpr, SymbolicExecutionManager manager) {
        Expr<?> varExpression = manager.getVariableExpression(arrayAccessExpr.getName().toString());
        Expr<IntSort> index = (Expr<IntSort>) arrayAccessExpr.getIndex().accept(this, manager);
        return manager.getZ3Context().mkSelect((Expr<ArraySort<IntSort, IntSort>>) varExpression, index);
    }
}
