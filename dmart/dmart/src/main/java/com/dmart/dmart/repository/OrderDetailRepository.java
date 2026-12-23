package com.dmart.dmart.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.dmart.dmart.entity.OrderDetail;

@Repository
public interface OrderDetailRepository extends JpaRepository<OrderDetail, Long> {

    
    List<OrderDetail> findByOrderId(Long orderId);

    // 1. Tổng quan KPI cho Dashboard
    @Query(value = "SELECT COALESCE(SUM(CAST(Price AS BIGINT) * Quantity), 0) FROM OrderDetails", nativeQuery = true)
    Long getTotalRevenue();

    @Query(value = "SELECT COUNT(*) FROM Orders", nativeQuery = true)
    Long getTotalOrders();

    @Query(value = "SELECT COUNT(*) FROM Products", nativeQuery = true)
    Long getTotalProducts();

    @Query(value = "SELECT COUNT(*) FROM Comments", nativeQuery = true)
    Long getTotalComments();

    // 2. Lấy danh sách các năm có đơn hàng (để đổ vào dropdown chọn năm)
    @Query(value = "SELECT DISTINCT YEAR(CreateDate) FROM Orders ORDER BY YEAR(CreateDate) DESC", nativeQuery = true)
    List<Integer> getOrderYears();

    // 3. Doanh thu theo từng tháng trong 1 năm
    @Query(value = """
        SELECT MONTH(o.CreateDate) AS m,
               COALESCE(SUM(CAST(od.Price AS BIGINT) * od.Quantity), 0) AS revenue
        FROM Orders o
        INNER JOIN OrderDetails od ON o.Id = od.OrderId
        WHERE YEAR(o.CreateDate) = :year
        GROUP BY MONTH(o.CreateDate)
        ORDER BY m
    """, nativeQuery = true)
    List<Object[]> getMonthlyRevenue(@Param("year") int year);

    // 4. Doanh thu theo từng năm
    @Query(value = """
        SELECT YEAR(o.CreateDate) AS y,
               COALESCE(SUM(CAST(od.Price AS BIGINT) * od.Quantity), 0) AS revenue
        FROM Orders o
        INNER JOIN OrderDetails od ON o.Id = od.OrderId
        GROUP BY YEAR(o.CreateDate)
        ORDER BY y
    """, nativeQuery = true)
    List<Object[]> getYearlyRevenue();

    // 5. Top 10 sản phẩm bán chạy nhất
    @Query(value = """
        SELECT TOP 10 p.Id, p.Name, p.Image, p.Price,
               SUM(od.Quantity) AS totalSold,
               SUM(CAST(od.Price AS BIGINT) * od.Quantity) AS totalRevenue
        FROM Products p
        INNER JOIN OrderDetails od ON p.Id = od.ProductId
        GROUP BY p.Id, p.Name, p.Image, p.Price
        ORDER BY totalSold DESC, totalRevenue DESC
    """, nativeQuery = true)
    List<Object[]> getTop10BestSelling();

    // 6. Top 10 sản phẩm bán chậm nhất (gồm cả sản phẩm chưa bán được cái nào)
    @Query(value = """
        SELECT TOP 10 p.Id, p.Name, p.Image, p.Price,
               COALESCE(SUM(od.Quantity), 0) AS totalSold,
               COALESCE(SUM(CAST(od.Price AS BIGINT) * od.Quantity), 0) AS totalRevenue
        FROM Products p
        LEFT JOIN OrderDetails od ON p.Id = od.ProductId
        GROUP BY p.Id, p.Name, p.Image, p.Price
        ORDER BY totalSold ASC, p.Id ASC
    """, nativeQuery = true)
    List<Object[]> getTop10SlowSelling();
}