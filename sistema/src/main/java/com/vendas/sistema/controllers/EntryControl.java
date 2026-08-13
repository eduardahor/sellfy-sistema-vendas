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

import com.vendas.sistema.models.Entry;
import com.vendas.sistema.models.EntryItem;
import com.vendas.sistema.models.Product;
import com.vendas.sistema.repository.EmployeeRepository;
import com.vendas.sistema.repository.EntryItemRepository;
import com.vendas.sistema.repository.EntryRepository;
import com.vendas.sistema.repository.ProductRepository;
import com.vendas.sistema.repository.ProviderRepository;

import jakarta.servlet.http.HttpSession;

@Controller
public class EntryControl {

	// Mesma correção aplicada no SaleControl: a lista de itens em construção
	// vai para a sessão HTTP em vez de um campo de instância do controller,
	// que é um bean singleton compartilhado por todos os usuários.
	private static final String SESSION_ITEM_LIST = "entryItemList";

	@Autowired
	private EntryRepository entryRepository;

	@Autowired
	private EntryItemRepository entryItemRepository;

	@Autowired
	private ProductRepository productRepository;

	@Autowired
	private EmployeeRepository employeeRepository;

	@Autowired
	private ProviderRepository providerRepository;

	@SuppressWarnings("unchecked")
	private List<EntryItem> getItemList(HttpSession session) {
		List<EntryItem> itemList = (List<EntryItem>) session.getAttribute(SESSION_ITEM_LIST);
		if (itemList == null) {
			itemList = new ArrayList<>();
			session.setAttribute(SESSION_ITEM_LIST, itemList);
		}
		return itemList;
	}

	private void setItemList(HttpSession session, List<EntryItem> itemList) {
		session.setAttribute(SESSION_ITEM_LIST, itemList);
	}

	private void clearItemList(HttpSession session) {
		session.removeAttribute(SESSION_ITEM_LIST);
	}

	@GetMapping("/entryRegistration")
	public ModelAndView register(Entry entry, EntryItem entryItem, HttpSession session) {
		ModelAndView mv = new ModelAndView("admin/entrys/register");
		mv.addObject("entry", entry);
		mv.addObject("entryItem", entryItem);
		mv.addObject("itemList", getItemList(session));
		mv.addObject("employeeList", employeeRepository.findAll());
		mv.addObject("providerList", providerRepository.findAll());
		mv.addObject("productList", productRepository.findAll());

		return mv;
	}

	@GetMapping("/entryEdit/{id}")
	public ModelAndView edit(@PathVariable("id") Long id, HttpSession session) {
		Optional<Entry> entry = entryRepository.findById(id);
		setItemList(session, entryItemRepository.searchForEntry(entry.get().getId()));

		return register(entry.get(), new EntryItem(), session);

	}

	@GetMapping("/entryList")
	public ModelAndView list() {
		ModelAndView mv = new ModelAndView("admin/entrys/list");
		mv.addObject("entryList", entryRepository.findAll());

		return mv;
	}

	@GetMapping("/entryRemove/{id}")
	public String remove(@PathVariable("id") Long id) {
		Optional<Entry> entryOpt = entryRepository.findById(id);

		if (entryOpt.isPresent()) {
			Entry entry = entryOpt.get();

			List<EntryItem> items = entryItemRepository.searchForEntry(entry.getId());

			for (EntryItem item : items) {
				Optional<Product> prodOpt = productRepository.findById(item.getProduct().getId());
				if (prodOpt.isPresent()) {
					Product product = prodOpt.get();

					product.setStock(product.getStock() - item.getQuantity());
					productRepository.saveAndFlush(product);
				}

				entryItemRepository.delete(item);
			}

			entryRepository.delete(entry);
		}
	    return "redirect:/entryList";
	}

	@PostMapping("/saveEntry")
	public ModelAndView save(String action, Entry entry, EntryItem entryItem, BindingResult result, HttpSession session) {
		if (result.hasErrors()) {
			return register(entry, entryItem, session);
		}

		if (action.equals("itens")) {
			getItemList(session).add(entryItem);
			entry.setTotalValue(entry.getTotalValue() + (entryItem.getValue() * entryItem.getQuantity()));
			entry.setQuantityValue(entry.getQuantityValue() + entryItem.getQuantity());

		} else if (action.equals("save")) {
			entryRepository.saveAndFlush(entry);

			for (EntryItem et : getItemList(session)) {
				et.setEntry(entry);
				entryItemRepository.saveAndFlush(et);

				Optional<Product> prod = productRepository.findById(et.getProduct().getId());
				Product product = prod.get();
				product.setStock(product.getStock() + et.getQuantity());
				product.setSellingPrice(et.getValue());
				product.setCostPrice(et.getCostValue());
				productRepository.saveAndFlush(product);
			}

			clearItemList(session);

			return register(new Entry(), new EntryItem(), session);
		}

		return register(entry, new EntryItem(), session);

	}

}
