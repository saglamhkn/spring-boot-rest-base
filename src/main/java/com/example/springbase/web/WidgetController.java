package com.example.springbase.web;

import com.example.springbase.service.WidgetService;
import com.example.springbase.web.dto.WidgetRequest;
import com.example.springbase.web.dto.WidgetResponse;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/api/v1/widgets")
public class WidgetController {

    private final WidgetService service;

    public WidgetController(WidgetService service) {
        this.service = service;
    }

    @GetMapping
    public Page<WidgetResponse> list(
            @RequestParam(required = false) String search,
            Pageable pageable
    ) {
        return service.list(search, pageable).map(WidgetResponse::from);
    }

    @GetMapping("/{id}")
    public WidgetResponse get(@PathVariable Long id) {
        return WidgetResponse.from(service.get(id));
    }

    @PostMapping
    public ResponseEntity<WidgetResponse> create(
            @Valid @RequestBody WidgetRequest request,
            UriComponentsBuilder uriBuilder
    ) {
        var created = service.create(request);
        URI location = uriBuilder.path("/api/v1/widgets/{id}").buildAndExpand(created.getId()).toUri();
        return ResponseEntity.created(location).body(WidgetResponse.from(created));
    }

    @PutMapping("/{id}")
    public WidgetResponse update(@PathVariable Long id, @Valid @RequestBody WidgetRequest request) {
        return WidgetResponse.from(service.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
