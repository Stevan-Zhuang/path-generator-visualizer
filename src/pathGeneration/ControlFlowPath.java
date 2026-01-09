package pathGeneration;

import com.github.javaparser.ast.body.Parameter;
import com.github.javaparser.ast.stmt.Statement;

import java.util.List;

public record ControlFlowPath(List<Parameter> methodArgs, List<Statement> statements, List<Boolean> negateIfs) {}