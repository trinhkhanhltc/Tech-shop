package com.example.controller.admin;

import java.util.Optional;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.example.common.Role;
import com.example.dto.Login;
import com.example.model.User;
import com.example.service.SecurityService;
import com.example.service.SessionService;
import com.example.service.UserService;

@Controller
@RequestMapping(value = "auth")
public class AuthController {

	@Autowired
	UserService userService;

	@Autowired
	SecurityService securityService;

	@Autowired
	SessionService session;

	@Autowired
	BCryptPasswordEncoder passwordEncoder;

	@GetMapping(value = "/login")
	public String login(Login login) {
		if (securityService.isAuthenticated()) {
			return "redirect:/home";
		}
		return "auth/admin/login";
	}

	@PostMapping(value = "/login")
	public String loginSubmit(Model model, @Valid @ModelAttribute(name = "login") Login login, BindingResult result,
			HttpServletRequest request, HttpServletResponse response) {
		securityService.logout(request, response);
		if (login.getUsername().trim().isEmpty() || login.getPassword().trim().isEmpty()) {
			model.addAttribute("error", "Vui lòng điền đầy đủ thông tin");
			return "auth/admin/login";
		}
		Optional<User> optionalUser = userService.findByUsername(login.getUsername());
		if (optionalUser.isEmpty()) {
			model.addAttribute("error", "Thông tin tài khoản không chính xác");
			return "auth/admin/login";
		}
		User user = optionalUser.get();
		if (!passwordEncoder.matches(login.getPassword(), user.getPassword())) {
			model.addAttribute("error", "Thông tin tài khoản không chính xác");
			return "auth/admin/login";
		}
		if (user.getRole() != Role.ROLE_ADMIN) {
			model.addAttribute("error", "Tài khoản không phải là tài khoản admin");
			return "auth/admin/login";
		}
		if (result.hasErrors()) {
			model.addAttribute("error", "Lỗi định dạng");
			return "auth/admin/login";
		}
		securityService.autoLogin(login.getUsername(), login.getPassword());
		return "redirect:/home";
	}

	@GetMapping(value = "/logout")
	public String logout(HttpServletRequest request, HttpServletResponse response) {
		securityService.logout(request, response);
		return "redirect:/auth/login";
	}

}
