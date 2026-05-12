package tools;

import java.io.FileInputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import com.jacob.activeX.ActiveXComponent;
import com.jacob.com.Dispatch;
import com.jacob.com.Variant;
import entity.JsonItem;
import javazoom.jl.player.Player;

/**
 * 文字转语音测试 jdk bin文件中需要导入jacob-1.17-M2-x64.dll
 *
 * @author zk
 * @date: 2019年6月25日 上午10:05:21
 */
public class RobotSpeaker {
    
    
    ActiveXComponent ax = null;
    Dispatch spVoice;
    
    public void init() {
        try {
            
            ax = new ActiveXComponent("Sapi.SpVoice");
            spVoice = ax.getObject();
            
            // 运行时输出语音内容
            Dispatch spVoice = ax.getObject();
            // 音量 0-100
            ax.setProperty("Volume", new Variant(100));
            // 语音朗读速度 -10 到 +10
            ax.setProperty("Rate", new Variant(-2));
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    public void speakItem(JsonItem item) {
        Path mp3Path = Paths.get(item.getParentDir(), item.getName() + ".mp3");
        if (Files.exists(mp3Path)) {
            
            if (playSingleMp3(mp3Path.toString())) {
                return;
            } else {
                speak(item.getName());
            }
        } else {
            speak(item.getName());
        }
    }
    
    /**
     * 播放单个MP3，阻塞当前线程直到播放结束
     *
     * @return 播放是否成功
     */
    private boolean playSingleMp3(String mp3Path) {
        try (FileInputStream fis = new FileInputStream(mp3Path)) {
            System.out.printf("开始播放：%s%n", mp3Path);
            // 创建播放器，play方法会阻塞直到播放完成
            Player player = new Player(fis);
            player.play();
            System.out.printf("播放完成：%s%n", mp3Path);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public void speak(String text) {
        // 执行朗读
        Dispatch.call(spVoice, "Speak", new Variant(text));
        
    }
    // 运行时输出语音内容
    
    public void release() {
        spVoice.safeRelease();
        ax.safeRelease();
    }
}