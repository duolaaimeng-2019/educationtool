package ui;

import java.awt.Image;
import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.filechooser.FileView;
import java.io.File;

// 继承Java自带的FileView抽象类，只重写我们需要的方法
public class ScaledIconFileView extends FileView {
    private final int targetSize; // 目标图标大小

    public ScaledIconFileView(int targetSize) {
        this.targetSize = targetSize; // 传入你想要的图标大小，比如32就是32*32
    }

    @Override
    public Icon getIcon(File f) {
        // 先获取系统默认的原始图标
        Icon originalIcon = super.getIcon(f);
        if (originalIcon instanceof ImageIcon) {
            Image originalImage = ((ImageIcon) originalIcon).getImage();
            // 把原始图标缩放到你指定的大小
            Image scaledImage = originalImage.getScaledInstance(
                    targetSize, targetSize, Image.SCALE_SMOOTH
            );
            return new ImageIcon(scaledImage);
        }
        // 如果不是ImageIcon，返回原图标不修改
        return originalIcon;
    }
}

