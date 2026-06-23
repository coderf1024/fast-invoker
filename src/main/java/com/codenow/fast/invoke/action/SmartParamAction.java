package com.codenow.fast.invoke.action;

import com.intellij.openapi.actionSystem.ActionUpdateThread;
import com.intellij.openapi.actionSystem.AnAction;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.progress.ProgressIndicator;
import com.intellij.openapi.progress.Task;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.Messages;
import com.intellij.openapi.util.NlsActions;
import com.intellij.psi.PsiMethod;
import com.codenow.fast.invoke.config.LLMConfig;
import com.codenow.fast.invoke.core.InvokeToolService;
import com.codenow.fast.invoke.util.SmartParamGenerator;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import javax.swing.*;

public class SmartParamAction extends AnAction {

    public SmartParamAction(@Nullable @NlsActions.ActionText String text, @Nullable Icon icon) {
        super(text, null, icon);
    }

    @Override
    public void actionPerformed(@NotNull AnActionEvent event) {
        Project project = event.getProject();
        if (project == null) {
            return;
        }

        LLMConfig config = LLMConfig.getInstance();
        if (!config.enabled) {
            Messages.showWarningDialog(project,
                "LLM 功能未启用，请在 Settings → Tools → Fast Invoker LLM 中配置并启用",
                "LLM 未启用");
            return;
        }

        InvokeToolService toolService = project.getService(InvokeToolService.class);
        PsiMethod currentMethod = toolService.getCurrentMethod();

        if (currentMethod == null) {
            Messages.showWarningDialog(project, "请先选择一个方法", "无方法信息");
            return;
        }

        Task.Backgroundable backgroundTask = new Task.Backgroundable(project, "AI 生成参数中...", true) {
            private String generatedParams;
            private Exception error;

            @Override
            public void run(@NotNull ProgressIndicator indicator) {
                indicator.setIndeterminate(true);
                indicator.setText("正在调用 LLM API...");

                try {
                    generatedParams = SmartParamGenerator.generateSmartParams(currentMethod, project);
                } catch (Exception e) {
                    error = e;
                }
            }

            @Override
            public void onSuccess() {
                if (error != null) {
                    Messages.showErrorDialog(project,
                        "AI 生成参数失败: " + error.getMessage(),
                        "生成失败");
                    return;
                }

                ApplicationManager.getApplication().invokeLater(() -> {
                    toolService.updateParamEditor(generatedParams);
                    toolService.setSystemMsg("AI 参数生成成功");
                });
            }

            @Override
            public void onThrowable(@NotNull Throwable error) {
                Messages.showErrorDialog(project,
                    "AI 生成参数时发生错误: " + error.getMessage(),
                    "错误");
            }
        };

        backgroundTask.queue();
    }

    @Override
    public @NotNull ActionUpdateThread getActionUpdateThread() {
        return ActionUpdateThread.BGT;
    }
}
