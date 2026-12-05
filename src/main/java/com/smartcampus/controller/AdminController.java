package com.smartcampus.controller;

import com.smartcampus.model.Event;
import com.smartcampus.model.Registration;
import com.smartcampus.repository.EventRepository;
import com.smartcampus.repository.RegistrationRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private EventRepository eventRepository;

    @Autowired
    private RegistrationRepository registrationRepository;

    @GetMapping("/dashboard")
    public String dashboard(Model model, 
                           @RequestParam(value = "search", required = false) String search,
                           @RequestParam(value = "dept", required = false) String dept,
                           @RequestParam(value = "type", required = false) String type) {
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
            events = eventRepository.findAllByOrderByEventDateAsc();
        }
        
        long totalEvents = eventRepository.count();
        long totalRegistrations = registrationRepository.count();

        model.addAttribute("events", events);
        model.addAttribute("totalEvents", totalEvents);
        model.addAttribute("totalRegistrations", totalRegistrations);
        model.addAttribute("search", search);
        model.addAttribute("dept", dept);
        model.addAttribute("type", type);
        return "admin/dashboard";
    }

    @GetMapping("/event/new")
    public String showEventForm(Model model) {
        model.addAttribute("event", new Event());
        return "admin/event-form";
    }

    @PostMapping("/event/save")
    public String saveEvent(@Valid @ModelAttribute("event") Event event, BindingResult result, Model model) {
        if (result.hasErrors()) {
            return "admin/event-form";
        }
        eventRepository.save(event);
        return "redirect:/admin/dashboard";
    }

    @GetMapping("/event/edit/{id}")
    public String editEvent(@PathVariable Long id, Model model) {
        Event event = eventRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Invalid event Id:" + id));
        model.addAttribute("event", event);
        return "admin/event-form";
    }

    @GetMapping("/event/delete/{id}")
    public String deleteEvent(@PathVariable Long id) {
        eventRepository.deleteById(id);
        return "redirect:/admin/dashboard";
    }

    @GetMapping("/registrations")
    public String viewAllRegistrations(Model model) {
        List<Registration> registrations = registrationRepository.findAllByOrderByRegistrationDateDesc();
        model.addAttribute("registrations", registrations);
        model.addAttribute("pageTitle", "All Registrations");
        return "admin/registrations";
    }

    @GetMapping("/event/{id}/registrations")
    public String viewEventRegistrations(@PathVariable Long id, Model model) {
        Event event = eventRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Invalid event Id:" + id));
        List<Registration> registrations = registrationRepository.findByEventId(id);
        model.addAttribute("registrations", registrations);
        model.addAttribute("pageTitle", "Registrations for " + event.getTitle());
        return "admin/registrations";
    }
}
