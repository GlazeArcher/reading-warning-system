package com.seth.reading.controller;

import com.seth.reading.entity.BookPageQuery;
import com.seth.reading.entity.StudentPageQuery;
import com.seth.reading.entity.WarningPageQuery;
import com.seth.reading.service.ImportExportService;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;

@RestController
@RequestMapping("/export")
public class ExportController {

    private static final MediaType EXCEL_MEDIA_TYPE = MediaType.parseMediaType(
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
    );

    private final ImportExportService importExportService;

    public ExportController(ImportExportService importExportService) {
        this.importExportService = importExportService;
    }

    @GetMapping("/student")
    public ResponseEntity<byte[]> exportStudents(StudentPageQuery query) throws Exception {
        byte[] content = importExportService.exportStudents(query);
        return buildExcelResponse(content, "students.xlsx");
    }

    @GetMapping("/book")
    public ResponseEntity<byte[]> exportBooks(BookPageQuery query) throws Exception {
        byte[] content = importExportService.exportBooks(query);
        return buildExcelResponse(content, "books.xlsx");
    }

    @GetMapping("/borrowRecord")
    public ResponseEntity<byte[]> exportBorrowRecords(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String status
    ) throws Exception {
        byte[] content = importExportService.exportBorrows(keyword, status);
        return buildExcelResponse(content, "borrow-records.xlsx");
    }

    @GetMapping("/warning")
    public ResponseEntity<byte[]> exportWarnings(WarningPageQuery query) throws Exception {
        byte[] content = importExportService.exportWarnings(query);
        return buildExcelResponse(content, "warnings.xlsx");
    }

    private ResponseEntity<byte[]> buildExcelResponse(byte[] content, String fileName) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(EXCEL_MEDIA_TYPE);
        headers.setContentDisposition(
                ContentDisposition.attachment()
                        .filename(fileName, StandardCharsets.UTF_8)
                        .build()
        );
        headers.setContentLength(content.length);
        return ResponseEntity.ok().headers(headers).body(content);
    }
}
