package com.seth.reading.mapper;

import com.seth.reading.entity.WarningDetailVO;
import com.seth.reading.entity.WarningListVO;
import com.seth.reading.entity.WarningOverviewVO;
import com.seth.reading.entity.WarningPageQuery;
import com.seth.reading.entity.WarningTrendVO;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface WarningMapper {

    @Select({
            "<script>",
            "SELECT COUNT(*) ",
            "FROM warning_record wr ",
            "LEFT JOIN student s ON wr.student_id = s.id ",
            "<where>",
            "  <if test='keyword != null and keyword != \"\"'>",
            "    AND s.name LIKE CONCAT('%', #{keyword}, '%')",
            "  </if>",
            "  <if test='grade != null and grade != \"\"'>",
            "    AND s.grade = #{grade}",
            "  </if>",
            "  <if test='className != null and className != \"\"'>",
            "    AND s.class_name = #{className}",
            "  </if>",
            "  <if test='riskLevel != null and riskLevel != \"\"'>",
            "    AND wr.risk_level = #{riskLevel}",
            "  </if>",
            "</where>",
            "</script>"
    })
    Long countPage(WarningPageQuery query);

    @Select({
            "<script>",
            "SELECT ",
            "wr.student_id AS studentId, ",
            "s.name AS studentName, ",
            "s.grade AS grade, ",
            "s.class_name AS className, ",
            "wr.profile_name AS profileName, ",
            "wr.anomaly_score AS anomalyScore, ",
            "wr.is_anomaly AS isAnomaly, ",
            "wr.risk_level AS riskLevel, ",
            "wr.warning_score AS warningScore, ",
            "wr.warning_reason AS warningReason, ",
            "wr.update_time AS updateTime ",
            "FROM warning_record wr ",
            "LEFT JOIN student s ON wr.student_id = s.id ",
            "<where>",
            "  <if test='keyword != null and keyword != \"\"'>",
            "    AND s.name LIKE CONCAT('%', #{keyword}, '%')",
            "  </if>",
            "  <if test='grade != null and grade != \"\"'>",
            "    AND s.grade = #{grade}",
            "  </if>",
            "  <if test='className != null and className != \"\"'>",
            "    AND s.class_name = #{className}",
            "  </if>",
            "  <if test='riskLevel != null and riskLevel != \"\"'>",
            "    AND wr.risk_level = #{riskLevel}",
            "  </if>",
            "</where>",
            "ORDER BY ",
            "CASE wr.risk_level ",
            "  WHEN '高风险' THEN 1 ",
            "  WHEN '中风险' THEN 2 ",
            "  WHEN '低风险' THEN 3 ",
            "  ELSE 4 ",
            "END, ",
            "wr.warning_score DESC, wr.update_time DESC ",
            "LIMIT #{offset}, #{pageSize}",
            "</script>"
    })
    List<WarningListVO> findPage(WarningPageQuery query);

    @Select("SELECT " +
            "wr.student_id AS studentId, " +
            "s.name AS studentName, " +
            "s.grade AS grade, " +
            "s.class_name AS className, " +
            "wr.profile_name AS profileName, " +
            "wr.profile_desc AS profileDesc, " +
            "wr.anomaly_score AS anomalyScore, " +
            "wr.is_anomaly AS isAnomaly, " +
            "wr.risk_level AS riskLevel, " +
            "wr.warning_score AS warningScore, " +
            "wr.warning_reason AS warningReason, " +
            "wr.suggestion AS suggestion, " +
            "wr.last_borrow_time AS lastBorrowTime, " +
            "wr.overdue_count AS overdueCount, " +
            "wr.max_duration_days AS maxDurationDays, " +
            "wr.main_category_ratio AS mainCategoryRatio, " +
            "wr.update_time AS updateTime " +
            "FROM warning_record wr " +
            "LEFT JOIN student s ON wr.student_id = s.id " +
            "WHERE wr.student_id = #{studentId} " +
            "LIMIT 1")
    WarningDetailVO findDetailByStudentId(Long studentId);

    @Select("SELECT " +
            "SUM(CASE WHEN risk_level = '高风险' THEN 1 ELSE 0 END) AS highRiskCount, " +
            "SUM(CASE WHEN risk_level = '中风险' THEN 1 ELSE 0 END) AS midRiskCount, " +
            "SUM(CASE WHEN risk_level = '低风险' THEN 1 ELSE 0 END) AS lowRiskCount " +
            "FROM warning_record")
    WarningOverviewVO getOverview();

    @Select("SELECT DATE_FORMAT(borrow_time, '%Y-%m') AS month, COUNT(*) AS count " +
            "FROM borrow_record " +
            "WHERE student_id = #{studentId} " +
            "AND borrow_time >= DATE_SUB(CURDATE(), INTERVAL 5 MONTH) " +
            "GROUP BY DATE_FORMAT(borrow_time, '%Y-%m') " +
            "ORDER BY month")
    List<WarningTrendVO> getStudentBorrowTrendRaw(Long studentId);

    @Select({
            "<script>",
            "SELECT ",
            "wr.student_id AS studentId, ",
            "s.name AS studentName, ",
            "s.grade AS grade, ",
            "s.class_name AS className, ",
            "wr.profile_name AS profileName, ",
            "wr.anomaly_score AS anomalyScore, ",
            "wr.is_anomaly AS isAnomaly, ",
            "wr.risk_level AS riskLevel, ",
            "wr.warning_score AS warningScore, ",
            "wr.warning_reason AS warningReason, ",
            "wr.update_time AS updateTime ",
            "FROM warning_record wr ",
            "LEFT JOIN student s ON wr.student_id = s.id ",
            "<where>",
            "  <if test='keyword != null and keyword != \"\"'>",
            "    AND s.name LIKE CONCAT('%', #{keyword}, '%')",
            "  </if>",
            "  <if test='grade != null and grade != \"\"'>",
            "    AND s.grade = #{grade}",
            "  </if>",
            "  <if test='className != null and className != \"\"'>",
            "    AND s.class_name = #{className}",
            "  </if>",
            "  <if test='riskLevel != null and riskLevel != \"\"'>",
            "    AND wr.risk_level = #{riskLevel}",
            "  </if>",
            "</where>",
            "ORDER BY wr.update_time DESC, wr.warning_score DESC",
            "</script>"
    })
    List<WarningListVO> findForExport(WarningPageQuery query);
}
