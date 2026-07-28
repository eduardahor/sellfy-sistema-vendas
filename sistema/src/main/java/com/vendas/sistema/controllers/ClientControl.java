package com.vendas.sistema.controllers;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.ModelAndView;

import com.vendas.sistema.models.Client;
import com.vendas.sistema.repository.CityRepository;
import com.vendas.sistema.repository.ClientRepository;

@Controller
public class ClientControl {
	
	@Autowired
	private CityRepository cityRepository;
	
	@Autowired
	private ClientRepository clientRepository;
	
	@GetMapping("/clientRegistration")
	public ModelAndView register(Client client) {
		ModelAndView mv = new ModelAndView("admin/clients/register");
		mv.addObject("client", client);
		mv.addObject("cityList", cityRepository.findAll());	
		
		return mv;
	}
	
	@GetMapping("/clientEdit/{id}")
	public ModelAndView edit(@PathVariable("id") Long id) {
		Optional<Client> client = clientRepository.findById(id);
		
		return register(client.get());
		
	}
	
	@GetMapping("/clientList")
	public ModelAndView list() {
		ModelAndView mv = new ModelAndView("admin/clients/list");
		mv.addObject("clientList", clientRepository.findAll());
		
		return mv;
	}
	
	@GetMapping("/clientRemove/{id}")
	public String remove(@PathVariable("id") Long id) {
		clientRepository.deleteById(id);
		return "redirect:/clientList";

	}
	
	@PostMapping("/saveClient")
	public ModelAndView save(Client client, BindingResult result) {
		if (result.hasErrors()) {
			return register(client);
		}
		clientRepository.saveAndFlush(client);
		
		return new ModelAndView("redirect:/clientList");
		
	}
}
