package com.vendas.sistema.controllers;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.ModelAndView;

import com.vendas.sistema.models.City;
import com.vendas.sistema.repository.CityRepository;
import com.vendas.sistema.repository.StateRepository;

@Controller
public class CityControl {
	
	@Autowired
	private CityRepository cityRepository;
	
	@Autowired
	private StateRepository stateRepository;
	
	@GetMapping("/cityRegistration")
	public ModelAndView register(City city) {
		ModelAndView mv = new ModelAndView("admin/cities/register");
		mv.addObject("city", city);
		mv.addObject("stateList", stateRepository.findAll());	
		
		return mv;
	}
	
	@GetMapping("/cityEdit/{id}")
	public ModelAndView edit(@PathVariable("id") Long id) {
		Optional<City> city = cityRepository.findById(id);
		
		return register(city.get());
		
	}
	
	@GetMapping("/cityList")
	public ModelAndView list() {
		ModelAndView mv = new ModelAndView("admin/cities/list");
		mv.addObject("cityList", cityRepository.findAll());
		
		return mv;
	}
	
	@GetMapping("/cityRemove/{id}")
	public String remove(@PathVariable("id") Long id) {
		cityRepository.deleteById(id);
	    return "redirect:/cityList";
	}
	
	@PostMapping("/saveCity")
	public ModelAndView save(City city, BindingResult result) {
		if (result.hasErrors()) {
			return register(city);
		}
		cityRepository.saveAndFlush(city);
		
		return new ModelAndView("redirect:/cityList");
		
	}
}
