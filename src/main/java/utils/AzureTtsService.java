package utils;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.concurrent.ExecutionException;

import com.microsoft.cognitiveservices.speech.ResultReason;
import com.microsoft.cognitiveservices.speech.SpeechConfig;
import com.microsoft.cognitiveservices.speech.SpeechSynthesisOutputFormat;
import com.microsoft.cognitiveservices.speech.SpeechSynthesisResult;
import com.microsoft.cognitiveservices.speech.SpeechSynthesizer;
import com.microsoft.cognitiveservices.speech.audio.AudioConfig;
import entity.JsonItem;

public class AzureTtsService implements AutoCloseable {
    
    private SpeechConfig speechConfig;
    private boolean initialized = false;
    
    /**
     * 1. 初始化语音服务（从环境变量读取密钥）
     */
    public void init(String key, String region) throws Exception {
        //        String key = System.getenv("SPEECH_KEY");
        //        String region = System.getenv("SPEECH_REGION");
        
        if (key == null || region == null) {
            throw new IllegalStateException("未找到环境变量 SPEECH_KEY 或 SPEECH_REGION，请先配置 Azure 密钥");
        }
        
        speechConfig = SpeechConfig.fromSubscription(key, region);
        
        // ✅ 使用微软高分拟人音色
        speechConfig.setSpeechSynthesisVoiceName("zh-CN-XiaoxiaoNeural");
        
        // ✅ 输出 MP3（体积小，兼容性好）
        speechConfig.setSpeechSynthesisOutputFormat(SpeechSynthesisOutputFormat.Audio16Khz32KBitRateMonoMp3);
        
        initialized = true;
    }
    
    /**
     * 2. 生成语音文件
     *
     * @param outputDir    当前目录或绝对路径
     * @param jsonItemList JsonItem 列表
     */
    public void generate(String outputDir, List<JsonItem> jsonItemList) throws Exception {
        if (!initialized) {
            throw new IllegalStateException("请先调用 init() 初始化语音服务");
        }
        
        Path dirPath = Paths.get(outputDir);
        if (!Files.exists(dirPath)) {
            Files.createDirectories(dirPath);
        }
        
        int index = 1;
        for (JsonItem item : jsonItemList) {
            //            if (!item.isSelected()) {
            //                continue;
            //            }
            
            String text = item.getName();
            if (text == null || text.trim().isEmpty()) {
                continue;
            }
            
            String safeName = text.replaceAll("[\\\\/:*?\"<>|]", "_");
            String fileName = String.format("%s.mp3", safeName);
            String filePath = dirPath.resolve(fileName).toString();
            
            try (AudioConfig audioConfig = AudioConfig.fromWavFileOutput(filePath);
                    SpeechSynthesizer synthesizer = new SpeechSynthesizer(speechConfig, audioConfig)) {
                System.out.println("🎤 合成：" + text);
                SpeechSynthesisResult result = synthesizer.SpeakTextAsync(text).get();
                
                if (result.getReason() != ResultReason.SynthesizingAudioCompleted) {
                    System.err.println("❌ 合成失败：" + text);
                }
            }
        }
    }
    
    
    /**
     * 3. 释放语音服务资源
     */
    @Override
    public void close() {
        if (speechConfig != null) {
            speechConfig.close();
            initialized = false;
        }
    }
    
    public void generateSingle(List<String> inputList, String outDir) throws ExecutionException, InterruptedException {
        if (!initialized) {
            throw new IllegalStateException("请先调用 init() 初始化语音服务");
        }
        
        Path dirPath = Paths.get(outDir);
        
        int index = 1;
        for (String input : inputList) {
            
            if (input == null || input.trim().isEmpty()) {
                continue;
            }
            
            String safeName = input.replaceAll("[\\\\/:*?\"<>|]", "_");
            String fileName = String.format("%s.mp3", safeName);
            String filePath = dirPath.resolve(fileName).toString();
            
            try (AudioConfig audioConfig = AudioConfig.fromWavFileOutput(filePath);
                    SpeechSynthesizer synthesizer = new SpeechSynthesizer(speechConfig, audioConfig)) {
                System.out.println("🎤 合成：" + input);
                SpeechSynthesisResult result = synthesizer.SpeakTextAsync(input).get();
                
                if (result.getReason() != ResultReason.SynthesizingAudioCompleted) {
                    System.err.println("❌ 合成失败：" + input);
                }
            }
        }
    }
}