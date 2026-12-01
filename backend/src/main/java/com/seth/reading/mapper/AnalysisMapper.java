package com.seth.reading.mapper;

import com.seth.reading.entity.*;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface AnalysisMapper {

    @Select({
            "<script>",
            "SELECT s.id AS studentId, s.name AS studentName, s.class_name AS className, COUNT(br.id) AS borrowCount ",
            "FROM borrow_record br ",
            "LEFT JOIN student s ON br.student_id = s.id ",
            "<where>",
            "  <if test='grade != null and grade != \"\"'>",
            "    AND s.grade = #{grade}",
            "  </if>",
            "  <if test='className != null and className != \"\"'>",
            "    AND s.class_name = #{className}",
            "  </if>",
            "</where>",
            "GROUP BY s.id, s.name, s.class_name ",
            "ORDER BY borrowCount DESC ",
            "LIMIT 10",
            "</script>"
    })
    List<StudentRankVO> getStudentRank(AnalysisQuery query);

    @Select({
            "<script>",
            "SELECT b.category AS category, COUNT(br.id) AS count ",
            "FROM borrow_record br ",
            "LEFT JOIN student s ON br.student_id = s.id ",
            "LEFT JOIN book b ON br.book_id = b.id ",
            "<where>",
            "  <if test='grade != null and grade != \"\"'>",
            "    AND s.grade = #{grade}",
            "  </if>",
            "  <if test='className != null and className != \"\"'>",
            "    AND s.class_name = #{className}",
            "  </if>",
            "  AND b.category IS NOT NULL AND b.category != '' ",
            "</where>",
            "GROUP BY b.category ",
            "ORDER BY count DESC",
            "</script>"
    })
    List<CategoryDistributionVO> getCategoryDistribution(AnalysisQuery query);

    @Select({
            "<script>",
            "SELECT DATE_FORMAT(br.borrow_time, '%Y-%m') AS month, COUNT(br.id) AS count ",
            "FROM borrow_record br ",
            "LEFT JOIN student s ON br.student_id = s.id ",
            "WHERE br.borrow_time >= DATE_SUB(CURDATE(), INTERVAL 5 MONTH) ",
            "  <if test='grade != null and grade != \"\"'>",
            "    AND s.grade = #{grade}",
            "  </if>",
            "  <if test='className != null and className != \"\"'>",
            "    AND s.class_name = #{className}",
            "  </if>",
            "GROUP BY DATE_FORMAT(br.borrow_time, '%Y-%m') ",
            "ORDER BY month",
            "</script>"
    })
    List<MonthlyTrendVO> getMonthlyTrendRaw(AnalysisQuery query);

    @Select({
            "<script>",
            "SELECT s.class_name AS className, COUNT(br.id) AS borrowCount ",
            "FROM borrow_record br ",
            "LEFT JOIN student s ON br.student_id = s.id ",
            "<where>",
            "  <if test='grade != null and grade != \"\"'>",
            "    AND s.grade = #{grade}",
            "  </if>",
            "  <if test='className != null and className != \"\"'>",
            "    AND s.class_name = #{className}",
            "  </if>",
            "  AND s.class_name IS NOT NULL AND s.class_name != '' ",
            "</where>",
            "GROUP BY s.class_name ",
            "ORDER BY borrowCount DESC",
            "</script>"
    })
    List<ClassBorrowStatVO> getClassBorrowStats(AnalysisQuery query);
}