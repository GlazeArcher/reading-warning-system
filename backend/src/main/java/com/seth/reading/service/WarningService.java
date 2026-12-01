package com.seth.reading.service;

import com.seth.reading.common.PageResult;
import com.seth.reading.entity.WarningDetailVO;
import com.seth.reading.entity.WarningListVO;
import com.seth.reading.entity.WarningOverviewVO;
import com.seth.reading.entity.WarningPageQuery;
import com.seth.reading.entity.WarningTrendVO;
import com.seth.reading.mapper.WarningMapper;
import org.springframework.stereotype.Service;

import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class WarningService {

    private final WarningMapper warningMapper;

    public WarningService(WarningMapper warningMapper) {
        this.warningMapper = warningMapper;
    }

    public PageResult<WarningListVO> page(WarningPageQuery query) {
        Long total = warningMapper.countPage(query);
        List<WarningListVO> records = warningMapper.findPage(query);
        return new PageResult<>(total, records);
    }

    public WarningOverviewVO getOverview() {
        WarningOverviewVO overview = warningMapper.getOverview();
        if (overview == null) {
            overview = new WarningOverviewVO();
            overview.setHighRiskCount(0L);
            overview.setMidRiskCount(0L);
            overview.setLowRiskCount(0L);
        } else {
            if (overview.getHighRiskCount() == null) overview.setHighRiskCount(0L);
            if (overview.getMidRiskCount() == null) overview.setMidRiskCount(0L);
            if (overview.getLowRiskCount() == null) overview.setLowRiskCount(0L);
        }
        return overview;
    }

    public WarningDetailVO getDetail(Long studentId) {
        return warningMapper.findDetailByStudentId(studentId);
    }

    public List<WarningTrendVO> getStudentBorrowTrend(Long studentId) {
        List<WarningTrendVO> rawList = warningMapper.getStudentBorrowTrendRaw(studentId);
        Map<String, Long> countMap = new HashMap<>();

        if (rawList != null) {
            for (WarningTrendVO item : rawList) {
                countMap.put(item.getMonth(), item.getCount());
            }
        }

        List<WarningTrendVO> result = new ArrayList<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM");
        YearMonth current = YearMonth.now();

        for (int i = 5; i >= 0; i--) {
            YearMonth month = current.minusMonths(i);
            String key = month.format(formatter);
            result.add(new WarningTrendVO(key, countMap.getOrDefault(key, 0L)));
        }

        return result;
    }

}
