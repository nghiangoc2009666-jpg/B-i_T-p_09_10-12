package vn.iotstar.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

	@GetMapping("/")
	public String home() {
		return "home";
	}

	// Trang chỉ ADMIN vào được, dùng để test phân quyền
	@GetMapping("/admin/test")
	public String adminTest() {
		return "admin/test";
	}
}
