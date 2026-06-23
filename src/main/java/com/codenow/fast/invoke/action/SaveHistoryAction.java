package com.codenow.fast.invoke.action;

import com.intellij.openapi.actionSystem.AnAction;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.util.NlsActions;
import com.codenow.fast.invoke.core.InvokeToolService;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import javax.swing.*;

public class SaveHistoryAction extends AnAction {

    public SaveHistoryAction(@Nullable @NlsActions.ActionText String text,
            @Nullable @NlsActions.ActionDescription String description, @Nullable Icon icon) {
        super(text, description, icon);
    }

    @Override
    public void actionPerformed(@NotNull AnActionEvent event) {
        Project project = event.getProject();
        if (project == null) {
            return;
        }
        InvokeToolService toolService = project.getService(InvokeToolService.class);
        toolService.saveToHistory();
    }
}
