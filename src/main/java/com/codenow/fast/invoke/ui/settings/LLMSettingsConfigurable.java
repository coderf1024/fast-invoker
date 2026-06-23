package com.codenow.fast.invoke.ui.settings;

import cn.hutool.core.util.StrUtil;
import com.intellij.openapi.options.Configurable;
import com.intellij.openapi.options.ConfigurationException;
import com.intellij.openapi.ui.ComboBox;
import com.intellij.ui.components.JBCheckBox;
import com.intellij.ui.components.JBLabel;
import com.intellij.ui.components.JBPasswordField;
import com.intellij.ui.components.JBTextField;
import com.intellij.util.ui.JBUI;
import com.codenow.fast.invoke.config.LLMConfig;
import org.jetbrains.annotations.Nls;
import org.jetbrains.annotations.Nullable;

import javax.swing.*;
import java.awt.*;

public class LLMSettingsConfigurable implements Configurable {

    private JPanel mainPanel;
    private JBCheckBox enabledCheckBox;
    private JBPasswordField apiKeyField;
    private JBTextField baseUrlField;
    private ComboBox<String> modelComboBox;
    private JBTextField temperatureField;
    private JButton testButton;

    @Nls(capitalization = Nls.Capitalization.Title)
    @Override
    public String getDisplayName() {
        return "Fast Invoker LLM";
    }

    @Nullable
    @Override
    public JComponent createComponent() {
        mainPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = JBUI.insets(5);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        int row = 0;

        enabledCheckBox = new JBCheckBox("启用 LLM 智能参数生成");
        gbc.gridx = 0;
        gbc.gridy = row++;
        gbc.gridwidth = 2;
        mainPanel.add(enabledCheckBox, gbc);
        gbc.gridwidth = 1;

        JBLabel apiKeyLabel = new JBLabel("API Key:");
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;
        mainPanel.add(apiKeyLabel, gbc);

        apiKeyField = new JBPasswordField();
        gbc.gridx = 1;
        gbc.gridy = row++;
        gbc.weightx = 1.0;
        mainPanel.add(apiKeyField, gbc);

        JBLabel baseUrlLabel = new JBLabel("Base URL:");
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;
        mainPanel.add(baseUrlLabel, gbc);

        baseUrlField = new JBTextField();
        gbc.gridx = 1;
        gbc.gridy = row++;
        gbc.weightx = 1.0;
        mainPanel.add(baseUrlField, gbc);

        JBLabel modelLabel = new JBLabel("模型:");
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;
        mainPanel.add(modelLabel, gbc);

        modelComboBox = new ComboBox<>(new String[]{
                "gpt-4o",
                "gpt-4o-mini",
                "gpt-3.5-turbo",
                "gpt-4-turbo",
                "deepseek-chat",
                "deepseek-coder"
        });
        modelComboBox.setEditable(true);
        gbc.gridx = 1;
        gbc.gridy = row++;
        gbc.weightx = 1.0;
        mainPanel.add(modelComboBox, gbc);

        JBLabel temperatureLabel = new JBLabel("Temperature:");
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;
        mainPanel.add(temperatureLabel, gbc);

        temperatureField = new JBTextField();
        gbc.gridx = 1;
        gbc.gridy = row++;
        gbc.weightx = 1.0;
        mainPanel.add(temperatureField, gbc);

        testButton = new JButton("测试连接");
        testButton.addActionListener(e -> testConnection());
        gbc.gridx = 0;
        gbc.gridy = row++;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        mainPanel.add(testButton, gbc);

        gbc.gridy = row;
        gbc.weighty = 1.0;
        mainPanel.add(new JPanel(), gbc);

        return mainPanel;
    }

    @Override
    public boolean isModified() {
        LLMConfig config = LLMConfig.getInstance();
        return enabledCheckBox.isSelected() != config.enabled
                || !new String(apiKeyField.getPassword()).equals(config.apiKey)
                || !baseUrlField.getText().equals(config.baseUrl)
                || !modelComboBox.getItem().equals(config.model)
                || !temperatureField.getText().equals(String.valueOf(config.temperature));
    }

    @Override
    public void apply() throws ConfigurationException {
        LLMConfig config = LLMConfig.getInstance();

        if (enabledCheckBox.isSelected()) {
            if (StrUtil.isBlank(new String(apiKeyField.getPassword()))) {
                throw new ConfigurationException("API Key 不能为空");
            }
            if (StrUtil.isBlank(baseUrlField.getText())) {
                throw new ConfigurationException("Base URL 不能为空");
            }
        }

        try {
            double temp = Double.parseDouble(temperatureField.getText());
            if (temp < 0 || temp > 2) {
                throw new ConfigurationException("Temperature 必须在 0 到 2 之间");
            }
            config.temperature = temp;
        } catch (NumberFormatException e) {
            throw new ConfigurationException("Temperature 必须是有效的数字");
        }

        config.enabled = enabledCheckBox.isSelected();
        config.apiKey = new String(apiKeyField.getPassword());
        config.baseUrl = baseUrlField.getText();
        config.model = (String) modelComboBox.getItem();
    }

    @Override
    public void reset() {
        LLMConfig config = LLMConfig.getInstance();
        enabledCheckBox.setSelected(config.enabled);
        apiKeyField.setText(config.apiKey);
        baseUrlField.setText(config.baseUrl);
        modelComboBox.setItem(config.model);
        temperatureField.setText(String.valueOf(config.temperature));
    }

    private void testConnection() {
        try {
            String apiKey = new String(apiKeyField.getPassword());
            String baseUrl = baseUrlField.getText();

            if (StrUtil.isBlank(apiKey) || StrUtil.isBlank(baseUrl)) {
                JOptionPane.showMessageDialog(mainPanel,
                        "请先填写 API Key 和 Base URL",
                        "配置不完整",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            JOptionPane.showMessageDialog(mainPanel,
                    "测试连接功能需要实际调用 API，请保存配置后在插件中使用 AI 生成参数功能进行测试",
                    "提示",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(mainPanel,
                    "测试失败: " + e.getMessage(),
                    "错误",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}
