package solver;

import com.microsoft.z3.*;

public class StringMethodHandler extends MethodHandler {

    public StringMethodHandler(Context z3context) {
        super(z3context);
        try {
            getMethodMap().put("length()", this.getClass().getDeclaredMethod("length",
                    Expr.class));
            getMethodMap().put("charAt(Int)", this.getClass().getDeclaredMethod("charAt",
                    Expr.class, Expr.class));
            getMethodMap().put("substring(Int)", this.getClass().getDeclaredMethod("substring",
                    Expr.class, Expr.class));
            getMethodMap().put("substring(Int,Int)", this.getClass().getDeclaredMethod("substring",
                    Expr.class, Expr.class, Expr.class));
            getMethodMap().put("contains(String)", this.getClass().getDeclaredMethod("contains",
                    Expr.class, Expr.class));
            getMethodMap().put("startsWith(String)", this.getClass().getDeclaredMethod("startsWith",
                    Expr.class, Expr.class));
            getMethodMap().put("endsWith(String)", this.getClass().getDeclaredMethod("endsWith",
                    Expr.class, Expr.class));
            getMethodMap().put("equals(String)", this.getClass().getDeclaredMethod("equals",
                    Expr.class, Expr.class));
        } catch (NoSuchMethodException e) {
            throw new RuntimeException("Error initializing method map", e);
        }
    }

    public Expr<?> length(Expr<?> string) {
        return getZ3Context().mkLength((Expr<SeqSort<CharSort>>) string);
    }

    public Expr<?> charAt(Expr<?> string, Expr<?> index) {
        return getZ3Context().mkAt((Expr<SeqSort<CharSort>>) string, (Expr<IntSort>) index);
    }

    public Expr<?> substring(Expr<?> string, Expr<?> beginIndex) {
        Expr<IntSort> substringLength = getZ3Context().mkSub(
                (Expr<IntSort>) this.length(string),
                (Expr<IntSort>) beginIndex
        );
        return getZ3Context().mkExtract((Expr<SeqSort<CharSort>>) string, (Expr<IntSort>) beginIndex, substringLength);
    }

    public Expr<?> substring(Expr<?> string, Expr<?> beginIndex, Expr<?> endIndex) {
        Expr<IntSort> substringLength = getZ3Context().mkSub(
                (Expr<IntSort>) endIndex,
                (Expr<IntSort>) beginIndex
        );
        return getZ3Context().mkExtract((Expr<SeqSort<CharSort>>) string, (Expr<IntSort>) beginIndex, substringLength);
    }

    public Expr<?> contains(Expr<?> string, Expr<?> s) {
        return getZ3Context().mkContains((Expr<SeqSort<CharSort>>) string, (Expr<SeqSort<CharSort>>) s);
    }

    public Expr<?> startsWith(Expr<?> string, Expr<?> prefix) {
        return getZ3Context().mkPrefixOf((Expr<SeqSort<CharSort>>) prefix, (Expr<SeqSort<CharSort>>) string);
    }

    public Expr<?> endsWith(Expr<?> string, Expr<?> suffix) {
        return getZ3Context().mkSuffixOf((Expr<SeqSort<CharSort>>) suffix, (Expr<SeqSort<CharSort>>) string);
    }

    public Expr<?> equals(Expr<?> string1, Expr<?> string2) {
        return getZ3Context().mkEq((Expr<SeqSort<CharSort>>) string1, (Expr<SeqSort<CharSort>>) string2);
    }
}