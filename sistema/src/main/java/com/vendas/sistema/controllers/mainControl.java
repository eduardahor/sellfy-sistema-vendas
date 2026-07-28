package com.vendas.sistema.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class mainControl {
	@GetMapping("/admin")
	public String accessMain() {
		return "admin/index";
	}
}
