package com.dmart.dmart.service;

import java.time.Year;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import com.dmart.dmart.dto.DashboardSummaryDTO;
import com.dmart.dmart.dto.RevenuePointDTO;
import com.dmart.dmart.dto.TopProductDTO;
import com.dmart.dmart.repository.OrderDetailRepository;

@Service
public class ReportService {
    private final OrderDetailRepository orderDetails;

    public ReportService(OrderDetailRepository orderDetails) {
        this.orderDetails = orderDetails;
    }

    public DashboardSummaryDTO getSummary() {
        List<Integer> years = orderDetails.getOrderYears();
        if (years == null || years.isEmpty()) {
            years = List.of(Year.now().getValue());
        }
        return new DashboardSummaryDTO(
            nvl(orderDetails.getTotalRevenue()),
            nvl(orderDetails.getTotalOrders()),
            nvl(orderDetails.getTotalProducts()),
            nvl(orderDetails.getTotalComments()),
            years
        );
    }

    public List<RevenuePointDTO> getMonthlyRevenue(int year) {
        Map<Integer, Long> revenueByMonth = new HashMap<>();
        for (Object[] row : orderDetails.getMonthlyRevenue(year)) {
            int month = ((Number) row[0]).intValue();
            long revenue = ((Number) row[1]).longValue();
            revenueByMonth.put(month, revenue);
        }
        List<RevenuePointDTO> result = new ArrayList<>();
        for (int m = 1; m <= 12; m++) {
            result.add(new RevenuePointDTO("Tháng " + m, revenueByMonth.getOrDefault(m, 0L)));
        }
        return result;
    }

    public List<RevenuePointDTO> getYearlyRevenue() {
        List<RevenuePointDTO> result = new ArrayList<>();
        for (Object[] row : orderDetails.getYearlyRevenue()) {
            String yearLabel = "Năm " + ((Number) row[0]).intValue();
            long revenue = ((Number) row[1]).longValue();
            result.add(new RevenuePointDTO(yearLabel, revenue));
        }
        return result;
    }

    public List<TopProductDTO> getTop10BestSelling() {
        return mapTopProducts(orderDetails.getTop10BestSelling());
    }

    public List<TopProductDTO> getTop10SlowSelling() {
        return mapTopProducts(orderDetails.getTop10SlowSelling());
    }

    private List<TopProductDTO> mapTopProducts(List<Object[]> rows) {
        List<TopProductDTO> list = new ArrayList<>();
        for (Object[] row : rows) {
            list.add(new TopProductDTO(
                ((Number) row[0]).intValue(),
                String.valueOf(row[1]),
                row[2] != null ? String.valueOf(row[2]) : "",
                ((Number) row[3]).intValue(),
                ((Number) row[4]).longValue(),
                ((Number) row[5]).longValue()
            ));
        }
        return list;
    }

    private long nvl(Long value) {
        return value != null ? value : 0L;
    }
}