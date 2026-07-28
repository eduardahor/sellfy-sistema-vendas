package com.vendas.sistema.controllers;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.ModelAndView;

import com.vendas.sistema.models.State;
import com.vendas.sistema.repository.StateRepository;

@Controller
public class StateControl {
	
	@Autowired
	private StateRepository stateRepository;
	
	@GetMapping("/stateRegistration")
	public ModelAndView register(State state) {
		ModelAndView mv = new ModelAndView("admin/states/register");
		mv.addObject("state", state);
		
		return mv;
	}
	
	@GetMapping("/stateEdit/{id}")
	public ModelAndView edit(@PathVariable("id") Long id) {
		Optional<State> state = stateRepository.findById(id);
		
		return register(state.get());
		
	}
	
	@GetMapping("/stateList")
	public ModelAndView list() {
		ModelAndView mv = new ModelAndView("admin/states/list");
		mv.addObject("stateList", stateRepository.findAll());
		
		return mv;
	}
	
	@GetMapping("/stateRemove/{id}")
	public String remove(@PathVariable("id") Long id) {
		stateRepository.deleteById(id);
		return "redirect:/stateList";
	}
	
	@PostMapping("/saveState")
	public ModelAndView save(State state, BindingResult result) {
		if (result.hasErrors()) {
			return register(state);
		}
		stateRepository.saveAndFlush(state);
		
		return new ModelAndView("redirect:/stateList");
		
	}
}
