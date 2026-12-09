package com.grc.platform.org;

import com.grc.platform.common.Roles;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/business-units")
public class BusinessUnitController {

    private final BusinessUnitService service;

    BusinessUnitController(BusinessUnitService service) {
        this.service = service;
    }

    @GetMapping
    public List<BusinessUnitDto.Response> list() {
        return service.list().stream().map(BusinessUnitDto.Response::of).toList();
    }

    @GetMapping("/{id}")
    public BusinessUnitDto.Response get(@PathVariable UUID id) {
        return BusinessUnitDto.Response.of(service.get(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('" + Roles.ADMIN + "')")
    public BusinessUnitDto.Response create(@Valid @RequestBody BusinessUnitDto.Request request) {
        return BusinessUnitDto.Response.of(service.create(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('" + Roles.ADMIN + "')")
    public BusinessUnitDto.Response update(@PathVariable UUID id, @Valid @RequestBody BusinessUnitDto.Request request) {
        return BusinessUnitDto.Response.of(service.update(id, request));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('" + Roles.ADMIN + "')")
    public void delete(@PathVariable UUID id) {
        service.delete(id);
    }
}
