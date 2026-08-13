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

import jakarta.servlet.http.HttpSession;

@Controller
public class SaleControl {

	// Chave usada para guardar a lista de itens em construção na sessão HTTP.
	// IMPORTANTE: antes essa lista era um campo de instância do controller.
	// Controllers Spring são beans singleton (uma unica instância para toda a
	// aplicação), entao um campo de instância é compartilhado por TODOS os
	// usuários simultaneamente - dois usuários lançando uma venda ao mesmo
	// tempo misturariam os itens um do outro. Guardando na sessão HTTP, cada
	// usuário passa a ter sua própria lista isolada.
	private static final String SESSION_ITEM_LIST = "saleItemList";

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

	@SuppressWarnings("unchecked")
	private List<SaleItem> getItemList(HttpSession session) {
		List<SaleItem> itemList = (List<SaleItem>) session.getAttribute(SESSION_ITEM_LIST);
		if (itemList == null) {
			itemList = new ArrayList<>();
			session.setAttribute(SESSION_ITEM_LIST, itemList);
		}
		return itemList;
	}

	private void setItemList(HttpSession session, List<SaleItem> itemList) {
		session.setAttribute(SESSION_ITEM_LIST, itemList);
	}

	private void clearItemList(HttpSession session) {
		session.removeAttribute(SESSION_ITEM_LIST);
	}

	@GetMapping("/saleRegistration")
	public ModelAndView register(Sale sale, SaleItem saleItem, HttpSession session) {
		ModelAndView mv = new ModelAndView("admin/sales/register");
		mv.addObject("sale", sale);
		mv.addObject("saleItem", saleItem);
		mv.addObject("itemList", getItemList(session));
		mv.addObject("employeeList", employeeRepository.findAll());
		mv.addObject("clientList", clientRepository.findAll());
		mv.addObject("productList", productRepository.findAll());

		return mv;
	}

	@GetMapping("/saleEdit/{id}")
	public ModelAndView edit(@PathVariable("id") Long id, HttpSession session) {
		Optional<Sale> sale = saleRepository.findById(id);
		setItemList(session, saleItemRepository.searchForSale(sale.get().getId()));

		return register(sale.get(), new SaleItem(), session);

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

					// Excluir uma venda desfaz a saida de estoque: o estoque deve
					// ser DEVOLVIDO (somado), nao descontado de novo. O codigo
					// original fazia "- item.getQuantity()" aqui, o que descontava
					// o estoque uma segunda vez e desalinhava o saldo real.
					product.setStock(product.getStock() + item.getQuantity());
					productRepository.saveAndFlush(product);
				}

				saleItemRepository.delete(item);
			}

			saleRepository.delete(sale);
		}
	    return "redirect:/saleList";
	}

	@PostMapping("/saveSale")
	public ModelAndView save(String action, Sale sale, SaleItem saleItem, BindingResult result, HttpSession session) {
		if (result.hasErrors()) {
			return register(sale, saleItem, session);
		}

		if (action.equals("itens")) {
			saleItem.setValue(saleItem.getProduct().getSellingPrice());
			saleItem.setSubtotal(saleItem.getProduct().getSellingPrice() * saleItem.getQuantity());

			sale.setTotalValue(sale.getTotalValue() + (saleItem.getValue() * saleItem.getQuantity()));
			sale.setQuantityValue(sale.getQuantityValue() + saleItem.getQuantity());

			getItemList(session).add(saleItem);

		} else if (action.equals("save")) {
			saleRepository.saveAndFlush(sale);

			for (SaleItem et : getItemList(session)) {
				et.setSale(sale);
				saleItemRepository.saveAndFlush(et);

				Optional<Product> prod = productRepository.findById(et.getProduct().getId());
				Product product = prod.get();
				product.setStock(product.getStock() - et.getQuantity());
				product.setSellingPrice(et.getValue());
				productRepository.saveAndFlush(product);
			}

			clearItemList(session);

			return register(new Sale(), new SaleItem(), session);
		}

		return register(sale, new SaleItem(), session);

	}

}
