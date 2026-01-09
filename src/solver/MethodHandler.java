package solver;

import com.microsoft.z3.Context;
import com.microsoft.z3.Expr;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public abstract class MethodHandler {
    private final Map<String, Method> methodMap;
    private final Context z3Context;

    public MethodHandler(Context z3context) {
        this.methodMap = new HashMap<>();
        this.z3Context = z3context;
    }

    public Expr<?> invoke(String methodName, Expr<?> scope, List<Expr<?>> args) {
        Method method = methodMap.get(methodName);
        if (method != null) {
            try {
                args.add(0, scope);
                return (Expr<?>) method.invoke(this, args.toArray(new Object[0]));
            } catch (Exception e) {
                throw new IllegalArgumentException("Error invoking method: " + e.getMessage());
            }
        } else {
            throw new IllegalArgumentException("Method not found: " + methodName);
        }
    }

    public Map<String, Method> getMethodMap() {
        return methodMap;
    }

    public Context getZ3Context() {
        return z3Context;
    }
}
