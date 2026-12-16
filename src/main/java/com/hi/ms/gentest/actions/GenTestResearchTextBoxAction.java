package com.hi.ms.gentest.actions;

import com.hi.ms.gentest.service.LLMService;
import com.hi.ms.gentest.service.PsiWriteFileToDirectory;
import com.hi.ms.gentest.utils.LLMActionUtils;
import com.intellij.openapi.actionSystem.AnAction;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.ui.Messages;
import org.jetbrains.annotations.NotNull;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.stream.Collectors;

public class GenTestResearchTextBoxAction extends AnAction {

    @Override
    public void actionPerformed(@NotNull AnActionEvent e) {
        List<String> contents;

        contents = findFile();

        while(true) {
            String prompt = new LLMActionUtils().getPrompt(e);

            if (prompt == null)
                break;
            String reply = "";
            for(String model : contents) {
                System.out.println("\nCurrent model: "  + model);
                reply = LLMService.beginChatWithChatMemory(prompt, model, "http://localhost:11434");
                if(reply != null && !reply.isEmpty()) {
                    new PsiWriteFileToDirectory().writeFileToDirectory(e, model, reply);
                }
                else
                    System.out.println("NO REPLY");
            }

            Messages.showInfoMessage(reply, "GenTest");
        }
        Messages.showInfoMessage("Thank you using GenTest", "GenTest");
        System.exit(0);

    }

    public List<String>findFile(){
        InputStream is = GenTestResearchTextBoxAction.class.getClassLoader().getResourceAsStream("LLMNameList");

        if (is == null) {
            throw new IllegalArgumentException("File not found in resources!");
        }

        List<String> lines = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))
                .lines()
                .collect(Collectors.toList());

        return lines;
    }
}

