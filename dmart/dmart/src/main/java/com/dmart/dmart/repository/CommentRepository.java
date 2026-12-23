package com.dmart.dmart.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.dmart.dmart.entity.Comment;

public interface CommentRepository extends JpaRepository<Comment, Integer> {

    // Lấy danh sách bình luận đang hiển thị của 1 sản phẩm (kèm tên người dùng & tên sản phẩm)
    @Query(value = """
        SELECT c.Id, c.Username, a.Fullname, c.ProductId, p.Name AS ProductName,
               c.Rating, c.Contents, c.[Date], c.Status
        FROM dbo.Comments c
        LEFT JOIN dbo.Accounts a ON c.Username = a.Username
        LEFT JOIN dbo.Products p ON c.ProductId = p.Id
        WHERE c.ProductId = :productId AND c.Status = 1
        ORDER BY c.[Date] DESC, c.Id DESC
    """, nativeQuery = true)
    List<Object[]> findVisibleByProductId(@Param("productId") Integer productId);

    // Lấy toàn bộ bình luận cho trang quản trị Admin
    @Query(value = """
        SELECT c.Id, c.Username, a.Fullname, c.ProductId, p.Name AS ProductName,
               c.Rating, c.Contents, c.[Date], c.Status
        FROM dbo.Comments c
        LEFT JOIN dbo.Accounts a ON c.Username = a.Username
        LEFT JOIN dbo.Products p ON c.ProductId = p.Id
        ORDER BY c.[Date] DESC, c.Id DESC
    """, nativeQuery = true)
    List<Object[]> findAllWithDetails();

    // Kiểm tra sản phẩm có tồn tại trước khi lưu bình luận
    @Query(value = "SELECT COUNT(*) FROM dbo.Products WHERE Id = :productId", nativeQuery = true)
    int countProductById(@Param("productId") Integer productId);
}