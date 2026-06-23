package com.codenow.fast.invoke.action;

import com.intellij.openapi.actionSystem.ActionUpdateThread;
import com.intellij.openapi.actionSystem.AnAction;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.progress.ProgressIndicator;
import com.intellij.openapi.progress.Task;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.util.NlsActions;
import com.codenow.fast.invoke.core.InvokeToolService;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import javax.swing.*;

public class SendInvokeAction extends AnAction {

    public SendInvokeAction(@Nullable @NlsActions.ActionText String text,
            @Nullable @NlsActions.ActionDescription String description, @Nullable Icon icon) {
        super(text, description, icon);
    }

    @Override
    public void actionPerformed(@NotNull AnActionEvent event) {
        Project project = event.getProject();
        if (project == null) {
            return;
        }
        // 创建后台任务，将耗时操作移到后台线程
        Task.Backgroundable backgroundTask = new Task.Backgroundable(project, "Invoking...", false) {
            @Override
            public void run(@NotNull ProgressIndicator indicator) {
                // 该方法在后台线程执行，不会阻塞 UI
                try {
                    // 设置进度提示（可选）
                    // indicator.setIndeterminate(true); // 不确定进度的加载
                    // indicator.setText("正在调用接口，请稍候...");

                    // 执行耗时的网络 IO 操作
                    InvokeToolService toolService = project.getService(InvokeToolService.class);
                    toolService.invoke();

                    // indicator.setText("调用完成！");
                } catch (Exception e) {
                    // 捕获异常，避免后台任务崩溃
                    // indicator.cancel();
                    // 在 UI 线程显示错误提示
                    // Messages.showErrorDialog(project, "网络调用失败：" + e.getMessage(), "调用失败");
                }
            }
        };
        // 启动后台任务（会自动在 IDE 的后台线程池执行）
        backgroundTask.queue();
    }

    @Override
    public @NotNull ActionUpdateThread getActionUpdateThread() {
        return ActionUpdateThread.BGT;
    }
}
