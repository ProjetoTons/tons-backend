package br.com.tonspersonalizados.service.usuarios;

import br.com.tonspersonalizados.dto.usuarios.StatusAceiteTermosDto;
import br.com.tonspersonalizados.entity.usuarios.Usuario;
import br.com.tonspersonalizados.exception.usuarios.UsuarioNaoEncontradoException;
import br.com.tonspersonalizados.repository.usuarios.UsuarioRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class AceiteTermosService {

    private final UsuarioRepository usuarioRepository;
    private final String versaoAtual;

    public AceiteTermosService(
            UsuarioRepository usuarioRepository,
            @Value("${termos.versao-atual:1}") String versaoAtual) {
        this.usuarioRepository = usuarioRepository;
        this.versaoAtual = versaoAtual;
    }

    public boolean aceitouVersaoAtual(Long usuarioId) {
        return usuarioRepository.existsByIdAndVersaoTermosAceitaAndTermosAceitosEmIsNotNull(
                usuarioId, versaoAtual);
    }

    public String getVersaoAtual() {
        return versaoAtual;
    }

    public StatusAceiteTermosDto consultarStatus(Long usuarioId) {
        Usuario usuario = buscarUsuario(usuarioId);
        boolean aceito = versaoAtual.equals(usuario.getVersaoTermosAceita())
                && usuario.getTermosAceitosEm() != null;

        return new StatusAceiteTermosDto(
                aceito,
                versaoAtual,
                aceito ? usuario.getTermosAceitosEm() : null);
    }

    @Transactional
    public StatusAceiteTermosDto aceitarTermos(Long usuarioId) {
        Usuario usuario = buscarUsuario(usuarioId);
        LocalDateTime aceitoEm = LocalDateTime.now();
        usuario.setVersaoTermosAceita(versaoAtual);
        usuario.setTermosAceitosEm(aceitoEm);
        usuarioRepository.save(usuario);

        return new StatusAceiteTermosDto(true, versaoAtual, aceitoEm);
    }

    private Usuario buscarUsuario(Long usuarioId) {
        return usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new UsuarioNaoEncontradoException("Usuário não encontrado."));
    }
}
