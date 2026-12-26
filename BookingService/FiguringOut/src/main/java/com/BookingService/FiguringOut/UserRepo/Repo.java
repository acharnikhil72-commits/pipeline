package com.BookingService.FiguringOut.UserRepo;

import org.springframework.stereotype.Repository;

import com.BookingService.FiguringOut.UserModel.Model;

import org.springframework.data.jpa.repository.JpaRepository;

@Repository
public interface Repo extends JpaRepository<Model, Long> {

}
