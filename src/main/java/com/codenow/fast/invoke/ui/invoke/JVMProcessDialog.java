package com.codenow.fast.invoke.ui.invoke;

import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.DialogWrapper;
import com.intellij.openapi.ui.Messages;
import com.intellij.ui.components.JBList;
import com.intellij.ui.components.JBScrollPane;
import com.sun.tools.attach.VirtualMachineDescriptor;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class JVMProcessDialog extends DialogWrapper {

    private final Project project;
    private final List<VirtualMachineDescriptor> vms;
    private VirtualMachineDescriptor selectedVm;

    private JBList<String> processList;

    public JVMProcessDialog(Project project, List<VirtualMachineDescriptor> vms) {
        super(project);
        this.project = project;
        this.vms = vms;
        setTitle("Select JVM Process");
        setModal(true);  // true 会阻塞用户对父窗口（IDEA 主界面）的所有操作。
        init();
    }

    @Override
    protected JComponent createCenterPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setPreferredSize(new Dimension(400,150));

        // 获取数据
        DefaultListModel<String> listModel = new DefaultListModel<>();
        for (VirtualMachineDescriptor vm : vms) {
            String displayName = vm.id() + " - " + vm.displayName();
            listModel.addElement(displayName);
        }

        // 填充数据到列表
        processList = new JBList<>(listModel);
        // processList.setPreferredSize(new Dimension(400,200));
        processList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        processList.setSelectedIndex(0);

        JBScrollPane scrollPane = new JBScrollPane(processList);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    @Override
    protected void doOKAction() {
        int selectedIndex = processList.getSelectedIndex();
        if (selectedIndex >= 0 && selectedIndex < vms.size()) {
            selectedVm = vms.get(selectedIndex);
            super.doOKAction();
        } else {
            Messages.showErrorDialog(project, "Please select a process", "Error");
        }
    }

    public VirtualMachineDescriptor getSelectedProcess() {
        return selectedVm;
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