package com.codenow.fast.invoke.ui;

import com.intellij.openapi.project.Project;
import com.intellij.openapi.wm.ToolWindow;
import com.intellij.openapi.wm.ToolWindowFactory;
import com.intellij.ui.content.Content;
import com.intellij.ui.content.ContentFactory;
import com.intellij.ui.content.ContentManager;
import com.codenow.fast.invoke.core.InvokeToolService;
import com.codenow.fast.invoke.ui.history.HistoryTabPanel;
import com.codenow.fast.invoke.ui.invoke.InvokeTabPanel;
import org.jetbrains.annotations.NotNull;

import java.util.*;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class FastInvokeToolWindow implements ToolWindowFactory {

    private static final Logger log = LoggerFactory.getLogger(FastInvokeToolWindow.class);

    InvokeTabPanel invokeTabPanel;
    HistoryTabPanel historyTabPanel;

    @Override
    public void createToolWindowContent(@NotNull Project project, ToolWindow toolWindow) {
        InvokeToolService toolService = project.getService(InvokeToolService.class);
        ContentManager contentManager = toolWindow.getContentManager();

        // 方法调用 panel
        invokeTabPanel = new InvokeTabPanel(project);
        toolService.initInvokeTabPanel(invokeTabPanel);
        Content invokeContent = ContentFactory.getInstance().createContent(invokeTabPanel, "Invoke", false);
        contentManager.addContent(invokeContent);

        // 历史记录 panel
        historyTabPanel = new HistoryTabPanel(project);
        toolService.initHistoryTabPanel(historyTabPanel);
        Content historyContent = ContentFactory.getInstance().createContent(historyTabPanel, "History", false);
        contentManager.addContent(historyContent);

        // 隐藏窗口左上角标题
        // toolWindow.getComponent().putClientProperty("HideIdLabel", "true");

    }

    private static float getJavaVersion(Properties properties) {
        return Float.parseFloat(properties.getProperty("java.specification.version"));
    }
}