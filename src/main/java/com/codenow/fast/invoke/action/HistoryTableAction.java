package com.codenow.fast.invoke.action;

import com.intellij.openapi.project.Project;
import com.codenow.fast.invoke.common.Constants;
import com.codenow.fast.invoke.core.InvokeToolService;

public class HistoryTableAction implements HistoryTableActionListener {

    private final Project project;

    public HistoryTableAction(Project project) {
        this.project = project;
    }

    @Override
    public void onEvent(int row,String cmd) {
        InvokeToolService toolService = project.getService(InvokeToolService.class);
        if (Constants.VIEW_TABLE_EVENT.equals(cmd)){
            toolService.viewHistoryDetail(row);
            System.out.println("view");
        }
        if (Constants.INVOKE_TABLE_EVENT.equals(cmd)){
            toolService.invokeHistory(row);
        }
    }
}
