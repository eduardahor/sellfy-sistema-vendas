package com.vendas.sistema.controllers;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.ModelAndView;

import com.vendas.sistema.models.Sale;
import com.vendas.sistema.models.SaleItem;
import com.vendas.sistema.models.Product;
import com.vendas.sistema.repository.EmployeeRepository;
import com.vendas.sistema.repository.SaleItemRepository;
import com.vendas.sistema.repository.SaleRepository;
import com.vendas.sistema.repository.ProductRepository;
import com.vendas.sistema.repository.ClientRepository;

@Controller
public class SaleControl {
	
	@Autowired
	private SaleRepository saleRepository;
	
	@Autowired
	private SaleItemRepository saleItemRepository;
	
	@Autowired
	private ProductRepository productRepository;
	
	@Autowired
	private EmployeeRepository employeeRepository;
	
	@Autowired
	private ClientRepository clientRepository;
	
	private List<SaleItem> itemList = new ArrayList<SaleItem>();
	
	@GetMapping("/saleRegistration")
	public ModelAndView register(Sale sale, SaleItem saleItem) {		
		ModelAndView mv = new ModelAndView("admin/sales/register");
		mv.addObject("sale", sale);
		mv.addObject("saleItem", saleItem);
		mv.addObject("itemList", this.itemList);
		mv.addObject("employeeList", employeeRepository.findAll());
		mv.addObject("clientList", clientRepository.findAll());
		mv.addObject("productList", productRepository.findAll());
		
		return mv;
	}
	
	@GetMapping("/saleEdit/{id}")
	public ModelAndView edit(@PathVariable("id") Long id) {
		Optional<Sale> sale = saleRepository.findById(id);
		this.itemList = saleItemRepository.searchForSale(sale.get().getId());
		
		return register(sale.get(), new SaleItem());
		
	}
	
	@GetMapping("/saleList")
	public ModelAndView list() {
		ModelAndView mv = new ModelAndView("admin/sales/list");
		mv.addObject("saleList", saleRepository.findAll());
		
		return mv;
	}
	
	@GetMapping("/saleRemove/{id}")
	public String remove(@PathVariable("id") Long id) {
		Optional<Sale> saleOpt = saleRepository.findById(id);
		
		if (saleOpt.isPresent()) {
			Sale sale = saleOpt.get();
			
			List<SaleItem> items = saleItemRepository.searchForSale(sale.getId());
			
			for (SaleItem item : items) {
				Optional<Product> prodOpt = productRepository.findById(item.getProduct().getId());
				if (prodOpt.isPresent()) {
					Product product = prodOpt.get();
					
					product.setStock(product.getStock() - item.getQuantity());
					productRepository.saveAndFlush(product);
				}
				
				saleItemRepository.delete(item);
			}
			
			saleRepository.delete(sale);
		}
	    return "redirect:/saleList";
	}
	
	@PostMapping("/saveSale")
	public ModelAndView save(String action, Sale sale, SaleItem saleItem, BindingResult result) {
		if (result.hasErrors()) {
			return register(sale, saleItem);
		}
		
		if (action.equals("itens")) {		
			saleItem.setValue(saleItem.getProduct().getSellingPrice());
			saleItem.setSubtotal(saleItem.getProduct().getSellingPrice() * saleItem.getQuantity());
			
			sale.setTotalValue(sale.getTotalValue() + (saleItem.getValue() * saleItem.getQuantity()));
			sale.setQuantityValue(sale.getQuantityValue() + saleItem.getQuantity());			
			
			this.itemList.add(saleItem);
			
		} else if (action.equals("save")) {
			saleRepository.saveAndFlush(sale);
			
			for(SaleItem et: itemList) {
				et.setSale(sale);
//				et.setSubtotal(et.getValue() * et.getQuantity());
				saleItemRepository.saveAndFlush(et);
				
				Optional<Product> prod = productRepository.findById(et.getProduct().getId());
				Product product = prod.get();
				product.setStock(product.getStock() - et.getQuantity());
				product.setSellingPrice(et.getValue());
//				product.setCostPrice(et.getCostValue());
				productRepository.saveAndFlush(product);
				
				this.itemList = new ArrayList<>();

			}
			
			return register(new Sale(), new SaleItem());
		}
		
		return register(sale, new SaleItem());
		
	}

	public List<SaleItem> getItemList() {
		return itemList;
	}

	public void setItemList(List<SaleItem> itemList) {
		this.itemList = itemList;
	}
	
	
}
