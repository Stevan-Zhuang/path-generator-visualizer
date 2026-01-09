package pathGeneration;

import com.github.javaparser.JavaParser;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.Node;
import com.github.javaparser.ast.body.MethodDeclaration;
import com.github.javaparser.ast.body.Parameter;
import com.github.javaparser.ast.stmt.*;

import java.util.*;

public class ControlFlowPathGenerator {

    private final String code;
    private final String functionName;

    public ControlFlowPathGenerator(String code, String functionName) {
        this.code = code;
        this.functionName = functionName;
    }

    public List<ControlFlowPath> generateControlFlowPaths() {
        JavaParser javaParser = new JavaParser();
        CompilationUnit compilationUnit = javaParser.parse(code).getResult().orElseThrow(() ->
                new IllegalArgumentException("Failed to parse the code"));

        MethodDeclaration targetMethod = compilationUnit.findAll(MethodDeclaration.class).stream()
                .filter(method -> method.getNameAsString().equals(functionName))
                .findFirst()
                .orElseThrow(() -> new NoSuchElementException("Method not found"));

        List<Parameter> parameters = new ArrayList<>(targetMethod.getParameters());
        return controlFlowPathBFS(getMethodFirstStatement(targetMethod), parameters);
    }

    private Statement getMethodFirstStatement(MethodDeclaration method) {
        if (method.getBody().isPresent()) {
            BlockStmt body = method.getBody().get();
            if (!body.getStatements().isEmpty()) {
                return body.getStatement(0);
            }
        }
        throw new IllegalArgumentException("The method has no statements.");
    }

    private Optional<Statement> getNextStatement(Node node) {
        return node.getParentNode()
                .flatMap(parent -> {
                    var siblings = parent.getChildNodes();
                    if (parent instanceof SwitchEntry parentEntry) {
                        if (parentEntry.getType() == SwitchEntry.Type.STATEMENT_GROUP && parent.getParentNode().isPresent()
                                && parent.getParentNode().get() instanceof SwitchStmt switchStmt) {
                            siblings = new ArrayList<>();
                            for (SwitchEntry entry : switchStmt.getEntries()) {
                                siblings.addAll(entry.getStatements());
                            }
                        }
                    }
                    int index = -1;
                    for (int i = 0; i < siblings.size(); i++) {
                        // Check for instance match via ==, .equals() will find duplicate statements
                        if (siblings.get(i) == node) {
                            index = i;
                            break;
                        }
                    }
                    if (index != -1 && index + 1 < siblings.size()) {
                        Node nextSibling = siblings.get(index + 1);
                        if (nextSibling instanceof Statement statement) {
                            return Optional.of(statement);
                        }
                    }
                    return Optional.empty();
                });
    }

    private Optional<Statement> getFirstStatementInIf(IfStmt ifStmt) {
        return ifStmt.getThenStmt()
                .toBlockStmt()
                .flatMap(blockStmt -> blockStmt.getStatements().stream().findFirst());
    }

    private Optional<Statement> getElseStatement(IfStmt ifStmt) {
        Optional<Statement> elseStmt = ifStmt.getElseStmt();
        if (elseStmt.isPresent()) {
            Statement statement = elseStmt.get();
            if (statement instanceof BlockStmt blockStmt) {
                if (!blockStmt.getStatements().isEmpty()) {
                    return Optional.of(blockStmt.getStatements().get(0));
                } else {
                    return Optional.empty();
                }
            }
        }
        return elseStmt;
    }

    private static Optional<Statement> getFirstStatementInSwitchEntry(SwitchEntry entry) {
        if (!entry.getStatements().isEmpty()) {
            Statement statement = entry.getStatements().get(0);
            if (statement instanceof BlockStmt) {
                return statement
                        .toBlockStmt()
                        .flatMap(blockStmt -> blockStmt.getStatements().stream().findFirst());
            } else {
                return Optional.of(statement);
            }
        }  else if (entry.getType() == SwitchEntry.Type.STATEMENT_GROUP) {
            // If statement group switch entry has no statements, find the next statement from any following entry
            return entry.getParentNode()
                    .flatMap(parent -> parent.findAll(SwitchEntry.class).stream()
                            .dropWhile(e -> e != entry)
                            .skip(1)
                            .flatMap(e -> e.getStatements().stream())
                            .findFirst());
        } else {
            return Optional.empty();
        }
    }

    private Optional<Statement> getFirstStatementInFor(ForStmt forStmt) {
        Optional<Statement> statement = Optional.ofNullable(forStmt.getBody());

        if (statement.isPresent()) {
            if (statement.get() instanceof BlockStmt) {
                return statement.get().toBlockStmt()
                        .flatMap(blockStmt -> blockStmt.getStatements().stream().findFirst());
            } else {
                return statement;
            }
        } else {
            return Optional.empty();
        }
    }

    private Optional<Statement> getFirstStatementInWhile(WhileStmt whileStmt) {
        Statement statement = whileStmt.getBody();

        if (statement instanceof BlockStmt) {
            return statement.toBlockStmt()
                    .flatMap(blockStmt -> blockStmt.getStatements().stream().findFirst());
        } else {
            return Optional.ofNullable(statement);
        }
    }

    private List<ControlFlowPath> controlFlowPathBFS(Statement firstStatement, List<Parameter> methodArgs) {
        return controlFlowPathBFSRecursion(Optional.of(firstStatement), methodArgs, new HashMap<>()).paths();
    }

    @SuppressWarnings("unchecked")
    private BFSResult controlFlowPathBFSRecursion(
            Optional<Statement> firstStatement,
            List<Parameter> methodArgs,
            Map<Statement, BFSResult> memo
    ) {
        List<ControlFlowPath> controlFlowPaths = new ArrayList<>();
        List<ControlFlowKeyword> controlFlowKeywords = new ArrayList<>();

        Queue<PathState> queue = new LinkedList<>();
        queue.add(new PathState(firstStatement, new ArrayList<>(), new ArrayList<>()));
        while (!queue.isEmpty()) {
            PathState currentState = queue.poll();
            List<Statement> currentPath = currentState.path;
            List<Boolean> currentNegateIfs = currentState.negateIfs;

            if (currentState.node.isEmpty()) {
                controlFlowPaths.add(new ControlFlowPath(
                        methodArgs,
                        new ArrayList<>(currentPath),
                        new ArrayList<>(currentNegateIfs)
                ));
                controlFlowKeywords.add(ControlFlowKeyword.NONE);
                continue;
            }
            Statement currentNode = currentState.node.get();

            List<Statement> newPath = new ArrayList<>(currentPath);
            newPath.add(currentNode);

            Optional<Statement> nextNode = getNextStatement(currentNode);

            switch (currentNode) {
                case ReturnStmt returnStmt -> {
                    controlFlowPaths.add(new ControlFlowPath(
                            methodArgs,
                            new ArrayList<>(newPath),
                            new ArrayList<>(currentNegateIfs)
                    ));
                    controlFlowKeywords.add(ControlFlowKeyword.RETURN);
                }
                case ContinueStmt continueStmt -> {
                    controlFlowPaths.add(new ControlFlowPath(
                            methodArgs,
                            new ArrayList<>(newPath),
                            new ArrayList<>(currentNegateIfs)
                    ));
                    controlFlowKeywords.add(ControlFlowKeyword.CONTINUE);
                }
                case BreakStmt breakStmt -> {
                    controlFlowPaths.add(new ControlFlowPath(
                            methodArgs,
                            new ArrayList<>(newPath),
                            new ArrayList<>(currentNegateIfs)
                    ));
                    controlFlowKeywords.add(ControlFlowKeyword.BREAK);
                }
                case IfStmt ifStmt -> {
                    BFSResult result = bfsIfRecursion(ifStmt, methodArgs, memo);

                    Set<ControlFlowKeyword> keywordsToCheck = Set.of(ControlFlowKeyword.NONE);
                    processResult(methodArgs, result, currentPath, currentNegateIfs, queue, nextNode, controlFlowPaths, controlFlowKeywords, keywordsToCheck);
                }
                case SwitchStmt switchStmt -> {
                    BFSResult result = bfsSwitchRecursion(switchStmt, methodArgs, memo);

                    Set<ControlFlowKeyword> keywordsToCheck = Set.of(ControlFlowKeyword.NONE, ControlFlowKeyword.BREAK);
                    processResult(methodArgs, result, newPath, currentNegateIfs, queue, nextNode, controlFlowPaths, controlFlowKeywords, keywordsToCheck);
                }
                case ForStmt forStmt -> {
                    BFSResult result = bfsForLoop(forStmt, methodArgs, memo);

                    Set<ControlFlowKeyword> keywordsToCheck = Set.of(ControlFlowKeyword.NONE, ControlFlowKeyword.BREAK, ControlFlowKeyword.CONTINUE);
                    processResult(methodArgs, result, currentPath, currentNegateIfs, queue, nextNode, controlFlowPaths, controlFlowKeywords, keywordsToCheck);
                }
                case WhileStmt whileStmt -> {
                    BFSResult result = bfsWhileLoop(whileStmt, methodArgs, memo);

                    Set<ControlFlowKeyword> keywordsToCheck = Set.of(ControlFlowKeyword.NONE, ControlFlowKeyword.BREAK, ControlFlowKeyword.CONTINUE);
                    processResult(methodArgs, result, currentPath, currentNegateIfs, queue, nextNode, controlFlowPaths, controlFlowKeywords, keywordsToCheck);
                }
                default -> queue.add(new PathState(nextNode, newPath, currentNegateIfs));
            }
        }
        return new BFSResult(controlFlowPaths, controlFlowKeywords);
    }

    private static void processResult(List<Parameter> methodArgs, BFSResult result, List<Statement> currentPath,
                                      List<Boolean> currentNegateIfs, Queue<PathState> queue, Optional<Statement> nextNode,
                                      List<ControlFlowPath> controlFlowPaths, List<ControlFlowKeyword> controlFlowKeywords, Set<ControlFlowKeyword> keywordsToCheck) {
        for (int pathIdx = 0; pathIdx < result.paths.size(); pathIdx++) {
            ControlFlowPath path = result.paths.get(pathIdx);
            ControlFlowKeyword controlFlowKeyword = result.keyword().get(pathIdx);

            List<Statement> newPath = new ArrayList<>(currentPath);
            newPath.addAll(path.statements());
            List<Boolean> newNegateIfs = new ArrayList<>(currentNegateIfs);
            newNegateIfs.addAll(path.negateIfs());

            if (keywordsToCheck.contains(controlFlowKeyword)) {
                queue.add(new PathState(nextNode, newPath, newNegateIfs));
            } else {
                controlFlowPaths.add(new ControlFlowPath(
                        methodArgs,
                        newPath,
                        newNegateIfs
                ));
                controlFlowKeywords.add(controlFlowKeyword);
            }
        }
    }

    private BFSResult bfsIfRecursion(
            IfStmt ifStmt,
            List<Parameter> methodArgs,
            Map<Statement, BFSResult> memo
    ) {
        if (memo.containsKey(ifStmt)) {
            return memo.get(ifStmt);
        }
        List<ControlFlowPath> resultPaths = new ArrayList<>();
        List<ControlFlowKeyword> controlFlowKeywords = new ArrayList<>();

        List<Statement> currentPath = new ArrayList<>();
        List<Boolean> negateIfs = new ArrayList<>();
        IfStmt currentIf = ifStmt;
        Optional<Statement> elseStatement;
        while (true) {
            BFSResult ifResult = controlFlowPathBFSRecursion(getFirstStatementInIf(currentIf), methodArgs, memo);
            currentPath.add(currentIf);
            List<Boolean> negateIfsTaken = new ArrayList<>(negateIfs);
            negateIfsTaken.add(false);
            resultPaths.addAll(mergePaths(methodArgs, currentPath, ifResult, negateIfsTaken));
            controlFlowKeywords.addAll(ifResult.keyword());
            negateIfs.add(true);

            elseStatement = getElseStatement(currentIf);
            if (elseStatement.isPresent() && elseStatement.get() instanceof IfStmt elseStmt) {
                currentIf = elseStmt;
            } else {
                break;
            }
        }
        BFSResult elseResult = controlFlowPathBFSRecursion(elseStatement, methodArgs, memo);
        resultPaths.addAll(mergePaths(methodArgs, currentPath, elseResult, negateIfs));
        controlFlowKeywords.addAll(elseResult.keyword());

        BFSResult finalResult = new BFSResult(resultPaths, controlFlowKeywords);
        memo.put(ifStmt, finalResult);
        return finalResult;
    }

    private BFSResult bfsSwitchRecursion(
            SwitchStmt switchStmt,
            List<Parameter> methodArgs,
            Map<Statement, BFSResult>
                    memo
    ) {
        if (memo.containsKey(switchStmt)) {
            return memo.get(switchStmt);
        }
        List<ControlFlowPath> resultPaths = new ArrayList<>();
        List<ControlFlowKeyword> controlFlowKeywords = new ArrayList<>();

        boolean hasDefault = false;
        for (SwitchEntry entry : switchStmt.getEntries()) {
            BFSResult result = controlFlowPathBFSRecursion(getFirstStatementInSwitchEntry(entry), methodArgs, memo);
            List<Boolean> negateIfs = new ArrayList<>();
            for (SwitchEntry e : switchStmt.getEntries()) {
                negateIfs.add(entry != e);
            }
            resultPaths.addAll(mergePaths(
                    methodArgs, new ArrayList<>(), result, negateIfs
            ));
            controlFlowKeywords.addAll(result.keyword());

            if (entry.isDefault()) {
                hasDefault = true;
            }
        }

        if (!hasDefault) {
            List<Boolean> negateIfs = new ArrayList<>(Arrays.asList(new Boolean[switchStmt.getEntries().size()]));
            Collections.fill(negateIfs, true);

            BFSResult result = controlFlowPathBFSRecursion(Optional.empty(), methodArgs, memo);
            resultPaths.addAll(mergePaths(methodArgs, new ArrayList<>(), result, negateIfs));
            controlFlowKeywords.addAll(result.keyword());
        }

        BFSResult finalResult = new BFSResult(resultPaths, controlFlowKeywords);
        memo.put(switchStmt, finalResult);
        return finalResult;
    }

    private BFSResult bfsForLoop(
            ForStmt forStmt,
            List<Parameter> methodArgs,
            Map<Statement, BFSResult> memo
    ) {
        if (memo.containsKey(forStmt)) {
            return memo.get(forStmt);
        }
        List<ControlFlowPath> resultPaths = new ArrayList<>();
        List<ControlFlowKeyword> controlFlowKeywords = new ArrayList<>();

        List<Statement> currentPath = new ArrayList<>();
        List<Boolean> negateIfs = new ArrayList<>();

        BFSResult forResult = controlFlowPathBFSRecursion(getFirstStatementInFor(forStmt), methodArgs, memo);
        currentPath.add(forStmt);
        List<Boolean> negateIfsTaken = new ArrayList<>(negateIfs);

        if (forStmt.getCompare().isPresent()) {
            negateIfsTaken.add(false);
            resultPaths.addAll(mergePaths(methodArgs, currentPath, forResult, negateIfsTaken));
            controlFlowKeywords.addAll(forResult.keyword());
            negateIfs.add(true);

            BFSResult notTakenFor = controlFlowPathBFSRecursion(Optional.empty(), methodArgs, memo);
            resultPaths.addAll(mergePaths(methodArgs, currentPath, notTakenFor, negateIfs));
            controlFlowKeywords.addAll(notTakenFor.keyword());
        } else {
            resultPaths.addAll(mergePaths(methodArgs, currentPath, forResult, negateIfsTaken));
            controlFlowKeywords.addAll(forResult.keyword());
        }

        BFSResult finalResult = new BFSResult(resultPaths, controlFlowKeywords);
        memo.put(forStmt, finalResult);
        return finalResult;
    }

    private BFSResult bfsWhileLoop(
            WhileStmt whileStmt,
            List<Parameter> methodArgs,
            Map<Statement, BFSResult> memo
    ) {
        if (memo.containsKey(whileStmt)) {
            return memo.get(whileStmt);
        }
        List<ControlFlowPath> resultPaths = new ArrayList<>();
        List<ControlFlowKeyword> controlFlowKeywords = new ArrayList<>();

        List<Statement> currentPath = new ArrayList<>();
        List<Boolean> negateIfs = new ArrayList<>();

        BFSResult whileResult = controlFlowPathBFSRecursion(getFirstStatementInWhile(whileStmt), methodArgs, memo);
        currentPath.add(whileStmt);
        List<Boolean> negateIfsTaken = new ArrayList<>(negateIfs);
        negateIfsTaken.add(false);
        resultPaths.addAll(mergePaths(methodArgs, currentPath, whileResult, negateIfsTaken));
        controlFlowKeywords.addAll(whileResult.keyword());
        negateIfs.add(true);

        BFSResult notTakenFor = controlFlowPathBFSRecursion(Optional.empty(), methodArgs, memo);
        resultPaths.addAll(mergePaths(methodArgs, currentPath, notTakenFor, negateIfs));
        controlFlowKeywords.addAll(notTakenFor.keyword());

        BFSResult finalResult = new BFSResult(resultPaths, controlFlowKeywords);
        memo.put(whileStmt, finalResult);
        return finalResult;
    }

    private static List<ControlFlowPath> mergePaths(
            List<Parameter> methodArgs,
            List<Statement> currentPath,
            BFSResult result,
            List<Boolean> currentNegateIfs
    ) {
        List<ControlFlowPath> resultPaths = new ArrayList<>();
        for (ControlFlowPath resultPath : result.paths) {
            List<Statement> branchPath = new ArrayList<>(currentPath);
            branchPath.addAll(resultPath.statements());
            List<Boolean> branchNegateIfs = new ArrayList<>(currentNegateIfs);
            branchNegateIfs.addAll(resultPath.negateIfs());
            resultPaths.add(new ControlFlowPath(
                    methodArgs, branchPath, branchNegateIfs
            ));
        }
        return resultPaths;
    }
    
    private record PathState(
            Optional<Statement> node,
            List<Statement> path,
            List<Boolean> negateIfs
    ) {}

    private record BFSResult(List<ControlFlowPath> paths, List<ControlFlowKeyword> keyword) {}

    private enum ControlFlowKeyword {
        RETURN,
        BREAK,
        CONTINUE,
        NONE
    }
}
