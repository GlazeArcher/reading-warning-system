package com.seth.reading.service;

import com.seth.reading.entity.StudentProfileVO;
import com.seth.reading.mapper.StudentProfileMapper;
import org.springframework.stereotype.Service;
import com.seth.reading.entity.ProfileDistributionVO;

import java.util.List;

@Service
public class StudentProfileService {

    private final StudentProfileMapper studentProfileMapper;

    public StudentProfileService(StudentProfileMapper studentProfileMapper) {
        this.studentProfileMapper = studentProfileMapper;
    }

    public List<StudentProfileVO> list() {
        return studentProfileMapper.findAll();
    }

    public StudentProfileVO getByStudentId(Long studentId) {
        return studentProfileMapper.findByStudentId(studentId);
    }

    public List<ProfileDistributionVO> getProfileDistribution() {
        return studentProfileMapper.getProfileDistribution();
    }
}