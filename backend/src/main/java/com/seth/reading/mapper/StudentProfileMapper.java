package com.seth.reading.mapper;

import com.seth.reading.entity.StudentProfileVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import com.seth.reading.entity.ProfileDistributionVO;
import java.util.List;

@Mapper
public interface StudentProfileMapper {

    @Select("SELECT sp.student_id AS studentId, s.name AS studentName, s.grade, s.class_name AS className, " +
            "sp.cluster_id AS clusterId, sp.profile_name AS profileName, sp.profile_desc AS profileDesc, " +
            "sp.anomaly_score AS anomalyScore, sp.is_anomaly AS isAnomaly " +
            "FROM student_profile sp " +
            "LEFT JOIN student s ON sp.student_id = s.id " +
            "ORDER BY sp.student_id")
    List<StudentProfileVO> findAll();

    @Select("SELECT sp.student_id AS studentId, s.name AS studentName, s.grade, s.class_name AS className, " +
            "sp.cluster_id AS clusterId, sp.profile_name AS profileName, sp.profile_desc AS profileDesc, " +
            "sp.anomaly_score AS anomalyScore, sp.is_anomaly AS isAnomaly " +
            "FROM student_profile sp " +
            "LEFT JOIN student s ON sp.student_id = s.id " +
            "WHERE sp.student_id = #{studentId}")
    StudentProfileVO findByStudentId(Long studentId);

    @Select("SELECT profile_name AS profileName, COUNT(*) AS count " +
            "FROM student_profile " +
            "GROUP BY profile_name " +
            "ORDER BY count DESC")
    List<ProfileDistributionVO> getProfileDistribution();
}