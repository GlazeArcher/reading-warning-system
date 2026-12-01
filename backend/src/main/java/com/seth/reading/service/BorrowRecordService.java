package com.seth.reading.service;

import com.seth.reading.common.PageResult;
import com.seth.reading.entity.BorrowRecord;
import com.seth.reading.entity.BorrowRecordPageQuery;
import com.seth.reading.entity.BorrowRecordVO;
import com.seth.reading.mapper.BorrowRecordMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BorrowRecordService {

    private final BorrowRecordMapper borrowRecordMapper;

    public BorrowRecordService(BorrowRecordMapper borrowRecordMapper) {
        this.borrowRecordMapper = borrowRecordMapper;
    }

    public BorrowRecord getById(Long id) {
        return borrowRecordMapper.findById(id);
    }

    public BorrowRecordVO getDetailById(Long id) {
        return borrowRecordMapper.findDetailById(id);
    }

    public boolean add(BorrowRecord borrowRecord) {
        return borrowRecordMapper.insert(borrowRecord) > 0;
    }

    public boolean update(BorrowRecord borrowRecord) {
        return borrowRecordMapper.updateById(borrowRecord) > 0;
    }

    public boolean deleteById(Long id) {
        return borrowRecordMapper.deleteById(id) > 0;
    }

    public PageResult<BorrowRecordVO> page(BorrowRecordPageQuery query) {
        Long total = borrowRecordMapper.count(query);
        List<BorrowRecordVO> records = borrowRecordMapper.findPage(query);
        return new PageResult<>(total, records);
    }
}