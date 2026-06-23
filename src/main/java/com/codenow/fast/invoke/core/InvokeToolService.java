package com.codenow.fast.invoke.core;

import cn.hutool.core.collection.IterUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.codenow.fast.invoke.model.*;
import com.codenow.fast.invoke.util.*;
import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.components.Service;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.Messages;
import com.intellij.openapi.wm.ToolWindow;
import com.intellij.openapi.wm.ToolWindowManager;
import com.intellij.psi.PsiClass;
import com.intellij.psi.PsiMethod;
import com.intellij.ui.EditorTextField;
import com.intellij.ui.content.Content;
import com.intellij.ui.content.ContentManager;
import com.sun.tools.attach.VirtualMachine;
import com.sun.tools.attach.VirtualMachineDescriptor;
import com.codenow.fast.invoke.config.InvokeScriptConfig;
import com.codenow.fast.invoke.ui.history.HistoryViewDialog;
import com.codenow.fast.invoke.ui.invoke.ScriptAddDialog;
import com.codenow.fast.invoke.ui.invoke.ScriptFunctionDialog;
import com.codenow.fast.invoke.common.Constants;
import com.codenow.fast.invoke.config.AttachStatusManger;
import com.codenow.fast.invoke.ui.history.HistoryTabPanel;
import com.codenow.fast.invoke.ui.invoke.InvokeTabPanel;
import com.codenow.fast.invoke.ui.invoke.JVMProcessDialog;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;
import java.util.Date;
import java.util.List;
import java.util.Properties;

@Service(Service.Level.PROJECT)
public final class InvokeToolService {

    private static final Logger log = LoggerFactory.getLogger(InvokeToolService.class);
    private final Project project;

    private InvokeTabPanel invokeTabPanel;
    private HistoryTabPanel historyTabPanel;
    private PsiMethod currentMethod;

    public InvokeToolService(Project project) {
        this.project = project;
    }

    public void initInvokeTabPanel(InvokeTabPanel invokeTabPanel) {
        this.invokeTabPanel = invokeTabPanel;
        // 将脚本配置从本地加载到页面
        List<InvokeScriptTpl> scriptTplList = InvokeScriptConfig.getInstance().scriptTplList;
        if (IterUtil.isNotEmpty(scriptTplList)) {
            // invokeTabPanel.scriptComboBox.setSelectedIndex(0);
            scriptTplList.forEach(invokeTabPanel.scriptComboBox::addItem);
        }
    }

    public void initHistoryTabPanel(HistoryTabPanel historyTabPanel) {
        this.historyTabPanel = historyTabPanel;
    }

    public void attach() {
        List<VirtualMachineDescriptor> vms = VirtualMachine.list();
        vms.removeIf(
                vm -> vm.displayName().contains("intellij") || vm.displayName().contains("gradle") || vm.displayName()
                        .contains("jetbrains"));
        if (vms.isEmpty()) {
            Messages.showErrorDialog(project, "No JVM processes found", "Error");
            return;
        }

        VirtualMachineDescriptor selectedVm = selectJVMProcess(vms);
        if (selectedVm == null) {
            return;
        }

        doAttach(selectedVm.id(), selectedVm.displayName());
    }

    public void invoke() {
        AttachStatusManger statusManger = AttachStatusManger.getINSTANCE();
        if (!statusManger.isAttach()) {
            ApplicationManager.getApplication()
                    .invokeLater(() -> Messages.showInfoMessage(project, "JVM进程未连接", "Info"));
            return;
        }

        InvokeBody invokeBody = getBodyFromPanel();
        if (invokeBody.hasEmpty()) {
            ApplicationManager.getApplication()
                    .invokeLater(() -> Messages.showErrorDialog(project, "Body不能为空", "Error"));
            return;
        }
        ApplicationManager.getApplication().invokeLater(() -> invokeTabPanel.resultEditor.setText(""));
        // 将 type 转为 jvm 规范命名
        invokeBody.getParamList().forEach(p -> p.setType(ClassNameConverter.toCanonicalName(p.getType())));
        int port = statusManger.getPort();
        Response response = InvokeHttpClient.sendInvoke(port, JSON.toJSONString(invokeBody));
        ApplicationManager.getApplication().invokeLater(() -> {
            invokeTabPanel.resultEditor.setText(JsonUtil.toPrettyStr(response.getData()));
            setSystemMsg(String.format("Message：%s", response.getMessage()));
        });
    }

    public void saveToHistory() {
        InvokeBody invokeBody = getBodyFromPanel();
        if (invokeBody.hasEmpty()) {
            Messages.showErrorDialog(project, "Body不能为空", "Error");
            return;
        }
        InvokeHistory invokeHistory = new InvokeHistory();
        invokeHistory.setInvokeBody(JsonUtil.toPrettyStr(invokeBody));
        invokeHistory.setInvokeResult(invokeTabPanel.resultEditor.getText());
        invokeHistory.setInvokeTime(DateUtil.formatDateTime(new Date()));
        historyTabPanel.tableModel.addRow(invokeHistory);
        showTab(Constants.HISTORY_TAB_INDEX);
    }

    public void showTab(int index) {
        ContentManager contentManager = getToolWindow().getContentManager();
        Content content = contentManager.getContent(index);
        if (content != null) {
            contentManager.setSelectedContent(content);
        }
    }

    public void setSystemMsg(String msg) {
        invokeTabPanel.systemMsgLabel.setText(msg);
    }

    public void setBodyToPanel(PsiMethod method) {
        this.currentMethod = method;

        PsiClass containingClass = method.getContainingClass();
        String className = containingClass != null ? containingClass.getQualifiedName() : "UnknownClass";
        String methodName = method.getName();

        InvokeParamGenerator generator = new InvokeParamGenerator();
        List<InvokeParam> param = generator.generateInvokeParam(method);

        ToolWindow toolWindow = getToolWindow();
        toolWindow.show(() -> {
            showTab(Constants.INVOKE_TAB_INDEX);
            invokeTabPanel.classNameText.setText(className);
            invokeTabPanel.methodNameText.setText(methodName);
            invokeTabPanel.paramEditor.setText(JsonUtil.toPrettyStr(param));
            invokeTabPanel.resultEditor.setText(StrUtil.EMPTY);
        });
    }

    public PsiMethod getCurrentMethod() {
        return currentMethod;
    }

    public void updateParamEditor(String paramsJson) {
        if (invokeTabPanel != null) {
            invokeTabPanel.paramEditor.setText(paramsJson);
        }
    }

    public void invokeHistory(int row) {
        // 获取历史数据
        InvokeHistory historyInvoke = historyTabPanel.tableModel.getHistoryInvoke(row);
        if (ObjUtil.isEmpty(historyInvoke)) {
            return;
        }

        // 渲染到 invoke tab
        ToolWindow toolWindow = getToolWindow();
        InvokeBody invokeBody = JSONObject.parseObject(historyInvoke.getInvokeBody(), InvokeBody.class);
        toolWindow.show(() -> {
            showTab(Constants.INVOKE_TAB_INDEX);
            invokeTabPanel.classNameText.setText(invokeBody.getClassName());
            invokeTabPanel.methodNameText.setText(invokeBody.getMethodName());
            invokeTabPanel.paramEditor.setText(JsonUtil.toPrettyStr(invokeBody.getParamList()));
            invokeTabPanel.scriptEditor.setText(invokeBody.getPreScript());
        });
    }

    public void viewHistoryDetail(int row) {
        InvokeHistory historyInvoke = historyTabPanel.tableModel.getHistoryInvoke(row);
        if (ObjUtil.isEmpty(historyInvoke)) {
            return;
        }
        HistoryViewDialog dialog = new HistoryViewDialog(project, historyInvoke);
        dialog.show();
    }

    public void saveScript() {
        String scriptContent = invokeTabPanel.scriptEditor.getText();

        if (StrUtil.isEmpty(scriptContent)) {
            Messages.showErrorDialog(project, "Script内容不能为空", "Error");
            return;
        }

        ScriptAddDialog addDialog = new ScriptAddDialog(project);
        addDialog.show();
        if (addDialog.isOK()) {
            String scriptName = addDialog.getScriptName();
            InvokeScriptTpl scriptTpl = new InvokeScriptTpl();
            scriptTpl.setScriptName(scriptName);
            scriptTpl.setScriptContent(scriptContent);
            InvokeScriptConfig.getInstance().scriptTplList.add(scriptTpl);
            invokeTabPanel.scriptComboBox.addItem(scriptTpl);
        }
    }

    public void selectScript() {
        InvokeScriptTpl scriptTpl = (InvokeScriptTpl) invokeTabPanel.scriptComboBox.getSelectedItem();
        if (scriptTpl == null) {
            return;
        }
        invokeTabPanel.scriptEditor.setText(scriptTpl.getScriptContent());
    }

    public void useFunction() {
        ScriptFunctionDialog functionDialog = new ScriptFunctionDialog(project);
        functionDialog.show();
        if (functionDialog.isOK()) {
            ScriptFunction function = functionDialog.getSelectedFunc();
            EditorTextField scriptEditor = invokeTabPanel.scriptEditor;
            String script = scriptEditor.getText();
            scriptEditor.setText(script + function.getFuncTpl());
        }
    }

    private InvokeBody getBodyFromPanel() {
        String param = invokeTabPanel.paramEditor.getText();
        List<InvokeParam> invokeParams = JSON.parseArray(param, InvokeParam.class);
        InvokeBody invokeBody = new InvokeBody();
        invokeBody.setClassName(invokeTabPanel.classNameText.getText());
        invokeBody.setMethodName(invokeTabPanel.methodNameText.getText());
        invokeBody.setParamList(invokeParams);
        invokeBody.setPreScript(invokeTabPanel.scriptEditor.getText());
        return invokeBody;
    }

    private VirtualMachineDescriptor selectJVMProcess(List<VirtualMachineDescriptor> vms) {
        JVMProcessDialog dialog = new JVMProcessDialog(project, vms);
        dialog.show();

        if (dialog.isOK()) {
            return dialog.getSelectedProcess();
        }
        return null;
    }

    private void doAttach(String pid, String name) {
        try {
            VirtualMachine vm = VirtualMachine.attach(pid);

            loadAgent(vm);

            vm.detach();  // 断开与目标 JVM 的连接，释放资源。注意：detach 不会卸载已加载的 agent！agent 会继续在目标 JVM 中运行。

            AttachStatusManger statusManger = AttachStatusManger.getINSTANCE();
            statusManger.setStatus(true);
            statusManger.setPid(pid);
            statusManger.setAttachMsg(pid + " - " + name);
            setSystemMsg("Connected to agent on pid " + statusManger.getAttachMsg());
        } catch (Exception e) {
            SwingUtilities.invokeLater(
                    () -> Messages.showErrorDialog(project, "Connect failed: " + e.getMessage(), "Error"));
        }
    }

    private void loadAgent(VirtualMachine vm) {
        checkJavaVersion(vm);
        try {
            String agentJarPath = AgentLoader.initAgentFile(false);
            vm.loadAgent(agentJarPath);
        } catch (Exception e) {
            if (!e.getMessage().equals("0")) {
                throw new RuntimeException("agent装载失败");
            }
        }
    }

    private void checkJavaVersion(VirtualMachine vm) {
        try {
            float currentJvmVersion = getJavaVersion(System.getProperties());
            float targetJvmVersion = getJavaVersion(vm.getSystemProperties());
            log.info("当前JVM版本:{} 目标JVM版本:{}", currentJvmVersion, targetJvmVersion);
        } catch (Exception e) {
            log.warn("checkJavaVersion:", e);
        }
    }

    private ToolWindow getToolWindow() {
        return ToolWindowManager.getInstance(project).getToolWindow(Constants.TOOL_WINDOW_ID);
    }

    private float getJavaVersion(Properties systemProperties) {
        return Float.parseFloat(systemProperties.getProperty("java.specification.version"));
    }
}
