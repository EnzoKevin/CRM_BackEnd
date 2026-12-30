package com.crm.MVP.modules.Business.Api;

import com.crm.MVP.modules.Business.Entity.Business;
import com.crm.MVP.modules.Business.Service.BusinessService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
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
@RequestMapping("/api/v1/deals")
public class DealsControllerV1 {

    public record DealRequest(
            @NotBlank @Size(max = 150) String title,
            @NotBlank @Size(max = 150) String contact,
            @NotBlank @Size(max = 150) String company,
            @DecimalMin("0") BigDecimal value,
            @NotBlank String stage,
            @Min(0) @Max(100) Integer probability,
            @NotBlank String closeDate,
            String owner) {}

    public record DealResponse(
            String id, String title, String contact, String company, BigDecimal value,
            String stage, Integer probability, String closeDate, String owner) {}

    private static final List<String> STAGES = List.of(
            "prospecting", "qualification", "proposal", "negotiation", "closed_won", "closed_lost");

    private final BusinessService service;

    public DealsControllerV1(BusinessService service) {
        this.service = service;
    }

    @GetMapping
    public List<DealResponse> findAll() {
        return service.findAll().stream().map(this::toResponse).toList();
    }

    @PostMapping
    public ResponseEntity<DealResponse> create(@Valid @RequestBody DealRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(service.create(fromRequest(request))));
    }

    @PutMapping("/{id}")
    public DealResponse update(@PathVariable Long id, @Valid @RequestBody DealRequest request) {
        return toResponse(service.update(id, fromRequest(request)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    private Business fromRequest(DealRequest request) {
        if (!STAGES.contains(request.stage())) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, "Estágio de negócio inválido.");
        }
        try {
            LocalDate.parse(request.closeDate());
        } catch (Exception exception) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, "Data de fechamento inválida.");
        }
        if (request.value() == null || request.value().signum() < 0) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, "O valor não pode ser negativo.");
        }
        int probability = request.probability() == null ? 0 : request.probability();
        if ("closed_won".equals(request.stage())) {
            probability = 100;
        } else if ("closed_lost".equals(request.stage())) {
            probability = 0;
        }
        Business business = new Business();
        business.setTitulo(request.title().trim());
        business.setContact(request.contact().trim());
        business.setNomeEmpresa(request.company().trim());
        business.setValorContrato(request.value());
        business.setEstagioDeNegociacao(request.stage());
        business.setProbability(probability);
        business.setCloseDate(request.closeDate());
        business.setData(request.closeDate());
        business.setOwner(request.owner() == null ? "Admin Sistema" : request.owner().trim());
        return business;
    }

    private DealResponse toResponse(Business business) {
        return new DealResponse(
                "deal_" + business.getId(),
                business.getTitulo(),
                business.getContact(),
                business.getNomeEmpresa(),
                business.getValorContrato(),
                business.getEstagioDeNegociacao(),
                business.getProbability(),
                business.getCloseDate() == null ? business.getData() : business.getCloseDate(),
                business.getOwner());
    }
}
