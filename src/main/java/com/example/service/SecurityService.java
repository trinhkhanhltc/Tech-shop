package com.example.service;

import com.example.dto.Login;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

public interface SecurityService {

	String username();

	boolean isAuthenticated();

	void autoLogin(String username, String password);

	void logout(HttpServletRequest request, HttpServletResponse response);

	boolean checkCurrentUserPassword(String password);

	boolean checkUsernameMatchPassword(Login login);

	boolean checkEmailRegistered(String email);

	//GoogleDto loginGoogle(HttpServletRequest request, String accessToken) throws ClientProtocolException, IOException;
}