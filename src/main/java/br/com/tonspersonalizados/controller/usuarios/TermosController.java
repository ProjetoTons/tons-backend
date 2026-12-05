package br.com.tonspersonalizados.controller.usuarios;

import br.com.tonspersonalizados.dto.usuarios.StatusAceiteTermosDto;
import br.com.tonspersonalizados.service.usuarios.AceiteTermosService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/termos")
@SecurityRequirement(name = "Bearer")
public class TermosController {

    private final AceiteTermosService aceiteTermosService;

    public TermosController(AceiteTermosService aceiteTermosService) {
        this.aceiteTermosService = aceiteTermosService;
    }

    @GetMapping("/status")
    public ResponseEntity<StatusAceiteTermosDto> consultarStatus() {
        return ResponseEntity.ok(aceiteTermosService.consultarStatus(usuarioAutenticadoId()));
    }

    @PostMapping("/aceite")
    public ResponseEntity<StatusAceiteTermosDto> aceitarTermos() {
        return ResponseEntity.ok(aceiteTermosService.aceitarTermos(usuarioAutenticadoId()));
    }

    private Long usuarioAutenticadoId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Object details = authentication.getDetails();
        if (details instanceof Long usuarioId) {
            return usuarioId;
        }
        throw new IllegalStateException("A autenticação não contém o ID do usuário.");
    }
}
