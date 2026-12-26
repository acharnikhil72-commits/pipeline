package com.BookingService.FiguringOut.Service;

import java.util.Optional;

import org.springframework.stereotype.Service;

import com.BookingService.FiguringOut.USERDTO.UserRequest;
import com.BookingService.FiguringOut.USERDTO.UserResponse;
import com.BookingService.FiguringOut.UserModel.Model;
import com.BookingService.FiguringOut.UserRepo.Repo;

@Service
public class UserService {

    private final Repo repo;

    public UserService(Repo repo) {
        this.repo = repo;
    }

    public UserResponse UserRegister(UserRequest request) {
        Model user = new Model();
        user.setUser_name(request.user_name());
        user.setUser_email(request.user_email());
        user.setUser_password(request.user_password());
        return toResponse(repo.save(user));
    }

    public Optional<UserResponse> getUser(Long id) {
        return repo.findById(id).map(this::toResponse);
    }

    private UserResponse toResponse(Model user) {
        return new UserResponse(user.getUser_id(), user.getUser_name(), user.getUser_email());
    }
}