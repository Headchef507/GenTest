package com.hi.ms.gentest.service;

import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.actionSystem.CommonDataKeys;
import com.intellij.openapi.actionSystem.LangDataKeys;
import com.intellij.openapi.application.WriteAction;
import com.intellij.psi.PsiDirectory;
import com.intellij.psi.PsiFile;
import com.intellij.psi.PsiFileFactory;
import com.intellij.util.IncorrectOperationException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class PsiWriteFileToDirectory {

    public void writeFileToDirectory(AnActionEvent e, String fileNameSuffix, String reply){
        //ALT: https://intellij-support.jetbrains.com/hc/en-us/community/posts/10816536580754-How-to-save-a-PsiFile-to-project
        //START https://stackoverflow.com/questions/53981070/how-to-create-a-file-from-an-action-event-for-an-intellij-plugin
        final PsiFileFactory factory = PsiFileFactory.getInstance(e.getProject());

        String currentFileText = e.getData(LangDataKeys.EDITOR).getDocument().getText();


        //https://plugins.jetbrains.com/docs/intellij/psi-files.html#what-can-i-do-with-a-psi-file
        PsiFile psiFile = e.getData(CommonDataKeys.PSI_FILE);
        PsiDirectory psiDirectory = findDirectory(psiFile);

        //https://plugins.jetbrains.com/docs/intellij/threading-model.html#-pbxdti_214

        String name = psiFile.getName().replace(".java", "");

        fileNameSuffix = fileNameSuffix.contains("-") ? fileNameSuffix.replace("-","") : fileNameSuffix;
        String fileName = name+fileNameSuffix.replace(":","")+"Test";

        String fileText = extractCodeFromReply(reply, fileName, currentFileText);
        String fileContentType = ".java";
        String failedFileContentType = ".txt";

        WriteAction.run(() -> {
            try {
                PsiFile newPsiFile = !fileText.contains("FAILED REPLY FROM LLM") ? factory.createFileFromText(fileName + fileContentType, fileText) : factory.createFileFromText(fileName + failedFileContentType, fileText);

                //https://plugins.jetbrains.com/docs/intellij/psi-files.html#how-long-do-psi-files-persist
                psiDirectory.add(newPsiFile);
            }
           catch (IncorrectOperationException exception) {
                System.out.println(exception.getMessage());
            }
        });
    }


    public PsiDirectory findDirectory(PsiFile psiFile) throws IncorrectOperationException {
        PsiDirectory currDirectory = psiFile.getContainingDirectory();

        boolean validConventionalPathToSrc = currDirectory.toString().contains("src/main/java"); //TODO use condition

        PsiDirectory parentDir = currDirectory.getParentDirectory();
        String directoryName = currDirectory.getName();

        boolean srcNotFound = true;
        List<String> pathOfDirectory = new ArrayList<String>();

        int stopIteration = 6;
        while(srcNotFound){
            if(parentDir.toString().endsWith("src") || stopIteration < 1)
                srcNotFound = false;
            else{
                pathOfDirectory.add(directoryName);
                directoryName = parentDir.getName();
                parentDir = parentDir.getParentDirectory();
                --stopIteration;
            }
        }
        //assumption is the directory already exists
        PsiDirectory testDir = parentDir.findSubdirectory("test");

        PsiDirectory result = testDir;

        Collections.reverse(pathOfDirectory);
        for(String path : pathOfDirectory){
            //TODO need to test if subdirectories were successfully created
            PsiDirectory temp = result.findSubdirectory(path);
            if (temp == null) {
                result = currDirectory.createSubdirectory(path);
            }
            else
                result = temp;
        }

        return result;
    }

    public String extractCodeFromReply(String p_reply, String p_newFileName, String currentFile){

        try {
            int start = p_reply.contains("```java") ? p_reply.lastIndexOf("```java") : p_reply.indexOf("```");
            int stop = p_reply.lastIndexOf("```");

            String result = p_reply.substring(start, stop);


            if (currentFile.contains("package ") && !result.contains("package ")) {
                int currentFilePackageStart = currentFile.indexOf("package ");
                int currentFilePackageStop = currentFile.indexOf(";");

                String currentFilePackageString = currentFile.substring(currentFilePackageStart, currentFilePackageStop) + ";\n";

                result = currentFilePackageString + result;
            }

            result = result.replace("```java", "");
            result = result.replace("```", "");

            int startOfClassName = p_reply.lastIndexOf("public class ") + 13;
            int endOfClassName = p_reply.indexOf("{");

            String className = p_reply.substring(startOfClassName, endOfClassName);

            result = result.replace(className, p_newFileName + " ");

            return result;
        }
        catch (Exception e) {
            return "FAILED REPLY FROM LLM \n"+ p_reply;
        }
    }
}
