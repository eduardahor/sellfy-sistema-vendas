package com.vendas.sistema.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.ModelAndView;

import com.vendas.sistema.dto.CityRequestDTO;
import com.vendas.sistema.repository.StateRepository;
import com.vendas.sistema.services.CityService;

import jakarta.validation.Valid;

@Controller
public class CityControl {

	private final CityService cityService;
	private final StateRepository stateRepository;

	public CityControl(CityService cityService, StateRepository stateRepository) {
		this.cityService = cityService;
		this.stateRepository = stateRepository;
	}

	@GetMapping("/cityRegistration")
	public ModelAndView register(CityRequestDTO cityRequestDTO) {
		ModelAndView mv = new ModelAndView("admin/cities/register");
		mv.addObject("city", cityRequestDTO);
		mv.addObject("stateList", stateRepository.findAll());

		return mv;
	}

	@GetMapping("/cityEdit/{id}")
	public ModelAndView edit(@PathVariable("id") Long id) {
		CityRequestDTO dto = cityService.findByIdForEdit(id);
		return register(dto);
	}

	@GetMapping("/cityList")
	public ModelAndView list() {
		ModelAndView mv = new ModelAndView("admin/cities/list");
		mv.addObject("cityList", cityService.findAll());
		return mv;
	}

	@GetMapping("/cityRemove/{id}")
	public String remove(@PathVariable("id") Long id) {
		cityService.deleteById(id);
	    return "redirect:/cityList";
	}

	@PostMapping("/saveCity")
	public ModelAndView save(@Valid @ModelAttribute("city") CityRequestDTO dto, BindingResult result) {
		if (result.hasErrors()) {
			return register(dto);
		}

		cityService.save(dto);
		return new ModelAndView("redirect:/cityList");

	}
}
