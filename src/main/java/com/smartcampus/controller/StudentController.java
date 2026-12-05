package com.smartcampus.controller;

import com.smartcampus.model.AppUser;
import com.smartcampus.model.Event;
import com.smartcampus.model.Registration;
import com.smartcampus.repository.EventRepository;
import com.smartcampus.repository.RegistrationRepository;
import com.smartcampus.repository.UserRepository;
import com.smartcampus.service.EmailService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

@Controller
public class StudentController {

    @Autowired
    private EventRepository eventRepository;

    @Autowired
    private RegistrationRepository registrationRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EmailService emailService;

    @GetMapping("/")
    public String viewUpcomingEvents(Model model, 
                                    @RequestParam(required = false) String search,
                                    @RequestParam(required = false) String dept,
                                    @RequestParam(required = false) String type) {
        List<Event> events;
        
        if (search != null && !search.isEmpty()) {
            events = eventRepository.findByTitleContainingIgnoreCaseOrDepartmentContainingIgnoreCaseOrEventTypeContainingIgnoreCase(search, search, search);
        } else if (dept != null && !dept.isEmpty() && type != null && !type.isEmpty()) {
            events = eventRepository.findByDepartmentAndEventType(dept, type);
        } else if (dept != null && !dept.isEmpty()) {
            events = eventRepository.findByDepartment(dept);
        } else if (type != null && !type.isEmpty()) {
            events = eventRepository.findByEventType(type);
        } else {
            events = eventRepository.findByEventDateGreaterThanEqualOrderByEventDateAsc(LocalDate.now());
        }
        
        model.addAttribute("events", events);
        model.addAttribute("search", search);
        model.addAttribute("dept", dept);
        model.addAttribute("type", type);
        return "student/events";
    }

    @GetMapping("/my-registrations")
    public String viewMyRegistrations(Model model, Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return "redirect:/login";
        }
        
        String userEmail = authentication.getName();
        List<Registration> registrations = registrationRepository.findByStudentEmailOrderByRegistrationDateDesc(userEmail);
        
        model.addAttribute("registrations", registrations);
        return "student/my-registrations";
    }

    @PostMapping("/api/register")
    @ResponseBody
    public ResponseEntity<?> registerForEvent(@RequestBody Registration registrationRequest, Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return ResponseEntity.status(401).body("Please login to register for events.");
        }

        String userEmail = authentication.getName();
        AppUser user = userRepository.findByEmail(userEmail).orElse(null);

        if (user == null) {
            return ResponseEntity.badRequest().body("User not found.");
        }

        if (registrationRequest.getEvent() == null || registrationRequest.getEvent().getId() == null) {
            return ResponseEntity.badRequest().body("Event is required");
        }

        Optional<Event> eventOpt = eventRepository.findById(registrationRequest.getEvent().getId());
        if (eventOpt.isPresent()) {
            Event event = eventOpt.get();
            
            // Check if already registered
            if (registrationRepository.existsByStudentEmailAndEventId(user.getEmail(), event.getId())) {
                String formattedDate = event.getEventDate() != null ? event.getEventDate().format(DateTimeFormatter.ofPattern("MMM dd, yyyy")) : "TBD";
                boolean emailSent = emailService.sendRegistrationConfirmation(
                    user.getEmail(),
                    user.getName(),
                    event.getTitle(),
                    formattedDate
                );
                if (emailSent) {
                    return ResponseEntity.ok("You are already registered. Confirmation email sent again.");
                }
                return ResponseEntity.ok("You are already registered, but the confirmation email could not be sent. Check the app's SMTP settings.");
            }

            Registration registration = new Registration();
            registration.setStudentName(user.getName());
            registration.setStudentEmail(user.getEmail());
            registration.setEvent(event);
            
            registrationRepository.save(registration);
            
            // Send the student confirmation and report whether SMTP accepted it.
            String formattedDate = event.getEventDate() != null ? event.getEventDate().format(DateTimeFormatter.ofPattern("MMM dd, yyyy")) : "TBD";
            boolean emailSent = emailService.sendRegistrationConfirmation(
                user.getEmail(),
                user.getName(),
                event.getTitle(),
                formattedDate
            );

            if (emailSent) {
                return ResponseEntity.ok("Registration successful! Confirmation email sent.");
            }
            return ResponseEntity.ok("Registration saved, but the confirmation email could not be sent. Check the app's SMTP settings.");
        } else {
            return ResponseEntity.badRequest().body("Event not found");
        }
    }
}
