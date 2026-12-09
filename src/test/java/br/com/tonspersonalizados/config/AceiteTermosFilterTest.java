package br.com.tonspersonalizados.config;

import br.com.tonspersonalizados.service.usuarios.AceiteTermosService;
import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AceiteTermosFilterTest {

    @Mock
    private AceiteTermosService aceiteTermosService;

    @AfterEach
    void limparContexto() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void deveBloquearRequisicaoAutenticadaSemAceiteAtual() throws Exception {
        AceiteTermosFilter filter = new AceiteTermosFilter(aceiteTermosService, new ObjectMapper());
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/pedidos");
        request.setServletPath("/pedidos");
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain chain = mock(FilterChain.class);
        autenticarUsuario(3L);
        when(aceiteTermosService.aceitouVersaoAtual(3L)).thenReturn(false);
        when(aceiteTermosService.getVersaoAtual()).thenReturn("2026-01");

        filter.doFilter(request, response, chain);

        assertEquals(403, response.getStatus());
        assertTrue(response.getContentAsString().contains("\"codigo\":\"TERMOS_NAO_ACEITOS\""));
        verify(chain, never()).doFilter(request, response);
    }

    @Test
    void deveLiberarRequisicaoAutenticadaComAceiteAtual() throws Exception {
        AceiteTermosFilter filter = new AceiteTermosFilter(aceiteTermosService, new ObjectMapper());
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/pedidos");
        request.setServletPath("/pedidos");
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain chain = mock(FilterChain.class);
        autenticarUsuario(3L);
        when(aceiteTermosService.aceitouVersaoAtual(3L)).thenReturn(true);

        filter.doFilter(request, response, chain);

        verify(chain).doFilter(request, response);
    }

    @Test
    void deveLiberarStatusParaUsuarioSemAceite() throws Exception {
        AceiteTermosFilter filter = new AceiteTermosFilter(aceiteTermosService, new ObjectMapper());
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/termos/status");
        request.setServletPath("/termos/status");
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain chain = mock(FilterChain.class);
        autenticarUsuario(3L);

        filter.doFilter(request, response, chain);

        verify(aceiteTermosService, never()).aceitouVersaoAtual(3L);
        verify(chain).doFilter(request, response);
    }

    @Test
    void deveLiberarCriacaoDeEmpresaSemAceite() throws Exception {
        verificarRotaLiberadaSemAceite("POST", "/empresas", 3L);
    }

    @Test
    void deveLiberarAssociacaoDeEmpresaAoProprioUsuarioSemAceite() throws Exception {
        verificarRotaLiberadaSemAceite("PUT", "/usuarios/3", 3L);
    }

    @Test
    void deveLiberarCadastroDeEnderecoDoProprioUsuarioSemAceite() throws Exception {
        verificarRotaLiberadaSemAceite("POST", "/usuarios/3/endereco", 3L);
    }

    @Test
    void deveBloquearCadastroDeEnderecoParaOutroUsuarioSemAceite() throws Exception {
        AceiteTermosFilter filter = new AceiteTermosFilter(aceiteTermosService, new ObjectMapper());
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/usuarios/4/endereco");
        request.setServletPath("/usuarios/4/endereco");
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain chain = mock(FilterChain.class);
        autenticarUsuario(3L);
        when(aceiteTermosService.aceitouVersaoAtual(3L)).thenReturn(false);
        when(aceiteTermosService.getVersaoAtual()).thenReturn("2026-01");

        filter.doFilter(request, response, chain);

        assertEquals(403, response.getStatus());
        verify(chain, never()).doFilter(request, response);
    }

    private void verificarRotaLiberadaSemAceite(String method, String path, Long usuarioId) throws Exception {
        AceiteTermosFilter filter = new AceiteTermosFilter(aceiteTermosService, new ObjectMapper());
        MockHttpServletRequest request = new MockHttpServletRequest(method, path);
        request.setServletPath(path);
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain chain = mock(FilterChain.class);
        autenticarUsuario(usuarioId);

        filter.doFilter(request, response, chain);

        verify(aceiteTermosService, never()).aceitouVersaoAtual(usuarioId);
        verify(chain).doFilter(request, response);
    }

    private void autenticarUsuario(Long usuarioId) {
        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken("usuario", null, List.of());
        authentication.setDetails(usuarioId);
        SecurityContextHolder.getContext().setAuthentication(authentication);
    }
}
