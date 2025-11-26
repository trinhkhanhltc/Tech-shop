package com.example.controller.shop;

import javax.mail.MessagingException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.example.config.CryptionAES;
import com.example.dto.ChangePassword;
import com.example.dto.MailRequest;
import com.example.service.SessionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import com.example.common.Role;
import com.example.dto.Login;
import com.example.dto.Register;
import com.example.model.User;
import com.example.service.SecurityService;
import com.example.service.UserService;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping(value = "molla/auth")
public class ShopAuthController {

	@Autowired
	UserService userService;

	@Autowired
	SecurityService securityService;

	@Autowired
	SessionService session;

	@Autowired
	BCryptPasswordEncoder passwordEncoder;

	@PostMapping(value = "/login")
	@ResponseBody
	public ResponseEntity<String> loginSubmit(@RequestBody Login login) {
		if (!userService.existsByUsername(login.getUsername()) || !securityService.checkUsernameMatchPassword(login))
			return new ResponseEntity<String>("Thông tin tài khoản không chính xác", HttpStatus.INTERNAL_SERVER_ERROR);
		securityService.autoLogin(login.getUsername(), login.getPassword());
		return new ResponseEntity<String>("Chúc mừng bạn đã đăng nhập thành công.", HttpStatus.OK);
	}

	@PostMapping(value = "/register")
	@ResponseBody
	public ResponseEntity<String> registerSubmit(@RequestBody Register register) {
		if (userService.existsByUsername(register.getUsername()))
			return new ResponseEntity<String>("Tên đăng nhập đã được sử dụng", HttpStatus.INTERNAL_SERVER_ERROR);
		if (userService.existsByEmail(register.getEmail()))
			return new ResponseEntity<String>("Email đã được sử dụng", HttpStatus.INTERNAL_SERVER_ERROR);
		User user = new User();
		user.setUsername(register.getUsername());
		user.setEmail(register.getEmail());
		user.setPassword(register.getPassword());
		user.setLogin(true);
		user.setRole(Role.ROLE_USER);
		userService.saveOrUpdate(user);
		return new ResponseEntity<String>("Chúc mừng bạn đã đăng ký thành công.", HttpStatus.OK);
	}

	@GetMapping(value = "/logout")
	public ResponseEntity<String> logout(HttpServletRequest request, HttpServletResponse response) {
		securityService.logout(request, response);
		return new ResponseEntity<String>(HttpStatus.OK);
	}

	@PostMapping("/change-password")
	public ResponseEntity<String> changePassword(@RequestBody ChangePassword changePassword) {
		if(!securityService.isAuthenticated()) {
			return new ResponseEntity<String>("Yêu cầu đăng nhập để đổi mật khẩu", HttpStatus.INTERNAL_SERVER_ERROR);
		}
		if(!securityService.checkCurrentUserPassword(changePassword.getPassword())) {
			return new ResponseEntity<String>("Mật khẩu người dùng không đúng", HttpStatus.INTERNAL_SERVER_ERROR);
		}
		userService.changePassword(securityService.username(), changePassword.getRetype_password());
		return new ResponseEntity<String>("Chúc mừng bạn đã đổi mật khẩu thành công.", HttpStatus.OK);
	}

	@PostMapping("/forgot-password")
	public ResponseEntity<String> changePassword(@RequestBody MailRequest mailRequest) throws MessagingException {
		if(!securityService.checkEmailRegistered(mailRequest.getEmail())) {
			return new ResponseEntity<String>("Email chưa được đăng ký", HttpStatus.INTERNAL_SERVER_ERROR);
		}
		userService.sendMail(mailRequest.getEmail(), mailRequest.getUrl());
		return new ResponseEntity<String>("Chúc mừng bạn đã gửi yêu cầu thành công.", HttpStatus.OK);
	}

	@GetMapping(value = "/forgot-password/reset-password")
	public String resetPassword(@RequestParam(name = "reset") String reset) {
		String username = CryptionAES.decrypt(reset, "MollaShopSpringBootAndThymeleaf");
		session.set("reset-password", username);
		return "auth/admin/reset-password";
	}

	@PostMapping(value = "/forgot-password/reset-password/submit")
	public String resetPasswordSubmit(Model model, @RequestParam(name = "password") String password,
									  @RequestParam(name = "againPassword") String againPassword, HttpServletRequest request,
									  HttpServletResponse response) {
		if (!password.equals(againPassword)) {
			model.addAttribute("error", "Mật khẩu xác nhận không khớp với mật khẩu. Vui lòng nhập lại");
			return "auth/admin/reset-password";
		}
		String username = session.get("reset-password");
		Optional<User> user = userService.changePassword(username, password);
		session.remove("reset-password");
		return "redirect:/molla/home";
	}
}
