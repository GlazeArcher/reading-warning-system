package com.seth.reading.mapper;

import com.seth.reading.entity.BorrowRecord;
import com.seth.reading.entity.BorrowRecordPageQuery;
import com.seth.reading.entity.BorrowRecordVO;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface BorrowRecordMapper {

    @Select("SELECT id, record_no AS recordNo, student_id AS studentId, book_id AS bookId, " +
            "borrow_time AS borrowTime, return_time AS returnTime, duration_days AS durationDays, " +
            "status, create_time AS createTime, update_time AS updateTime " +
            "FROM borrow_record WHERE id = #{id}")
    BorrowRecord findById(Long id);

    @Insert("INSERT INTO borrow_record (record_no, student_id, book_id, borrow_time, return_time, duration_days, status) " +
            "VALUES (#{recordNo}, #{studentId}, #{bookId}, #{borrowTime}, #{returnTime}, #{durationDays}, #{status})")
    int insert(BorrowRecord borrowRecord);

    @Update("UPDATE borrow_record SET record_no = #{recordNo}, student_id = #{studentId}, book_id = #{bookId}, " +
            "borrow_time = #{borrowTime}, return_time = #{returnTime}, duration_days = #{durationDays}, " +
            "status = #{status} WHERE id = #{id}")
    int updateById(BorrowRecord borrowRecord);

    @Delete("DELETE FROM borrow_record WHERE id = #{id}")
    int deleteById(Long id);

    @Select({
            "<script>",
            "SELECT br.id, br.record_no AS recordNo, br.student_id AS studentId, s.name AS studentName, ",
            "br.book_id AS bookId, b.book_name AS bookName, b.category, ",
            "br.borrow_time AS borrowTime, br.return_time AS returnTime, br.duration_days AS durationDays, ",
            "br.status, br.create_time AS createTime, br.update_time AS updateTime ",
            "FROM borrow_record br ",
            "LEFT JOIN student s ON br.student_id = s.id ",
            "LEFT JOIN book b ON br.book_id = b.id ",
            "<where>",
            "  <if test='keyword != null and keyword != \"\"'>",
            "    AND (br.record_no LIKE CONCAT('%', #{keyword}, '%')",
            "      OR s.name LIKE CONCAT('%', #{keyword}, '%')",
            "      OR b.book_name LIKE CONCAT('%', #{keyword}, '%'))",
            "  </if>",
            "  <if test='studentName != null and studentName != \"\"'>",
            "    AND s.name LIKE CONCAT('%', #{studentName}, '%')",
            "  </if>",
            "  <if test='bookName != null and bookName != \"\"'>",
            "    AND b.book_name LIKE CONCAT('%', #{bookName}, '%')",
            "  </if>",
            "  <if test='borrowDate != null and borrowDate != \"\"'>",
            "    AND DATE(br.borrow_time) = #{borrowDate}",
            "  </if>",
            "  <if test='status != null and status != \"\"'>",
            "    AND br.status = #{status}",
            "  </if>",
            "</where>",
            "ORDER BY br.id DESC ",
            "LIMIT #{offset}, #{pageSize}",
            "</script>"
    })
    List<BorrowRecordVO> findPage(BorrowRecordPageQuery query);

    @Select({
            "<script>",
            "SELECT COUNT(*) ",
            "FROM borrow_record br ",
            "LEFT JOIN student s ON br.student_id = s.id ",
            "LEFT JOIN book b ON br.book_id = b.id ",
            "<where>",
            "  <if test='keyword != null and keyword != \"\"'>",
            "    AND (br.record_no LIKE CONCAT('%', #{keyword}, '%')",
            "      OR s.name LIKE CONCAT('%', #{keyword}, '%')",
            "      OR b.book_name LIKE CONCAT('%', #{keyword}, '%'))",
            "  </if>",
            "  <if test='studentName != null and studentName != \"\"'>",
            "    AND s.name LIKE CONCAT('%', #{studentName}, '%')",
            "  </if>",
            "  <if test='bookName != null and bookName != \"\"'>",
            "    AND b.book_name LIKE CONCAT('%', #{bookName}, '%')",
            "  </if>",
            "  <if test='borrowDate != null and borrowDate != \"\"'>",
            "    AND DATE(br.borrow_time) = #{borrowDate}",
            "  </if>",
            "  <if test='status != null and status != \"\"'>",
            "    AND br.status = #{status}",
            "  </if>",
            "</where>",
            "</script>"
    })
    Long count(BorrowRecordPageQuery query);

    @Select("SELECT br.id, br.record_no AS recordNo, br.student_id AS studentId, s.name AS studentName, " +
            "br.book_id AS bookId, b.book_name AS bookName, b.category, " +
            "br.borrow_time AS borrowTime, br.return_time AS returnTime, br.duration_days AS durationDays, " +
            "br.status, br.create_time AS createTime, br.update_time AS updateTime " +
            "FROM borrow_record br " +
            "LEFT JOIN student s ON br.student_id = s.id " +
            "LEFT JOIN book b ON br.book_id = b.id " +
            "WHERE br.id = #{id}")
    BorrowRecordVO findDetailById(Long id);

    @Select({
            "<script>",
            "SELECT br.id, br.record_no AS recordNo, br.student_id AS studentId, s.name AS studentName, ",
            "br.book_id AS bookId, b.book_name AS bookName, b.category, ",
            "br.borrow_time AS borrowTime, br.return_time AS returnTime, br.duration_days AS durationDays, ",
            "br.status, br.create_time AS createTime, br.update_time AS updateTime ",
            "FROM borrow_record br ",
            "LEFT JOIN student s ON br.student_id = s.id ",
            "LEFT JOIN book b ON br.book_id = b.id ",
            "<where>",
            "  <if test='keyword != null and keyword != \"\"'>",
            "    AND (br.record_no LIKE CONCAT('%', #{keyword}, '%') ",
            "      OR s.name LIKE CONCAT('%', #{keyword}, '%') ",
            "      OR b.book_name LIKE CONCAT('%', #{keyword}, '%'))",
            "  </if>",
            "  <if test='status != null and status != \"\"'>",
            "    AND br.status = #{status}",
            "  </if>",
            "</where>",
            "ORDER BY br.id DESC",
            "</script>"
    })
    List<BorrowRecordVO> findForExport(@Param("keyword") String keyword, @Param("status") String status);
}
