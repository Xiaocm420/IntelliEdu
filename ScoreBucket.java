package com.intelliedu.entity;

/**
 * 成绩分布区间，例如 90-100 分的人数。
 */
public class ScoreBucket {

    private String range;
    private Long count;

    public String getRange() {
        return range;
    }

    public void setRange(String range) {
        this.range = range;
    }

    public Long getCount() {
        return count;
    }

    public void setCount(Long count) {
        this.count = count;
    }
}
