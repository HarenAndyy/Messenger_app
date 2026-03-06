package com.example.app.service;

import com.example.app.dto.ContactRequest;
import com.example.app.dto.ContactResponse;
import com.example.app.entity.Contact;
import com.example.app.entity.User;
import com.example.app.repository.ContactRepository;
import com.example.app.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ContactService {

    @Autowired
    private ContactRepository contactRepository;

    @Autowired
    private UserRepository userRepository;

    private User getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    public ContactResponse addContact(ContactRequest request) {
        User currentUser = getCurrentUser();

        User contactUser = userRepository.findById(request.getContactUserId())
                .orElseThrow(() -> new RuntimeException("Contact user not found"));

        if (contactRepository.existsByUserAndContactUser(currentUser, contactUser)) {
            throw new RuntimeException("Contact already exists");
        }

        Contact contact = new Contact();
        contact.setUser(currentUser);
        contact.setContactUser(contactUser);
        contact.setNickname(request.getNickname());

        contact = contactRepository.save(contact);

        return new ContactResponse(
                contact.getId(),
                contactUser.getId(),
                contactUser.getName(),
                contactUser.getEmail(),
                contact.getNickname(),
                contact.getCreatedAt()
        );
    }

    public List<ContactResponse> getMyContacts() {
        User currentUser = getCurrentUser();
        List<Contact> contacts = contactRepository.findByUser(currentUser);

        return contacts.stream()
                .map(contact -> new ContactResponse(
                        contact.getId(),
                        contact.getContactUser().getId(),
                        contact.getContactUser().getName(),
                        contact.getContactUser().getEmail(),
                        contact.getNickname(),
                        contact.getCreatedAt()
                ))
                .collect(Collectors.toList());
    }

    public void deleteContact(Long contactId) {
        User currentUser = getCurrentUser();
        Contact contact = contactRepository.findById(contactId)
                .orElseThrow(() -> new RuntimeException("Contact not found"));

        if (!contact.getUser().getId().equals(currentUser.getId())) {
            throw new RuntimeException("Unauthorized");
        }

        contactRepository.delete(contact);
    }
}
