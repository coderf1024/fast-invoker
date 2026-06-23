package com.codenow.fast.invoke.action;

import com.intellij.openapi.project.Project;
import com.codenow.fast.invoke.core.InvokeToolService;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class SelectScriptListener implements ActionListener {

    private final Project project;
    public SelectScriptListener(Project project) {

        this.project = project;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        InvokeToolService service = project.getService(InvokeToolService.class);
        service.selectScript();
    }
}
