package com.dmart.dmart.service;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Service;
import com.dmart.dmart.dto.CommentCreateRequest;
import com.dmart.dmart.dto.CommentViewDTO;
import com.dmart.dmart.dto.ProductReviewSummaryDTO;
import com.dmart.dmart.entity.Comment;
import com.dmart.dmart.repository.CommentRepository;

@Service
public class CommentService {
    private final CommentRepository comments;

    public CommentService(CommentRepository comments) {
        this.comments = comments;
    }

    public ProductReviewSummaryDTO getProductReviews(Integer productId) {
        List<CommentViewDTO> list = mapRows(comments.findVisibleByProductId(productId));
        long total = list.size();
        double avg = 0.0;
        if (total > 0) {
            double sum = list.stream().mapToInt(c -> c.rating() != null ? c.rating() : 5).sum();
            avg = Math.round((sum / total) * 10.0) / 10.0;
        }
        return new ProductReviewSummaryDTO(avg, total, list);
    }

    public Comment createComment(String username, CommentCreateRequest req) {
        if (req.productId() == null || comments.countProductById(req.productId()) == 0) {
            throw new IllegalArgumentException("Sản phẩm không tồn tại.");
        }
        int rating = (req.rating() != null) ? req.rating() : 5;
        if (rating < 1 || rating > 5) {
            throw new IllegalArgumentException("Số sao đánh giá phải từ 1 đến 5.");
        }
        String content = (req.contents() != null) ? req.contents().trim() : "";
        if (content.isEmpty()) {
            throw new IllegalArgumentException("Vui lòng nhập nội dung bình luận.");
        }
        if (content.length() > 500) {
            throw new IllegalArgumentException("Nội dung bình luận tối đa 500 ký tự.");
        }

        Comment comment = new Comment();
        comment.setUsername(username);
        comment.setProductId(req.productId());
        comment.setRating(rating);
        comment.setContents(content);
        comment.setDate(LocalDateTime.now());
        comment.setStatus(true);
        return comments.save(comment);
    }

    public List<CommentViewDTO> getAllForAdmin(Integer rating, Boolean status, String keyword) {
        List<CommentViewDTO> all = mapRows(comments.findAllWithDetails());
        String kw = (keyword != null) ? keyword.trim().toLowerCase(Locale.ROOT) : "";

        return all.stream()
            .filter(c -> rating == null || rating.equals(c.rating()))
            .filter(c -> status == null || status.equals(c.status()))
            .filter(c -> kw.isEmpty()
                || containsIgnoreCase(c.username(), kw)
                || containsIgnoreCase(c.fullname(), kw)
                || containsIgnoreCase(c.productName(), kw)
                || containsIgnoreCase(c.contents(), kw))
            .toList();
    }

    public Comment toggleStatus(Integer id) {
        Comment comment = comments.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy bình luận #" + id));
        boolean current = Boolean.TRUE.equals(comment.getStatus());
        comment.setStatus(!current);
        return comments.save(comment);
    }

    public void delete(Integer id) {
        comments.deleteById(id);
    }

    private List<CommentViewDTO> mapRows(List<Object[]> rows) {
        List<CommentViewDTO> result = new ArrayList<>();
        for (Object[] r : rows) {
            result.add(new CommentViewDTO(
                r[0] != null ? ((Number) r[0]).intValue() : null,
                r[1] != null ? String.valueOf(r[1]) : "",
                r[2] != null ? String.valueOf(r[2]) : "",
                r[3] != null ? ((Number) r[3]).intValue() : null,
                r[4] != null ? String.valueOf(r[4]) : "Chưa gắn sản phẩm",
                r[5] != null ? ((Number) r[5]).intValue() : 5,
                r[6] != null ? String.valueOf(r[6]) : "",
                toLocalDateTime(r[7]),
                toBoolean(r[8])
            ));
        }
        return result;
    }

    private LocalDateTime toLocalDateTime(Object value) {
        if (value == null) return null;
        if (value instanceof LocalDateTime ldt) return ldt;
        if (value instanceof Timestamp ts) return ts.toLocalDateTime();
        return null;
    }

    private boolean toBoolean(Object value) {
        if (value instanceof Boolean b) return b;
        if (value instanceof Number n) return n.intValue() != 0;
        return true;
    }

    private boolean containsIgnoreCase(String source, String keyword) {
        return source != null && source.toLowerCase(Locale.ROOT).contains(keyword);
    }
}