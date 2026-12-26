package com.BookingService.FiguringOut.Service;

import java.util.Optional;

import org.springframework.stereotype.Service;

import com.BookingService.FiguringOut.UserRepo.Repo;

import com.BookingService.FiguringOut.UserModel.Model;

@Service
public class UserService {

    public final Repo repo;

    public UserService(Repo repo) {
        this.repo = repo;
    }

    public Model UserRegister(Model model) {
        return repo.save(model);
    }

    public Optional<Model> getUser(Long id) {
        return repo.findById(id);
    }

}
