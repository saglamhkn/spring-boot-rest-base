package com.example.springbase.service;

import com.example.springbase.domain.Widget;
import com.example.springbase.repository.WidgetRepository;
import com.example.springbase.web.dto.WidgetRequest;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class WidgetService {

    private static final String CACHE = "widgets";

    private final WidgetRepository repository;

    public WidgetService(WidgetRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public Page<Widget> list(String search, Pageable pageable) {
        if (search == null || search.isBlank()) {
            return repository.findAll(pageable);
        }
        return repository.findByNameContainingIgnoreCase(search, pageable);
    }

    @Cacheable(value = CACHE, key = "#id")
    @Transactional(readOnly = true)
    public Widget get(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new WidgetNotFoundException(id));
    }

    public Widget create(WidgetRequest request) {
        Widget w = new Widget();
        w.setName(request.name());
        w.setDescription(request.description());
        return repository.save(w);
    }

    @CacheEvict(value = CACHE, key = "#id")
    public Widget update(Long id, WidgetRequest request) {
        Widget w = repository.findById(id)
                .orElseThrow(() -> new WidgetNotFoundException(id));
        w.setName(request.name());
        w.setDescription(request.description());
        return repository.save(w);
    }

    @CacheEvict(value = CACHE, key = "#id")
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new WidgetNotFoundException(id);
        }
        repository.deleteById(id);
    }

    public static class WidgetNotFoundException extends RuntimeException {
        public WidgetNotFoundException(Long id) {
            super("Widget not found: " + id);
        }
    }
}
