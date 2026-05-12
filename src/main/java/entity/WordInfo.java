package entity;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class WordInfo {
    private String wordStr;
    private String owner;
    private int realIndex;

    public WordInfo(String wordStr, String owner, int realIndex) {
        this.wordStr = wordStr;
        this.owner = owner;
        this.realIndex = realIndex;
    }


    public String toOutString() {
        return String.format("%s,%3d,%s", owner, realIndex, wordStr);
    }
}
