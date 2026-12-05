package com.smartcampus.repository;

import com.smartcampus.model.Event;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface EventRepository extends JpaRepository<Event, Long> {
    List<Event> findAllByOrderByEventDateAsc();
    List<Event> findByEventDateGreaterThanEqualOrderByEventDateAsc(LocalDate date);
    
    // Search by title, department or type
    List<Event> findByTitleContainingIgnoreCaseOrDepartmentContainingIgnoreCaseOrEventTypeContainingIgnoreCase(String title, String department, String type);
    
    List<Event> findByDepartmentAndEventType(String department, String eventType);
    List<Event> findByDepartment(String department);
    List<Event> findByEventType(String eventType);
}
