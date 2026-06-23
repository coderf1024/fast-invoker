package com.codenow.fast.invoke.ui.invoke;

import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.DialogWrapper;
import com.intellij.openapi.ui.Messages;
import com.intellij.ui.components.JBScrollPane;
import com.intellij.ui.components.JBTextArea;
import org.jetbrains.annotations.Nullable;

import javax.swing.*;
import java.awt.*;

public class ScriptAddDialog extends DialogWrapper {

    private JBTextArea textArea;

    private final Project project;

    public ScriptAddDialog(@Nullable Project project) {
        super(project);
        this.project = project;
        setTitle("Input Script Name");
        setModal(true);  // true 会阻塞用户对父窗口（IDEA 主界面）的所有操作。
        init();
    }

    @Override
    protected JComponent createCenterPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BorderLayout());

        panel.setPreferredSize(new Dimension(200,-1));

        textArea = new JBTextArea();

        JBScrollPane scrollPane = new JBScrollPane(textArea);
        panel.add(scrollPane,BorderLayout.CENTER);

        return panel;
    }

    @Override
    protected void doOKAction() {
        if (textArea.getText().isEmpty()) {
            Messages.showErrorDialog(project, "请输入脚本名称", "Error");
        } else if (textArea.getText().length() > 15) {
            Messages.showErrorDialog(project, "脚本名称长度不能超过 15", "Error");
        } else {
            super.doOKAction();
        }
    }

    public String getScriptName() {
        return textArea.getText();
    }
}
