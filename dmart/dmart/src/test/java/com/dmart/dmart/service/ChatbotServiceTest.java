package com.dmart.dmart.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import com.dmart.dmart.entity.Order;
import com.dmart.dmart.entity.Category;
import com.dmart.dmart.entity.Product;
import com.dmart.dmart.repository.CategoryRepository;
import com.dmart.dmart.repository.ManufactureRepository;
import com.dmart.dmart.repository.OrderRepository;
import com.dmart.dmart.repository.ProductDistributeRepository;
import com.dmart.dmart.repository.ProductRepository;

class ChatbotServiceTest {
    private ProductRepository products;
    private CategoryRepository categories;
    private ManufactureRepository manufactures;
    private ProductDistributeRepository distributions;
    private OrderRepository orders;
    private ChatbotService chatbot;

    @BeforeEach
    void setUp() {
        products = mock(ProductRepository.class);
        categories = mock(CategoryRepository.class);
        manufactures = mock(ManufactureRepository.class);
        distributions = mock(ProductDistributeRepository.class);
        orders = mock(OrderRepository.class);
        chatbot = new ChatbotService(products, categories, manufactures, distributions, orders);
    }

    @Test
    void recommendsProductsMatchingTypeAndPrice() {
        Product affordableLaptop = product(1, "Laptop HP Pavilion", 16_000_000);
        Product expensiveLaptop = product(2, "Laptop HP Envy", 26_000_000);
        when(products.findByAvailableTrue()).thenReturn(List.of(affordableLaptop, expensiveLaptop));

        ChatbotService.Reply reply = chatbot.ask("Tư vấn laptop HP dưới 20 triệu", null);

        assertEquals(1, reply.products().size());
        assertEquals(1, reply.products().get(0).getId());
    }

    @Test
    void recognizesProductCategoryWhenNameDoesNotContainCategoryWord() {
        Product macbook = product(3, "MacBook Air M1", 18_000_000);
        macbook.setCategoryId("1002");
        Category laptopCategory = new Category();
        laptopCategory.setId("1002");
        laptopCategory.setName("Laptop Apple");
        when(categories.findById("1002")).thenReturn(Optional.of(laptopCategory));
        when(products.findByAvailableTrue()).thenReturn(List.of(macbook));

        ChatbotService.Reply reply = chatbot.ask("Tư vấn laptop dưới 20 triệu", null);

        assertEquals(1, reply.products().size());
        assertEquals("MacBook Air M1", reply.products().get(0).getName());
    }

    @Test
    void doesNotAllowAnonymousOrderLookup() {
        ChatbotService.Reply reply = chatbot.ask("Tra cứu đơn hàng #7", null);

        assertTrue(reply.response().contains("/login.html"));
    }

    @Test
    void onlyShowsOrderOwnedBySignedInCustomer() {
        Order order = new Order();
        order.setId(7L);
        order.setUsername("alice");
        order.setCreateDate(LocalDateTime.now());
        when(orders.findById(7L)).thenReturn(Optional.of(order));
        var authentication = new UsernamePasswordAuthenticationToken(
                "bob", "unused", List.of(new SimpleGrantedAuthority("ROLE_CUSTOMER")));

        ChatbotService.Reply reply = chatbot.ask("Tra cứu đơn hàng #7", authentication);

        assertTrue(reply.response().contains("Không tìm thấy"));
    }

    @Test
    void showsTheSignedInCustomersOrder() {
        Order order = new Order();
        order.setId(7L);
        order.setUsername("alice");
        order.setCreateDate(LocalDateTime.now());
        when(orders.findById(7L)).thenReturn(Optional.of(order));
        var authentication = new UsernamePasswordAuthenticationToken(
                "alice", "unused", List.of(new SimpleGrantedAuthority("ROLE_CUSTOMER")));

        ChatbotService.Reply reply = chatbot.ask("Tra cứu đơn hàng #7", authentication);

        assertTrue(reply.response().contains("Đơn #7"));
    }

    @Test
    void returnsFallbackForUnsupportedQuestion() {
        ChatbotService.Reply reply = chatbot.ask("xin chào", null);

        assertTrue(reply.response().contains("Mình có thể tư vấn"));
        assertTrue(reply.products().isEmpty());
    }

    private Product product(int id, String name, int price) {
        Product product = new Product();
        product.setId(id);
        product.setName(name);
        product.setPrice(price);
        product.setCategoryId("1005");
        product.setAvailable(true);
        return product;
    }
}
