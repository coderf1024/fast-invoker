package com.codenow.fast.invoke.ui.history;

import com.intellij.json.JsonFileType;
import com.intellij.json.JsonLanguage;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.DialogWrapper;
import com.intellij.ui.components.JBScrollPane;
import com.codenow.fast.invoke.model.InvokeHistory;
import com.codenow.fast.invoke.model.InvokeHistoryView;
import com.codenow.fast.invoke.ui.common.InvokeTextField;
import com.codenow.fast.invoke.util.JsonUtil;
import org.jetbrains.annotations.Nullable;

import javax.swing.*;
import java.awt.*;

public class HistoryViewDialog extends DialogWrapper {

    private final InvokeHistory invokeHistory;

    private final Project project;

    private InvokeTextField historyDetailViewer;

    public HistoryViewDialog(Project project, InvokeHistory invokeHistory) {
        super(project);
        this.project = project;
        this.invokeHistory = invokeHistory;
        setTitle("View History Detail");
        setModal(false);
        init();
    }

    @Override
    protected JComponent createSouthPanel() {
        // 禁用底部区域
        return null;
    }

    @Override
    protected @Nullable JComponent createCenterPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setPreferredSize(new Dimension(800, 450));

        historyDetailViewer = new InvokeTextField(project, JsonLanguage.INSTANCE, JsonFileType.INSTANCE, true, true);
        historyDetailViewer.setText(JsonUtil.toPrettyStr(InvokeHistoryView.build(invokeHistory)));

        JBScrollPane scrollPane = new JBScrollPane(historyDetailViewer);
        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }
}
