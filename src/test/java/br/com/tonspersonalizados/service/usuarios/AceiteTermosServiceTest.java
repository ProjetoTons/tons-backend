package br.com.tonspersonalizados.service.usuarios;

import br.com.tonspersonalizados.dto.usuarios.StatusAceiteTermosDto;
import br.com.tonspersonalizados.entity.usuarios.Usuario;
import br.com.tonspersonalizados.repository.usuarios.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AceiteTermosServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    private AceiteTermosService service;

    @Test
    void deveRegistrarVersaoEDataDoAceite() {
        Usuario usuario = new Usuario();
        when(usuarioRepository.findById(3L)).thenReturn(Optional.of(usuario));
        when(usuarioRepository.save(usuario)).thenReturn(usuario);

        StatusAceiteTermosDto status = service.aceitarTermos(3L);

        assertTrue(status.aceito());
        assertEquals("2026-01", status.versaoAtual());
        assertNotNull(status.aceitoEm());
        assertEquals("2026-01", usuario.getVersaoTermosAceita());
        assertEquals(status.aceitoEm(), usuario.getTermosAceitosEm());
        verify(usuarioRepository).save(usuario);
    }

    @Test
    void deveConsiderarAceiteDeVersaoAnteriorComoPendente() {
        Usuario usuario = new Usuario();
        usuario.setVersaoTermosAceita("2025-01");
        when(usuarioRepository.findById(3L)).thenReturn(Optional.of(usuario));

        StatusAceiteTermosDto status = service.consultarStatus(3L);

        assertFalse(status.aceito());
        assertEquals("2026-01", status.versaoAtual());
    }

    @BeforeEach
    void criarService() {
        service = new AceiteTermosService(usuarioRepository, "2026-01");
    }
}
