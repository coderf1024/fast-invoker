package com.codenow.fast.invoke.ui.history;

import cn.hutool.core.util.ObjUtil;
import com.alibaba.fastjson2.JSONObject;
import com.intellij.openapi.project.Project;
import com.codenow.fast.invoke.config.InvokeHistoryConfig;
import com.codenow.fast.invoke.model.InvokeBody;
import com.codenow.fast.invoke.model.InvokeHistory;

import javax.swing.table.AbstractTableModel;
import java.util.List;

public class HistoryTableModel extends AbstractTableModel {

    private final String[] COLUMNS = { "Class", "Method", "Time","Operation"};

    // 初始化时从配置文件读取历史数据
    private final List<InvokeHistory> historyList;

    public HistoryTableModel(Project project) {
        InvokeHistoryConfig historyConfig = project.getService(InvokeHistoryConfig.class);
        this.historyList = historyConfig.historyList;
    }

    @Override
    public int getRowCount() {
        return historyList.size();
    }

    @Override
    public int getColumnCount() {
        return COLUMNS.length;
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        InvokeHistory historyItem = historyList.get(rowIndex);
        InvokeBody invokeBody = JSONObject.parseObject(historyItem.getInvokeBody(), InvokeBody.class);
        return switch (columnIndex) {
            case 0 -> invokeBody.getClassName();
            case 1 -> invokeBody.getMethodName();
            case 2 -> historyItem.getInvokeTime();
            case 3 -> ""; // 这一列的值不重要，只是占位
            default -> null;
        };
    }

    @Override
    public String getColumnName(int column) {
        return COLUMNS[column];
    }

    @Override
    public boolean isCellEditable(int rowIndex, int columnIndex) {
        return columnIndex == COLUMNS.length - 1; // 只有最后一列可编辑（为了触发按钮点击）
    }

    public InvokeHistory getHistoryInvoke(int i) {
        return historyList.get(i);
    }

    public void addRow(InvokeHistory invokeHistory) {
        if (ObjUtil.hasEmpty(invokeHistory, invokeHistory.getInvokeBody(), invokeHistory.getInvokeTime())) {
            return;
        }
        addFirst(invokeHistory);
    }

    public void removeRow(int modelRow) {
        if (modelRow < 0 || modelRow >= historyList.size()) return;
        historyList.remove(modelRow);
        fireTableRowsDeleted(modelRow, modelRow); // 通知表格删了一行

        // 立即保存（而非等待 IDE 自动保存）
        // ServiceManager.getService(project, StateStorageManager.class).notifyStateChanged(historyConfig);
    }

    private void addFirst(InvokeHistory invokeHistory) {
        historyList.add(0, invokeHistory);
        // 通知表格模型：第一行（索引0）插入了新数据
        fireTableRowsInserted(0, 0);
    }

    private void addLast(InvokeHistory invokeHistory) {
        int row = historyList.size();
        historyList.add(invokeHistory);
        fireTableRowsInserted(row, row);   // 通知表格新增一行 row 要插入的行的坐标
    }
}
