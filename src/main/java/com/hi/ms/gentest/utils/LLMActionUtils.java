package com.hi.ms.gentest.utils;

import com.hi.ms.gentest.service.PromptCreator;
import com.intellij.openapi.actionSystem.LangDataKeys;
import com.intellij.openapi.ui.Messages;
import com.intellij.openapi.actionSystem.AnActionEvent;

public class LLMActionUtils{
    public String getPrompt(AnActionEvent anActionEvent) {
        String userDialog = Messages.showInputDialog("Enter which method you want to create test cases for the current file. Else enter 'all' for the whole code", "GenTest", null);

        if(userDialog != null && userDialog.equals("bye"))
            return null;
        else {
            String currentFile = anActionEvent.getData(LangDataKeys.EDITOR).getDocument().getText();

            return new PromptCreator().createPrompt(currentFile, userDialog);
        }
    }
}
