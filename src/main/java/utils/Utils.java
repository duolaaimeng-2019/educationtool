package utils;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Toolkit;
import java.io.File;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableColumn;

import entity.ResultItem;
import entity.ResultTableModel;

public class Utils {
    // 新增方法
    public static void showFullScreenResultDialog(JComponent parent, String dataFilePath) {
        // 1. 创建全屏模态对话框
        JDialog dialog = new JDialog((JFrame) SwingUtilities.getWindowAncestor(parent), "任务结果",
                Dialog.ModalityType.APPLICATION_MODAL);
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        dialog.setSize(screenSize.width, screenSize.height - 20);
        dialog.setLocationRelativeTo(null);
        
        // 2. 读取文件内容，准备表格数据
        java.util.List<ResultItem> resultList = new ArrayList<>();
        try {
            List<String> lines = Files.readAllLines(new File(dataFilePath).toPath());
            int seq = 1;
            for (String line : lines) {
                if (!line.isBlank()) {
                    resultList.add(new ResultItem(seq++, line.trim()));
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(dialog, "读取文件失败：" + e.getMessage());
            return;
        }
        
        // 3. 创建带隔行变色的表格
        ResultTableModel tableModel = new ResultTableModel(resultList);
        JTable resultTable = new JTable(tableModel) {
            // 重写方法实现隔行变色
            @Override
            public Component prepareRenderer(TableCellRenderer renderer, int row, int column) {
                Component comp = super.prepareRenderer(renderer, row, column);
                if (!isCellSelected(row, column)) {
                    comp.setBackground(row % 2 == 0 ? Color.WHITE : new Color(235, 245, 255));
                }
                return comp;
            }
        };
        
        // 同步你之前设置的24号字体
        Font tableFont = new Font("Dialog", Font.PLAIN, 48);
        resultTable.setFont(tableFont);
        resultTable.setRowHeight(60);
        resultTable.getTableHeader().setFont(tableFont);
        // 设置对齐
        DefaultTableCellRenderer leftRenderer = new DefaultTableCellRenderer();
        leftRenderer.setFont(tableFont);
        leftRenderer.setHorizontalAlignment(SwingConstants.LEFT);
        resultTable.getColumnModel().getColumn(0).setCellRenderer(leftRenderer);
        
        // 固定第一列宽度的关键代码
        TableColumn firstColumn = resultTable.getColumnModel().getColumn(0);
        firstColumn.setPreferredWidth(86);
        firstColumn.setMinWidth(86);
        firstColumn.setMaxWidth(86);
        resultTable.setAutoResizeMode(JTable.AUTO_RESIZE_LAST_COLUMN);
        
        // 4. 添加确定按钮
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 10));
        JButton confirmBtn = new JButton("确定");
        confirmBtn.setFont(tableFont);
        confirmBtn.addActionListener(e -> dialog.dispose());
        bottomPanel.add(confirmBtn);
        
        // 5. 组装布局
        dialog.add(new JScrollPane(resultTable), BorderLayout.CENTER);
        dialog.add(bottomPanel, BorderLayout.SOUTH);
        
        // 显示对话框
        dialog.setVisible(true);
    }
}
