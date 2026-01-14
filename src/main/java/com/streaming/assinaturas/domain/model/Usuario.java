package com.streaming.assinaturas.domain.model;

import com.streaming.assinaturas.domain.exception.DomainException;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;
import java.util.regex.Pattern;

/**
 * Entidade Usuario - Representa um usuário do sistema.
 * Contém validações de negócio e regras de domínio.
 */
@Getter
@NoArgsConstructor
@AllArgsConstructor
@lombok.Builder
public class Usuario {

    private static final Pattern EMAIL_PATTERN =
        Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private static final Pattern CPF_PATTERN =
        Pattern.compile("^\\d{3}\\.\\d{3}\\.\\d{3}-\\d{2}$");

    private UUID id;
    private String nome;
    private String email;
    private String cpf;
    private boolean ativo;
    private LocalDateTime dataCriacao;
    private LocalDateTime dataAtualizacao;

    /**
     * Factory method para criar um novo usuário.
     */
    public static Usuario criar(String nome, String email, String cpf) {
        validarNome(nome);
        validarEmail(email);
        validarCpf(cpf);

        LocalDateTime agora = LocalDateTime.now();

        return new Usuario(
            UUID.randomUUID(),
            nome.trim(),
            email.toLowerCase().trim(),
            cpf.trim(),
            true,
            agora,
            agora
        );
    }

    /**
     * Atualiza os dados do usuário.
     */
    public void atualizar(String nome, String email) {
        validarNome(nome);
        validarEmail(email);

        this.nome = nome.trim();
        this.email = email.toLowerCase().trim();
        this.dataAtualizacao = LocalDateTime.now();
    }

    /**
     * Desativa o usuário.
     */
    public void desativar() {
        if (!ativo) {
            throw new DomainException("Usuário já está desativado");
        }
        this.ativo = false;
        this.dataAtualizacao = LocalDateTime.now();
    }

    /**
     * Reativa o usuário.
     */
    public void reativar() {
        if (ativo) {
            throw new DomainException("Usuário já está ativo");
        }
        this.ativo = true;
        this.dataAtualizacao = LocalDateTime.now();
    }

    private static void validarNome(String nome) {
        if (nome == null || nome.trim().isEmpty()) {
            throw new DomainException("Nome é obrigatório");
        }
        if (nome.trim().length() < 3) {
            throw new DomainException("Nome deve ter no mínimo 3 caracteres");
        }
        if (nome.trim().length() > 100) {
            throw new DomainException("Nome deve ter no máximo 100 caracteres");
        }
    }

    private static void validarEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            throw new DomainException("Email é obrigatório");
        }
        if (!EMAIL_PATTERN.matcher(email.trim()).matches()) {
            throw new DomainException("Email inválido");
        }
    }

    private static void validarCpf(String cpf) {
        if (cpf == null || cpf.trim().isEmpty()) {
            throw new DomainException("CPF é obrigatório");
        }
        if (!CPF_PATTERN.matcher(cpf.trim()).matches()) {
            throw new DomainException("CPF deve estar no formato: XXX.XXX.XXX-XX");
        }
        if (!isCpfValido(cpf.replaceAll("[^0-9]", ""))) {
            throw new DomainException("CPF inválido");
        }
    }

    /**
     * Valida CPF usando o algoritmo de validação.
     */
    private static boolean isCpfValido(String cpf) {
        if (cpf.length() != 11) {
            return false;
        }

        // Verifica se todos os dígitos são iguais
        if (cpf.matches("(\\d)\\1{10}")) {
            return false;
        }

        // Valida primeiro dígito verificador
        int soma = 0;
        for (int i = 0; i < 9; i++) {
            soma += Character.getNumericValue(cpf.charAt(i)) * (10 - i);
        }
        int primeiroDigito = 11 - (soma % 11);
        if (primeiroDigito >= 10) primeiroDigito = 0;

        if (Character.getNumericValue(cpf.charAt(9)) != primeiroDigito) {
            return false;
        }

        // Valida segundo dígito verificador
        soma = 0;
        for (int i = 0; i < 10; i++) {
            soma += Character.getNumericValue(cpf.charAt(i)) * (11 - i);
        }
        int segundoDigito = 11 - (soma % 11);
        if (segundoDigito >= 10) segundoDigito = 0;

        return Character.getNumericValue(cpf.charAt(10)) == segundoDigito;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Usuario)) return false;
        Usuario usuario = (Usuario) o;
        return id != null && id.equals(usuario.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
