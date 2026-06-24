package org.example.emarketplace.controller;

import jakarta.servlet.http.HttpSession;
import org.example.emarketplace.dto.ItemFormDto;
import org.example.emarketplace.model.Item;
import org.example.emarketplace.model.User;
import org.example.emarketplace.service.ItemService;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;

@Controller
@RequestMapping("/items")
public class ItemController {

    private final ItemService itemService;

    public ItemController(ItemService itemService) {
        this.itemService = itemService;
    }

    @GetMapping
    public String viewItemsPage(@RequestParam(defaultValue = "0") int page,
                                @RequestParam(defaultValue = "dateDesc") String sortBy,
                                Model model,
                                HttpSession session) {
        Page<Item> itemsPage = itemService.getItemsPage(page, sortBy);

        model.addAttribute("items", itemsPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", itemsPage.getTotalPages());
        model.addAttribute("totalItems", itemsPage.getTotalElements());
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("currentUser", session.getAttribute("currentUser"));

        return "index";
    }

    @GetMapping("/{id}")
    public String viewItem(@PathVariable Long id, Model model, HttpSession session) {
        model.addAttribute("item", itemService.getItemById(id));
        model.addAttribute("currentUser", session.getAttribute("currentUser"));
        return "item";
    }

    @GetMapping("/new")
    public String showNewItemForm(Model model, HttpSession session) {
        if (session.getAttribute("currentUser") == null) {
            return "redirect:/login";
        }
        model.addAttribute("itemDto", new ItemFormDto());
        model.addAttribute("currentUser", session.getAttribute("currentUser"));
        return "new-item";
    }

    @PostMapping("/new")
    public String saveItem(@ModelAttribute("itemDto") ItemFormDto dto, HttpSession session, Model model) {
        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/login";
        }

        if (dto.getPrice() == null || dto.getPrice() <= 0) {
            model.addAttribute("error", "Price must be greater than 0");
            model.addAttribute("itemDto", dto);
            model.addAttribute("currentUser", currentUser);
            return "new-item";
        }

        try {
            itemService.saveItem(dto, currentUser);
        } catch (IOException e) {
            model.addAttribute("error", "Failed to upload image. Try again.");
            model.addAttribute("itemDto", dto);
            model.addAttribute("currentUser", currentUser);
            return "new-item";
        }
        return "redirect:/items";
    }
}