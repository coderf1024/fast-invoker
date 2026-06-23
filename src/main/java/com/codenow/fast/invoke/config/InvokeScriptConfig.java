package com.codenow.fast.invoke.config;

import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.components.PersistentStateComponent;
import com.intellij.openapi.components.Service;
import com.intellij.openapi.components.State;
import com.intellij.openapi.components.Storage;
import com.codenow.fast.invoke.model.InvokeScriptTpl;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

@State(name = "InvokeHistoryConfig",
        storages = { @Storage(value = "fast-invoker-script.xml")
        })
@Service(Service.Level.APP) // 声明为全局配置
public final class InvokeScriptConfig implements PersistentStateComponent<InvokeScriptConfig> {

    public List<InvokeScriptTpl> scriptTplList = new ArrayList<>();

    public static InvokeScriptConfig getInstance() {
        return ApplicationManager.getApplication().getService(InvokeScriptConfig.class);
    }

    @Override
    public InvokeScriptConfig getState() {
        return this;
    }

    @Override
    public void loadState(@NotNull InvokeScriptConfig state) {
        this.scriptTplList = state.scriptTplList;
    }
}
