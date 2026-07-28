package com.vendas.sistema.controllers;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.ModelAndView;

import com.vendas.sistema.models.Employee;
import com.vendas.sistema.repository.EmployeeRepository;
import com.vendas.sistema.repository.CityRepository;

@Controller
public class EmployeeControl {
	
	@Autowired
	private CityRepository cityRepository;
	
	@Autowired
	private EmployeeRepository empRepository;
	
	@GetMapping("/empRegistration")
	public ModelAndView register(Employee emp) {
		ModelAndView mv = new ModelAndView("admin/employees/register");
		mv.addObject("emp", emp);
		mv.addObject("cityList", cityRepository.findAll());	
		
		return mv;
	}
	
	@GetMapping("/empEdit/{id}")
	public ModelAndView edit(@PathVariable("id") Long id) {
		Optional<Employee> emp = empRepository.findById(id);
		
		return register(emp.get());
		
	}
	
	@GetMapping("/empList")
	public ModelAndView list() {
		ModelAndView mv = new ModelAndView("admin/employees/list");
		mv.addObject("empList", empRepository.findAll());
		
		return mv;
	}
	
	@GetMapping("/empRemove/{id}")
	public String remove(@PathVariable("id") Long id) {
		empRepository.deleteById(id);	
		return "redirect:/empList";
	}
	
	@PostMapping("/saveEmp")
	public ModelAndView save(Employee emp, BindingResult result) {
		if (result.hasErrors()) {
			return register(emp);
		}
		empRepository.saveAndFlush(emp);
		
		return new ModelAndView("redirect:/empList");
		
	}
}
