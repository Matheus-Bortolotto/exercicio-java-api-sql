package com.fiap.restapi.service;

import com.fiap.restapi.model.Professor;
import com.fiap.restapi.repository.ProfessorRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

@Service
public class ProfessorService {

    private final ProfessorRepository repo;

    public ProfessorService(ProfessorRepository repo) {
        this.repo = repo;
    }

    public Professor adicionar(Professor p) {
        if (p == null) throw new IllegalArgumentException("Corpo da requisição é obrigatório.");
        Professor t = trim(p);
        validarCriacaoOuAtualizacao(t);
        return repo.adicionar(new Professor(null, t.getNome(), t.getDepartamento(), t.getEmail(), t.getTitulacao()));
    }

    public Optional<Professor> buscarPorId(Long id) {
        validarId(id);
        return repo.buscarPorId(id);
    }

    public List<Professor> listar() {
        return repo.listar();
    }

    public Optional<Professor> atualizar(Long id, Professor p) {
        validarId(id);
        if (p == null) throw new IllegalArgumentException("Corpo da requisição é obrigatório.");
        Professor t = trim(p);
        validarCriacaoOuAtualizacao(t);
        return repo.atualizar(id, new Professor(id, t.getNome(), t.getDepartamento(), t.getEmail(), t.getTitulacao()));
    }

    public boolean deletar(Long id) {
        validarId(id);
        return repo.deletar(id);
    }

    // ===== validações =====

    private static final Pattern EMAIL_RX =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private void validarId(Long id) {
        if (id == null || id <= 0) throw new IllegalArgumentException("Id deve ser maior que zero.");
    }

    private void validarCriacaoOuAtualizacao(Professor p) {
        if (isBlank(p.getNome())) throw new IllegalArgumentException("Nome é obrigatório.");
        if (isBlank(p.getDepartamento())) throw new IllegalArgumentException("Departamento é obrigatório.");
        if (isBlank(p.getEmail())) throw new IllegalArgumentException("E-mail é obrigatório.");
        if (!EMAIL_RX.matcher(p.getEmail()).matches()) throw new IllegalArgumentException("E-mail inválido.");

        if (p.getNome().length() > 150) throw new IllegalArgumentException("Nome excede 150 caracteres.");
        if (p.getDepartamento().length() > 100) throw new IllegalArgumentException("Departamento excede 100 caracteres.");
        if (p.getEmail().length() > 150) throw new IllegalArgumentException("E-mail excede 150 caracteres.");
        if (p.getTitulacao() != null && p.getTitulacao().length() > 80)
            throw new IllegalArgumentException("Titulação excede 80 caracteres.");
    }

    private Professor trim(Professor p) {
        return new Professor(
                p.getId(),
                safeTrim(p.getNome()),
                safeTrim(p.getDepartamento()),
                safeTrim(p.getEmail()),
                safeTrimOrNull(p.getTitulacao())
        );
    }

    private static boolean isBlank(String s) { return s == null || s.trim().isEmpty(); }
    private static String safeTrim(String s) { return s == null ? null : s.trim(); }
    private static String safeTrimOrNull(String s) {
        if (s == null) return null;
        String t = s.trim();
        return t.isEmpty() ? null : t;
    }
}
