package com.hi.ms.gentest.actions;

import com.hi.ms.gentest.service.LLMService;
import com.hi.ms.gentest.service.PsiWriteFileToDirectory;
import com.hi.ms.gentest.utils.LLMActionUtils;
import com.intellij.openapi.actionSystem.AnAction;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.ui.Messages;
import org.jetbrains.annotations.NotNull;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

public class GenTestResearchTextBoxAction extends AnAction {

    @Override
    public void actionPerformed(@NotNull AnActionEvent e) {
        List<String> contents;

        try {
            contents = findFile();
        } catch (IOException ex) {
            throw new RuntimeException(ex);
        }

        while(true) {
            String prompt = new LLMActionUtils().getPrompt(e);

            if (prompt == null)
                break;
            //StringBuilder replyBuilder = new StringBuilder();
            String reply = "";
            for(String model : contents) {
                System.out.println("\nCurrent model: "  + model);
                //replyBuilder.append("\"").append(LLMService.beginChatWithChatMemory(prompt, model, "http://localhost:11434"));
                reply = LLMService.beginChatWithChatMemory(prompt, model, "http://localhost:11434");
                if(reply != null && !reply.isEmpty()) {
                    new PsiWriteFileToDirectory().writeFileToDirectory(e, model, reply);
                }
                else
                    System.out.println("NO REPLY");
            }
            //reply = replyBuilder.toString();

            Messages.showInfoMessage(reply, "GenTest");
        }
        Messages.showInfoMessage("Thank you using GenTest", "GenTest");
        System.exit(0);

    }

    //REF https://www.baeldung.com/reading-file-in-java
    public List<String>findFile() throws IOException { //WORKED
        Path path = Paths.get("/Users/arnar.thor.sigurdsson/Documents/MS_Thesis_work/plugin_dev/GenTest/src/main/resources/LLMNameList");

        BufferedReader reader = Files.newBufferedReader(path);
        List<String> lines = reader.lines().toList();

        return lines;
    }
}

