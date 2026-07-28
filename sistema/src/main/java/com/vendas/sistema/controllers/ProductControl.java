package com.vendas.sistema.controllers;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.ModelAndView;

import com.vendas.sistema.models.Product;
import com.vendas.sistema.repository.ProductRepository;

@Controller
public class ProductControl {
	
	@Autowired
	private ProductRepository productRepository;
	
	@GetMapping("/productRegistration")
	public ModelAndView register(Product product) {
		ModelAndView mv = new ModelAndView("admin/products/register");
		mv.addObject("product", product);
		
		return mv;
	}
	
	@GetMapping("/productEdit/{id}")
	public ModelAndView edit(@PathVariable("id") Long id) {
		Optional<Product> product = productRepository.findById(id);
		
		return register(product.get());
		
	}
	
	@GetMapping("/productList")
	public ModelAndView list() {
		ModelAndView mv = new ModelAndView("admin/products/list");
		mv.addObject("productList", productRepository.findAll());
		
		return mv;
	}
	
	@GetMapping("/productRemove/{id}")
	public String remove(@PathVariable("id") Long id) {
		productRepository.deleteById(id);
	    return "redirect:/productList";
	}
	
	@PostMapping("/saveProduct")
	public ModelAndView save(Product product, BindingResult result) {
		if (result.hasErrors()) {
			return register(product);
		}
		productRepository.saveAndFlush(product);
		
		return new ModelAndView("redirect:/productList");
		
	}
}
