package com.codenow.fast.invoke.action;

import com.intellij.openapi.actionSystem.AnAction;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.project.Project;
import com.codenow.fast.invoke.core.InvokeToolService;
import org.jetbrains.annotations.NotNull;

import javax.swing.*;

public class ScriptFunctionAction extends AnAction {

    public ScriptFunctionAction(String text, Icon icon) {
        super(text, null, icon);
    }

    @Override
    public void actionPerformed(@NotNull AnActionEvent event) {
        Project project = event.getProject();
        if (project == null) {
            return;
        }
        InvokeToolService toolService = project.getService(InvokeToolService.class);
        toolService.useFunction();
    }
}
