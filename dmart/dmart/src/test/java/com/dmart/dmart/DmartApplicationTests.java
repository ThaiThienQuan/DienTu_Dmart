package com.dmart.dmart;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SpringBootTest
@AutoConfigureMockMvc
class DmartApplicationTests {
	@Autowired
	private MockMvc mockMvc;

	@Test
	void contextLoads() {
	}

	@Test
	void publicPagesRenderThymeleafTemplates() throws Exception {
		assertTemplate("/", "index", null);
		assertTemplate("/index.html", "index", null);
		assertTemplate("/products.html", "products", null);
		assertTemplate("/product-detail.html", "product-detail", null);
		assertTemplate("/cart.html", "cart", null);
		assertTemplate("/checkout.html", "checkout", null);
		assertTemplate("/login.html", "login", null);
		assertTemplate("/register.html", "register", null);
		MockHttpSession customer = authenticatedSession("ROLE_CUSTOMER");
		assertTemplate("/history.html", "history", customer);
		assertTemplate("/profile.html", "profile", customer);
		MockHttpSession admin = authenticatedSession("ROLE_ADMIN");
		assertTemplate("/admin-orders.html", "admin-orders", admin);
		assertTemplate("/admin-products.html", "admin-products", admin);
		assertTemplate("/admin-categories.html", "admin-categories", admin);
		assertTemplate("/admin-manufactures.html", "admin-manufactures", admin);
		assertTemplate("/admin-accounts.html", "admin-accounts", admin);
		assertTemplate("/admin-comments.html", "admin-comments", admin);
	}

	private void assertTemplate(String path, String template, MockHttpSession session)
			throws Exception {
		var request = get(path);
		if (session != null) {
			request.session(session);
		}
		mockMvc.perform(request)
				.andExpect(status().isOk())
				.andExpect(view().name(template));
	}

	private MockHttpSession authenticatedSession(String role) {
		MockHttpSession session = new MockHttpSession();
		SecurityContext context = SecurityContextHolder.createEmptyContext();
		context.setAuthentication(new UsernamePasswordAuthenticationToken(
				"template-test", "unused", java.util.List.of(new SimpleGrantedAuthority(role))));
		session.setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY,
				context);
		return session;
	}
}
