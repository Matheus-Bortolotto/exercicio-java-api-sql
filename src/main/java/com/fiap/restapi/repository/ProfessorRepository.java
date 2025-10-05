package com.fiap.restapi.repository;

import com.fiap.restapi.config.ConnectionFactory;
import com.fiap.restapi.model.Professor;
import org.springframework.stereotype.Repository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class ProfessorRepository {

    public Professor adicionar(Professor p) {
        final String sql = "INSERT INTO PROFESSOR (NOME, DEPARTAMENTO, EMAIL, TITULACAO) VALUES (?, ?, ?, ?)";

        // 👇 Pede explicitamente a coluna ID (evita receber ROWID como generated key)
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, new String[]{"ID"})) {

            ps.setString(1, p.getNome());
            ps.setString(2, p.getDepartamento());
            ps.setString(3, p.getEmail());
            if (p.getTitulacao() == null) {
                ps.setNull(4, Types.VARCHAR);
            } else {
                ps.setString(4, p.getTitulacao());
            }

            ps.executeUpdate();

            Long idGerado = null;

            // === Tenta pegar a chave gerada ===
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs != null && rs.next()) {
                    // Alguns drivers retornam por índice; outros, por nome.
                    try {
                        idGerado = rs.getLong(1);
                        if (rs.wasNull()) idGerado = null;
                    } catch (SQLException ignore) {
                        // Se der conversão inválida (ex.: ROWID), tenta por nome
                        try {
                            idGerado = rs.getLong("ID");
                            if (rs.wasNull()) idGerado = null;
                        } catch (SQLException ignore2) {
                            // vai cair no fallback abaixo
                        }
                    }
                }
            } catch (SQLException ignore) {
                // ORA-17132 pode aparecer aqui; seguimos para o fallback
            }

            // === Fallback: busca pelo e-mail (único) caso o driver não retorne a chave numérica ===
            if (idGerado == null) {
                try (PreparedStatement ps2 = conn.prepareStatement("SELECT ID FROM PROFESSOR WHERE EMAIL = ?")) {
                    ps2.setString(1, p.getEmail());
                    try (ResultSet rs2 = ps2.executeQuery()) {
                        if (rs2.next()) idGerado = rs2.getLong(1);
                    }
                }
            }

            return new Professor(idGerado, p.getNome(), p.getDepartamento(), p.getEmail(), p.getTitulacao());

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public Optional<Professor> buscarPorId(Long id) {
        final String sql = "SELECT ID, NOME, DEPARTAMENTO, EMAIL, TITULACAO FROM PROFESSOR WHERE ID = ?";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return Optional.empty();
                return Optional.of(map(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public List<Professor> listar() {
        final String sql = "SELECT ID, NOME, DEPARTAMENTO, EMAIL, TITULACAO FROM PROFESSOR ORDER BY ID";
        List<Professor> out = new ArrayList<>();
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) out.add(map(rs));
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return out;
    }

    public Optional<Professor> atualizar(Long id, Professor p) {
        final String sql = "UPDATE PROFESSOR SET NOME = ?, DEPARTAMENTO = ?, EMAIL = ?, TITULACAO = ? WHERE ID = ?";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, p.getNome());
            ps.setString(2, p.getDepartamento());
            ps.setString(3, p.getEmail());
            if (p.getTitulacao() == null) {
                ps.setNull(4, Types.VARCHAR);
            } else {
                ps.setString(4, p.getTitulacao());
            }
            ps.setLong(5, id);

            int rows = ps.executeUpdate();
            if (rows == 0) return Optional.empty();
            return buscarPorId(id);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public boolean deletar(Long id) {
        final String sql = "DELETE FROM PROFESSOR WHERE ID = ?";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private Professor map(ResultSet rs) throws SQLException {
        return new Professor(
                rs.getLong("ID"),
                rs.getString("NOME"),
                rs.getString("DEPARTAMENTO"),
                rs.getString("EMAIL"),
                rs.getString("TITULACAO")
        );
    }
}
