package com.example.springbase.repository;

import com.example.springbase.domain.Widget;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface WidgetRepository extends JpaRepository<Widget, Long> {
    Page<Widget> findByNameContainingIgnoreCase(String name, Pageable pageable);
}
