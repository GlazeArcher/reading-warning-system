package com.seth.reading.service;

import com.seth.reading.entity.*;
import com.seth.reading.mapper.BookMapper;
import com.seth.reading.mapper.BorrowRecordMapper;
import com.seth.reading.mapper.StudentMapper;
import com.seth.reading.mapper.WarningMapper;
import com.seth.reading.util.SpreadsheetUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
public class ImportExportService {

    private static final DateTimeFormatter RECORD_NO_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
    private static final List<DateTimeFormatter> DATE_TIME_FORMATTERS = List.of(
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"),
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"),
            DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss"),
            DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm"),
            DateTimeFormatter.ISO_LOCAL_DATE_TIME
    );
    private static final List<DateTimeFormatter> DATE_FORMATTERS = List.of(
            DateTimeFormatter.ofPattern("yyyy-MM-dd"),
            DateTimeFormatter.ofPattern("yyyy/MM/dd"),
            DateTimeFormatter.BASIC_ISO_DATE
    );

    private final StudentMapper studentMapper;
    private final BookMapper bookMapper;
    private final BorrowRecordMapper borrowRecordMapper;
    private final WarningMapper warningMapper;

    public ImportExportService(
            StudentMapper studentMapper,
            BookMapper bookMapper,
            BorrowRecordMapper borrowRecordMapper,
            WarningMapper warningMapper
    ) {
        this.studentMapper = studentMapper;
        this.bookMapper = bookMapper;
        this.borrowRecordMapper = borrowRecordMapper;
        this.warningMapper = warningMapper;
    }

    @Transactional(rollbackFor = Exception.class)
    public int importStudents(MultipartFile file) throws IOException {
        List<Map<String, String>> rows = readRows(file);
        int imported = 0;

        for (Map<String, String> row : rows) {
            Map<String, String> values = normalizeRow(row);
            if (isAllEmpty(values, "studentNo", "学号", "name", "姓名")) {
                continue;
            }

            Student student = new Student();
            student.setStudentNo(requireValue(values, "学号不能为空", "studentNo", "学号"));
            student.setName(requireValue(values, "姓名不能为空", "name", "姓名"));
            student.setGender(getValue(values, "gender", "性别"));
            student.setGrade(getValue(values, "grade", "年级"));
            student.setClassName(getValue(values, "className", "className", "class", "班级"));
            student.setStatus(parseStudentStatus(getValue(values, "status", "状态"), 1));

            imported += studentMapper.insert(student);
        }

        return imported;
    }

    @Transactional(rollbackFor = Exception.class)
    public int importBooks(MultipartFile file) throws IOException {
        List<Map<String, String>> rows = readRows(file);
        int imported = 0;

        for (Map<String, String> row : rows) {
            Map<String, String> values = normalizeRow(row);
            if (isAllEmpty(values, "bookNo", "图书编号", "bookName", "书名")) {
                continue;
            }

            Book book = new Book();
            book.setBookNo(requireValue(values, "图书编号不能为空", "bookNo", "图书编号"));
            book.setBookName(requireValue(values, "书名不能为空", "bookName", "书名"));
            book.setCategory(getValue(values, "category", "分类"));
            book.setAuthor(getValue(values, "author", "作者"));
            book.setPublisher(getValue(values, "publisher", "出版社"));
            book.setKeywords(getValue(values, "keywords", "关键词"));
            book.setDescription(getValue(values, "description", "简介", "描述"));
            book.setCoverUrl(getValue(values, "coverUrl", "cover", "封面", "封面地址"));
            book.setStatus(parseBookStatus(getValue(values, "status", "状态"), 1));

            if (bookMapper.insert(book)) {
                imported++;
            }
        }

        return imported;
    }

    @Transactional(rollbackFor = Exception.class)
    public int importBorrows(MultipartFile file) throws IOException {
        List<Map<String, String>> rows = readRows(file);
        int imported = 0;

        for (int i = 0; i < rows.size(); i++) {
            Map<String, String> values = normalizeRow(rows.get(i));
            if (isAllEmpty(values, "recordNo", "记录编号", "studentNo", "学号", "bookNo", "图书编号")) {
                continue;
            }

            BorrowRecord record = new BorrowRecord();
            record.setRecordNo(defaultIfBlank(getValue(values, "recordNo", "记录编号"), generateRecordNo(i)));
            record.setStudentId(resolveStudentId(values));
            record.setBookId(resolveBookId(values));

            LocalDateTime borrowTime = parseDateTime(getValue(values, "borrowTime", "借阅时间"));
            LocalDateTime returnTime = parseDateTime(getValue(values, "returnTime", "归还时间"));

            if (borrowTime == null) {
                throw new IllegalArgumentException("借阅时间不能为空");
            }

            record.setBorrowTime(borrowTime);
            record.setReturnTime(returnTime);
            record.setDurationDays(resolveDurationDays(values, borrowTime, returnTime));
            record.setStatus(defaultIfBlank(getValue(values, "status", "借阅状态", "status"), "借阅中"));

            imported += borrowRecordMapper.insert(record);
        }

        return imported;
    }

    public byte[] exportStudents(StudentPageQuery query) throws IOException {
        List<Student> students = studentMapper.findForExport(query);
        List<String> headers = List.of("学号", "姓名", "性别", "年级", "班级", "状态", "创建时间", "更新时间");
        List<List<?>> rows = new ArrayList<>();

        for (Student student : students) {
            rows.add(row(
                    safe(student.getStudentNo()),
                    safe(student.getName()),
                    safe(student.getGender()),
                    safe(student.getGrade()),
                    safe(student.getClassName()),
                    formatStudentStatus(student.getStatus()),
                    student.getCreateTime(),
                    student.getUpdateTime()
            ));
        }

        return SpreadsheetUtils.writeWorkbook("学生信息", headers, rows);
    }

    public byte[] exportBooks(BookPageQuery query) throws IOException {
        List<Book> books = bookMapper.findForExport(query);
        List<String> headers = List.of("图书编号", "书名", "分类", "作者", "出版社", "关键词", "简介", "状态", "封面地址");
        List<List<?>> rows = new ArrayList<>();

        for (Book book : books) {
            rows.add(row(
                    safe(book.getBookNo()),
                    safe(book.getBookName()),
                    safe(book.getCategory()),
                    safe(book.getAuthor()),
                    safe(book.getPublisher()),
                    safe(book.getKeywords()),
                    safe(book.getDescription()),
                    formatBookStatus(book.getStatus()),
                    safe(book.getCoverUrl())
            ));
        }

        return SpreadsheetUtils.writeWorkbook("图书信息", headers, rows);
    }

    public byte[] exportBorrows(String keyword, String status) throws IOException {
        List<BorrowRecordVO> records = borrowRecordMapper.findForExport(keyword, status);
        List<String> headers = List.of("记录编号", "学生ID", "学生姓名", "图书ID", "图书名称", "图书分类", "借阅时间", "归还时间", "借阅时长(天)", "借阅状态");
        List<List<?>> rows = new ArrayList<>();

        for (BorrowRecordVO record : records) {
            rows.add(row(
                    safe(record.getRecordNo()),
                    record.getStudentId() == null ? "" : record.getStudentId(),
                    safe(record.getStudentName()),
                    record.getBookId() == null ? "" : record.getBookId(),
                    safe(record.getBookName()),
                    safe(record.getCategory()),
                    record.getBorrowTime(),
                    record.getReturnTime(),
                    record.getDurationDays() == null ? "" : record.getDurationDays(),
                    safe(record.getStatus())
            ));
        }

        return SpreadsheetUtils.writeWorkbook("借阅记录", headers, rows);
    }

    public byte[] exportWarnings(WarningPageQuery query) throws IOException {
        List<WarningListVO> warnings = warningMapper.findForExport(query);
        List<String> headers = List.of("学生ID", "学生姓名", "年级", "班级", "阅读画像", "异常分数", "异常标记", "风险等级", "预警分数", "预警原因", "更新时间");
        List<List<?>> rows = new ArrayList<>();

        for (WarningListVO warning : warnings) {
            rows.add(row(
                    warning.getStudentId() == null ? "" : warning.getStudentId(),
                    safe(warning.getStudentName()),
                    safe(warning.getGrade()),
                    safe(warning.getClassName()),
                    safe(warning.getProfileName()),
                    warning.getAnomalyScore() == null ? "" : warning.getAnomalyScore(),
                    formatAnomalyFlag(warning.getIsAnomaly()),
                    safe(warning.getRiskLevel()),
                    warning.getWarningScore() == null ? "" : warning.getWarningScore(),
                    safe(warning.getWarningReason()),
                    warning.getUpdateTime()
            ));
        }

        return SpreadsheetUtils.writeWorkbook("预警结果", headers, rows);
    }

    private List<Map<String, String>> readRows(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("上传文件不能为空");
        }
        return SpreadsheetUtils.readRows(file);
    }

    private Long resolveStudentId(Map<String, String> values) {
        Long studentId = parseLong(getValue(values, "studentId", "学生Id", "学生ID"));
        if (studentId != null) {
            return studentId;
        }

        String studentNo = getValue(values, "studentNo", "学号");
        if (studentNo == null || studentNo.isBlank()) {
            throw new IllegalArgumentException("借阅记录缺少学生ID或学号");
        }

        Student student = studentMapper.findByStudentNo(studentNo);
        if (student == null || student.getId() == null) {
            throw new IllegalArgumentException("未找到学号为 " + studentNo + " 的学生");
        }
        return student.getId();
    }

    private Long resolveBookId(Map<String, String> values) {
        Long bookId = parseLong(getValue(values, "bookId", "图书Id", "图书ID"));
        if (bookId != null) {
            return bookId;
        }

        String bookNo = getValue(values, "bookNo", "图书编号");
        if (bookNo == null || bookNo.isBlank()) {
            throw new IllegalArgumentException("借阅记录缺少图书ID或图书编号");
        }

        Book book = bookMapper.findByBookNo(bookNo);
        if (book == null || book.getId() == null) {
            throw new IllegalArgumentException("未找到图书编号为 " + bookNo + " 的图书");
        }
        return book.getId();
    }

    private Integer resolveDurationDays(Map<String, String> values, LocalDateTime borrowTime, LocalDateTime returnTime) {
        Integer duration = parseInteger(getValue(values, "durationDays", "借阅时长", "借阅天数"));
        if (duration != null) {
            return duration;
        }
        if (borrowTime == null || returnTime == null) {
            return 0;
        }
        long days = java.time.Duration.between(borrowTime, returnTime).toDays();
        return (int) Math.max(days, 0);
    }

    private Map<String, String> normalizeRow(Map<String, String> row) {
        Map<String, String> normalized = new LinkedHashMap<>();
        for (Map.Entry<String, String> entry : row.entrySet()) {
            normalized.put(normalizeKey(entry.getKey()), entry.getValue() == null ? "" : entry.getValue().trim());
        }
        return normalized;
    }

    private String getValue(Map<String, String> values, String... aliases) {
        for (String alias : aliases) {
            String value = values.get(normalizeKey(alias));
            if (value != null && !value.isBlank()) {
                return value.trim();
            }
        }
        return null;
    }

    private String requireValue(Map<String, String> values, String errorMessage, String... aliases) {
        String value = getValue(values, aliases);
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(errorMessage);
        }
        return value;
    }

    private boolean isAllEmpty(Map<String, String> values, String... aliases) {
        for (String alias : aliases) {
            if (getValue(values, alias) != null) {
                return false;
            }
        }
        return true;
    }

    private String normalizeKey(String key) {
        if (key == null) {
            return "";
        }
        return key.replace("_", "").replace(" ", "").trim().toLowerCase(Locale.ROOT);
    }

    private Integer parseStudentStatus(String value, Integer defaultValue) {
        if (value == null || value.isBlank()) {
            return defaultValue;
        }

        Map<String, Integer> mapping = new HashMap<>();
        mapping.put("在读", 1);
        mapping.put("休学", 2);
        mapping.put("请假", 3);

        Integer mapped = mapping.get(value.trim());
        if (mapped != null) {
            return mapped;
        }

        Integer parsed = parseInteger(value);
        return parsed == null ? defaultValue : parsed;
    }

    private Integer parseBookStatus(String value, Integer defaultValue) {
        if (value == null || value.isBlank()) {
            return defaultValue;
        }

        if ("可借".equals(value.trim())) {
            return 1;
        }
        if ("下架".equals(value.trim())) {
            return 0;
        }

        Integer parsed = parseInteger(value);
        return parsed == null ? defaultValue : parsed;
    }

    private Long parseLong(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return Long.parseLong(value.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private Integer parseInteger(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private LocalDateTime parseDateTime(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }

        String text = value.trim().replace("T", " ");

        for (DateTimeFormatter formatter : DATE_TIME_FORMATTERS) {
            try {
                return LocalDateTime.parse(text, formatter);
            } catch (DateTimeParseException ignored) {
            }
        }

        for (DateTimeFormatter formatter : DATE_FORMATTERS) {
            try {
                return LocalDate.parse(text, formatter).atStartOfDay();
            } catch (DateTimeParseException ignored) {
            }
        }

        throw new IllegalArgumentException("无法识别的时间格式: " + value);
    }

    private String generateRecordNo(int rowIndex) {
        return "BR" + LocalDateTime.now().format(RECORD_NO_TIME_FORMATTER) + String.format("%03d", rowIndex + 1);
    }

    private String formatStudentStatus(Integer status) {
        if (status == null) {
            return "";
        }
        return switch (status) {
            case 1 -> "在读";
            case 2 -> "休学";
            case 3 -> "请假";
            default -> String.valueOf(status);
        };
    }

    private String formatBookStatus(Integer status) {
        if (status == null) {
            return "";
        }
        return status == 1 ? "可借" : status == 0 ? "下架" : String.valueOf(status);
    }

    private String formatAnomalyFlag(Integer isAnomaly) {
        if (isAnomaly == null) {
            return "";
        }
        return isAnomaly == 1 ? "异常" : "正常";
    }

    private Object safe(Object value) {
        return value == null ? "" : value;
    }

    private String defaultIfBlank(String value, String defaultValue) {
        return value == null || value.isBlank() ? defaultValue : value;
    }

    private List<?> row(Object... values) {
        return Arrays.asList(values);
    }
}
