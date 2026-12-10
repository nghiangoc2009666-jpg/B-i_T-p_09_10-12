package vn.iotstar;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.logout;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;

import vn.iotstar.repository.UserRepository;

@SpringBootTest
@AutoConfigureMockMvc
class LoginTests {

	@Autowired
	MockMvc mvc;

	@Autowired
	UserRepository userRepository;

	private MockHttpSession loginAs(String login, String password) throws Exception {
		return (MockHttpSession) mvc.perform(formLogin("/login").user(login).password(password))
				.andReturn().getRequest().getSession(false);
	}

	@Test
	void chuaDangNhap_biChuyenVeLogin() throws Exception {
		mvc.perform(get("/")).andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrlPattern("**/login"));
	}

	@Test
	void trangLogin_truyCapDuocKhongCanDangNhap() throws Exception {
		mvc.perform(get("/login")).andExpect(status().isOk());
	}

	@Test
	void dangNhapBangUsername() throws Exception {
		mvc.perform(formLogin("/login").user("user01").password("123456"))
				.andExpect(authenticated().withUsername("user01")).andExpect(redirectedUrl("/"));
	}

	@Test
	void dangNhapBangEmail() throws Exception {
		// principal.username vẫn là "user01" dù đăng nhập bằng email
		mvc.perform(formLogin("/login").user("user01@gmail.com").password("123456"))
				.andExpect(authenticated().withUsername("user01"));
	}

	@Test
	void saiMatKhau() throws Exception {
		mvc.perform(formLogin("/login").user("user01").password("sai"))
				.andExpect(unauthenticated()).andExpect(redirectedUrl("/login?error=true"));
	}

	@Test
	void usernameKhongTonTai() throws Exception {
		mvc.perform(formLogin("/login").user("khongco").password("123456"))
				.andExpect(unauthenticated()).andExpect(redirectedUrl("/login?error=true"));
	}

	@Test
	void taiKhoanBiKhoa_khongDangNhapDuoc() throws Exception {
		var u = userRepository.findByUsername("user01").orElseThrow();
		u.setEnabled(false);
		userRepository.save(u);
		try {
			mvc.perform(formLogin("/login").user("user01").password("123456"))
					.andExpect(unauthenticated()).andExpect(redirectedUrl("/login?error=true"));
		} finally {
			u.setEnabled(true);
			userRepository.save(u);
		}
	}

	@Test
	void headerHienThiThongTinUser() throws Exception {
		MockHttpSession session = loginAs("user01", "123456");
		String html = mvc.perform(get("/").session(session)).andExpect(status().isOk())
				.andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
		org.hamcrest.MatcherAssert.assertThat(html, containsString("Nguyễn Hữu Trung"));
		org.hamcrest.MatcherAssert.assertThat(html, containsString("(user01)"));
		org.hamcrest.MatcherAssert.assertThat(html, containsString("user01@gmail.com"));
		org.hamcrest.MatcherAssert.assertThat(html, containsString("ROLE_USER"));
		org.hamcrest.MatcherAssert.assertThat(html, containsString("/images/user.png"));
	}

	@Test
	void user_vaoTrangAdmin_bi403() throws Exception {
		MockHttpSession session = loginAs("user01", "123456");
		mvc.perform(get("/admin/test").session(session)).andExpect(status().isForbidden());
	}

	@Test
	void admin_vaoTrangAdmin_duoc200() throws Exception {
		MockHttpSession session = loginAs("admin01", "123456");
		mvc.perform(get("/admin/test").session(session)).andExpect(status().isOk());
	}

	@Test
	void dangXuat() throws Exception {
		mvc.perform(logout("/logout")).andExpect(redirectedUrl("/login?logout=true"));
	}

	@Test
	void taiNguyenTinh_khongCanDangNhap() throws Exception {
		mvc.perform(get("/images/user.png")).andExpect(status().isOk());
	}
}
