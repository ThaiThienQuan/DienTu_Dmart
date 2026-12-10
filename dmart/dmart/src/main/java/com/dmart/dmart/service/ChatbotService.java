package com.dmart.dmart.service;

import java.security.Principal;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import com.dmart.dmart.entity.Order;
import com.dmart.dmart.entity.Product;
import com.dmart.dmart.repository.CategoryRepository;
import com.dmart.dmart.repository.ManufactureRepository;
import com.dmart.dmart.repository.OrderRepository;
import com.dmart.dmart.repository.ProductDistributeRepository;
import com.dmart.dmart.repository.ProductRepository;

@Service
public class ChatbotService {
    private static final Pattern PRICE_RANGE = Pattern.compile(
            "(?:từ|tu)\\s*(\\d+(?:[.,]\\d+)?)\\s*(?:đến|den|-)\\s*(\\d+(?:[.,]\\d+)?)\\s*(triệu|tr|m)?");
    private static final Pattern PRICE_MAX = Pattern.compile(
            "(?:dưới|duoi|tối đa|toi da|<=?)\\s*(\\d+(?:[.,]\\d+)?)\\s*(triệu|tr|m)?");
    private static final Pattern ORDER_NUMBER = Pattern.compile("#?\\b(\\d{1,18})\\b");
    private static final List<String> BRANDS =
            List.of("asus", "dell", "hp", "lenovo", "msi", "logitech", "samsung", "apple", "xiaomi");

    private final ProductRepository products;
    private final CategoryRepository categories;
    private final ManufactureRepository manufactures;
    private final ProductDistributeRepository distribution;
    private final OrderRepository orders;

    public ChatbotService(ProductRepository products, CategoryRepository categories,
            ManufactureRepository manufactures, ProductDistributeRepository distribution,
            OrderRepository orders) {
        this.products = products;
        this.categories = categories;
        this.manufactures = manufactures;
        this.distribution = distribution;
        this.orders = orders;
    }

    public Reply ask(String message, Authentication authentication) {
        if (message == null || message.isBlank()) {
            return fallback();
        }
        String text = message.toLowerCase(Locale.ROOT);
        if (isOrderQuestion(text)) {
            return orderReply(text, authentication);
        }

        Long min = null;
        Long max = null;
        Matcher range = PRICE_RANGE.matcher(text);
        if (range.find()) {
            min = amount(range.group(1), range.group(3));
            max = amount(range.group(2), range.group(3));
        } else {
            Matcher upper = PRICE_MAX.matcher(text);
            if (upper.find()) {
                max = amount(upper.group(1), upper.group(2));
            }
        }

        boolean recognized = min != null || max != null
                || BRANDS.stream().anyMatch(text::contains)
                || List.of("laptop", "macbook", "điện thoại", "iphone", "samsung",
                        "xiaomi", "pc", "gaming", "chuột", "bàn phím", "phụ kiện")
                        .stream().anyMatch(text::contains)
                || categories.findAll().stream()
                        .anyMatch(c -> {
                            String categoryName = c.getName().toLowerCase(Locale.ROOT);
                            return text.contains(categoryName)
                                    || List.of("laptop", "điện thoại", "tablet", "ipad", "pc", "phụ kiện")
                                            .stream().anyMatch(term -> text.contains(term)
                                                    && categoryName.contains(term));
                        });
        if (!recognized) {
            return fallback();
        }

        final Long minimumPrice = min;
        final Long maximumPrice = max;
        List<Product> matches = products.findByAvailableTrue().stream()
                .filter(p -> matchesCategory(p, text))
                .filter(p -> matchesBrand(p, text))
                .filter(p -> minimumPrice == null || p.getPrice() >= minimumPrice)
                .filter(p -> maximumPrice == null || p.getPrice() <= maximumPrice)
                .limit(5)
                .toList();
        if (matches.isEmpty()) {
            return new Reply("Mình chưa tìm thấy sản phẩm phù hợp. Hãy thử thêm thương hiệu, loại sản phẩm hoặc khoảng giá.", List.of());
        }
        return new Reply("Mình tìm được " + matches.size() + " sản phẩm phù hợp:", matches);
    }

    private boolean matchesCategory(Product product, String text) {
        boolean hasType = List.of("laptop", "macbook", "điện thoại", "iphone", "samsung",
                "xiaomi", "pc", "gaming", "chuột", "bàn phím", "phụ kiện").stream()
                .anyMatch(text::contains);
        if (!hasType) {
            return true;
        }
        String productName = product.getName().toLowerCase(Locale.ROOT);
        boolean nameMatch = List.of("laptop", "macbook", "điện thoại", "iphone", "samsung",
                "xiaomi", "pc", "gaming", "chuột", "bàn phím", "phụ kiện").stream()
                .filter(text::contains).anyMatch(productName::contains);
        if (nameMatch) {
            return true;
        }
        return categories.findById(product.getCategoryId())
                .map(c -> {
                    String categoryName = c.getName().toLowerCase(Locale.ROOT);
                    return text.contains(categoryName)
                            || List.of("laptop", "điện thoại", "tablet", "ipad", "pc", "phụ kiện")
                                    .stream().anyMatch(term -> text.contains(term)
                                            && categoryName.contains(term));
                })
                .orElse(false);
    }

    private boolean matchesBrand(Product product, String text) {
        String brand = BRANDS.stream().filter(text::contains).findFirst().orElse(null);
        if (brand == null) {
            return true;
        }
        if (product.getName().toLowerCase(Locale.ROOT).contains(brand)) {
            return true;
        }
        return distribution.findByProductId(product.getId()).stream()
                .map(d -> manufactures.findById(d.getManufactureId()).orElse(null))
                .anyMatch(m -> m != null && m.getName().toLowerCase(Locale.ROOT).contains(brand));
    }

    private Reply orderReply(String text, Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getPrincipal())) {
            return new Reply("Vui lòng đăng nhập để tra cứu đơn hàng: /login.html", List.of());
        }
        Matcher matcher = ORDER_NUMBER.matcher(text);
        Order order = null;
        if (matcher.find()) {
            try {
                order = orders.findById(Long.parseLong(matcher.group(1))).orElse(null);
            } catch (NumberFormatException ignored) {
                return new Reply("Mã đơn hàng không hợp lệ.", List.of());
            }
        } else {
            if (isStaff(authentication)) {
                order = orders.findAllByOrderByCreateDateDesc().stream().findFirst().orElse(null);
            } else {
                order = orders.findFirstByUsernameOrderByCreateDateDesc(authentication.getName())
                        .orElse(null);
            }
        }
        if (order == null || (!isStaff(authentication)
                && !order.getUsername().equals(authentication.getName()))) {
            return new Reply("Không tìm thấy đơn hàng phù hợp với tài khoản của bạn.", List.of());
        }
        return new Reply("Đơn #" + order.getId() + " được ghi nhận ngày "
                + order.getCreateDate() + ". Schema hiện tại không lưu trạng thái đơn hàng.", List.of());
    }

    private boolean isStaff(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN")
                        || a.getAuthority().equals("ROLE_STAFF"));
    }

    private boolean isOrderQuestion(String text) {
        return text.contains("đơn hàng") || text.contains("don hang")
                || text.contains("tra cứu đơn") || text.contains("tra cuu don")
                || text.contains("kiểm tra đơn") || text.contains("kiem tra don")
                || text.matches(".*#\\d+.*");
    }

    private long amount(String number, String unit) {
        double parsed = Double.parseDouble(number.replace(',', '.'));
        return Math.round(parsed * (unit == null ? 1 : 1_000_000));
    }

    private Reply fallback() {
        return new Reply("Mình có thể tư vấn laptop, điện thoại, thương hiệu, khoảng giá hoặc tra cứu đơn hàng.", List.of());
    }

    public record Reply(String response, List<Product> products) {}
}
