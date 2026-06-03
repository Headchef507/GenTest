package com.hi.ms.gentest.service;

import com.github.javaparser.StaticJavaParser;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.ImportDeclaration;
import com.github.javaparser.ast.NodeList;
import com.intellij.openapi.project.Project;
import com.intellij.psi.PsiFile;
import com.intellij.psi.search.FilenameIndex;
import com.intellij.psi.search.GlobalSearchScope;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class PromptCreator {
    public String createPrompt(String p_currentFile, String userDialog){
        String rslt = "";
        String currentFile = simplifyCodeString(p_currentFile) + "\n";
        String preFix = "Check out the this Java code: \n" + currentFile;
        String rsltStart;
        if(userDialog.equals("all"))
            rsltStart = "Only reply with Java unit test case for the Java Code above. Write the same package from original code into unit test and use that to include an import in the unit test case to the original code. Include imports from original code into the test class if needed.\n";
//01.03       rsltStart = "Only create and print a Java unit test case for the Java Code above. Include an import in the unit test case to the original code and include imports from original code into the test class if needed. Write the same package from original code into unit test \n";
//            rsltStart = "Only create and print a Java unit test case for the Java Code above\n";
//            rsltStart = "Only create and print a Java unit test case for the following Java Code. Write the same package from original code into unit test \n";
        else if(userDialog.contains(",")){
            //TODO unknown dependency String methodNamesFromPsiFile = extractMethodNames(psiFile);
            List<String> methodNames = Arrays.asList(userDialog.split(",")).stream().filter(a -> currentFile.contains(a)).toList();
            rsltStart = "Only create and print a Java unit test cases for the following methods " + methodNames + "They are found in the Code above. Include an import in the unit test case to the original code. \n";
        }
        else if(currentFile.contains(userDialog))
            rsltStart = "Only create and print a Java unit test case for the method" + userDialog + "that is found in the previous Code. Include an import in the unit test case to the original code. \n";
        else
            rsltStart = "Only create and print a Java unit test case for the previous Java Code \n";

        rslt = preFix + rsltStart;
/*
        List<String> importList = extractImports(currentFile, project);
        if(importList != null && !importList.isEmpty())
            rslt = rslt + "\nNOTE the following code has these imports. Do not add the imports in original code but only have it in mind while creating tests. Here are the imports code\n" + importList;

//rslt = rslt + "\n" + preFix + rsltStart + currentFile
        */

        rslt = rslt +"Do NOT include changes to pom in your reply";

        System.out.println(rslt);
        return rslt;
    }


    public List<String> extractImports(String code, Project project) {
        CompilationUnit cu = StaticJavaParser.parse(code);
        NodeList<ImportDeclaration> importDeclarationNodeList =  cu.getImports();

        List<String> importsCode = new ArrayList<>();
        for(ImportDeclaration importDeclaration : importDeclarationNodeList) {
            String importDeclarationName = String.valueOf(importDeclaration.getName());

            //REF https://stackoverflow.com/questions/7347856/how-to-convert-a-string-into-an-arraylist
            List<String> importDeclarationNameSections = new ArrayList<>(Arrays.asList(importDeclarationName.split("\\.")));

            PsiFile importPsiFile = getImportFiles(importDeclarationNameSections, project);

            if(importPsiFile != null) {
                String importsCodeString = simplifyImportsCode(importPsiFile);

                importsCode.add(importsCodeString);
            }
        }

        return importsCode;
    }

/*
    //TODO need to fix dependencies
    //https://intellij-support.jetbrains.com/hc/en-us/community/posts/206771545-How-do-I-get-method-list-from-PsiFile-or-VirtualFile#:~:text=If%20you%20want%20to%20search%20methods%20for%20another%20languages%20you,Permalink
    //Gemini
    public String extractMethodNames(PsiFile psiFile) {
        List<PsiElement> psiElements = Arrays.asList(psiFile.getChildren());
        List<PsiMethod> psiMethods = psiElements.stream().filter(a -> a instanceof PsiMethod).map(a -> (PsiMethod)a).collect(Collectors.toList());

        List<String> methodNames = psiMethods.stream().map(psiMethod -> psiMethod.getName()).collect(Collectors.toList());
        return methodNames.toString();
    }
*/
    public String simplifyImportsCode(PsiFile importPsiFile) {
        String importsCodeString = importPsiFile.getFileDocument().getText();

        //TODO check if it's package
        return simplifyCodeString(importsCodeString);
    }
    public String simplifyCodeString(String importsCodeString) {
        importsCodeString = importsCodeString.replaceFirst("^.*\n", ""); //Remove starting package name TODO might want to remove this

        while(importsCodeString.contains("  ")) { // Remove all double spaces
            importsCodeString = importsCodeString.replaceAll(" {2}", " ");
        }
        while(importsCodeString.contains("//")) { //remove all line comments
            importsCodeString = importsCodeString.replaceAll("//.*\n", "\n");
        }

//        while(importsCodeString.contains("/*"))//remove comment block sections
//            importsCodeString = importsCodeString.replaceAll("/\\*(.*?)\\*/", "\n");

        importsCodeString = importsCodeString.replace("\n", ""); //Remove all new line

        //TODO
//         CompilationUnit importCu = StaticJavaParser.parse(importPsiFile.getFileDocument().getText());
//         Method[] methods = importPsiFile.getClass().getMethods();
//         Method[] methods1 = importPsiFile.getClass().getDeclaredMethods();
//         Method[] methods2 = importCu.getClass().getMethods();
        return importsCodeString;
    }


    public PsiFile getImportFiles(List<String> importPath, Project project) {
        String fileName = importPath.get(importPath.size()-1) + ".java"; // "StringConverter.java"

        //https://plugins.jetbrains.com/docs/intellij/psi-cookbook.html#general
        //https://github.com/JetBrains/intellij-community/blob/idea/253.29346.240/platform/indexing-api/src/com/intellij/psi/search/FilenameIndex.java
        PsiFile [] currImport = FilenameIndex.getFilesByName(project, fileName, GlobalSearchScope.projectScope(project)); //works
        return currImport.length > 0 ? currImport[0] : null;
    }
}
