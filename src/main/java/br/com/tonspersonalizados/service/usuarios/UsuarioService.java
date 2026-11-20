package br.com.tonspersonalizados.service.usuarios;


import java.time.LocalDateTime;
import java.util.List;

import br.com.tonspersonalizados.dto.usuarios.*;
import br.com.tonspersonalizados.entity.AcaoLog;
import br.com.tonspersonalizados.service.LogSistemaService;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import br.com.tonspersonalizados.entity.usuarios.Acesso;
import br.com.tonspersonalizados.entity.usuarios.Empresa;
import br.com.tonspersonalizados.entity.usuarios.Endereco;
import br.com.tonspersonalizados.entity.usuarios.Login;
import br.com.tonspersonalizados.entity.usuarios.Usuario;
import br.com.tonspersonalizados.exception.usuarios.EmailJaExisteException;
import br.com.tonspersonalizados.exception.usuarios.EnderecoNaoEncontradoException;
import br.com.tonspersonalizados.exception.usuarios.UsuarioNaoEncontradoException;
import br.com.tonspersonalizados.repository.usuarios.EnderecoRepository;
import br.com.tonspersonalizados.repository.usuarios.UsuarioRepository;
import br.com.tonspersonalizados.service.notificacoes.WhatsAppService;
import org.springframework.web.server.ResponseStatusException;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final EnderecoRepository enderecoRepository;
    private final AcessoService acessoService;
    private final EmpresaService empresaService;
    private final PasswordEncoder passwordEncoder;
    private final WhatsAppService whatsAppService;
    private final CloudinaryService cloudinaryService;
    private final LogSistemaService logSistemaService;

    @Value("${tons.cnpj}")
    private String cnpjTons;


    public UsuarioService(
            AcessoService acessoService, EmpresaService empresaService,
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            EnderecoRepository enderecoRepository,
            WhatsAppService whatsAppService,
            CloudinaryService cloudinaryService,
            @Lazy LogSistemaService logSistemaService) {
        this.acessoService = acessoService;
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.empresaService = empresaService;
        this.enderecoRepository = enderecoRepository;
        this.whatsAppService = whatsAppService;
        this.cloudinaryService = cloudinaryService;
        this.logSistemaService = logSistemaService;

    }

    @CacheEvict(cacheNames = "clientes", allEntries = true)
    public void cadastrar(UsuarioRequestDto usuarioDto) {

        Usuario usuario = new Usuario();
        usuario.setFuncionario(false);
        usuario.setNome(usuarioDto.getNome());
        usuario.setCpf(usuarioDto.getCpf());
        usuario.setTelefone(usuarioDto.getTelefone());

        Login login = new Login();
        login.setEmail(usuarioDto.getEmail());
        login.setSenhaHash(passwordEncoder.encode(usuarioDto.getSenha()));
        login.setUsuario(usuario);
        usuario.setLogin(login);

        // cadastro de endereço é feito posteriormente(endpoints abaixo)

        if (usuarioDto.getEmpresaId() != null) {

            Empresa empresa = empresaService.buscarPorId(usuarioDto.getEmpresaId());
            usuario.setEmpresa(empresa);
        }

        if (buscarPorEmail(usuario.getLogin().getEmail()) != null) {
            throw new EmailJaExisteException("Email já cadastrado!");
        }

        try {
            usuarioRepository.save(usuario);
        }
        catch (DataIntegrityViolationException e){
            String mensagem = e.getMessage() != null ? e.getMessage().toLowerCase() : "";
            if (mensagem.contains("cpf")) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "CPF já cadastrado no sistema.");
            } else if (mensagem.contains("email")) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "E-mail já cadastrado no sistema.");
            }
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Dados inválidos. Verifique as informações e tente novamente.");
        }

        try {
            whatsAppService.enviarTemplate("55" + usuario.getTelefone(), "confirmacao_cadastro", usuario.getNome());
        } catch (Exception e) {
            // Não impede o cadastro se o WhatsApp falhar
        }

        logSistemaService.registrar(
                usuario.getId(), AcaoLog.CRIAR, "Usuario",
                usuario.getId(), "Novo usuário criado",
                null, UsuarioLogDto.from(usuario));
    }

    @CacheEvict(cacheNames = "funcionarios", allEntries = true)
    public void cadastrarFuncionario(FuncionarioRequestDto funcionarioDto) {
        Usuario funcionario = new Usuario();
        funcionario.setFuncionario(true);
        funcionario.setNome(funcionarioDto.getNome());
        funcionario.setFotoUrl(funcionarioDto.getFotoUrl());
        funcionario.setTelefone(funcionarioDto.getTelefone());
        funcionario.setDataNascimento(funcionarioDto.getDataNascimento());

        Login login = new Login();
        login.setEmail(funcionarioDto.getEmail());
        login.setSenhaHash(passwordEncoder.encode(funcionarioDto.getSenha()));
        login.setUsuario(funcionario);
        funcionario.setLogin(login);

        //assim sempre o funcionario estará vinculado a tons.
        Empresa empresa = empresaService.buscarPorCnpj(cnpjTons);
        funcionario.setEmpresa(empresa);

        // Adicionar acessos
        List<Acesso> acessos = acessoService.listarAcessosById(funcionarioDto.getAcessos());
        funcionario.setAcessos(acessos);

        usuarioRepository.save(funcionario);

        logSistemaService.registrar(
                funcionario.getId(), AcaoLog.CRIAR, "Funcionario",
                funcionario.getId(), "Novo funcionário criado",
                null, UsuarioLogDto.from(funcionario));
    }

    public Usuario buscarPorEmail(String email) {
        return usuarioRepository
                .findByLoginEmail(email)
                .orElse(null);
    }

    public Usuario buscarPorId(Long id) {
        return usuarioRepository
                .findById(id)
                .orElseThrow(() -> new UsuarioNaoEncontradoException("Usuário não encontrado"));
    }

    @Cacheable(cacheNames = "usuarioPerfil", key = "#id")
    public UsuarioResponseDto buscarPorIdDto(Long id) {
        Usuario usuario = usuarioRepository
                .findById(id)
                .orElseThrow(() -> new UsuarioNaoEncontradoException("Usuário não encontrado"));

        UsuarioResponseDto dto = new UsuarioResponseDto();
        dto.setCpf(usuario.getCpf());
        dto.setNome(usuario.getNome());
        dto.setTelefone(usuario.getTelefone());
        dto.setDataNascimento(usuario.getDataNascimento());
        dto.setEmail(usuario.getLogin().getEmail());
        dto.setEmpresa(usuario.getEmpresa());
        dto.setEndereco(usuario.getEndereco());

        return dto;
    }

    public UsuarioResponseDto buscarPorCpf(String cpf) {
        Usuario usuario = usuarioRepository
                .findByCpfAndIsFuncionarioIsFalseAndDataDeDeletadoIsNull(cpf)
                .orElseThrow(() -> new UsuarioNaoEncontradoException("Usuário não encontrado"));

        UsuarioResponseDto dto = new UsuarioResponseDto();
        dto.setCpf(usuario.getCpf());
        dto.setNome(usuario.getNome());
        dto.setTelefone(usuario.getTelefone());
        dto.setDataNascimento(usuario.getDataNascimento());
        dto.setEmail(usuario.getLogin().getEmail());
        dto.setEmpresa(usuario.getEmpresa());
        dto.setEndereco(usuario.getEndereco());

        return dto;
    }

    @Cacheable(cacheNames = "funcionarios", key = "'todos'")
    public List<FuncionarioResponseDto> listarFuncionarios() {

        return usuarioRepository.findAllByIsFuncionarioIsTrueAndDataDeDeletadoIsNull()
                .stream()
                .map((funcionario) -> {
                    FuncionarioResponseDto dto = new FuncionarioResponseDto();
                    dto.setId(funcionario.getId());
                    dto.setNome(funcionario.getNome());
                    if (funcionario.getLogin() != null) {
                        dto.setEmail(funcionario.getLogin().getEmail());
                    }
                    dto.setTelefone(funcionario.getTelefone());
                    dto.setDataNascimento(funcionario.getDataNascimento());
                    dto.setAcessos(funcionario.getAcessos());
                    dto.setAtivo(funcionario.getDataDeDeletado() == null);
                    dto.setDataCriacao(funcionario.getDataDeCadastro());
                    dto.setFotoUrl(funcionario.getFotoUrl());

                    return dto;
                }).toList();
    }

    @Cacheable(cacheNames = "clientes", key = "'todos'")
    public List<ClienteResponseDto> listarClientes() {
        return usuarioRepository.findAllByIsFuncionarioIsFalseAndDataDeDeletadoIsNull()
                .stream()
                .map(cliente -> {
                    ClienteResponseDto dto = new ClienteResponseDto();
                    dto.setId(cliente.getId());
                    dto.setNome(cliente.getNome());
                    dto.setCpf(cliente.getCpf());
                    dto.setTelefone(cliente.getTelefone());
                    if (cliente.getEmpresa() != null) {
                        dto.setNomeEmpresa(cliente.getEmpresa().getRazaoSocial());
                        dto.setCnpj(cliente.getEmpresa().getCnpj());
                    }
                    return dto;
                }).toList();
    }

    @Caching(evict = {
            @CacheEvict(cacheNames = "usuarioPerfil", key = "#id"),
            @CacheEvict(cacheNames = "clientes", allEntries = true)
    })
    public void atualizar(Long id, UsuarioAtualizarRequestDto usuarioDto) {
        validarProprietarioOuFalhar(id);

        Usuario usuarioExistente = usuarioRepository.findById(id)
                .orElseThrow(() -> new UsuarioNaoEncontradoException("Usuário não encontrado"));

        UsuarioLogDto valorAnterior = UsuarioLogDto.from(usuarioExistente);

        usuarioExistente.setNome(usuarioDto.getNome());
        usuarioExistente.setTelefone(usuarioDto.getTelefone());

        usuarioExistente.getLogin().setEmail(usuarioDto.getEmail());

        if (usuarioDto.getIdEmpresa() != null) {

            Empresa empresa = empresaService.buscarPorId(usuarioDto.getIdEmpresa());

            usuarioExistente.setEmpresa(empresa);
        }
        else if (usuarioExistente.getEmpresa() != null) {
            // Usuário desvinculando da empresa atual
            usuarioExistente.setEmpresa(null);
        }

        // Atualizar endereço se informado
        if (usuarioDto.getEndereco() != null) {
            EnderecoRequestDto endDto = usuarioDto.getEndereco();
            if (usuarioExistente.getEndereco() != null) {
                Endereco endExistente = usuarioExistente.getEndereco();
                endExistente.setLogradouro(endDto.getLogradouro());
                endExistente.setNumero(endDto.getNumero());
                endExistente.setCep(endDto.getCep());
                endExistente.setComplemento(endDto.getComplemento());
                endExistente.setBairro(endDto.getBairro());
                endExistente.setCidade(endDto.getCidade());
                endExistente.setEstado(endDto.getEstado());
            } else {
                Endereco novoEndereco = new Endereco();
                novoEndereco.setUsuario(usuarioExistente);
                novoEndereco.setLogradouro(endDto.getLogradouro());
                novoEndereco.setNumero(endDto.getNumero());
                novoEndereco.setCep(endDto.getCep());
                novoEndereco.setComplemento(endDto.getComplemento());
                novoEndereco.setBairro(endDto.getBairro());
                novoEndereco.setCidade(endDto.getCidade());
                novoEndereco.setEstado(endDto.getEstado());
                usuarioExistente.setEndereco(novoEndereco);
            }
        }

        usuarioRepository.save(usuarioExistente);

        logSistemaService.registrar(
                usuarioExistente.getId(), AcaoLog.ATUALIZAR, "Usuario",
                usuarioExistente.getId(), "Usuário atualizado",
                valorAnterior, UsuarioLogDto.from(usuarioExistente));
    }

    private void validarProprietarioOuFalhar(Long idUsuario) {
        Authentication autenticacao = SecurityContextHolder.getContext().getAuthentication();
        Object detalhe = autenticacao == null ? null : autenticacao.getDetails();

        if (!(detalhe instanceof Long idAutenticado) || !idAutenticado.equals(idUsuario)) {
            throw new AccessDeniedException("Usuário não autorizado a alterar este recurso");
        }
    }

    public void atualizar(Usuario usuario) {
        usuarioRepository.save(usuario);
    }

    @Caching(evict = {
            @CacheEvict(cacheNames = "usuarioPerfil", key = "#id"),
            @CacheEvict(cacheNames = "funcionarios", allEntries = true)
    })
    public void atualizarFuncionario(Long id, FuncionarioAtualizarRequestDto funcionarioDto) {
        Usuario funcionarioExistente = usuarioRepository.findById(id)
                .orElseThrow(() -> new UsuarioNaoEncontradoException("Funcionário não encontrado"));

        UsuarioLogDto valorAnterior = UsuarioLogDto.from(funcionarioExistente);

        funcionarioExistente.setNome(funcionarioDto.getNome());

        if (funcionarioDto.getFotoUrl() != null && !funcionarioDto.getFotoUrl().isBlank() && !funcionarioDto.getFotoUrl().equals(funcionarioExistente.getFotoUrl())){
            if (funcionarioExistente.getFotoPublicId() != null && !funcionarioExistente.getFotoPublicId().isBlank()) {
                cloudinaryService.deletar(funcionarioExistente.getFotoPublicId());
            }

            funcionarioExistente.setFotoUrl(funcionarioDto.getFotoUrl());
            funcionarioExistente.setFotoPublicId(funcionarioDto.getFotoPublicId());
        }

        funcionarioExistente.setTelefone(funcionarioDto.getTelefone());

        List<Acesso> acessos = acessoService.listarAcessosById(funcionarioDto.getAcessos());

        funcionarioExistente.setAcessos(acessos);

        usuarioRepository.save(funcionarioExistente);

        logSistemaService.registrar(
                funcionarioExistente.getId(), AcaoLog.ATUALIZAR, "Funcionario",
                funcionarioExistente.getId(), "Funcionário atualizado",
                valorAnterior, UsuarioLogDto.from(funcionarioExistente));
    }

    @Caching(evict = {
            @CacheEvict(cacheNames = "usuarioPerfil", key = "#id"),
            @CacheEvict(cacheNames = "funcionarios", allEntries = true),
            @CacheEvict(cacheNames = "clientes", allEntries = true)
    })
    public void deletar(Long id) {
        // Soft-delete
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new UsuarioNaoEncontradoException("Usuário não encontrado"));

        String entidade = Boolean.TRUE.equals(usuario.getFuncionario()) ? "Funcionario" : "Usuario";
        String descricao = Boolean.TRUE.equals(usuario.getFuncionario()) ? "Funcionário removido" : "Usuário removido";
        UsuarioLogDto anterior = UsuarioLogDto.from(usuario);

        usuario.setDataDeDeletado(LocalDateTime.now());

        usuarioRepository.save(usuario);

        logSistemaService.registrar(
                usuario.getId(), AcaoLog.DELETAR, entidade,
                usuario.getId(), descricao,
                anterior, null);
    }


    @CacheEvict(cacheNames = "usuarioPerfil", key = "#idUsuario")
    public Endereco cadastrarEnderecoUsuario(EnderecoRequestDto enderecoDto, Long idUsuario) {

        Usuario usuario = usuarioRepository.findById(idUsuario)
                .orElseThrow(() -> new UsuarioNaoEncontradoException("Usuário não encontrado"));

        Endereco endereco = new Endereco();
        endereco.setUsuario(usuario);
        endereco.setLogradouro(enderecoDto.getLogradouro());
        endereco.setNumero(enderecoDto.getNumero());
        endereco.setCep(enderecoDto.getCep());
        endereco.setComplemento(enderecoDto.getComplemento());
        endereco.setBairro(enderecoDto.getBairro());
        endereco.setCidade(enderecoDto.getCidade());
        endereco.setEstado(enderecoDto.getEstado());

        usuario.setEndereco(endereco);

        usuarioRepository.save(usuario);

        return usuario.getEndereco();
    }

    public Endereco buscarEndereco(Long idUsuario) {

        return enderecoRepository.findByUsuarioId(idUsuario)
                .orElse(null);

    }

    @CacheEvict(cacheNames = "usuarioPerfil", key = "#id")
    public Endereco atualizarEndereco(EnderecoRequestDto enderecoDto, Long id) {

        Endereco enderecoExistente = enderecoRepository.findByUsuarioId(id)
                .orElseThrow(() -> new EnderecoNaoEncontradoException("Endereço não encontrado"));

        enderecoExistente.setLogradouro(enderecoDto.getLogradouro());
        enderecoExistente.setNumero(enderecoDto.getNumero());
        enderecoExistente.setCep(enderecoDto.getCep());
        enderecoExistente.setComplemento(enderecoDto.getComplemento());
        enderecoExistente.setBairro(enderecoDto.getBairro());
        enderecoExistente.setCidade(enderecoDto.getCidade());
        enderecoExistente.setEstado(enderecoDto.getEstado());

        return enderecoRepository.save(enderecoExistente);

    }

    @CacheEvict(cacheNames = "usuarioPerfil", key = "#id")
    public void deletarEndereco(Long id) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(UsuarioNaoEncontradoException::new);

        if (usuario.getEndereco() != null) {

            // Desvinculando endereço do usuário para que o JPA possa deletar esse endereço
            usuario.getEndereco().setUsuario(null);
            usuario.setEndereco(null);
        }


        usuarioRepository.save(usuario);
    }
}
