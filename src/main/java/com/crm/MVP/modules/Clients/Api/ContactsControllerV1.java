package com.crm.MVP.modules.Clients.Api;

import com.crm.MVP.modules.Clients.DTO.ClientsRequestDTO;
import com.crm.MVP.modules.Clients.Entity.Contacts;
import com.crm.MVP.modules.Clients.Services.ClientsServices;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/v1/contacts")
public class ContactsControllerV1 {

    public record ContactRequest(
            @NotBlank @Size(max = 100) String name,
            @NotBlank @Email @Size(max = 255) String email,
            @NotBlank @Size(max = 100) String phone,
            @NotBlank @Size(max = 150) String company,
            @NotBlank String status,
            @DecimalMin("0") BigDecimal value,
            String lastContact,
            String assignedTo) {}

    public record ContactResponse(
            String id, String name, String email, String phone, String company,
            String status, BigDecimal value, String lastContact, String assignedTo) {}

    private final ClientsServices service;

    public ContactsControllerV1(ClientsServices service) {
        this.service = service;
    }

    @GetMapping
    public List<ContactResponse> findAll() {
        return service.findAll().stream().map(this::toResponse).toList();
    }

    @PostMapping
    public ResponseEntity<ContactResponse> create(@Valid @RequestBody ContactRequest request) {
        Contacts contact = fromRequest(request);
        Contacts saved = service.create(contact);
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(saved));
    }

    @PutMapping("/{id}")
    public ContactResponse update(@PathVariable Long id, @Valid @RequestBody ContactRequest request) {
        Contacts contact = fromRequest(request);
        return toResponse(service.update(id, contact));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    private Contacts fromRequest(ContactRequest request) {
        String status = request.status();
        if (status == null || !List.of("lead", "prospect", "customer", "inactive").contains(status)) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, "Status de contato inválido.");
        }
        if (request.value() != null && request.value().signum() < 0) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, "O valor não pode ser negativo.");
        }
        if (request.lastContact() != null) {
            try {
                LocalDate.parse(request.lastContact());
            } catch (Exception exception) {
                throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, "Data inválida.");
            }
        }
        Contacts contact = new Contacts();
        contact.setNome(request.name().trim());
        contact.setEmail(request.email().trim().toLowerCase());
        contact.setTelefone(request.phone().trim());
        contact.setEmpresa(request.company().trim());
        contact.setStatus(status);
        contact.setData(request.lastContact() == null ? LocalDate.now().toString() : request.lastContact());
        contact.setValue(request.value() == null ? "0" : request.value().toPlainString());
        contact.setResponsible(request.assignedTo());
        return contact;
    }

    private ContactResponse toResponse(Contacts contact) {
        BigDecimal value;
        try {
            value = contact.getValue() == null ? BigDecimal.ZERO : new BigDecimal(contact.getValue());
        } catch (NumberFormatException exception) {
            value = BigDecimal.ZERO;
        }
        return new ContactResponse(
                "con_" + contact.getId(),
                contact.getNome(),
                contact.getEmail(),
                contact.getTelefone(),
                contact.getEmpresa(),
                contact.getStatus(),
                value,
                contact.getData(),
                contact.getResponsible());
    }
}
