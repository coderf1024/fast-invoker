package com.codenow.fast.invoke.config;

import com.intellij.openapi.components.PersistentStateComponent;
import com.intellij.openapi.components.Service;
import com.intellij.openapi.components.State;
import com.intellij.openapi.components.Storage;
import com.codenow.fast.invoke.model.InvokeHistory;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

@State(name = "InvokeHistoryConfig", // 状态名称（用于XML节点）
        storages = { @Storage(value = "fast-invoker-history.xml") // 存储路径：.idea/xxx.xml
        })
@Service(Service.Level.PROJECT) // 声明为项目级配置
public final class InvokeHistoryConfig implements PersistentStateComponent<InvokeHistoryConfig> {

    public List<InvokeHistory> historyList = new ArrayList<>();

    /**
     * IDE 保存时自动调用该方法，将返回的数据写入xml文件
     * @return 要保存的数据
     */
    @Override
    public InvokeHistoryConfig getState() {
        return this;
    }

    /**
     * IDE 加载时自动调用该方法，将xml文件中的数据传过来
     * @param invokeHistoryConfig 已保存的配置数据
     */
    @Override
    public void loadState(@NotNull InvokeHistoryConfig invokeHistoryConfig) {
        this.historyList = invokeHistoryConfig.historyList;
    }
}
