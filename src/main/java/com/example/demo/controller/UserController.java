package com.example.demo.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import com.example.demo.entity.Roles;
import com.example.demo.entity.User;
import com.example.demo.repository.RoleRepository;
import com.example.demo.repository.UserRepository;

import jakarta.validation.Valid;

@Controller
public class UserController {
	
	@Autowired
	UserRepository userrepo;
	
	@Autowired
	RoleRepository rolerepo;
	
	private BCryptPasswordEncoder encoder=new BCryptPasswordEncoder(12);
	
	@GetMapping("/home")
	public String home(Model model) {
		return "home";
	}
	
	@GetMapping("/login")
	public String login(Model model) {
		return "login";
	}
	
	@GetMapping("/signup")
	public String signup(Model model) {
		model.addAttribute("user", new User());
		return"signup";
	}
	
	@PostMapping("/registerUser")
	public String registerUser(
			 @Valid @ModelAttribute("user") User user,BindingResult result,
	        Model model) {
		 if (result.hasErrors()) {
		        return "signup";
		    }
		 if(userrepo.existsByEmail(user.getEmail())) {
			 model.addAttribute("error", "Email already registered");
			 return "signup";
			 
		 }

	    if (!user.getPassword().equals(user.getConfirmPwd())) {
	        model.addAttribute("error", "Passwords do not match");
	        return "signup";
	    }

	    user.setPassword(encoder.encode(user.getPassword()));

	    Roles role = rolerepo.findByRoleName("USER");
	    user.setRoles(role);
	    
	    userrepo.save(user);

	    model.addAttribute("success", "User registered successfully");
	    return "login";
	}


}
