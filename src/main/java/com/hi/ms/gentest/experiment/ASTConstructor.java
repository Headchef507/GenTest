package com.hi.ms.gentest.experiment;

import com.github.javaparser.StaticJavaParser;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.Node;

public class ASTConstructor {
    public String dumpNodeStart(String source) {
        CompilationUnit cu = StaticJavaParser.parse(source);

        return dumpNode(cu, 0);
    }

    private String dumpNode(Node node, int depth) {
        String indent = "  ".repeat(depth);
        StringBuilder sb = new StringBuilder();
        sb.append(indent)
                .append(node.getClass().getSimpleName());
        if (node instanceof com.github.javaparser.ast.body.MethodDeclaration) {
            sb.append(" name=")
                    .append(((com.github.javaparser.ast.body.MethodDeclaration) node).getName());
        }
        sb.append("\n");

        for (Node child : node.getChildNodes()) {
            sb.append(dumpNode(child, depth + 1));
        }
        return sb.toString();
    }
}
