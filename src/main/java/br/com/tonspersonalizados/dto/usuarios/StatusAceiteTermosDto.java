package br.com.tonspersonalizados.dto.usuarios;

import java.time.LocalDateTime;

public record StatusAceiteTermosDto(
        boolean aceito,
        String versaoAtual,
        LocalDateTime aceitoEm
) {
}
