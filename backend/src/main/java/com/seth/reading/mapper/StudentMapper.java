package com.seth.reading.mapper;

import com.seth.reading.entity.Student;
import com.seth.reading.entity.StudentPageQuery;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface StudentMapper {

    @Select("SELECT id, student_no AS studentNo, name, gender, grade, class_name AS className, status, create_time AS createTime, update_time AS updateTime FROM student")
    List<Student> findAll();

    @Select("SELECT id, student_no AS studentNo, name, gender, grade, class_name AS className, status, create_time AS createTime, update_time AS updateTime FROM student WHERE id = #{id}")
    Student findById(Long id);

    @Select("SELECT id, student_no AS studentNo, name, gender, grade, class_name AS className, status, create_time AS createTime, update_time AS updateTime FROM student WHERE student_no = #{studentNo} LIMIT 1")
    Student findByStudentNo(String studentNo);

    @Insert("INSERT INTO student (student_no, name, gender, grade, class_name, status) " +
            "VALUES (#{studentNo}, #{name}, #{gender}, #{grade}, #{className}, #{status})")
    int insert(Student student);

    @Update("UPDATE student SET student_no = #{studentNo}, name = #{name}, gender = #{gender}, " +
            "grade = #{grade}, class_name = #{className}, status = #{status} WHERE id = #{id}")
    int updateById(Student student);

    @Delete("DELETE FROM student WHERE id = #{id}")
    int deleteById(Long id);

    @Select({
            "<script>",
            "SELECT id, student_no AS studentNo, name, gender, grade, class_name AS className, status, ",
            "create_time AS createTime, update_time AS updateTime ",
            "FROM student ",
            "<where>",
            "  <if test='keyword != null and keyword != \"\"'>",
            "    AND (student_no LIKE CONCAT('%', #{keyword}, '%') OR name LIKE CONCAT('%', #{keyword}, '%'))",
            "  </if>",
            "  <if test='grade != null and grade != \"\"'>",
            "    AND grade = #{grade}",
            "  </if>",
            "  <if test='className != null and className != \"\"'>",
            "    AND class_name = #{className}",
            "  </if>",
            "</where>",
            "ORDER BY id DESC ",
            "LIMIT #{offset}, #{pageSize}",
            "</script>"
    })
    List<Student> findPage(StudentPageQuery query);

    @Select({
            "<script>",
            "SELECT COUNT(*) FROM student ",
            "<where>",
            "  <if test='keyword != null and keyword != \"\"'>",
            "    AND (student_no LIKE CONCAT('%', #{keyword}, '%') OR name LIKE CONCAT('%', #{keyword}, '%'))",
            "  </if>",
            "  <if test='grade != null and grade != \"\"'>",
            "    AND grade = #{grade}",
            "  </if>",
            "  <if test='className != null and className != \"\"'>",
            "    AND class_name = #{className}",
            "  </if>",
            "</where>",
            "</script>"
    })
    Long count(StudentPageQuery query);

    @Select({
            "<script>",
            "SELECT id, student_no AS studentNo, name, gender, grade, class_name AS className, status, ",
            "create_time AS createTime, update_time AS updateTime ",
            "FROM student ",
            "<where>",
            "  <if test='keyword != null and keyword != \"\"'>",
            "    AND (student_no LIKE CONCAT('%', #{keyword}, '%') OR name LIKE CONCAT('%', #{keyword}, '%'))",
            "  </if>",
            "  <if test='grade != null and grade != \"\"'>",
            "    AND grade = #{grade}",
            "  </if>",
            "  <if test='className != null and className != \"\"'>",
            "    AND class_name = #{className}",
            "  </if>",
            "</where>",
            "ORDER BY id DESC",
            "</script>"
    })
    List<Student> findForExport(StudentPageQuery query);


    @Select("SELECT DISTINCT grade FROM student WHERE grade IS NOT NULL AND grade != '' ORDER BY grade")
    List<String> findAllGrades();

    @Select("SELECT DISTINCT class_name FROM student WHERE class_name IS NOT NULL AND class_name != '' ORDER BY class_name")
    List<String> findAllClassNames();
}
