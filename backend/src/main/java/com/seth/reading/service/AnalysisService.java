package com.seth.reading.service;

import com.seth.reading.entity.*;
import com.seth.reading.mapper.AnalysisMapper;
import org.springframework.stereotype.Service;

import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class AnalysisService {

    private final AnalysisMapper analysisMapper;

    public AnalysisService(AnalysisMapper analysisMapper) {
        this.analysisMapper = analysisMapper;
    }

    public List<StudentRankVO> getStudentRank(AnalysisQuery query) {
        return analysisMapper.getStudentRank(query);
    }

    public List<CategoryDistributionVO> getCategoryDistribution(AnalysisQuery query) {
        return analysisMapper.getCategoryDistribution(query);
    }

    public List<MonthlyTrendVO> getMonthlyTrend(AnalysisQuery query) {
        List<MonthlyTrendVO> rawList = analysisMapper.getMonthlyTrendRaw(query);
        Map<String, Long> countMap = new HashMap<>();

        if (rawList != null) {
            for (MonthlyTrendVO item : rawList) {
                countMap.put(item.getMonth(), item.getCount());
            }
        }

        List<MonthlyTrendVO> result = new ArrayList<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM");
        YearMonth current = YearMonth.now();

        for (int i = 5; i >= 0; i--) {
            YearMonth month = current.minusMonths(i);
            String key = month.format(formatter);
            result.add(new MonthlyTrendVO(key, countMap.getOrDefault(key, 0L)));
        }

        return result;
    }

    public List<ClassBorrowStatVO> getClassBorrowStats(AnalysisQuery query) {
        return analysisMapper.getClassBorrowStats(query);
    }
}