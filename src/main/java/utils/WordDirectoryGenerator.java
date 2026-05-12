package utils;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

import com.alibaba.fastjson.JSON;
import entity.JsonItem;
import org.apache.commons.io.FileUtils;

public class WordDirectoryGenerator {
    AzureTtsService azureTtsService = new AzureTtsService();
    private String speechRegion;
    private String speechKey;
    
    /**
     * 扫描指定目录，逐个处理所有JSON文件生成对应目录
     *
     * @param sourceDir 源目录路径
     * @throws IllegalArgumentException 如果目录无效直接抛出异常
     */
    public void processDirectory(String sourceDir) {
        File rootDir = new File(sourceDir);
        if (!rootDir.exists() || !rootDir.isDirectory()) {
            throw new IllegalArgumentException("指定目录不存在或不是有效目录: " + sourceDir);
        }
        
        File[] allFiles = rootDir.listFiles();
        if (allFiles == null) {
            return;
        }
        
        try {
            azureTtsService.init(speechKey, speechRegion);
            // 遍历目录下所有文件，只处理json
            for (File file : allFiles) {
                if (file.isFile() && file.getName().toLowerCase().endsWith(".json")) {
                    processSingleJsonFile(file);
                }
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        } finally {
            azureTtsService.close();
            azureTtsService = null;
        }
        
        
    }
    
    /**
     * 处理单个JSON文件
     */
    private void processSingleJsonFile(File jsonFile) throws IOException {
        // 1. Hutool读取文件，FastJSON解析为对象集合
        String content = null;
        try {
            content = FileUtils.readFileToString(jsonFile, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        List<JsonItem> currentItems = JSON.parseArray(content, JsonItem.class);
        
        // 2. 创建和JSON同名的目标目录
        String fileName = jsonFile.getName();
        String dirName = fileName.substring(0, fileName.lastIndexOf("."));
        File targetDir = new File(jsonFile.getParentFile(), dirName);
        
        // 3. 已存在则清空重建目录
        if (targetDir.exists()) {
            FileUtils.delete(targetDir);
        }
        FileUtils.forceMkdir(targetDir);
        
        // ========== 自定义处理入口 ==========
        customProcess(currentItems, targetDir);
        // ===================================
    }
    
    /**
     * 自定义处理方法，替换成你的业务逻辑即可
     *
     * @param items     当前JSON解析出的所有数据项
     * @param targetDir 当前JSON对应的输出目录
     */
    protected void customProcess(List<JsonItem> items, File targetDir) {
        // 默认空实现，你在这里写自己的生成逻辑即可
        try {
            azureTtsService.generate(targetDir.getAbsolutePath(), items);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
    
    public void setEnv(String speechKey, String speechRegion) {
        this.speechKey = speechKey;
        this.speechRegion = speechRegion;
    }
    
    public void genMp3(List<String> inputList, String outDir) {
        try {
            azureTtsService.init(speechKey, speechRegion);
            azureTtsService.generateSingle(inputList, outDir);
        } catch (Exception e) {
            throw new RuntimeException(e);
        } finally {
            azureTtsService.close();
        }
        
        
    }
    
}