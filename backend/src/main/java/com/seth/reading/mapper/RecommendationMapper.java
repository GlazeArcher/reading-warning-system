package com.seth.reading.mapper;

import com.seth.reading.entity.Book;
import com.seth.reading.entity.RecommendationRecord;
import com.seth.reading.entity.RecommendationSummaryVO;
import com.seth.reading.entity.RecommendationVO;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface RecommendationMapper {

    @Select("SELECT risk_level FROM warning_record WHERE student_id = #{studentId} LIMIT 1")
    String findRiskLevelByStudentId(Long studentId);

    @Select("SELECT id AS studentId, name AS studentName, grade, class_name AS className " +
            "FROM student WHERE id = #{studentId}")
    RecommendationSummaryVO findStudentSummary(Long studentId);

    @Select("SELECT b.category " +
            "FROM borrow_record br " +
            "LEFT JOIN book b ON br.book_id = b.id " +
            "WHERE br.student_id = #{studentId} " +
            "AND b.category IS NOT NULL AND b.category != '' " +
            "GROUP BY b.category " +
            "ORDER BY COUNT(*) DESC " +
            "LIMIT 3")
    List<String> findTopCategoriesByStudent(Long studentId);

    @Select({
            "<script>",
            "SELECT id, ",
            "book_no AS bookNo, ",
            "book_name AS bookName, ",
            "category, ",
            "author, ",
            "publisher, ",
            "keywords, ",
            "description, ",
            "status, ",
            "cover_url AS coverUrl ",
            "FROM book ",
            "WHERE status = 1 ",
            "AND id NOT IN (SELECT book_id FROM borrow_record WHERE student_id = #{studentId}) ",
            "<if test='categories != null and categories.size() > 0'>",
            "  AND category IN ",
            "  <foreach collection='categories' item='item' open='(' separator=',' close=')'>",
            "    #{item}",
            "  </foreach>",
            "</if>",
            "ORDER BY id DESC ",
            "LIMIT #{limit}",
            "</script>"
    })
    List<Book> findBooksByCategories(@Param("studentId") Long studentId,
                                     @Param("categories") List<String> categories,
                                     @Param("limit") Integer limit);

    @Select("SELECT b.id, " +
            "b.book_no AS bookNo, " +
            "b.book_name AS bookName, " +
            "b.category, " +
            "b.author, " +
            "b.publisher, " +
            "b.keywords, " +
            "b.description, " +
            "b.status, " +
            "b.cover_url AS coverUrl " +
            "FROM book b " +
            "LEFT JOIN borrow_record br ON b.id = br.book_id " +
            "WHERE b.status = 1 " +
            "AND b.id NOT IN (SELECT book_id FROM borrow_record WHERE student_id = #{studentId}) " +
            "GROUP BY b.id, b.book_no, b.book_name, b.category, b.author, b.publisher, b.keywords, b.description, b.status, b.cover_url " +
            "ORDER BY COUNT(br.id) DESC, b.id DESC " +
            "LIMIT #{limit}")
    List<Book> findPopularBooks(@Param("studentId") Long studentId, @Param("limit") Integer limit);

    @Delete("DELETE FROM recommendation_record WHERE student_id = #{studentId}")
    int clearByStudentId(Long studentId);

    @Insert("INSERT INTO recommendation_record (student_id, book_id, score, rec_type, rec_reason) " +
            "VALUES (#{studentId}, #{bookId}, #{score}, #{recType}, #{recReason})")
    int insert(RecommendationRecord record);

    @Select("SELECT rr.student_id AS studentId, " +
            "rr.book_id AS bookId, " +
            "b.book_no AS bookNo, " +
            "b.book_name AS bookName, " +
            "b.category, " +
            "b.author, " +
            "b.publisher, " +
            "b.keywords, " +
            "b.description, " +
            "b.cover_url AS coverUrl, " +
            "rr.score, " +
            "rr.rec_type AS recType, " +
            "rr.rec_reason AS recReason, " +
            "rr.create_time AS createTime " +
            "FROM recommendation_record rr " +
            "LEFT JOIN book b ON rr.book_id = b.id " +
            "WHERE rr.student_id = #{studentId} " +
            "ORDER BY rr.score DESC, rr.create_time DESC")
    List<RecommendationVO> findByStudentId(Long studentId);
}