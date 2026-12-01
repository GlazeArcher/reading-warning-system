package com.seth.reading.entity;

import lombok.Data;

@Data
public class BookPageQuery {
    private Integer pageNum = 1;
    private Integer pageSize = 10;
    private String keyword;
    private String category;
    private String author;

    public Integer getOffset() {
        return (pageNum - 1) * pageSize;
    }
}
