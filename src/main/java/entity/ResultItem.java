package entity;

import lombok.Getter;

@Getter
public class ResultItem {
    private final Integer seq;
    private final String content;
    
    public ResultItem(Integer seq, String content) {
        this.seq = seq;
        this.content = content;
    }
}