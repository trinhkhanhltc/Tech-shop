package com.example.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class ChangePassword {
	@NotBlank(message = "{notblank.password}")
	private String password;

    @NotBlank(message = "{notblank.password}")
	private String retype_password;

    @NotBlank(message = "{notblank.password}")
	private String retype_password2;
}
