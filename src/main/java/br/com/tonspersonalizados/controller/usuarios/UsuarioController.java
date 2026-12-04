package br.com.tonspersonalizados.controller.usuarios;


import br.com.tonspersonalizados.dto.usuarios.*;
import br.com.tonspersonalizados.entity.usuarios.Empresa;
import br.com.tonspersonalizados.entity.usuarios.Endereco;
import br.com.tonspersonalizados.entity.usuarios.Login;
import br.com.tonspersonalizados.entity.usuarios.Usuario;
import br.com.tonspersonalizados.usecase.usuarios.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.apache.coyote.Response;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/usuarios")
@Tag(name = "Usuarios")
//@CrossOrigin(origins = "*")
public class UsuarioController {

    private final CadastrarUsuarioUseCase cadastrarUsuarioUseCase;
    private final BuscarUsuarioPorCpfUseCase buscarUsuarioPorCpfUseCase;
    private final BuscarUsuarioPorIdUseCase buscarUsuarioPorIdUseCase;
    private final CadastrarFuncionarioUseCase cadastrarFuncionarioUseCase;
    private final ListarFuncionariosUseCase listarFuncionariosUseCase;
    private final ListarClientesUseCase listarClientesUseCase;
    private final AtualizarUsuarioUseCase atualizarUsuarioUseCase;
    private final AlterarSenhaUseCase alterarSenhaUseCase;
    private final AtualizarFuncionarioUseCase atualizarFuncionarioUseCase;
    private final DeletarUsuarioUseCase deletarUsuarioUseCase;
    private final CadastrarEnderecoUsuarioUseCase cadastrarEnderecoUsuarioUseCase;
    private final BuscarEnderecoUsuarioUseCase buscarEnderecoUsuarioUseCase;
    private final AtualizarEnderecoUsuarioUseCase atualizarEnderecoUsuarioUseCase;
    private final DeletarEnderecoUsuarioUseCase deletarEnderecoUsuarioUseCase;

    public UsuarioController(CadastrarUsuarioUseCase cadastrarUsuarioUseCase,
            BuscarUsuarioPorCpfUseCase buscarUsuarioPorCpfUseCase,
            BuscarUsuarioPorIdUseCase buscarUsuarioPorIdUseCase,
            CadastrarFuncionarioUseCase cadastrarFuncionarioUseCase,
            ListarFuncionariosUseCase listarFuncionariosUseCase,
            ListarClientesUseCase listarClientesUseCase,
            AtualizarUsuarioUseCase atualizarUsuarioUseCase,
            AlterarSenhaUseCase alterarSenhaUseCase,
            AtualizarFuncionarioUseCase atualizarFuncionarioUseCase,
            DeletarUsuarioUseCase deletarUsuarioUseCase,
            CadastrarEnderecoUsuarioUseCase cadastrarEnderecoUsuarioUseCase,
            BuscarEnderecoUsuarioUseCase buscarEnderecoUsuarioUseCase,
            AtualizarEnderecoUsuarioUseCase atualizarEnderecoUsuarioUseCase,
            DeletarEnderecoUsuarioUseCase deletarEnderecoUsuarioUseCase) {
        this.cadastrarUsuarioUseCase = cadastrarUsuarioUseCase;
        this.buscarUsuarioPorCpfUseCase = buscarUsuarioPorCpfUseCase;
        this.buscarUsuarioPorIdUseCase = buscarUsuarioPorIdUseCase;
        this.cadastrarFuncionarioUseCase = cadastrarFuncionarioUseCase;
        this.listarFuncionariosUseCase = listarFuncionariosUseCase;
        this.listarClientesUseCase = listarClientesUseCase;
        this.atualizarUsuarioUseCase = atualizarUsuarioUseCase;
        this.alterarSenhaUseCase = alterarSenhaUseCase;
        this.atualizarFuncionarioUseCase = atualizarFuncionarioUseCase;
        this.deletarUsuarioUseCase = deletarUsuarioUseCase;
        this.cadastrarEnderecoUsuarioUseCase = cadastrarEnderecoUsuarioUseCase;
        this.buscarEnderecoUsuarioUseCase = buscarEnderecoUsuarioUseCase;
        this.atualizarEnderecoUsuarioUseCase = atualizarEnderecoUsuarioUseCase;
        this.deletarEnderecoUsuarioUseCase = deletarEnderecoUsuarioUseCase;
    }

    @Operation(summary = "Cadastrar um novo usuário", description = "Realiza o cadastro de um novo usuário comum no sistema.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Usuário cadastrado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados da requisição inválidos")
    })
    @PostMapping
    public ResponseEntity<String> cadastrar(@RequestBody @Valid UsuarioRequestDto dto) {
        cadastrarUsuarioUseCase.executar(dto);

        return ResponseEntity.status(201).body("Usuário cadastrado com sucesso!");
    }

    @Operation(summary = "Buscar usuário por CPF", description = "Recupera os dados de um usuário comum (não funcionário) pelo CPF. Requer autenticação.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Usuário encontrado"),
            @ApiResponse(responseCode = "404", description = "Usuário não encontrado"),
            @ApiResponse(responseCode = "403", description = "Acesso não autorizado")
    })
    @GetMapping("/cpf/{cpf}")
    @SecurityRequirement(name = "Bearer")
    public ResponseEntity<UsuarioResponseDto> buscarPorCpf(@PathVariable String cpf) {
        return ResponseEntity.ok(buscarUsuarioPorCpfUseCase.executar(cpf));
    }

    @Operation(summary = "Buscar usuário por ID", description = "Recupera os dados completos do usuário logado pelo ID. Requer autenticação.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Usuário encontrado"),
            @ApiResponse(responseCode = "404", description = "Usuário não encontrado"),
            @ApiResponse(responseCode = "403", description = "Acesso não autorizado")
    })
    @GetMapping("/{id}")
    @SecurityRequirement(name = "Bearer")
    public ResponseEntity<UsuarioResponseDto> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(buscarUsuarioPorIdUseCase.executar(id));
    }

    @Operation(summary = "Cadastrar um funcionário", description = "Realiza o cadastro de um novo funcionário. Requer autenticação e permissões específicas.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Funcionário cadastrado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados da requisição inválidos"),
            @ApiResponse(responseCode = "403", description = "Acesso não autorizado")
    })
    @PostMapping("/funcionario")
    @SecurityRequirement(name = "Bearer")
    public ResponseEntity<String> cadastrarFuncionario(@RequestBody @Valid FuncionarioRequestDto dto) {
        cadastrarFuncionarioUseCase.executar(dto);

        return ResponseEntity.status(201).body("Funcionário cadastrado com sucesso!");
    }


    @Operation(summary = "Buscar funcionários", description = "Recupera as informações de todos os funcionários. Requer autenticação.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Funcionários encontrados com sucesso"),
            @ApiResponse(responseCode = "403", description = "Acesso não autorizado")
    })
    @GetMapping("funcionario")
    @SecurityRequirement(name = "Bearer")
    public ResponseEntity<List<FuncionarioResponseDto>> buscarTodosFuncionarios(){
        return ResponseEntity.ok(listarFuncionariosUseCase.executar());
    }

    @Operation(summary = "Buscar clientes", description = "Recupera todos os clientes ativos (não funcionários). Requer autenticação.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Clientes encontrados com sucesso"),
            @ApiResponse(responseCode = "403", description = "Acesso não autorizado")
    })
    @GetMapping("clientes")
    @SecurityRequirement(name = "Bearer")
    public ResponseEntity<List<ClienteResponseDto>> buscarTodosClientes() {
        return ResponseEntity.ok(listarClientesUseCase.executar());
    }

    @Operation(summary = "Atualizar usuário", description = "Atualiza os dados de um usuário existente. Requer autenticação.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Usuário atualizado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados da requisição inválidos"),
            @ApiResponse(responseCode = "404", description = "Usuário não encontrado"),
            @ApiResponse(responseCode = "403", description = "Acesso não autorizado")
    })
    @PutMapping("/{id}")
    @SecurityRequirement(name = "Bearer")
    public ResponseEntity<String> atualizar(@PathVariable Long id, @RequestBody @Valid UsuarioAtualizarRequestDto usuario) {
        atualizarUsuarioUseCase.executar(id, usuario);

        return ResponseEntity.ok("Usuário atualizado com sucesso!");
    }

    @Operation(summary = "Alterar senha", description = "Altera a senha do usuário informando a senha atual. Requer autenticação.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Senha alterada com sucesso"),
            @ApiResponse(responseCode = "400", description = "Senha atual incorreta"),
            @ApiResponse(responseCode = "404", description = "Usuário não encontrado")
    })
    @PatchMapping("/{id}/senha")
    @SecurityRequirement(name = "Bearer")
    public ResponseEntity<Void> alterarSenha(@PathVariable Long id, @RequestBody @Valid AlterarSenhaRequestDto dto) {
        alterarSenhaUseCase.executar(id, dto.getSenhaAtual(), dto.getNovaSenha());
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Atualizar funcionário", description = "Atualiza os dados de um funcionário existente. Requer autenticação.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Funcionário atualizado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados da requisição inválidos"),
            @ApiResponse(responseCode = "404", description = "Funcionário não encontrado"),
            @ApiResponse(responseCode = "403", description = "Acesso não autorizado")
    })
    @PutMapping("funcionario/{id}")
    @SecurityRequirement(name = "Bearer")
    public ResponseEntity<String> atualizarFuncionario(@PathVariable Long id, @RequestBody @Valid FuncionarioAtualizarRequestDto funcionario) {
        atualizarFuncionarioUseCase.executar(id, funcionario);

        return ResponseEntity.ok("Funcionário atualizado com sucesso.");
    }

    @Operation(summary = "Deletar usuário", description = "Remove um usuário do sistema pelo seu ID. Requer autenticação.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Usuário deletado com sucesso"),
            @ApiResponse(responseCode = "404", description = "Usuário não encontrado"),
            @ApiResponse(responseCode = "403", description = "Acesso não autorizado")
    })
    @DeleteMapping("/{id}")
    @SecurityRequirement(name = "Bearer")
    public ResponseEntity<String> deletar(@PathVariable Long id) {

        deletarUsuarioUseCase.executar(id);

        return ResponseEntity.ok("Usuário deletado com sucesso!");
    }

    @Operation(summary = "Cadastrar endereço do usuário", description = "Cadastra um novo endereço associado a um usuário específico. Requer autenticação.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Endereço cadastrado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados da requisição inválidos"),
            @ApiResponse(responseCode = "404", description = "Usuário não encontrado"),
            @ApiResponse(responseCode = "403", description = "Acesso não autorizado")
    })
    @PostMapping("/{id}/endereco")
    @SecurityRequirement(name = "Bearer")
    public ResponseEntity<Endereco> cadastrarEndereco(@RequestBody @Valid EnderecoRequestDto enderecoDto, @PathVariable Long id) {


        return ResponseEntity.status(201).body(cadastrarEnderecoUsuarioUseCase.executar(enderecoDto, id));

    }

    @Operation(summary = "Buscar endereço do usuário", description = "Recupera o endereço cadastrado para o ID do usuário fornecido. Requer autenticação.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Endereço retornado com sucesso"),
            @ApiResponse(responseCode = "404", description = "Endereço ou usuário não encontrado"),
            @ApiResponse(responseCode = "403", description = "Acesso não autorizado")
    })
    @GetMapping("/{id}/endereco")
    @SecurityRequirement(name = "Bearer")
    public ResponseEntity<Endereco> buscarEndereco(@PathVariable Long id) {

        return ResponseEntity.status(200).body(buscarEnderecoUsuarioUseCase.executar(id));

    }

    @Operation(summary = "Atualizar endereço do usuário", description = "Atualiza os dados do endereço de um usuário específico. Requer autenticação.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Endereço atualizado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados da requisição inválidos"),
            @ApiResponse(responseCode = "404", description = "Endereço não encontrado vinculados ao usuário"),
            @ApiResponse(responseCode = "403", description = "Acesso não autorizado")
    })
    @PutMapping("/{id}/endereco")
    @SecurityRequirement(name = "Bearer")
    public ResponseEntity<Endereco> atualizarEndereco(@RequestBody @Valid EnderecoRequestDto enderecoDto, @PathVariable Long id) {

        return ResponseEntity.status(200).body(atualizarEnderecoUsuarioUseCase.executar(enderecoDto, id));
    }


    @Operation(summary = "Deletar endereço do usuário", description = "Remove o endereço associado ao ID do usuário. Requer autenticação.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Endereço deletado com sucesso"),
            @ApiResponse(responseCode = "404", description = "Endereço não encontrado"),
            @ApiResponse(responseCode = "403", description = "Acesso não autorizado")
    })
    @DeleteMapping("/{id}/endereco")
    @SecurityRequirement(name = "Bearer")
    public ResponseEntity<Void> deletarEndereco(@PathVariable Long id) {

        deletarEnderecoUsuarioUseCase.executar(id);

        return ResponseEntity.status(204).build();
    }

}
