package com.thuexe.thuexetulai.controller;

import com.thuexe.thuexetulai.model.*;
import com.thuexe.thuexetulai.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpSession;
import java.security.Principal;
import java.util.List;
import org.springframework.ui.Model;
import org.springframework.stereotype.Controller;

@Controller
@RequestMapping("/wishlist")
public class WishlistController {

    @Autowired
    private WishlistRepository wishlistRepo;

    @Autowired
    private CarRepository carRepo;

    @Autowired
    private UserRepository userRepo;

    // ❤️ ADD
    @PostMapping("/{carId}")
    @ResponseBody   // 🔥 THÊM
    public String add(@PathVariable Long carId, HttpSession session) {

        User user = (User) session.getAttribute("user");

        if (user == null) return "NOT_LOGIN";

        Car car = carRepo.findById(carId).orElseThrow();

        if (wishlistRepo.findByUserAndCar(user, car).isPresent()) {
            return "EXISTS";
        }

        Wishlist w = new Wishlist();
        w.setUser(user);
        w.setCar(car);

        wishlistRepo.save(w);

        return "OK";
    }

    // ❌ REMOVE
    @DeleteMapping("/{carId}")
    @ResponseBody   // 🔥 THÊM
    public String remove(@PathVariable Long carId, HttpSession session) {

        User user = (User) session.getAttribute("user");

        if (user == null) return "NOT_LOGIN";

        Car car = carRepo.findById(carId).orElseThrow();

        wishlistRepo.deleteByUserAndCar(user, car);

        return "OK";
    }

    // 📦 LOAD (API JSON)
    @GetMapping
    @ResponseBody   // 🔥 THÊM
    public List<Wishlist> getAll(HttpSession session) {

        User user = (User) session.getAttribute("user");

        if (user == null) return List.of();

        return wishlistRepo.findByUser(user);
    }

    // 🖥 PAGE HTML
    @GetMapping("/page")
    public String wishlistPage(HttpSession session, Model model) {

        User user = (User) session.getAttribute("user");

        if (user == null) {
            return "redirect:/login";
        }

        List<Wishlist> list = wishlistRepo.findByUser(user);

        model.addAttribute("list", list);

        return "wishlist";
    }
}