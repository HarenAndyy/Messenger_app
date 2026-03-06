package com.example.app.repository;

import com.example.app.entity.Contact;
import com.example.app.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ContactRepository extends JpaRepository<Contact, Long> {
    List<Contact> findByUser(User user);
    Optional<Contact> findByUserAndContactUser(User user, User contactUser);
    boolean existsByUserAndContactUser(User user, User contactUser);
}
