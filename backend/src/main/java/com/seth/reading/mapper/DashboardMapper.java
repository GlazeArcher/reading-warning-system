package com.seth.reading.mapper;

import com.seth.reading.entity.BookCategoryRankVO;
import com.seth.reading.entity.BorrowTrendVO;
import com.seth.reading.entity.RecentWarningVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface DashboardMapper {

    @Select("SELECT COUNT(*) FROM student")
    Long countStudents();

    @Select("SELECT COUNT(*) FROM book")
    Long countBooks();

    @Select("SELECT COUNT(*) FROM borrow_record")
    Long countBorrowRecords();

    @Select("SELECT COUNT(DISTINCT student_id) FROM borrow_record WHERE status = '逾期'")
    Long countRiskStudents();

    @Select("SELECT DATE_FORMAT(borrow_time, '%Y-%m') AS month, COUNT(*) AS count " +
            "FROM borrow_record " +
            "WHERE borrow_time >= DATE_SUB(CURDATE(), INTERVAL 5 MONTH) " +
            "GROUP BY DATE_FORMAT(borrow_time, '%Y-%m') " +
            "ORDER BY month")
    List<BorrowTrendVO> getBorrowTrendRaw();

    @Select("SELECT b.category AS category, COUNT(*) AS count " +
            "FROM borrow_record br " +
            "LEFT JOIN book b ON br.book_id = b.id " +
            "WHERE b.category IS NOT NULL AND b.category != '' " +
            "GROUP BY b.category " +
            "ORDER BY count DESC " +
            "LIMIT 5")
    List<BookCategoryRankVO> getBookCategoryRank();

    @Select("SELECT s.name AS studentName, CONCAT(IFNULL(s.grade, ''), IFNULL(s.class_name, '')) AS className, " +
            "CASE " +
            "  WHEN br.duration_days >= 45 THEN '高风险' " +
            "  WHEN br.duration_days >= 30 THEN '中风险' " +
            "  ELSE '低风险' " +
            "END AS riskLevel, " +
            "DATE_FORMAT(br.update_time, '%Y-%m-%d %H:%i') AS warningTime " +
            "FROM borrow_record br " +
            "LEFT JOIN student s ON br.student_id = s.id " +
            "WHERE br.status = '逾期' " +
            "ORDER BY br.update_time DESC " +
            "LIMIT 5")
    List<RecentWarningVO> getRecentWarnings();
}