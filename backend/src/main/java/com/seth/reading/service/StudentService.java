package com.seth.reading.service;

import com.seth.reading.common.PageResult;
import com.seth.reading.entity.Student;
import com.seth.reading.entity.StudentPageQuery;
import com.seth.reading.mapper.StudentMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StudentService {

    private final StudentMapper studentMapper;

    public StudentService(StudentMapper studentMapper) {
        this.studentMapper = studentMapper;
    }

    public List<Student> list() {
        return studentMapper.findAll();
    }

    public Student getById(Long id) {
        return studentMapper.findById(id);
    }

    public boolean add(Student student) {
        return studentMapper.insert(student) > 0;
    }

    public boolean update(Student student) {
        return studentMapper.updateById(student) > 0;
    }

    public boolean deleteById(Long id) {
        return studentMapper.deleteById(id) > 0;
    }

    public PageResult<Student> page(StudentPageQuery query) {
        Long total = studentMapper.count(query);
        List<Student> records = studentMapper.findPage(query);
        return new PageResult<>(total, records);
    }

    public List<String> getAllGrades() {
        return studentMapper.findAllGrades();
    }

    public List<String> getAllClassNames() {
        return studentMapper.findAllClassNames();
    }
}