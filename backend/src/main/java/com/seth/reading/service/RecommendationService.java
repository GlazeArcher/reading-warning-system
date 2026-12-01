package com.seth.reading.service;

import com.seth.reading.entity.*;
import com.seth.reading.mapper.RecommendationMapper;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class RecommendationService {

    private final RecommendationMapper recommendationMapper;

    public RecommendationService(RecommendationMapper recommendationMapper) {
        this.recommendationMapper = recommendationMapper;
    }

    public RecommendationSummaryVO getSummary(Long studentId) {
        RecommendationSummaryVO summary = recommendationMapper.findStudentSummary(studentId);
        if (summary == null) {
            return null;
        }
        summary.setRiskLevel(Optional.ofNullable(recommendationMapper.findRiskLevelByStudentId(studentId)).orElse("正常"));
        summary.setPreferredCategories(Optional.ofNullable(recommendationMapper.findTopCategoriesByStudent(studentId)).orElse(new ArrayList<>()));
        return summary;
    }

    public List<RecommendationVO> listByStudentId(Long studentId) {
        return recommendationMapper.findByStudentId(studentId);
    }

    public List<RecommendationVO> generate(Long studentId) {
        recommendationMapper.clearByStudentId(studentId);

        String riskLevel = recommendationMapper.findRiskLevelByStudentId(studentId);
        List<String> preferredCategories = Optional.ofNullable(
                recommendationMapper.findTopCategoriesByStudent(studentId)
        ).orElse(new ArrayList<>());

        Set<Long> addedBookIds = new LinkedHashSet<>();

        // 1. 干预推荐
        if ("高风险".equals(riskLevel) || "中风险".equals(riskLevel)) {
            List<String> interventionCategories = new ArrayList<>();
            interventionCategories.add("心理成长");
            if ("高风险".equals(riskLevel)) {
                interventionCategories.add("童话寓言");
            }

            List<Book> interventionBooks = recommendationMapper.findBooksByCategories(studentId, interventionCategories, 4);

            int order = 0;
            for (Book book : interventionBooks) {
                if (addedBookIds.contains(book.getId())) {
                    continue;
                }
                addedBookIds.add(book.getId());

                RecommendationRecord record = new RecommendationRecord();
                record.setStudentId(studentId);
                record.setBookId(book.getId());
                record.setScore(Math.max(80 - order * 3, 72));
                record.setRecType("干预推荐");
                record.setRecReason("结合当前风险状态，优先推荐情绪调适与成长支持类图书。");
                recommendationMapper.insert(record);

                order++;
                if (order >= 3) {
                    break;
                }
            }
        }

        // 2. 偏好推荐
        if (!preferredCategories.isEmpty()) {
            List<Book> preferenceBooks = recommendationMapper.findBooksByCategories(studentId, preferredCategories, 8);

            int order = 0;
            for (Book book : preferenceBooks) {
                if (addedBookIds.contains(book.getId())) {
                    continue;
                }
                addedBookIds.add(book.getId());

                RecommendationRecord record = new RecommendationRecord();
                record.setStudentId(studentId);
                record.setBookId(book.getId());
                record.setScore(Math.max(78 - order * 3, 68));
                record.setRecType("偏好推荐");
                record.setRecReason("基于该学生近期借阅偏好，推荐同类别延伸阅读内容。");
                recommendationMapper.insert(record);

                order++;
                if (order >= 3) {
                    break;
                }
            }
        }

        // 3. 热门推荐补足
        List<Book> popularBooks = recommendationMapper.findPopularBooks(studentId, 10);
        int currentCount = recommendationMapper.findByStudentId(studentId).size();
        int needCount = 6 - currentCount;

        if (needCount > 0) {
            int order = 0;
            for (Book book : popularBooks) {
                if (addedBookIds.contains(book.getId())) {
                    continue;
                }
                addedBookIds.add(book.getId());

                RecommendationRecord record = new RecommendationRecord();
                record.setStudentId(studentId);
                record.setBookId(book.getId());
                record.setScore(Math.max(70 - order * 2, 60));
                record.setRecType("热门推荐");
                record.setRecReason("结合平台热门借阅情况与阅读多样性需求进行推荐。");
                recommendationMapper.insert(record);

                order++;
                if (order >= needCount) {
                    break;
                }
            }
        }

        return recommendationMapper.findByStudentId(studentId);
    }
}