package com.codenow.fast.invoke.ui.history;

import com.codenow.fast.invoke.action.HistoryTableActionListener;
import com.codenow.fast.invoke.common.Constants;
import com.codenow.fast.invoke.ui.common.Icons;

import javax.swing.*;
import javax.swing.table.TableCellEditor;
import javax.swing.table.TableCellRenderer;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class HistoryTableActionPanel extends AbstractCellEditor implements TableCellRenderer, TableCellEditor, ActionListener {

    private JButton viewButton;
    private JButton invokeButton;
    // private JTable table;
    private int currentRow;

    private final HistoryTableActionListener listener;

    public HistoryTableActionPanel(HistoryTableActionListener listener) {
        // this.table = table;
        this.listener = listener;
    }

    private JPanel createPanel() {
        // 创建按钮面板
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        panel.setOpaque(true);

        // 编辑按钮
        viewButton = new JButton(Icons.VIEW);
        viewButton.setPreferredSize(new Dimension(35, 25));
        viewButton.setFocusable(false);
        viewButton.addActionListener(this);
        viewButton.setActionCommand(Constants.VIEW_TABLE_EVENT);

        // 删除按钮
        invokeButton = new JButton(Icons.INVOKE);
        invokeButton.setPreferredSize(new Dimension(35, 25));
        invokeButton.setFocusable(false);
        invokeButton.addActionListener(this);
        invokeButton.setActionCommand(Constants.INVOKE_TABLE_EVENT);

        panel.add(viewButton);
        panel.add(invokeButton);
        return panel;
    }

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus,
            int row, int column) {

        JPanel panel = createPanel();
        // 设置背景色
        if (isSelected) {
            panel.setBackground(table.getSelectionBackground());
        } else {
            panel.setBackground(table.getBackground());
        }

        return panel;
    }

    @Override
    public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row, int column) {
        this.currentRow = row;

        JPanel panel = createPanel();
        if (isSelected) {
            panel.setBackground(table.getSelectionBackground());
        } else {
            panel.setBackground(table.getBackground());
        }

        return panel;
    }

    @Override
    public Object getCellEditorValue() {
        return "";
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        fireEditingStopped(); // 停止编辑

        if (listener != null) {
            String cmd = e.getActionCommand();
            listener.onEvent(currentRow,cmd);
        }
    }
}