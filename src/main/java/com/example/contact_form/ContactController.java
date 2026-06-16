package com.example.contact_form;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@RestController
@CrossOrigin(origins = "http://localhost:8080")
public class ContactController {
    
    @Autowired
    private ContactRepository contactRepository;
    
    // SAVE contact
    @PostMapping("/contact")
    public ApiResponse saveContact(@RequestBody Contact contact) {
        try {
            // Validate
            if (contact.getName() == null || contact.getName().trim().isEmpty()) {
                return new ApiResponse(false, "Name is required", 400);
            }
            if (contact.getEmail() == null || contact.getEmail().trim().isEmpty()) {
                return new ApiResponse(false, "Email is required", 400);
            }
            if (contact.getMessage() == null || contact.getMessage().trim().isEmpty()) {
                return new ApiResponse(false, "Message is required", 400);
            }
            
            // Set timestamp
            if (contact.getSubmittedAt() == null) {
                contact.setSubmittedAt(LocalDateTime.now());
            }
            
            // Save to database
            Contact savedContact = contactRepository.save(contact);
            
            // Log
            logContactSubmission(savedContact);
            
            return new ApiResponse(true, "Contact saved! ID: " + savedContact.getId(), 200, savedContact);
        } catch (Exception e) {
            return new ApiResponse(false, "Error: " + e.getMessage(), 500);
        }
    }
    
    // GET all contacts
    @GetMapping("/contacts")
    public ApiResponse getAllContacts() {
        try {
            List<Contact> contacts = contactRepository.findAll();
            return new ApiResponse(true, "Retrieved " + contacts.size() + " contact(s)", 200, contacts);
        } catch (Exception e) {
            return new ApiResponse(false, "Error: " + e.getMessage(), 500);
        }
    }
    
    // GET contact by ID
    @GetMapping("/contacts/{id}")
    public ApiResponse getContactById(@PathVariable Long id) {
        try {
            Optional<Contact> contact = contactRepository.findById(id);
            if (contact.isPresent()) {
                return new ApiResponse(true, "Contact found", 200, contact.get());
            } else {
                return new ApiResponse(false, "Contact not found", 404);
            }
        } catch (Exception e) {
            return new ApiResponse(false, "Error: " + e.getMessage(), 500);
        }
    }
    
    // GET contacts by email
    @GetMapping("/contacts/search/email/{email}")
    public ApiResponse getContactsByEmail(@PathVariable String email) {
        try {
            List<Contact> contacts = contactRepository.findByEmail(email);
            return new ApiResponse(true, "Found " + contacts.size() + " contact(s)", 200, contacts);
        } catch (Exception e) {
            return new ApiResponse(false, "Error: " + e.getMessage(), 500);
        }
    }
    
    // DELETE contact
    @DeleteMapping("/contacts/{id}")
    public ApiResponse deleteContact(@PathVariable Long id) {
        try {
            if (contactRepository.existsById(id)) {
                contactRepository.deleteById(id);
                return new ApiResponse(true, "Contact deleted", 200);
            } else {
                return new ApiResponse(false, "Contact not found", 404);
            }
        } catch (Exception e) {
            return new ApiResponse(false, "Error: " + e.getMessage(), 500);
        }
    }
    
    // HEALTH check
    @GetMapping("/health")
    public ApiResponse health() {
        return new ApiResponse(true, "Application is running ✓", 200);
    }
    
    private void logContactSubmission(Contact contact) {
        System.out.println("\n" + "=".repeat(70));
        System.out.println("📧 NEW CONTACT SUBMISSION - ID: " + contact.getId());
        System.out.println("=".repeat(70));
        System.out.println("📝 Name      : " + contact.getName());
        System.out.println("✉️  Email     : " + contact.getEmail());
        System.out.println("💬 Message   : " + contact.getMessage());
        System.out.println("⏰ Timestamp  : " + contact.getSubmittedAt());
        System.out.println("✅ Status    : Saved to database");
        System.out.println("=".repeat(70) + "\n");
    }
}

class ApiResponse {
    private boolean success;
    private String message;
    private int statusCode;
    private Object data;
    
    public ApiResponse(boolean success, String message, int statusCode) {
        this.success = success;
        this.message = message;
        this.statusCode = statusCode;
    }
    
    public ApiResponse(boolean success, String message, int statusCode, Object data) {
        this.success = success;
        this.message = message;
        this.statusCode = statusCode;
        this.data = data;
    }
    
    public boolean isSuccess() { return success; }
    public String getMessage() { return message; }
    public int getStatusCode() { return statusCode; }
    public Object getData() { return data; }
}