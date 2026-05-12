package entity;

import lombok.Getter;
import lombok.Setter;

// -------------------------- 辅助内部类 --------------------------
// 文件列表的实体类
@Setter
@Getter
public class FileItem {
    // getter setter
    private Integer seq;
    private String fileName;
    private boolean selected;
    
    public FileItem(Integer seq, String fileName, boolean selected) {
        this.seq = seq;
        this.fileName = fileName;
        this.selected = selected;
    }
    
}
