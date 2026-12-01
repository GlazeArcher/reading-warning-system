package com.seth.reading.controller;

import com.seth.reading.common.PageResult;
import com.seth.reading.common.Result;
import com.seth.reading.entity.BorrowRecord;
import com.seth.reading.entity.BorrowRecordPageQuery;
import com.seth.reading.entity.BorrowRecordVO;
import com.seth.reading.service.BorrowRecordService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/borrowRecord")
public class BorrowRecordController {

    private final BorrowRecordService borrowRecordService;

    public BorrowRecordController(BorrowRecordService borrowRecordService) {
        this.borrowRecordService = borrowRecordService;
    }

    @GetMapping("/page")
    public Result<PageResult<BorrowRecordVO>> page(BorrowRecordPageQuery query) {
        return Result.success(borrowRecordService.page(query));
    }

    @GetMapping("/{id}")
    public Result<BorrowRecord> getById(@PathVariable Long id) {
        BorrowRecord borrowRecord = borrowRecordService.getById(id);
        if (borrowRecord == null) {
            return Result.error("借阅记录不存在");
        }
        return Result.success(borrowRecord);
    }

    @GetMapping("/detail/{id}")
    public Result<BorrowRecordVO> getDetailById(@PathVariable Long id) {
        BorrowRecordVO vo = borrowRecordService.getDetailById(id);
        if (vo == null) {
            return Result.error("借阅记录不存在");
        }
        return Result.success(vo);
    }

    @PostMapping
    public Result<String> add(@RequestBody BorrowRecord borrowRecord) {
        boolean success = borrowRecordService.add(borrowRecord);
        if (!success) {
            return Result.error("新增借阅记录失败");
        }
        return Result.success("新增借阅记录成功", null);
    }

    @PutMapping
    public Result<String> update(@RequestBody BorrowRecord borrowRecord) {
        if (borrowRecord.getId() == null) {
            return Result.error("借阅记录ID不能为空");
        }
        boolean success = borrowRecordService.update(borrowRecord);
        if (!success) {
            return Result.error("修改借阅记录失败");
        }
        return Result.success("修改借阅记录成功", null);
    }

    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id) {
        boolean success = borrowRecordService.deleteById(id);
        if (!success) {
            return Result.error("删除借阅记录失败");
        }
        return Result.success("删除借阅记录成功", null);
    }
}