/*
PSIFile Doc
ChatGPT
 */
package com.hi.ms.gentest.experiment;

import com.github.javaparser.JavaParser;
import com.github.javaparser.StaticJavaParser;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.Node;
import com.github.javaparser.printer.YamlPrinter;
import com.intellij.openapi.actionSystem.AnAction;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.Messages;
import com.intellij.openapi.vfs.LocalFileSystem;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.psi.PsiFile;
import com.intellij.psi.PsiFileFactory;
import com.intellij.psi.PsiManager;
import com.intellij.psi.impl.DebugUtil;
import org.jetbrains.annotations.NotNull;


import org.eclipse.jdt.core.dom.*;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

public class ExperimentHelloWorld extends AnAction {
    @Override
    public void actionPerformed(@NotNull AnActionEvent e) {
        dumpNodeStart();
        String code = "public class HelloWorldAction { public void sayHello() { System.out.println(\"Hello, World!\"); } }";
        JavaParser javaParser = new JavaParser();

        //chatGPT(code);
        geminiIdea(e);
        geminiIdeaWithLambdaFilters(e);

        Project project = e.getProject();
        //PsiFile psiFile = e.getData(CommonDataKeys.PSI_FILE);
        PsiFileFactory psiFileFactory = PsiFileFactory.getInstance(project);
        String fileContent = "public class MyClass { public void myMethod() {} }";
        PsiFile psiFil2e = psiFileFactory.createFileFromText("MyClass.java", fileContent);
        chatGPTPSI(psiFil2e);

        /*
        System.out.println("\n===========Starting PsiMethod PART===========\n");
        for(PsiElement psiElement : psiFil2e.getChildren()) {
            PsiMethod containingMethod = PsiTreeUtil.getParentOfType(psiElement, PsiMethod.class);
            findMethodCalls(containingMethod);
        }
        System.out.println("\n===========Ending PsiMethod PART===========\n");

         */

        System.out.println("\n===========Starting ActionPerformed PART===========\n");
        System.out.println(psiFil2e.getText());
        System.out.println(psiFil2e.getNode().toString());
        System.out.println("\n===========Ending ActionPerformed PART===========\n");
        //ParseResult<CompilationUnit> cu = javaParser.parse(code);
        //PsiFile psiFile = javaParser.parse(new StringReader(code));
        CompilationUnit cu = StaticJavaParser.parse(code);
        YamlPrinter printer = new YamlPrinter(true);
        //System.out.println(printer.output(cu));
        //System.out.println(cu);
        //System.out.println(cu.getResult().toString());
        //System.out.println(javaParser.parseExplicitConstructorInvocationStmt(cu.getResult().toString()));
        Messages.showInfoMessage("Hello World", "Info");
    }
    public void chatGPT(){
        String source =
                "public class Hello { void greet() { System.out.println(\"hi\"); } }";

        ASTParser parser = ASTParser.newParser(AST.JLS17); // Java 17
        parser.setSource(source.toCharArray());

        Map<String, String> options = new HashMap<>();
        parser.setCompilerOptions(options);

//        CompilationUnit cu = (CompilationUnit) parser.createAST(null);
//        cu.accept(new ASTVisitor() {
//            @Override
//            public boolean visit(MethodDeclaration node) {
//                System.out.println("Method: " + node.getName());
//                return super.visit(node);
//            }
//        });
    }
    public PsiFile getPsiFileFromPath(Project project, String filePath) {
        // 1. Obtain VirtualFile from the file path
        File ioFile = new File(filePath);
        VirtualFile virtualFile = LocalFileSystem.getInstance().findFileByIoFile(ioFile);

        if (virtualFile == null) {
            System.out.println("VirtualFile not found for path: " + filePath);
            return null;
        }

        // 2. Obtain PsiFile from the VirtualFile
        PsiFile psiFile = PsiManager.getInstance(project).findFile(virtualFile);

        if (psiFile == null) {
            System.out.println("PsiFile not found for VirtualFile: " + virtualFile.getPath());
        }

        return psiFile;
    }

    public void codeformationTemp(@NotNull AnActionEvent e){

//        Project project = e.getProject();
//        PsiFileFactory psiFileFactory = PsiFileFactory.getInstance(project);
//
//        String fileContent = "public class MyClass { public void myMethod() {} }";
//        PsiFile psiFile = psiFileFactory.createFileFromText("MyClass.java", fileContent);
//        FormattingModelProvider.createFormattingModelForPsiFile(psiFile, );
    }

    /**
     * Gemini response to "Is there a tool that prints every node in AST java"
     *
     * Several tools and libraries can be used to print every node in a Java Abstract Syntax Tree (AST):
     * JavaParser: This is a popular open-source library for parsing Java code and manipulating its AST.
     * You can traverse the AST using its visitor pattern or by iterating through child nodes and print
     * information about each node as you encounter it.
     */
    public void geminiIdea(AnActionEvent e){

        System.out.println("\n===========Starting Gemini Idea===========\n");
        String code = "class MyClass { void myMethod() { System.out.println(\"Hello\"); } }";
        CompilationUnit cu = StaticJavaParser.parse(code);

        cu.walk(node ->
                System.out.println(node.getClass().getSimpleName() + ": " + node.toString()));

        System.out.println("\n===========Ending Gemini Idea===========\n");
    }
    public void geminiIdeaWithLambdaFilters(AnActionEvent e){

        System.out.println("\n===========Starting Gemini Idea With Filters===========\n");
        String code = "class MyClass { void myMethod() { System.out.println(\"Hello\"); } }";
        CompilationUnit cu = StaticJavaParser.parse(code);

        cu.walk(node -> {
            if((!node.toString().contains("MethodCallExpr") || !node.toString().contains("ExpressionStmt"))) {
                System.out.println("===========NODE START===========");
                System.out.println(node.getClass().getSimpleName() + ": " + node.toString());
                System.out.println("=========== NODE END ===========");
            }
        });

        System.out.println("\n===========Ending Gemini Idea With Filters===========\n");
    }
    /*
    public void chatGPTJavaAST(String sourceCode){
        System.out.println("\n===========Starting CHATGPT PART===========\n");
        //CompilationUnit cu = JavaParser.parse(sourceCode);
        CompilationUnit cu = StaticJavaParser.parse(sourceCode);
        System.out.println(cu.toString());        // Pretty-printed code
        System.out.println(cu.toString(PrettyPrinterConfiguration.PrintMode.DEBUG)); // AST with structure
        System.out.println("\n===========Ending CHATGPT PART===========\n");
    }

     */
    public void chatGPTPSI(PsiFile psiFile){
        System.out.println("\n===========Starting CHATGPT PSI PART===========\n");
        //CompilationUnit cu = JavaParser.parse(sourceCode);
        String treeDump = DebugUtil.psiToString(psiFile, /* showOffsets = */ true);
        System.out.println(treeDump);
        System.out.println("\n===========Ending CHATGPT PSI PART===========\n");
    }
    /*
        public void printCompact(Node node, int indent) {
            String indentation = "  ".repeat(indent);

            // Start with the node type
            StringBuilder sb = new StringBuilder();
            sb.append(indentation).append(node.getClass().getSimpleName());

            // Add important metadata if present
            node.getOptionalChildLabel().ifPresent(label -> sb.append(" label=").append(label));

            node.getRange().ifPresent(range -> {
                // don't show full range, just #lines spanned if >1
                int lines = range.end.line - range.begin.line + 1;
                if (lines > 1) sb.append(" lines=").append(lines);
            });

            node.getMetaModel().getDeclaredPropertyMetaModels().forEach(pm -> {
                if (pm.isAttribute() && pm.getValue(node).isPresent()) {
                    Object val = pm.getValue(node).get();
                    if (val instanceof String s && !s.isBlank()) {
                        if (s.length() > 30) s = s.substring(0, 30) + "...";
                        sb.append(" ").append(pm.getName()).append("=").append(s);
                    }
                }
            });

            System.out.println(sb);

            // Recurse into children
            for (Node child : node.getChildNodes()) {
                printCompact(child, indent + 1);
            }
        }
        */
/*

        public void findMethodCalls(PsiMethod method) {

            PsiCodeBlock body = method.getBody();
            if (body != null) {
                for (PsiStatement statement : body.getStatements()) {
                    if (statement instanceof PsiExpressionStatement) {
                        PsiExpression expression = ((PsiExpressionStatement) statement).getExpression();
                        if (expression instanceof PsiMethodCallExpression) {
                            PsiMethodCallExpression methodCall = (PsiMethodCallExpression) expression;
                            System.out.println("Found method call: " + methodCall.getMethodExpression().getReferenceName());
                        }
                    }
                }
            }
        }

 */
    public void dumpNodeStart() {
        System.out.println("\n===========Starting DUMP NODE===========\n");
        String source = """
            public class OrderService {
              public void createOrder(int quantity) {
                if(quantity > 0) {
                  System.out.println("Order created");
                }
              }
            }
            """;

        CompilationUnit cu = StaticJavaParser.parse(source);

        String dump = dumpNode(cu, 0);
        System.out.println(dump);
        System.out.println("\n===========Ending DUMP NODE===========\n");
    }

    private String dumpNode(Node node,int depth) {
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
/*
    private static String dumpPsi(com.intellij.psi.PsiElement element, int depth) {
        String indent = "  ".repeat(depth);
        StringBuilder sb = new StringBuilder();

        // print node type
        sb.append(indent).append(element.getClass().getSimpleName());


        // attach names for interesting PSI nodes
        if (element instanceof com.intellij.psi.PsiClass psiClass) {
            sb.append(" name=").append(psiClass.getName());
        } else if (element instanceof com.intellij.psi.PsiMethod psiMethod) {
            sb.append(" name=").append(psiMethod.getName());
        } else if (element instanceof com.intellij.psi.PsiVariable psiVar) {
            sb.append(" name=").append(psiVar.getName());
        }

        sb.append("\n");

        // recurse into children
        for (var child : element.getChildren()) {
            sb.append(dumpPsi(child, depth + 1));
        }
        return sb.toString();
    }

 */








}
