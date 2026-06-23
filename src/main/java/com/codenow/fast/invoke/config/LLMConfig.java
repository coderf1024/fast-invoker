package com.codenow.fast.invoke.config;

import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.components.PersistentStateComponent;
import com.intellij.openapi.components.Service;
import com.intellij.openapi.components.State;
import com.intellij.openapi.components.Storage;
import org.jetbrains.annotations.NotNull;

@State(name = "LLMConfig",
        storages = { @Storage(value = "fast-invoker-llm.xml") })
@Service(Service.Level.APP)
public final class LLMConfig implements PersistentStateComponent<LLMConfig> {

    public String apiKey = "";
    public String baseUrl = "https://api.openai.com/v1";
    public String model = "gpt-4o-mini";
    public double temperature = 0.7;
    public boolean enabled = false;

    public static LLMConfig getInstance() {
        return ApplicationManager.getApplication().getService(LLMConfig.class);
    }

    @Override
    public LLMConfig getState() {
        return this;
    }

    @Override
    public void loadState(@NotNull LLMConfig state) {
        this.apiKey = state.apiKey;
        this.baseUrl = state.baseUrl;
        this.model = state.model;
        this.temperature = state.temperature;
        this.enabled = state.enabled;
    }
}
