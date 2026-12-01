package com.seth.reading.entity;

import lombok.Data;

@Data
public class BorrowRecordPageQuery {
    private Integer pageNum = 1;
    private Integer pageSize = 10;
    private String keyword;
    private String studentName;
    private String bookName;
    private String borrowDate;
    private String status;

    public Integer getOffset() {
        return (pageNum - 1) * pageSize;
    }
}
