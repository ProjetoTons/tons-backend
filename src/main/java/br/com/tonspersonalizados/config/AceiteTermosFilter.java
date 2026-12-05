package br.com.tonspersonalizados.config;

import br.com.tonspersonalizados.service.usuarios.AceiteTermosService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.util.Map;

public class AceiteTermosFilter extends OncePerRequestFilter {

    private static final String STATUS_PATH = "/termos/status";
    private static final String ACEITE_PATH = "/termos/aceite";
    private static final String LOGIN_PATH = "/login";
    private static final String USUARIOS_PATH = "/usuarios";

    private final AceiteTermosService aceiteTermosService;
    private final ObjectMapper objectMapper;

    public AceiteTermosFilter(AceiteTermosService aceiteTermosService, ObjectMapper objectMapper) {
        this.aceiteTermosService = aceiteTermosService;
        this.objectMapper = objectMapper;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getServletPath();
        return ("GET".equals(request.getMethod()) && STATUS_PATH.equals(path))
                || ("POST".equals(request.getMethod()) && ACEITE_PATH.equals(path))
                || (LOGIN_PATH.equals(path) || path.startsWith(LOGIN_PATH + "/"))
                || ("POST".equals(request.getMethod()) && USUARIOS_PATH.equals(path));
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {
            filterChain.doFilter(request, response);
            return;
        }

        Object details = authentication.getDetails();
        if (!(details instanceof Long usuarioId)) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }

        if (!aceiteTermosService.aceitouVersaoAtual(usuarioId)) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.setCharacterEncoding("UTF-8");
            objectMapper.writeValue(response.getOutputStream(), Map.of(
                    "codigo", "TERMOS_NAO_ACEITOS",
                    "versaoAtual", aceiteTermosService.getVersaoAtual()));
            return;
        }

        filterChain.doFilter(request, response);
    }
}
