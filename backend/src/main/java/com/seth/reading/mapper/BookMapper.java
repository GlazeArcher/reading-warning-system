package com.seth.reading.mapper;

import com.seth.reading.entity.Book;
import com.seth.reading.entity.BookPageQuery;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface BookMapper {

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
            "<where>",
            "  <if test='keyword != null and keyword != \"\"'>",
            "    AND (book_no LIKE CONCAT('%', #{keyword}, '%')",
            "      OR book_name LIKE CONCAT('%', #{keyword}, '%'))",
            "  </if>",
            "  <if test='category != null and category != \"\"'>",
            "    AND category = #{category}",
            "  </if>",
            "  <if test='author != null and author != \"\"'>",
            "    AND author = #{author}",
            "  </if>",
            "</where>",
            "ORDER BY id DESC ",
            "LIMIT #{offset}, #{pageSize}",
            "</script>"
    })
    List<Book> findPage(BookPageQuery query);

    @Select({
            "<script>",
            "SELECT COUNT(*) ",
            "FROM book ",
            "<where>",
            "  <if test='keyword != null and keyword != \"\"'>",
            "    AND (book_no LIKE CONCAT('%', #{keyword}, '%')",
            "      OR book_name LIKE CONCAT('%', #{keyword}, '%'))",
            "  </if>",
            "  <if test='category != null and category != \"\"'>",
            "    AND category = #{category}",
            "  </if>",
            "  <if test='author != null and author != \"\"'>",
            "    AND author = #{author}",
            "  </if>",
            "</where>",
            "</script>"
    })
    Long count(BookPageQuery query);

    @Select("SELECT id, " +
            "book_no AS bookNo, " +
            "book_name AS bookName, " +
            "category, " +
            "author, " +
            "publisher, " +
            "keywords, " +
            "description, " +
            "status, " +
            "cover_url AS coverUrl " +
            "FROM book WHERE id = #{id}")
    Book findById(Long id);

    @Select("SELECT id, " +
            "book_no AS bookNo, " +
            "book_name AS bookName, " +
            "category, " +
            "author, " +
            "publisher, " +
            "keywords, " +
            "description, " +
            "status, " +
            "cover_url AS coverUrl " +
            "FROM book WHERE book_no = #{bookNo} LIMIT 1")
    Book findByBookNo(String bookNo);

    @Insert("INSERT INTO book (book_no, book_name, category, author, publisher, keywords, description, status, cover_url) " +
            "VALUES (#{bookNo}, #{bookName}, #{category}, #{author}, #{publisher}, #{keywords}, #{description}, #{status}, #{coverUrl})")
    boolean insert(Book book);

    @Update("UPDATE book SET " +
            "book_no = #{bookNo}, " +
            "book_name = #{bookName}, " +
            "category = #{category}, " +
            "author = #{author}, " +
            "publisher = #{publisher}, " +
            "keywords = #{keywords}, " +
            "description = #{description}, " +
            "status = #{status}, " +
            "cover_url = #{coverUrl} " +
            "WHERE id = #{id}")
    boolean update(Book book);

    @Delete("DELETE FROM book WHERE id = #{id}")
    boolean deleteById(Long id);

    @Select("SELECT DISTINCT category FROM book WHERE category IS NOT NULL AND category != '' ORDER BY category")
    List<String> findAllCategories();

    @Select("SELECT DISTINCT author FROM book WHERE author IS NOT NULL AND author != '' ORDER BY author")
    List<String> findAllAuthors();

    @Select("SELECT id, " +
            "book_no AS bookNo, " +
            "book_name AS bookName, " +
            "category, " +
            "author, " +
            "publisher, " +
            "keywords, " +
            "description, " +
            "status, " +
            "cover_url AS coverUrl " +
            "FROM book ORDER BY id DESC")
    List<Book> findAll();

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
            "<where>",
            "  <if test='keyword != null and keyword != \"\"'>",
            "    AND (book_no LIKE CONCAT('%', #{keyword}, '%')",
            "      OR book_name LIKE CONCAT('%', #{keyword}, '%'))",
            "  </if>",
            "  <if test='category != null and category != \"\"'>",
            "    AND category = #{category}",
            "  </if>",
            "  <if test='author != null and author != \"\"'>",
            "    AND author = #{author}",
            "  </if>",
            "</where>",
            "ORDER BY id DESC",
            "</script>"
    })
    List<Book> findForExport(BookPageQuery query);
}
