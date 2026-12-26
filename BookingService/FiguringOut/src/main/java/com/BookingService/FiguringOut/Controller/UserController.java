package com.BookingService.FiguringOut.Controller;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.BookingService.FiguringOut.Service.UserService;
import com.BookingService.FiguringOut.UserModel.Model;

@RestController
@RequestMapping("/user")
public class UserController {

    @Autowired
    public UserService userService;

    public Model UserRegister(@RequestBody Model model) {
        return userService.UserRegister(model);
    }

    @GetMapping("/{id}")
    public Optional<Model> getUser(@PathVariable Long id) {
        return userService.getUser(id);
    }

}
