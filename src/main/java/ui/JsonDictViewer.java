package ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Toolkit;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import entity.FileItem;
import entity.JsonItem;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.FilenameUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import task.TaskWorker;
import tools.ContentWork;
import utils.Utils;

public class JsonDictViewer extends JFrame {
    public static final String SELECTED_FILE = "selected.txt";
    private static final Logger log = LoggerFactory.getLogger(JsonDictViewer.class);
    // 记忆文件，存储最后打开的目录路径
    private static final String HISTORY_FILE = System.getProperty(
            "user.home") + File.separator + ".jsondictviewer_history";
    private final JFileChooser fileChooser;
    private final DefaultTableModel tableModel;
    // 中间面板：表格+按钮区域
    JPanel centerPanel = new JPanel(new BorderLayout(5, 5));
    private List<JsonItem> currentData;
    private File currentFile;
    private DefaultTableModel tableModelFiles;
    private File currentDir;  // 当前目录
    private List<FileItem> currentFiles = new ArrayList<>(); // 目录选择情况
    
    
    public JsonDictViewer() {
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        int screenWidth = screenSize.width;
        
        // 全局统一设置字号为28：通过UIManager覆盖所有UI默认字体
        Font globalFont = new Font("Dialog", Font.PLAIN, 20);
        Font globalFont2 = new Font("Dialog", Font.PLAIN, 28);
        
        UIManager.put("Label.font", globalFont);
        UIManager.put("Button.font", globalFont);
        UIManager.put("TextField.font", globalFont);
        UIManager.put("TextArea.font", globalFont);
        UIManager.put("Table.font", globalFont);
        UIManager.put("TableHeader.font", globalFont);
        UIManager.put("CheckBox.font", globalFont2);
        UIManager.put("RadioButton.font", globalFont);
        UIManager.put("ComboBox.font", globalFont);
        UIManager.put("List.font", globalFont);
        UIManager.put("Menu.font", globalFont);
        UIManager.put("MenuItem.font", globalFont);
        UIManager.put("FileChooser.font", globalFont);
        UIManager.put("TitledBorder.font", globalFont);
        
        UIManager.put("Table.alternateRowColor", new Color(230, 240, 250));
        
        
        // 窗口基础设置
        setTitle("JSON听写工具");
        //        setSize(2000, 1200);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        // 整体布局：左文件树，右表格+按钮
        setLayout(new BorderLayout(5, 5));
        
        // 左侧文件资源管理器，配置目录记忆
        fileChooser = new JFileChooser();
        
        //        fileChooser.setFileView(fileChooser.setFileView(new ScaledIconFileView(32)););
        fileChooser.setFileView(new ScaledIconFileView(32));
        
        // 加载上次打开的目录
        File lastDir = loadLastDirectory();
        if (lastDir != null && lastDir.exists()) {
            fileChooser.setCurrentDirectory(lastDir);
        }
        fileChooser.setFileSelectionMode(JFileChooser.FILES_AND_DIRECTORIES);
        
        
        fileChooser.setPreferredSize(new Dimension((int) (screenWidth * 0.15), 0));
        
        add(fileChooser, BorderLayout.WEST);
        
        ContentWork.findEnd();
        
        tableModel = initSingleFile();
        
        initMultiFiles(lastDir);
        
        // 文件选择事件：选择JSON文件后加载，并保存当前目录到历史
        fileChooser.addActionListener(e -> {
            currentFile = fileChooser.getSelectedFile();
            // 保存当前选择的目录
            saveLastDirectory(fileChooser.getCurrentDirectory());
            if (currentFile != null && currentFile.getName().toLowerCase().endsWith(".json")) {
                loadJsonFile(currentFile);
                
                currentDir = currentFile.getParentFile();
                loadFileSelected(currentDir);
                refreshFilesTable();
            }
        });
        
        // 窗口关闭时保存当前目录
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent windowEvent) {
                saveLastDirectory(fileChooser.getCurrentDirectory());
                System.exit(0);
            }
        });
    }
    
    private static void setButtonStyle(JButton startBtn) {
        // 1. 开启不透明
        startBtn.setOpaque(true);
        // 2. 设置你想要的背景色（这里以红色为例）
        startBtn.setBackground(Color.BLACK);
        // 3. 关闭默认边框绘制，消除边缘的白边/灰边
        startBtn.setBorderPainted(false);
        
        // 顺便提一句：如果你想改字体颜色，加这一行
        startBtn.setForeground(Color.WHITE);
    }
    
    private DefaultTableModel initSingleFile() {
        final DefaultTableModel tableModel;
        // 初始化表格：4列：序号、选中、名称、释义
        String[] columnNames = {"序号", "选中", "名称", "释义"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                // 第二列是复选框类型
                if (columnIndex == 1) {
                    return Boolean.class;
                }
                return super.getColumnClass(columnIndex);
            }
            
            @Override
            public boolean isCellEditable(int row, int column) {
                // 只有复选框和info列允许编辑
                return column == 1; //|| column == 3
            }
        };
        
        Font tableFont = new Font("Dialog", Font.PLAIN, 36);
        JTable jsonTable = new JTable(tableModel);
        jsonTable.setFont(tableFont);
        jsonTable.setRowHeight(40); // 适配字号调整行高
        
        // 设置列宽
        jsonTable.getColumnModel().getColumn(0).setPreferredWidth(30);
        jsonTable.getColumnModel().getColumn(1).setPreferredWidth(30);
        jsonTable.getColumnModel().getColumn(2).setPreferredWidth(300);
        jsonTable.getColumnModel().getColumn(3).setPreferredWidth(600);
        centerPanel.add(new JScrollPane(jsonTable), BorderLayout.CENTER);
        
        // 底部按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        JButton saveBtn = new JButton("保存");
        JButton startBtn = new JButton("开始听写");
        
        
        setButtonStyle(startBtn);
        
        // 保存按钮事件：更新数据并写回文件
        saveBtn.addActionListener(e -> {
            if (saveWordsSelected()) {
                JOptionPane.showMessageDialog(this, "保存成功!", "提示", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "保存文件失败: ", "错误", JOptionPane.ERROR_MESSAGE);
                //                JOptionPane.showMessageDialog(this, "保存文件失败: " + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            }
        });
        // 开始听写按钮：先保存，再打印JSON到控制台
        startBtn.addActionListener(e -> {
            startRead();
        });
        
        // 全选按钮
        JButton selectAll = new JButton("全选");
        JButton deselectAll = new JButton("取消全选");
        
        selectAll.addActionListener(e -> {
            if (currentData == null || currentData.isEmpty()) {
                return;
            }
            
            for (JsonItem item : currentData) {
                item.setSelected(true);
            }
            
            refreshTable();
        });
        
        deselectAll.addActionListener(e -> {
            if (currentData == null || currentData.isEmpty()) {
                return;
            }
            
            for (JsonItem item : currentData) {
                item.setSelected(false);
            }
            
            refreshTable();
        });
        
        buttonPanel.add(selectAll);
        buttonPanel.add(deselectAll);
        
        buttonPanel.add(saveBtn);
        buttonPanel.add(startBtn);
        
        JButton btnViewResult = new JButton("查看结果");
        buttonPanel.add(btnViewResult); // 添加到按钮组最右侧
        
        btnViewResult.addActionListener(e -> {
            Utils.showFullScreenResultDialog(buttonPanel, ContentWork.LISTEN_RESULT_TXT);
        });
        
        centerPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        add(centerPanel, BorderLayout.CENTER);
        return tableModel;
    }
    
    private void initMultiFiles(File lastDir) {
        // -------------------------- 右侧功能区开始 --------------------------
        JPanel rightPanel = new JPanel(new BorderLayout());
        
        // 1. 上方多选列表区域
        // 初始化表格：4列：序号、选中、名称、释义
        String[] columnNames = {"序", "选", "名称"};
        tableModelFiles = new DefaultTableModel(columnNames, 0) {
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                // 第二列是复选框类型
                if (columnIndex == 1) {
                    return Boolean.class;
                }
                return super.getColumnClass(columnIndex);
            }
            
            @Override
            public boolean isCellEditable(int row, int column) {
                // 只有复选框和info列允许编辑
                return column == 1; //|| column == 3
            }
        };
        
        
        currentDir = lastDir;
        
        if (currentDir != null) {
            loadFileSelected(currentDir);
        }
        
        
        // 删掉重复创建tableModelFiles的那行，改为逐行添加数据到已有模型
        int seq = 1;
        for (FileItem item : currentFiles) {
            // 按列添加数据：序号、选中状态、文件名称
            tableModelFiles.addRow(new Object[] {seq++, item.isSelected(), item.getFileName()});
        }
        
        JTable fileTable = new JTable(tableModelFiles);
        
        // 新增：设置表格整体字体为24号
        Font tableFont = new Font("Dialog", Font.PLAIN, 36);
        fileTable.setFont(tableFont);
        fileTable.setRowHeight(36); // 行高跟着字体适配一下，避免文字被截断
        fileTable.getTableHeader().setFont(tableFont); // 表头也同步改为24号
        
        // 原有列宽和对齐设置保持不变
        DefaultTableCellRenderer leftRenderer = new DefaultTableCellRenderer();
        leftRenderer.setFont(tableFont); // 单元格渲染器也同步用24号字体
        leftRenderer.setHorizontalAlignment(SwingConstants.LEFT);
        fileTable.getColumnModel().getColumn(0).setCellRenderer(leftRenderer);
        fileTable.getColumnModel().getColumn(2).setCellRenderer(leftRenderer);
        fileTable.getColumnModel().getColumn(0).setPreferredWidth(40); // 列宽也跟着放大适配大字体
        fileTable.getColumnModel().getColumn(1).setPreferredWidth(40);
        fileTable.getColumnModel().getColumn(2).setPreferredWidth(180);
        
        JScrollPane tableScrollPane = new JScrollPane(fileTable);
        
        // 2. 下方按钮区域
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        JButton btnSelectAll = new JButton("全选");
        JButton btnUnselectAll = new JButton("取消全选");
        JButton btnSave = new JButton("保存");
        JButton btnBatchDictation = new JButton("批量听写");
        setButtonStyle(btnBatchDictation);
        
        btnPanel.add(btnSelectAll);
        btnPanel.add(btnUnselectAll);
        btnPanel.add(btnSave);
        btnPanel.add(btnBatchDictation);
        
        // 把两个部分加入右侧面板
        rightPanel.add(tableScrollPane, BorderLayout.CENTER);
        // rightPanel.add(btnPanel, FlowLayout.class.cast(btnPanel.getParent())).add(btnPanel); // 修正排版：实际为如下代码
        rightPanel.add(btnPanel, BorderLayout.SOUTH);
        
        // 添加到主窗口的右侧，替换原有你的add代码
        add(rightPanel, BorderLayout.EAST);
        
        
        // 右侧批量文件处理区-------------------------- 按钮事件绑定（加到你原来的初始化位置） --------------------------
        // 全选
        btnSelectAll.addActionListener(e -> {
            batchSelectedOrCancel(true);
        });
        
        
        // 全取消
        btnUnselectAll.addActionListener(e -> {
            batchSelectedOrCancel(false);
        });
        
        // 保存配置
        btnSave.addActionListener(e -> {
            saveFileSelected();
        });
        
        // 批量听写，按照你的要求输出list<JsonItem>
        btnBatchDictation.addActionListener(e -> {
            batchRead();
        });
        
        // -------------------------- 右侧功能区结束 --------------------------
    }
    
    private void batchSelectedOrCancel(boolean selected) {
        for (FileItem item : currentFiles) {
            item.setSelected(selected);
        }
        
        
        refreshFilesTable();
    }
    
    private void batchRead() {
        // 先保存
        saveFileSelected();
        
        // 中间的部分也要存
        saveWordsSelected();
        
        // 重新加载
        loadFileSelected(currentDir);
        
        try {
            List<JsonItem> jsonItems = new ArrayList<>();
            
            for (FileItem item : currentFiles) {
                // 只处理选中为true的文件
                if (item.isSelected()) {
                    File jsonFile = new File(String.valueOf(Path.of(currentDir.getAbsolutePath(), item.getFileName())));
                    String content = Files.readString(jsonFile.toPath());
                    // 解析json数组，转为List<JsonItem>
                    List<JsonItem> items = com.alibaba.fastjson.JSONArray.parseArray(content, JsonItem.class);
                    addParentDir(items, String.valueOf(
                            Path.of(jsonFile.getParent(), FilenameUtils.getBaseName(jsonFile.getAbsolutePath()))));
                    
                    jsonItems.addAll(items);
                }
            }
            // --------------------------
            // 这里resultList就是你要的结果，接下来写你自己的听写逻辑即可
            System.out.println("加载完成，共" + jsonItems.size() + "个词条");
            // 示例：yourDictateMethod(resultList);
            
            centerPanel.setVisible(false);
            centerPanel.revalidate();
            centerPanel.repaint();
            
            ContentWork.findEnd();
            
            TaskWorker taskWorker = new TaskWorker(centerPanel, jsonItems);
            taskWorker.execute();
            
            // --------------------------
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(null, "读取文件失败：" + ex.getMessage());
        }
    }
    
    private void addParentDir(List<JsonItem> items, String baseName) {
        for (JsonItem item : items) {
            item.setParentDir(baseName);
        }
    }
    
    private void saveFileSelected() {
        if (currentDir == null || currentFiles == null) {
            // JOptionPane.showMessageDialog(this, "请先选择一个JSON文件", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // 从表格更新内存中的数据
        for (int i = 0; i < tableModelFiles.getRowCount(); i++) {
            FileItem item = currentFiles.get(i);
            item.setSelected((Boolean) tableModelFiles.getValueAt(i, 1));
        }
        
        JSONObject jsSelectedObj = new JSONObject();
        for (FileItem item : currentFiles) {
            jsSelectedObj.put(item.getFileName(), item.isSelected());
        }
        
        // 写回文件
        try {
            String jsonStr = JSON.toJSONString(jsSelectedObj, true);
            //Files.write(Path.of(currentDir.getAbsolutePath() + SELECTED_FILE), jsonStr.getBytes());
            FileUtils.writeStringToFile(new File(currentDir, SELECTED_FILE), jsonStr);
        } catch (IOException e2) {
            return;
        }
    }
    
    // 从历史文件加载上次打开的目录
    private File loadLastDirectory() {
        try {
            File history = new File(HISTORY_FILE);
            if (history.exists()) {
                String path = FileUtils.readFileToString(history, "utf-8");
                return new File(path);
            }
        } catch (IOException e) {
            // 读取失败忽略，使用默认目录
        }
        return null;
    }
    
    // 保存当前目录到历史文件
    private void saveLastDirectory(File dir) {
        if (dir == null) {
            return;
        }
        try {
            Files.write(Paths.get(HISTORY_FILE), dir.getAbsolutePath().getBytes());
        } catch (IOException e) {
            // 保存失败不影响主程序运行
        }
    }
    
    // 加载JSON文件并显示到表格
    private void loadJsonFile(File file) {
        try {
            String content = FileUtils.readFileToString(file, "utf-8");
            currentData = JSON.parseArray(content, JsonItem.class);
            addParentDir(currentData,
                    String.valueOf(Path.of(file.getParent(), FilenameUtils.getBaseName(file.getAbsolutePath()))));
            
            refreshTable();
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "读取文件失败: " + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    // 刷新表格内容
    private void refreshTable() {
        tableModel.setRowCount(0);
        for (int i = 0; i < currentData.size(); i++) {
            JsonItem item = currentData.get(i);
            tableModel.addRow(new Object[] {i + 1, item.isSelected(), item.getName(), item.getInfo()});
        }
    }
    
    // 将表格内容更新后保存回JSON文件
    private boolean saveWordsSelected() {
        if (currentData == null || currentFile == null) {
            JOptionPane.showMessageDialog(this, "请先选择一个JSON文件", "提示", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        // 从表格更新内存中的数据
        for (int i = 0; i < tableModel.getRowCount(); i++) {
            JsonItem item = currentData.get(i);
            item.setSelected((Boolean) tableModel.getValueAt(i, 1));
            item.setInfo((String) tableModel.getValueAt(i, 3));
        }
        // 写回文件
        try {
            String jsonStr = JSON.toJSONString(currentData, true);
            Files.write(Paths.get(currentFile.getAbsolutePath()), jsonStr.getBytes());
            return true;
        } catch (IOException e) {
            return false;
        }
    }
    
    
    private void startRead() {
        saveWordsSelected();
        
        centerPanel.setVisible(false);
        centerPanel.revalidate();
        centerPanel.repaint();
        
        ContentWork.findEnd();
        
        TaskWorker taskWorker = new TaskWorker(centerPanel, currentData);
        taskWorker.execute();
    }
    
    
    // 刷新表格内容
    private void refreshFilesTable() {
        tableModelFiles.setRowCount(0);
        for (int i = 0; i < currentFiles.size(); i++) {
            FileItem item = currentFiles.get(i);
            tableModelFiles.addRow(new Object[] {i + 1, item.isSelected(), item.getFileName()});
        }
    }
    
    /**
     * 初始化文件表格
     */
    private void loadFileSelected(File scanDir) {
        
        log.info("last file selected: " + scanDir.getAbsolutePath());
        
        // 定义全局成员变量，方便后续操作
        //private JTable fileTable2;
        File configFile;
        Map<String, Boolean> fileConfigMap;
        
        // 初始化配置文件
        configFile = new File(scanDir, SELECTED_FILE);
        fileConfigMap = new HashMap<>();
        
        // 读取配置文件，不存在就创建空文件
        if (configFile.exists()) {
            try {
                String json = Files.readString(configFile.toPath());
                if (!json.isBlank()) {
                    // 假设你使用hutool的json工具，也可以替换成自己的json工具
                    fileConfigMap = (Map<String, Boolean>) new com.alibaba.fastjson.JSONObject().parseObject(json,
                            Map.class);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else {
            try {
                Files.writeString(configFile.toPath(), "{}");
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        
        // 扫描目录下所有json文件
        currentFiles = new ArrayList<>();
        File[] jsonFiles = scanDir.listFiles((dir, name) -> name.toLowerCase().endsWith(".json"));
        if (jsonFiles != null) {
            int seq = 1;
            for (File f : jsonFiles) {
                if (f.isFile()) {
                    // 用配置文件初始化选中状态，默认选中
                    boolean selected = fileConfigMap.getOrDefault(f.getName(), true);
                    currentFiles.add(new FileItem(seq++, f.getName(), selected));
                }
            }
        }
        
        
    }
    
}

