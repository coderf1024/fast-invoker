package com.codenow.fast.invoke.config;

import com.intellij.openapi.project.Project;
import com.intellij.openapi.startup.StartupActivity;
import com.codenow.fast.invoke.util.AgentLoader;
import org.jetbrains.annotations.NotNull;

/**
 * 插件更新
 */
public class PluginUpdateHandler implements StartupActivity {

    @Override
    public void runActivity(@NotNull Project project) {
        // 非单元测试模块
        // if (ApplicationManager.getApplication().isUnitTestMode()) {
        //     return;
        // }
        AgentLoader.initAgentFile(true);
    }
}