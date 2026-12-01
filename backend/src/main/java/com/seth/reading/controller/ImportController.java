package com.seth.reading.controller;

import com.seth.reading.common.Result;
import com.seth.reading.service.ImportExportService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/import")
public class ImportController {

    private final ImportExportService importExportService;

    public ImportController(ImportExportService importExportService) {
        this.importExportService = importExportService;
    }

    @PostMapping("/student")
    public Result<String> importStudents(@RequestParam("file") MultipartFile file) {
        return doImport(() -> importExportService.importStudents(file), "学生");
    }

    @PostMapping("/book")
    public Result<String> importBooks(@RequestParam("file") MultipartFile file) {
        return doImport(() -> importExportService.importBooks(file), "图书");
    }

    @PostMapping("/borrowRecord")
    public Result<String> importBorrowRecords(@RequestParam("file") MultipartFile file) {
        return doImport(() -> importExportService.importBorrows(file), "借阅记录");
    }

    private Result<String> doImport(ImportAction action, String label) {
        try {
            int count = action.execute();
            return Result.success(label + "导入成功，共导入 " + count + " 条", null);
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        } catch (Exception e) {
            return Result.error(label + "导入失败：" + e.getMessage());
        }
    }

    @FunctionalInterface
    private interface ImportAction {
        int execute() throws Exception;
    }
}
