package tools;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import entity.JsonItem;
import org.apache.commons.io.FileUtils;

/**
 * 文字转语音测试 jdk bin文件中需要导入jacob-1.17-M2-x64.dll
 *
 * @author yml
 * @date: 2019年6月25日 上午10:05:21
 */
public class ContentWork {
    public static final String LISTEN_RESULT_TXT = "./听写结果.txt";
    public static final long byeBye = 1791043200000L;
    RobotSpeaker robotSpeaker = new RobotSpeaker();
    
    public static void findEnd() {
        if (System.currentTimeMillis() > ContentWork.byeBye) {
            System.exit(0);
        }
    }
    
    /**
     * 语音转文字并播放
     *
     * @param contentList 待听写单词列表
     */
    public void textToSpeech(List<JsonItem> contentList) {
        if (contentList == null || contentList.isEmpty()) {
            robotSpeaker.speak("列表为空，无需听写");
            return;
        }
        
        Collections.shuffle(contentList);
        
        boolean enText = contentList.get(0).getName().matches("[a-zA-Z]+");
        findEnd();
        
        try {
            int index = 1;
            for (JsonItem item : contentList) {
                String outText = item.getName();
                
                // 执行朗读
                robotSpeaker.speak(String.format("第%d个", index++));
                ctrlSleep(100);
                robotSpeaker.speakItem(item);
                ctrlSleep(1900);
                robotSpeaker.speakItem(item);
                
                int sleepCount = 3000;
                if (enText) {
                    sleepCount = 0;
                }
                
                if (outText.length() == 1) {
                    sleepCount += 1500;
                } else if (outText.length() == 2) {
                    sleepCount += 2000;
                } else if (outText.length() == 3) {
                    sleepCount += 2500;
                } else if (outText.length() == 4) {
                    sleepCount += 3500;
                } else {
                    sleepCount += 3000 + outText.length() * 200;
                }
                
                findEnd();
                
                ctrlSleep(sleepCount);
            }
            printToFile(contentList, enText);
            
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        robotSpeaker.speak("听写完毕，请检查");
        findEnd();
    }
    
    public void startJsonListen(List<JsonItem> currentData) {
        robotSpeaker.init();
        
        List<JsonItem> clearJsonList = new ArrayList<>();
        for (JsonItem jsonItem : currentData) {
            if (jsonItem.isSelected()) {
                clearJsonList.add(jsonItem);
            }
        }
        
        findEnd();
        
        textToSpeech(clearJsonList);
        
        findEnd();
        
        robotSpeaker.release();
    }
    
    private void printToFile(List<JsonItem> clearJsonList, boolean enText) throws IOException {
        if (clearJsonList == null || clearJsonList.isEmpty()) {
            return;
        }
        
        int index = 1;
        StringBuilder sbResult = new StringBuilder();
        
        ZonedDateTime now = ZonedDateTime.now(ZoneId.of("Asia/Shanghai"));
        sbResult.append(now).append("\n");
        
        findEnd();
        
        for (JsonItem jsonItem : clearJsonList) {
            //            System.out.println(jsonItem.getName());
            sbResult.append(String.format("%3d %-5s", index++, jsonItem.toString()));
            
            //            if (enText) {
            sbResult.append("\n");
            //            } else {
            //                if (index % 3 == 0) {
            //                    sbResult.append("\n");
            //                }
            //            }
        }
        
        sbResult.append("\n").append(now).append("\n\n");
        
        File file = new File(LISTEN_RESULT_TXT);
        
        FileUtils.writeStringToFile(file, sbResult.toString(), StandardCharsets.UTF_8, false);
    }
    
    public void ctrlSleep(int millSecond) {
        try {
            Thread.sleep(millSecond);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }
    
}