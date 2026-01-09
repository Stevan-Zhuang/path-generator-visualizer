package solver;

import com.github.javaparser.ast.Node;
import com.github.javaparser.ast.stmt.IfStmt;
import com.github.javaparser.ast.stmt.Statement;
import com.github.javaparser.ast.stmt.SwitchEntry;
import com.github.javaparser.ast.stmt.SwitchStmt;
import pathGeneration.ControlFlowPath;
import pathGeneration.ControlFlowPathGenerator;

import java.util.List;

public class Mock {
    public static void main(String[] args) {
        Mock.mockPathGenerate();
    }

    public static void mockPathGenerate() {
        String code = """
                public class Example {
                    public void lectureExample(int a) {
                        int x = 42;
                        int y = a;
                        int z = 4;
                        int w = 14;
                        if(y > 0) {
                            y = z;
                            x = x + w;
                        }
                        if(y < 0) {
                            x = x + y;
                        }
                        print(x);
                    }
                    public void switchExample(int a) {
                        int i = 1;
                        switch (a) {
                            case 0:
                                i = 0;
                            case 1:
                            case 2:
                                i = 2;
                            default:
                                i = 3;
                        }
                        if (i == 2) {}
                    }
                    public void switchAltExample(int a) {
                        int i = 1;
                        switch (a) {
                            case 1 -> i = 1;
                            case 2 -> {
                                i = 2;
                                i = 20;
                            }
                            default -> i = 3;
                        }
                        if (i == 2) {}
                    }
                    public void ifElseExample(int a, String b) {
                        if (b.startsWith("foo")) {
                            a = b.length();
                        } else if (b.endsWith("bar")) {
                            a = 100;
                        } else {
                            return;
                        }
                        a -= 5;
                        if (a == 15) {}
                    }
                    public void ifReturnExample(int a, String b) {
                        if (a == 15) {
                            if (b.startsWith("foo")) {
                                a = b.length();
                            } else if (b.endsWith("bar")) {
                                a = 100;
                            } else {
                                return;
                                if (a == 100) {}
                            }
                            a -= 5;
                        }
                    }
                }
                """;
        String methodName = "switchExample";
        ControlFlowPathGenerator controlFlowPathGenerator = new ControlFlowPathGenerator(code, methodName);
        List<ControlFlowPath> paths = controlFlowPathGenerator.generateControlFlowPaths();
        for (ControlFlowPath path : paths) {
            //System.out.println(path);

            for (Node s : path.statements()) {
                if (s instanceof IfStmt ifStmt) {
                    System.out.println("If " + ifStmt.getCondition());
                } else if (s instanceof SwitchStmt switchStmt) {
                    System.out.println("Switch " + switchStmt.getSelector());
                } else if (s instanceof SwitchEntry switchEntry) {
                    System.out.println(switchEntry.getLabels());
                } else {
                    System.out.println(s);
                }
            }

            System.out.println(path.negateIfs());
            //System.out.println(ConstraintSolver.solveSinglePath(path));
            System.out.println("\n------------------------------");
        }
    }
}
