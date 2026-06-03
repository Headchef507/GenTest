package com.hi.ms.gentest.actions;

import com.hi.ms.gentest.service.LLMService;
import com.hi.ms.gentest.service.PsiWriteFileToDirectory;
import com.hi.ms.gentest.utils.LLMActionUtils;
import com.intellij.openapi.actionSystem.AnAction;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.ui.Messages;
import org.jetbrains.annotations.NotNull;

public class Codegeex4TextBoxAction extends AnAction {

    @Override
    public void actionPerformed(@NotNull AnActionEvent e) {
        while(true) {


            String MODEL = "codegeex4";
            String BASE_URL = "http://localhost:11434";
            String prompt = new LLMActionUtils().getPrompt(e);

            if (prompt == null)
                break;

            String reply = LLMService.beginChatWithChatMemory(prompt, MODEL, BASE_URL);

            new PsiWriteFileToDirectory().writeFileToDirectory(e, MODEL,reply);

            Messages.showInfoMessage(reply, "GenTest");
        }
        Messages.showInfoMessage("Thank you using GenTest", "GenTest");
    }
/*
    //https://plugins.jetbrains.com/docs/intellij/using-file-templates.html#custom-create-file-from-template-actions
    protected void buildDialog(Project project, PsiDirectory directory,
                               CreateFileFromTemplateDialog.Builder builder) {
        builder
                .setTitle("My File")
                .addKind("Class", MyIcons.CLASS_ICON, "My Class")
                .addKind("Record", MyIcons.RECORD_ICON, "My Record")
                .addKind("Enum", MyIcons.ENUM_ICON, "My Enum");
    }

 */
}
