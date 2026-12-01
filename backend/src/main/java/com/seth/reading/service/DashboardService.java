package com.seth.reading.service;

import com.seth.reading.entity.BookCategoryRankVO;
import com.seth.reading.entity.BorrowTrendVO;
import com.seth.reading.entity.DashboardOverviewVO;
import com.seth.reading.entity.RecentWarningVO;
import com.seth.reading.mapper.DashboardMapper;
import org.springframework.stereotype.Service;

import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class DashboardService {

    private final DashboardMapper dashboardMapper;

    public DashboardService(DashboardMapper dashboardMapper) {
        this.dashboardMapper = dashboardMapper;
    }

    public DashboardOverviewVO getOverview() {
        DashboardOverviewVO vo = new DashboardOverviewVO();
        vo.setStudentTotal(Optional.ofNullable(dashboardMapper.countStudents()).orElse(0L));
        vo.setBookTotal(Optional.ofNullable(dashboardMapper.countBooks()).orElse(0L));
        vo.setBorrowTotal(Optional.ofNullable(dashboardMapper.countBorrowRecords()).orElse(0L));
        vo.setRiskStudentTotal(Optional.ofNullable(dashboardMapper.countRiskStudents()).orElse(0L));
        return vo;
    }

    public List<BorrowTrendVO> getBorrowTrend() {
        List<BorrowTrendVO> rawList = dashboardMapper.getBorrowTrendRaw();
        Map<String, Long> countMap = new HashMap<>();

        if (rawList != null) {
            for (BorrowTrendVO item : rawList) {
                countMap.put(item.getMonth(), item.getCount());
            }
        }

        List<BorrowTrendVO> result = new ArrayList<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM");
        YearMonth current = YearMonth.now();

        for (int i = 5; i >= 0; i--) {
            YearMonth month = current.minusMonths(i);
            String key = month.format(formatter);
            result.add(new BorrowTrendVO(key, countMap.getOrDefault(key, 0L)));
        }

        return result;
    }

    public List<BookCategoryRankVO> getBookCategoryRank() {
        return dashboardMapper.getBookCategoryRank();
    }

    public List<RecentWarningVO> getRecentWarnings() {
        return dashboardMapper.getRecentWarnings();
    }
}