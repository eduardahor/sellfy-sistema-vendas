package com.vendas.sistema.controllers;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.ModelAndView;

import com.vendas.sistema.models.Provider;
import com.vendas.sistema.repository.CityRepository;
import com.vendas.sistema.repository.ProviderRepository;

@Controller
public class ProviderControl {
	
	@Autowired
	private CityRepository cityRepository;
	
	@Autowired
	private ProviderRepository providerRepository;
	
	@GetMapping("/providerRegistration")
	public ModelAndView register(Provider provider) {
		ModelAndView mv = new ModelAndView("admin/provider/register");
		mv.addObject("provider", provider);
		mv.addObject("cityList", cityRepository.findAll());	
		
		return mv;
	}
	
	@GetMapping("/providerEdit/{id}")
	public ModelAndView edit(@PathVariable("id") Long id) {
		Optional<Provider> provider = providerRepository.findById(id);
		
		return register(provider.get());
		
	}
	
	@GetMapping("/providerList")
	public ModelAndView list() {
		ModelAndView mv = new ModelAndView("admin/provider/list");
		mv.addObject("providerList", providerRepository.findAll());
		
		return mv;
	}
	
	@GetMapping("/providerRemove/{id}")
	public String remove(@PathVariable("id") Long id) {
		providerRepository.deleteById(id);
		return "redirect:/providerList";
	}
	
	@PostMapping("/saveProvider")
	public ModelAndView save(Provider provider, BindingResult result) {
		if (result.hasErrors()) {
			return register(provider);
		}
		providerRepository.saveAndFlush(provider);
		
		return new ModelAndView("redirect:/providerList");
		
	}
}
