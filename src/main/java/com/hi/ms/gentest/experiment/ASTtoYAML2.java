package com.hi.ms.gentest.experiment;

import com.github.javaparser.ast.Node;
import com.github.javaparser.ast.visitor.GenericVisitorAdapter;

public class ASTtoYAML2 {

//    public static void main(String[] args) throws IOException {
//        // Read and parse source file
//        FileInputStream in = new FileInputStream("Calculator.java");
//        CompilationUnit cu = StaticJavaParser.parse(in);
//
//        // Use StringBuilder to store YAML as a string
//        StringBuilder yamlBuilder = new StringBuilder();
//
//        // Build YAML representation in memory
//        yamlBuilder.append("CompilationUnit:\n");
//        cu.accept(new YAMLVisitor(), "  ");
//
//        // Store final YAML in variable
//        String astYAML = yamlBuilder.toString();
//
//        // Print it (optional)
//        System.out.println("===========ASTtoYAML2============");
//        System.out.println(astYAML);
//        System.out.println("===========ASTtoYAML2 END============");
//
//        // You now have the AST YAML stored as a variable
//        // Example usage:
//        // Files.write(Path.of("ast.yaml"), astYAML.getBytes());
//    }

    private static class YAMLVisitor extends GenericVisitorAdapter<Void, String> {

        private void print(StringBuilder builder, String indent, String key, Object value) {
            builder.append(indent).append(key).append(": ").append(value).append("\n");
        }

        private String nextIndent(String indent) {
            return indent + "  ";
        }

        // Overloaded accept method to carry the StringBuilder
        public Void accept(Node node, String indent, StringBuilder builder) {
            node.accept(this, indent);
            return null;
        }

        @Override
        public Void visit(com.github.javaparser.ast.body.ClassOrInterfaceDeclaration n, String indent) {
            StringBuilder builder = ASTtoYAMLContext.builder;
            print(builder, indent, "ClassDeclaration", n.getName());
            String next = nextIndent(indent);
            print(builder, next, "Modifiers", n.getModifiers());
            print(builder, next, "Name", n.getName());
            builder.append(next).append("Body:\n");
            for (Node member : n.getMembers()) {
                ASTtoYAMLContext.builder = builder;
                member.accept(this, nextIndent(next));
            }
            return null;
        }

        @Override
        public Void visit(com.github.javaparser.ast.body.MethodDeclaration n, String indent) {
            StringBuilder builder = ASTtoYAMLContext.builder;
            print(builder, indent, "MethodDeclaration", n.getName());
            String next = nextIndent(indent);
            print(builder, next, "Modifiers", n.getModifiers());
            print(builder, next, "ReturnType", n.getType());
            print(builder, next, "Name", n.getName());
            builder.append(next).append("Parameters:\n");
            String paramIndent = nextIndent(next);
            n.getParameters().forEach(param ->
                    builder.append(paramIndent).append("- Parameter: ").append(param.getType())
                            .append(" ").append(param.getName()).append("\n")
            );
            builder.append(next).append("Body:\n");
            n.getBody().ifPresent(b -> {
                ASTtoYAMLContext.builder = builder;
                b.accept(this, nextIndent(next));
            });
            return null;
        }

        @Override
        public Void visit(com.github.javaparser.ast.stmt.ReturnStmt n, String indent) {
            StringBuilder builder = ASTtoYAMLContext.builder;
            print(builder, indent, "ReturnStatement", "");
            n.getExpression().ifPresent(expr -> {
                ASTtoYAMLContext.builder = builder;
                expr.accept(this, nextIndent(indent));
            });
            return null;
        }

        @Override
        public Void visit(com.github.javaparser.ast.expr.BinaryExpr n, String indent) {
            StringBuilder builder = ASTtoYAMLContext.builder;
            print(builder, indent, "BinaryExpression", "'" + n.getOperator() + "'");
            String next = nextIndent(indent);
            print(builder, next, "Left", "Identifier(" + n.getLeft() + ")");
            print(builder, next, "Right", "Identifier(" + n.getRight() + ")");
            return null;
        }
    }

    // Helper class to hold current StringBuilder context (simplifies recursion)
    private static class ASTtoYAMLContext {
        static StringBuilder builder;
    }
}
