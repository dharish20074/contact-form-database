package com.example.contact_form;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ContactRepository extends JpaRepository<Contact, Long> {
    
    // Find all contacts
    List<Contact> findAll();
    
    // Find contacts by email
    List<Contact> findByEmail(String email);
    
    // Find contacts by name
    List<Contact> findByName(String name);
}