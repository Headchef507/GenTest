package com.hi.ms.gentest.experiment;

import com.github.javaparser.StaticJavaParser;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.Node;
import com.intellij.openapi.actionSystem.AnAction;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.ui.Messages;
import org.jetbrains.annotations.NotNull;

public class ExperimentTextBoxAction extends AnAction {

    @Override
    public void actionPerformed(@NotNull AnActionEvent e) {
        DumpAST dumpAST = new DumpAST();
        dumpAST.callFromAction(e);
        //Messages.InputDialog inputDialog = new Messages.InputDialog("write something", "anything", null, null, null);


        boolean dialogInProcess = true;
        while(dialogInProcess) {
            String questionSuffix = Messages.showInputDialog("write Java code to create unit tests", "anything", null);

            String question = "Create a unit test case for the following Abstract Syntax Tree \n";
            if(questionSuffix.equals("bye"))
                break;
            else {
                //TODO add current project

                ASTConstructor astConstructor = new ASTConstructor();
                question = "Create a unit test case for the following Abstract Syntax Tree \n" + dumpNodeStart(question);

            }
            String reply = CodeGemma7bLLMService.beginChatWithChatMemory(question);

            Messages.showInfoMessage(reply, "LLM Reply");
        }
        Messages.showInfoMessage("Thank you using GenTest", "LLM Reply");
    }
    public String dumpNodeStart(String question) {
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
        return dump;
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
