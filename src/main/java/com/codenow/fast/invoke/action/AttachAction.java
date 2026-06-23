package com.codenow.fast.invoke.action;

import com.intellij.openapi.actionSystem.ActionUpdateThread;
import com.intellij.openapi.actionSystem.AnAction;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.actionSystem.Presentation;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.util.NlsActions;
import com.codenow.fast.invoke.config.AttachStatusManger;
import com.codenow.fast.invoke.core.InvokeToolService;
import com.codenow.fast.invoke.ui.common.Icons;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import javax.swing.*;

public class AttachAction extends AnAction {


    public AttachAction(@Nullable @NlsActions.ActionText String text,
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
        toolService.attach();
    }

    @Override
    public void update(@NotNull AnActionEvent event) {
        Project project = event.getProject();
        if (project == null) {
            return;
        }

        InvokeToolService toolService = project.getService(InvokeToolService.class);
        Presentation presentation = event.getPresentation();
        AttachStatusManger statusManger = AttachStatusManger.getINSTANCE();
        statusManger.checkStatus();
        if (statusManger.isAttach()) {
            // presentation.setEnabled(false);
            presentation.setIcon(Icons.CONNECT);
            presentation.setText(statusManger.getAttachMsg());
        } else {
            // presentation.setEnabled(true);
            presentation.setIcon(Icons.DIS_CONNECT);
            toolService.setSystemMsg("Disconnected!");
        }
    }

    @Override
    public @NotNull ActionUpdateThread getActionUpdateThread() {
        return ActionUpdateThread.EDT;
    }
}
