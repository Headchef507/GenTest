package com.hi.ms.gentest.experiment;

import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.diagnostic.Logger;
import com.intellij.openapi.project.Project;
import com.intellij.psi.*;
import com.intellij.lang.ASTNode;
import org.jetbrains.annotations.NotNull;

//ORIGIN: CHATGPT
public class DumpAST{

    private static final Logger LOG = Logger.getInstance("DumpJavaAST");

    //@Override
    //public void actionPerformed(@NotNull AnActionEvent e) {
    public void callFromAction(@NotNull AnActionEvent e) {
        Project project = e.getProject();
        PsiFileFactory psiFileFactory = PsiFileFactory.getInstance(project);

        String fileContent = "public class MyClass { public void myMethod() {} }";
        PsiFile psiFile = psiFileFactory.createFileFromText("MyClass.java", fileContent);
        //PsiFile psiFile = e.getData(CommonDataKeys.PSI_FILE);

        /*if (!(psiFile instanceof PsiJavaFile)) {
            LOG.info("Not a Java file.");
            return;
        }*/

        PsiFile javaFile = psiFile;

        StringBuilder sb = new StringBuilder();

        sb.append("===== PSI TREE =====\n");
        dumpPsi(javaFile, 0, sb);

        sb.append("\n\n===== RAW AST NODE TREE =====\n");
        dumpAst(javaFile.getNode(), 0, sb);

        LOG.info(sb.toString());
    }

    private void dumpPsi(PsiElement element, int indent, StringBuilder sb) {
        indent(sb, indent)
                .append(element.getClass().getSimpleName())
                .append(" : ")
                .append(truncate(element.getText()))
                .append("\n");

        for (PsiElement child : element.getChildren()) {
            dumpPsi(child, indent + 2, sb);
        }
    }

    private void dumpAst(ASTNode node, int indent, StringBuilder sb) {
        indent(sb, indent)
                .append(node.getElementType())
                .append(" : ")
                .append(truncate(node.getText()))
                .append("\n");

        for (ASTNode child = node.getFirstChildNode(); child != null; child = child.getTreeNext()) {
            dumpAst(child, indent + 2, sb);
        }
    }

    private StringBuilder indent(StringBuilder sb, int indent) {
        return sb.append(" ".repeat(Math.max(0, indent)));
    }

    private String truncate(String text) {
        text = text.replace("\n", "\\n");
        return text.length() > 30 ? text.substring(0, 30) + "..." : text;
    }
}