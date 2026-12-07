package com.campuscert.campuscert.repository;

import com.campuscert.campuscert.model.Event;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EventRepository extends JpaRepository<Event, Long> {

    List<Event> findAllByOrderByStartAtAsc();
    List<Event> findByStatusOrderByStartAtAsc(String status);

}