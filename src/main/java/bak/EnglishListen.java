package bak;

import org.apache.commons.io.FileUtils;
import tools.RobotSpeaker;

import javax.sound.sampled.*;
import java.io.File;
import java.io.IOException;
import java.nio.charset.Charset;
import java.util.*;

public class EnglishListen {
    private List<String> inputDirList = new ArrayList<>();
    RobotSpeaker robotSpeaker = new RobotSpeaker();

    private Map<String, String> translateMap = new HashMap<>();

    private void initTranslateMap() {
        List<String> inputList = null;
        try {
//            String resourceFile = "tools/单词英汉对照.txt";
            String resourceFile = "tools/wordRelation.txt";
            String input = Objects.requireNonNull(getClass().getClassLoader().getResource(resourceFile)).getFile();
//            String input = Objects.requireNonNull(ChineseListen.class.getClassLoader().getResource(resourceFile)).getFile();
            File tmp = new File(input);

            inputList = FileUtils.readLines(new File(input), Charset.defaultCharset());


//            inputList = FileUtils.readLines(new File("E:\\code\\test001\\test001\\src\\main\\resources\\toolsYSR\\单词英汉对照.txt"), Charset.defaultCharset());
        } catch (IOException e) {
            System.out.println("翻译文件出错");
        }

        String unitPreName = "";

        for (String line : inputList) {
            line = line.trim();

            if (line.isEmpty()) {
                continue;
            }

            String[] words = line.split("\t");
            if (words.length < 2) {
                unitPreName = words[0];
            } else {
                translateMap.put(getUnitName(unitPreName, words[0]), String.format("%s (%s)", words[1], words[2]));
            }
        }

    }

    public void startWork() throws IOException {
        initTranslateMap();

        robotSpeaker.init();


        String resourceFile = "tools/inputDir";
        String path = Objects.requireNonNull(getClass().getClassLoader().getResource(resourceFile)).getFile();

        inputDirList = FileUtils.readLines(new File(path), Charset.defaultCharset());
        Collections.shuffle(inputDirList);

        List<File> allWavListFiles = new ArrayList<>();
        for (String inputDir : inputDirList) {
            if (inputDir.startsWith("#")) {
                continue;
            }

            Collection<File> perDirListFiles = FileUtils.listFiles(new File(inputDir), new String[]{"wav"}, true);

            if (perDirListFiles.isEmpty()) {
                System.out.println("空目录：" + inputDir);
                continue;
            }

            List<File> shufflyList = new ArrayList<>(perDirListFiles);

            allWavListFiles.addAll(shufflyList);
        }

        Collections.shuffle(allWavListFiles);

        for (File curFile : allWavListFiles) {
            playWav(curFile);
        }

        robotSpeaker.release();
    }

    int wordIndex = 0;

    private void playWav(File audioFile) {
        robotSpeaker.speak(String.format("第%d个", wordIndex));

        String unitName = getUnitName(audioFile.getParentFile().getParentFile().getName(), audioFile.getName());

        System.out.println(String.format("%3d\t%s, %s", wordIndex++,
                unitName.replace(".wav", ""), translateMap.get(unitName)
        ));

        try {
            AudioInputStream audioStream = AudioSystem.getAudioInputStream(audioFile);

            Clip audioClip = AudioSystem.getClip();
            audioClip.open(audioStream);

            audioClip.start();
            // 等待音频播放完毕
            Thread.sleep(audioStream.getFormat().getFrameSize() * 1000L + 500);

            // 等待杨舒然写6秒
            Thread.sleep(5 * 1000);

            audioClip.stop();

            audioClip.close();

        } catch (UnsupportedAudioFileException | IOException e) {
            System.out.println("创建失败，文件名：" + audioFile.getAbsoluteFile());
            throw new RuntimeException(e);
        } catch (LineUnavailableException e) {
            System.out.println("打开失败，文件名：" + audioFile.getAbsoluteFile());
            throw new RuntimeException(e);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }

    }

    private static String getUnitName(String unit, String name) {
        return unit + "/" + name;
    }

    public static void main(String[] args) {
        try {
            new EnglishListen().startWork();
        } catch (IOException e) {
            System.out.println("启动听写任务失败");
            throw new RuntimeException(e);
        }
    }

}
