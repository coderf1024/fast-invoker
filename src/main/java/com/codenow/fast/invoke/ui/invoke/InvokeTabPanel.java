package com.codenow.fast.invoke.ui.invoke;

import com.codenow.fast.invoke.action.*;
import com.intellij.icons.AllIcons;
import com.intellij.json.JsonFileType;
import com.intellij.json.JsonLanguage;
import com.intellij.openapi.actionSystem.*;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.ComboBox;
import com.intellij.ui.*;
import com.intellij.ui.components.JBLabel;
import com.intellij.ui.components.JBScrollPane;
import com.intellij.util.ui.JBUI;
import com.intellij.util.ui.UIUtil;
import com.codenow.fast.invoke.model.InvokeScriptTpl;
import com.codenow.fast.invoke.ui.common.Colors;
import com.codenow.fast.invoke.ui.common.Icons;
import com.codenow.fast.invoke.ui.common.InvokeTextField;
import org.jetbrains.plugins.groovy.GroovyFileType;
import org.jetbrains.plugins.groovy.GroovyLanguage;

import javax.swing.*;
import java.awt.*;

public class InvokeTabPanel extends JPanel {

    // private final Project project;

    public final JTextField classNameText; // 类名标签
    public final JTextField methodNameText; // 方法名标签
    public final EditorTextField paramEditor;
    public final EditorTextField resultEditor;
    public final EditorTextField scriptEditor;
    public final JBLabel systemMsgLabel;

    public final JComboBox<InvokeScriptTpl> scriptComboBox;

    public InvokeTabPanel(Project project) {
        // this.project = project;
        setLayout(new BorderLayout());

        // 顶部工具栏
        DefaultActionGroup topActionGroup = new DefaultActionGroup();
        topActionGroup.add(new AttachAction("Attach", null, Icons.DIS_CONNECT));
        topActionGroup.addSeparator(" | ");
        topActionGroup.add(new SendInvokeAction("Send", null, AllIcons.Actions.Execute));
        topActionGroup.add(new SaveHistoryAction("Save", null, Icons.SAVE_HISTORY));

        // false = 垂直布局（从上到下） true = 水平布局（从左到右）
        ActionToolbar actionToolbar = ActionManager.getInstance()
                .createActionToolbar(ActionPlaces.TOOLWINDOW_CONTENT, topActionGroup, true);
        actionToolbar.setTargetComponent(this);
        JComponent toolbarComponent = actionToolbar.getComponent();
        toolbarComponent.setBorder(JBUI.Borders.empty());
        // 边框线
        Color lineColor = JBUI.CurrentTheme.CustomFrameDecorations.separatorForeground();
        toolbarComponent.setBorder(JBUI.Borders.customLineBottom(lineColor));

        // 若想“线 + 内边距”，用 JBUI 的 empty 组合
        // toolbarComponent.setBorder(
        //         JBUI.Borders.compound(
        //                 JBUI.Borders.customLine(lineColor, 1),   // 外框线
        //                 JBUI.Borders.empty(4)                    // 内留白
        //         )
        // );

        // 顶部面板：类名信息
        JPanel topPanel = new JPanel(new BorderLayout());
        // topPanel.setBorder(JBUI.Borders.empty(5));

        JPanel methodPanel = new JPanel(new BorderLayout());
        methodPanel.setBorder(JBUI.Borders.empty(3, 4, 0, 2));
        Label methodLabel = new Label();
        methodLabel.setText("Method ");
        methodLabel.setForeground(UIUtil.getLabelForeground());  // 使用主题色
        // methodLabel.setPreferredSize(new Dimension(80, -1));
        methodNameText = new JTextField();
        methodPanel.add(methodLabel, BorderLayout.WEST);
        methodPanel.add(methodNameText, BorderLayout.CENTER);

        JPanel classPanel = new JPanel(new BorderLayout());
        classPanel.setBorder(JBUI.Borders.empty(3, 4, 0, 2));
        Label classLabel = new Label();
        classLabel.setText("Class ");
        classPanel.setForeground(UIUtil.getLabelForeground());
        // methodLabel.setPreferredSize(new Dimension(80, -1));
        classNameText = new JTextField();
        classPanel.add(classLabel, BorderLayout.WEST);
        classPanel.add(classNameText, BorderLayout.CENTER);

        JPanel classMethodPanel = new JPanel(new BorderLayout());
        classMethodPanel.add(classPanel, BorderLayout.NORTH);
        classMethodPanel.add(methodPanel, BorderLayout.SOUTH);

        // 组装顶部
        topPanel.add(toolbarComponent, BorderLayout.NORTH);
        topPanel.add(classMethodPanel, BorderLayout.SOUTH);
        add(topPanel, BorderLayout.NORTH);

        // JSON 参数编辑区
        // jsonParamArea = new EditorTextField(project, com.intellij.json.JsonFileType.INSTANCE);
        // jsonParamArea = new LanguageTextField(JsonLanguage.INSTANCE, project, "", false);
        paramEditor = new InvokeTextField(project, JsonLanguage.INSTANCE, JsonFileType.INSTANCE, false, true);

        // 创建参数编辑区的工具栏（包含 AI 生成按钮）
        JPanel paramPanel = new JPanel(new BorderLayout());
        JPanel paramToolBar = new JPanel(new BorderLayout());
        paramToolBar.setPreferredSize(new Dimension(-1, 30));
        paramToolBar.setBorder(JBUI.Borders.empty());

        DefaultActionGroup paramActionGroup = new DefaultActionGroup();
        paramActionGroup.add(new SmartParamAction("大模型生成参数", Icons.SMART_PARAM));
        ActionToolbar paramActionToolbar = ActionManager.getInstance()
                .createActionToolbar(ActionPlaces.TOOLBAR, paramActionGroup, true);
        paramActionToolbar.setTargetComponent(paramToolBar);

        paramToolBar.add(paramActionToolbar.getComponent(), BorderLayout.WEST);
        // paramPanel.add(paramToolBar, BorderLayout.NORTH);

        JBScrollPane jsonScroll = new JBScrollPane(paramEditor);
        jsonScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED); // 启用横向滚动
        paramPanel.add(jsonScroll, BorderLayout.CENTER);

        // 结果展示区
        resultEditor = new InvokeTextField(project, JsonLanguage.INSTANCE, JsonFileType.INSTANCE, true, true);
        JBScrollPane resultScroll = new JBScrollPane(resultEditor);

        // 创建垂直分割面板：参数区域 + 结果区域
        JBSplitter mainSplitter = new OnePixelSplitter(true);
        mainSplitter.setBorder(JBUI.Borders.empty(1));
        mainSplitter.setFirstComponent(paramPanel);
        mainSplitter.setSecondComponent(resultScroll);
        mainSplitter.setProportion(0.5f);

        JPanel scriptPanel = new JPanel();
        scriptPanel.setLayout(new BorderLayout());

        JPanel scriptToolBar = new JPanel();
        scriptToolBar.setLayout(new BorderLayout());
        scriptToolBar.setPreferredSize(new Dimension(-1, 30));
        scriptToolBar.setBorder(JBUI.Borders.empty());

        // SaveScriptAction saveScriptAction = new SaveScriptAction("Save Script", null, Icons.SAVE_HISTORY);
        // ActionButton actionButton = new ActionButton(saveScriptAction, saveScriptAction.getTemplatePresentation(),
        //         ActionPlaces.EDITOR_TOOLBAR, new Dimension(-1, -1));

        // scriptToolBar.add(Box.createHorizontalStrut(2));
        // scriptToolBar.add(Box.createHorizontalGlue());


        DefaultActionGroup scriptActionGroup = new DefaultActionGroup();
        scriptActionGroup.add(new SaveScriptAction("Save Script", Icons.SAVE_SCRIPT));
        // scriptActionGroup.add(new ScriptFunctionAction("Script Function", Icons.SCRIPT_FUNC));
        ActionToolbar scriptActionToolbar = ActionManager.getInstance()
                .createActionToolbar(ActionPlaces.TOOLBAR, scriptActionGroup, true);
        scriptActionToolbar.setTargetComponent(scriptToolBar);

        // 前置脚本选择器
        scriptComboBox = new ComboBox<>();
        scriptComboBox.setPreferredSize(JBUI.size(200, -1));
        scriptComboBox.addItem(InvokeScriptTpl.noScript());
        scriptComboBox.addActionListener(new SelectScriptListener(project));

        scriptToolBar.add(scriptActionToolbar.getComponent(), BorderLayout.WEST); // 左侧添加普通按钮
        scriptToolBar.add(scriptComboBox, BorderLayout.EAST);

        scriptEditor = new InvokeTextField(project, GroovyLanguage.INSTANCE, GroovyFileType.GROOVY_FILE_TYPE, false,
                true);

        // ToolbarDecorator decorator = ToolbarDecorator.createDecorator(tempPanel);
        // CommonActionsPanel actionsPanel = decorator.getActionsPanel();

        scriptPanel.add(scriptToolBar, BorderLayout.NORTH);
        scriptPanel.add(scriptEditor, BorderLayout.CENTER);

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Body", mainSplitter);
        tabbedPane.addTab("Script", scriptPanel);
        tabbedPane.setBorder(JBUI.Borders.empty());
        add(tabbedPane, BorderLayout.CENTER);

        // 底部面板：系统信息
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        systemMsgLabel = new JBLabel();
        // systemMsg.setPreferredSize(new Dimension(-1, 12));
        systemMsgLabel.setFont(systemMsgLabel.getFont().deriveFont(10.0f));
        systemMsgLabel.setForeground(Colors.DARK_GREEN);
        // systemMsgLabel.setText("Welcome to fast invoker!");
        // systemMsg.setHorizontalAlignment(SwingConstants.LEFT);

        bottomPanel.add(systemMsgLabel);
        // 创建滚动面板，只显示横向滚动条
        JBScrollPane scrollPane = new JBScrollPane(bottomPanel);
        scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        // scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_NEVER);
        // scrollPane.setBorder(null); // 可选：移除边框
        add(scrollPane, BorderLayout.SOUTH);
    }

}