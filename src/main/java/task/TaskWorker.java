package task;

import javax.swing.*;
import java.util.List;
import java.util.concurrent.ExecutionException;

import entity.JsonItem;
import tools.ContentWork;
import utils.Utils;

public class TaskWorker extends SwingWorker<Void, Void> {

    private final JComponent ui;
    private List<JsonItem> currentData;

    public TaskWorker(JComponent ui, List<JsonItem> currentData) {
        this.ui = ui;
        this.currentData = currentData;
    }

    /**
     * ✅ 后台执行（非 EDT，不会卡 UI）
     */
    @Override
    protected Void doInBackground() throws Exception {
        ContentWork.findEnd();

        new ContentWork().startJsonListen(currentData);

        return null;
    }

    /**
     * ✅ 任务完成后（回到 EDT）
     */
    @Override
    protected void done() {
        try {
            get(); // 如果有异常，会在这里抛出
//            JOptionPane.showMessageDialog(ui, "任务完成！");
            // 替换原来的 JOptionPane.showMessageDialog 这一行，调用下面方法即可
            Utils.showFullScreenResultDialog(ui, ContentWork.LISTEN_RESULT_TXT); // 把路径改成你的实际文件路径

        } catch (InterruptedException | ExecutionException e) {
            JOptionPane.showMessageDialog(
                    ui,
                    "任务失败：" + e.getMessage(),
                    "错误",
                    JOptionPane.ERROR_MESSAGE
            );
        } finally {
            ui.setVisible(true);
            ui.revalidate();
            ui.repaint();
        }
    }


//    private void doHeavyWork() {
//        // 文件读写 / 网络请求 / 大数据处理
//        System.out.println("任务执行中...");
//    }
}
