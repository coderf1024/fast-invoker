package com.codenow.fast.invoke.ui.history;

import com.intellij.openapi.project.Project;
import com.intellij.ui.ToolbarDecorator;
import com.intellij.ui.components.JBScrollPane;
import com.intellij.ui.table.JBTable;
import com.codenow.fast.invoke.action.HistoryTableAction;
import com.codenow.fast.invoke.common.Constants;

import javax.swing.*;
import javax.swing.table.TableColumn;
import javax.swing.table.TableColumnModel;
import java.awt.*;

public class HistoryTabPanel extends JPanel {

    private Project project;

    public JBTable historyTable;
    public HistoryTableModel tableModel;

    public HistoryTabPanel(Project project) {
        this.project = project;

        setLayout(new BorderLayout());

        tableModel = new HistoryTableModel(project);
        historyTable = new JBTable(tableModel);
        historyTable.setRowHeight(25); // 设置行高
        TableColumnModel columnModel = historyTable.getColumnModel();
        TableColumn timeColumn = columnModel.getColumn(Constants.TIME_COL);// 设置列宽
        int timeFixedWidth = 142;
        timeColumn.setMinWidth(timeFixedWidth);
        timeColumn.setMaxWidth(timeFixedWidth);
        timeColumn.setPreferredWidth(timeFixedWidth);
        // historyTable.getTableHeader().setResizingAllowed(false); // 禁止所有列的拖动调整宽度，设置最大最小宽度会禁止拖动
        historyTable.getTableHeader().setReorderingAllowed(false); // 禁止列重新排序

        HistoryTableActionPanel buttonColumn = new HistoryTableActionPanel(new HistoryTableAction(project));

        // 应用渲染器和编辑器到最后一列
        TableColumn operateColumn = columnModel.getColumn(Constants.OPERATE_COL);
        int operateFixedWidth = 71;
        operateColumn.setMinWidth(operateFixedWidth);
        operateColumn.setMaxWidth(operateFixedWidth);
        operateColumn.setPreferredWidth(operateFixedWidth);
        operateColumn.setCellRenderer(buttonColumn);
        operateColumn.setCellEditor(buttonColumn);

        // 2. 用 ToolbarDecorator 给表格包一层按钮条
        JComponent decorator = ToolbarDecorator.createDecorator(historyTable).setRemoveAction(b -> {
            int[] sel = historyTable.getSelectedRows();
            if (sel.length > 0) {
                // 倒序删，索引才不会乱
                for (int i = sel.length - 1; i >= 0; i--) {
                    tableModel.removeRow(historyTable.convertRowIndexToModel(sel[i]));
                }
            }
        }).createPanel();

        JScrollPane scroll = new JBScrollPane(decorator);
        add(scroll, BorderLayout.CENTER);
    }
}
