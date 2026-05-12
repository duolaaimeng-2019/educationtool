package entity;

import lombok.Data;

@Data
public class JsonItem {
    // 数据实体类
    private String name;
    private String info;
    private boolean selected;
    
    //        public String getName() { return name; }
    //        public void setName(String name) { this.name = name; }
    //        public String getInfo() { return info; }
    //        public void setInfo(String info) { this.info = info; }
    //        public boolean isSelected() { return selected; }
    //        public void setSelected(boolean selected) { this.selected = selected; }
    private String parentDir;
    
    @Override
    public String toString() {
        return name + ":" + info;
    }
}
