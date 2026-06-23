package com.codenow.fast.invoke.ui.invoke;

import com.google.common.collect.Lists;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.DialogWrapper;
import com.intellij.openapi.ui.Messages;
import com.intellij.ui.components.JBList;
import com.intellij.ui.components.JBScrollPane;
import com.codenow.fast.invoke.model.ScriptFunction;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class ScriptFunctionDialog extends DialogWrapper {

    private final Project project;

    private final List<ScriptFunction> funcList = Lists.newArrayList(ScriptFunction.getObjFunc(),ScriptFunction.getObjFunc());

    private ScriptFunction selectedFunc;

    private JBList<String> funcSelector;

    public ScriptFunctionDialog(Project project) {
        super(project);
        this.project = project;
        setTitle("Function");
        setModal(true);  // true 会阻塞用户对父窗口（IDEA 主界面）的所有操作。
        init();
    }

    @Override
    protected JComponent createCenterPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setPreferredSize(new Dimension(600,100));

        // 获取数据
        DefaultListModel<String> listModel = new DefaultListModel<>();
        for (ScriptFunction function : funcList) {
            String content = function.getFuncFullName() + function.getFuncComment();
            listModel.addElement(content);
        }

        // 填充数据到列表
        funcSelector = new JBList<>(listModel);
        funcSelector.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        funcSelector.setSelectedIndex(0);

        JBScrollPane scrollPane = new JBScrollPane(funcSelector);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    @Override
    protected void doOKAction() {
        int selectedIndex = funcSelector.getSelectedIndex();
        if (selectedIndex >= 0 && selectedIndex < funcList.size()) {
            selectedFunc = funcList.get(selectedIndex);
            super.doOKAction();
        } else {
            Messages.showErrorDialog(project, "Please select a function", "Error");
        }
    }

    public ScriptFunction getSelectedFunc() {
        return selectedFunc;
    }

    // private String getProcessName(VirtualMachineDescriptor vm) {
    //     try {
    //         VirtualMachine virtualMachine = VirtualMachine.attach(vm.id());
    //         String name = virtualMachine.getAgentProperties().getProperty("sun.java.command");
    //         virtualMachine.detach();
    //         return name != null ? name.split(" ")[0] : vm.displayName();
    //     } catch (Exception e) {
    //         return vm.displayName();
    //     }
    // }
}