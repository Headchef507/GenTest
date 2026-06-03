package com.hi.ms.gentest.actions;

import com.hi.ms.gentest.service.LLMService;
import com.hi.ms.gentest.utils.LLMActionUtils;
import com.intellij.openapi.actionSystem.AnAction;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.ui.Messages;
import org.jetbrains.annotations.NotNull;

public class CodeLlama13bTextBoxAction extends AnAction {

    @Override
    public void actionPerformed(@NotNull AnActionEvent e) {
        while(true) {
            String prompt = new LLMActionUtils().getPrompt(e);


            String MODEL = "codellama:13b";
            String BASE_URL = "http://localhost:11434";

            if (prompt == null)
                break;

            String reply = LLMService.beginChatWithChatMemory(prompt, MODEL, BASE_URL);

            Messages.showInfoMessage(reply, "GenTest");
        }
        Messages.showInfoMessage("Thank you using GenTest", "GenTest");
    }
}
