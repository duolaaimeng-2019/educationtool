package entity;

import javax.swing.table.AbstractTableModel;
import java.util.List;

// 结果表格模型
public class ResultTableModel extends AbstractTableModel {
    private final List<ResultItem> resultList;
    private final String[] columns = {"序号", "内容"};
    public ResultTableModel(List<ResultItem> resultList) {
        this.resultList = resultList;
    }
    @Override
    public int getRowCount() { return resultList.size(); }
    @Override
    public int getColumnCount() { return columns.length; }
    @Override
    public String getColumnName(int column) { return columns[column]; }
    @Override
    public Class<?> getColumnClass(int columnIndex) { return columnIndex == 0 ? Integer.class : String.class; }
    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        ResultItem item = resultList.get(rowIndex);
        return columnIndex == 0 ? item.getSeq() : item.getContent();
    }
}
