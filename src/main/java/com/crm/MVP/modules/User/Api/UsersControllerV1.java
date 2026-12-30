package com.crm.MVP.modules.User.Api;

import com.crm.MVP.modules.User.Entity.User;
import com.crm.MVP.modules.User.Service.UserService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/v1/users")
public class UsersControllerV1 {

    public record UserRequest(
            @NotBlank @Size(max = 100) String name,
            @NotBlank @Email @Size(max = 255) String email,
            @NotBlank String role,
            @NotBlank String status,
            @Size(max = 100) String department,
            String joinDate) {}

    public record UserRecord(
            String id, String name, String email, String role, String status,
            String department, String joinDate, int dealsCount, BigDecimal revenueGenerated) {}

    public record StatusRequest(@NotBlank String status) {}

    public record Notifications(boolean email, boolean push, boolean weekly) {}

    public record Settings(
            String name, String email, String language, Notifications notifications,
            String timezone, String dateFormat) {}

    private final UserService service;

    public UsersControllerV1(UserService service) {
        this.service = service;
    }

    @GetMapping
    public List<UserRecord> findAll() {
        return service.findAll().stream().map(this::toRecord).toList();
    }

    @PostMapping
    public ResponseEntity<UserRecord> create(@Valid @RequestBody UserRequest request) {
        validateAdminFields(request.role(), request.status(), request.joinDate());
        User user = fromRequest(request);
        user.setDealsCount(0);
        user.setRevenueGenerated(BigDecimal.ZERO);
        if (user.getJoinDate() == null) {
            user.setJoinDate(LocalDate.now().toString());
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(toRecord(service.create(user)));
    }

    @PutMapping("/{id}")
    public UserRecord update(@PathVariable Long id, @Valid @RequestBody UserRequest request) {
        validateAdminFields(request.role(), request.status(), request.joinDate());
        User existing = service.findById(id);
        User user = fromRequest(request);
        user.setId(id);
        user.setDealsCount(existing.getDealsCount());
        user.setRevenueGenerated(existing.getRevenueGenerated());
        user.setIdioma(existing.getIdioma());
        user.setFusoHorario(existing.getFusoHorario());
        user.setFormatoDeData(existing.getFormatoDeData());
        user.setNotificacoesEmail(existing.isNotificacoesEmail());
        user.setAlertasWeb(existing.isAlertasWeb());
        user.setResumoSemanal(existing.isResumoSemanal());
        return toRecord(service.update(id, user));
    }

    @PatchMapping("/{id}/status")
    public Map<String, String> updateStatus(@PathVariable Long id, @Valid @RequestBody StatusRequest request) {
        if (!List.of("active", "inactive", "pending").contains(request.status())) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, "Status de usuário inválido.");
        }
        User user = service.findById(id);
        user.setStatus(request.status());
        service.update(id, user);
        return Map.of("id", "usr_" + id, "status", request.status());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/settings")
    public Settings getSettings(@PathVariable Long id) {
        return toSettings(service.findById(id));
    }

    @PutMapping("/{id}/settings")
    public Settings updateSettings(@PathVariable Long id, @Valid @RequestBody Settings settings) {
        validateSettings(settings);
        User user = service.findById(id);
        user.setNome(settings.name().trim());
        user.setEmail(settings.email().trim().toLowerCase());
        user.setIdioma(settings.language());
        user.setFusoHorario(settings.timezone());
        user.setFormatoDeData(settings.dateFormat());
        user.setNotificacoesEmail(settings.notifications().email());
        user.setAlertasWeb(settings.notifications().push());
        user.setResumoSemanal(settings.notifications().weekly());
        return toSettings(service.update(id, user));
    }

    private User fromRequest(UserRequest request) {
        User user = new User();
        user.setNome(request.name().trim());
        user.setEmail(request.email().trim().toLowerCase());
        user.setRole(request.role());
        user.setStatus(request.status());
        user.setDepartment(request.department());
        user.setJoinDate(request.joinDate());
        user.setAdmin("admin".equals(request.role()));
        if (user.getIdioma() == null) user.setIdioma("pt-BR");
        if (user.getFusoHorario() == null) user.setFusoHorario("America/Sao_Paulo");
        if (user.getFormatoDeData() == null) user.setFormatoDeData("DD/MM/YYYY");
        return user;
    }

    private void validateAdminFields(String role, String status, String joinDate) {
        if (!List.of("admin", "manager", "agent").contains(role)) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, "Cargo inválido.");
        }
        if (!List.of("active", "inactive", "pending").contains(status)) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, "Status de usuário inválido.");
        }
        if (joinDate != null) {
            try {
                LocalDate.parse(joinDate);
            } catch (Exception exception) {
                throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, "Data de entrada inválida.");
            }
        }
    }

    private void validateSettings(Settings settings) {
        if (!List.of("pt-BR", "en", "es").contains(settings.language())) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, "Idioma inválido.");
        }
        if (!List.of("DD/MM/YYYY", "MM/DD/YYYY", "YYYY-MM-DD").contains(settings.dateFormat())) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, "Formato de data inválido.");
        }
    }

    private UserRecord toRecord(User user) {
        String role = user.getRole();
        if (role == null) role = user.isAdmin() ? "admin" : "agent";
        String status = user.getStatus();
        if (status == null) status = "active";
        BigDecimal revenue = user.getRevenueGenerated();
        return new UserRecord(
                "usr_" + user.getId(),
                user.getNome(),
                user.getEmail(),
                role,
                status,
                user.getDepartment(),
                user.getJoinDate(),
                user.getDealsCount(),
                revenue == null ? BigDecimal.ZERO : revenue);
    }

    private Settings toSettings(User user) {
        return new Settings(
                user.getNome(),
                user.getEmail(),
                user.getIdioma() == null ? "pt-BR" : user.getIdioma(),
                new Notifications(
                        user.isNotificacoesEmail(),
                        user.isAlertasWeb(),
                        user.isResumoSemanal()),
                user.getFusoHorario() == null ? "America/Sao_Paulo" : user.getFusoHorario(),
                user.getFormatoDeData() == null ? "DD/MM/YYYY" : user.getFormatoDeData());
    }
}
