package com.hi.ms.gentest.experiment;

import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.Node;
import com.github.javaparser.ast.visitor.GenericVisitorAdapter;

public class ASTtoYAML {

    private static class ASTVisitor extends GenericVisitorAdapter<Void, String> {

        private void printNode(String indent, String label) {
            System.out.println(indent + label);
        }

        private String nextIndent(String indent) {
            return indent + "    ";
        }

        @Override
        public Void visit(CompilationUnit n, String indent) {
            // handled in main
            return super.visit(n, indent);
        }

        @Override
        public Void visit(com.github.javaparser.ast.body.ClassOrInterfaceDeclaration n, String indent) {
            printNode(indent + "└── ", "ClassDeclaration: " + n.getName());
            String childIndent = nextIndent(indent);
            printNode(childIndent + "├── ", "Modifiers: " + n.getModifiers());
            printNode(childIndent + "├── ", "Name: " + n.getName());
            printNode(childIndent + "└── ", "Body:");
            for (Node member : n.getMembers()) {
                member.accept(this, childIndent + "    ");
            }
            return null;
        }

        @Override
        public Void visit(com.github.javaparser.ast.body.MethodDeclaration n, String indent) {
            printNode(indent + "└── ", "MethodDeclaration: " + n.getName());
            String childIndent = nextIndent(indent);
            printNode(childIndent + "├── ", "Modifiers: " + n.getModifiers());
            printNode(childIndent + "├── ", "ReturnType: " + n.getType());
            printNode(childIndent + "├── ", "Name: " + n.getName());
            printNode(childIndent + "├── ", "Parameters:");
            for (var param : n.getParameters()) {
                printNode(childIndent + "│   ├── ", "Parameter: " + param.getType() + " " + param.getName());
            }
            printNode(childIndent + "└── ", "Body:");
            n.getBody().ifPresent(b -> b.accept(this, childIndent + "    "));
            return null;
        }

        @Override
        public Void visit(com.github.javaparser.ast.stmt.ReturnStmt n, String indent) {
            printNode(indent + "└── ", "ReturnStatement");
            String childIndent = nextIndent(indent);
            n.getExpression().ifPresent(expr -> expr.accept(this, childIndent));
            return null;
        }

        @Override
        public Void visit(com.github.javaparser.ast.expr.BinaryExpr n, String indent) {
            printNode(indent + "└── ", "BinaryExpression: '" + n.getOperator() + "'");
            String childIndent = nextIndent(indent);
            printNode(childIndent + "├── ", "Left: Identifier(" + n.getLeft() + ")");
            printNode(childIndent + "└── ", "Right: Identifier(" + n.getRight() + ")");
            return null;
        }
    }
}