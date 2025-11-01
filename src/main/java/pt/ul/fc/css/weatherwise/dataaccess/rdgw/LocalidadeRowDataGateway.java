package pt.ul.fc.css.weatherwise.dataaccess.rdgw;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import pt.ul.fc.css.weatherwise.dataaccess.DatabaseConnection;
import pt.ul.fc.css.weatherwise.dataaccess.exception.PersistenceException;
import pt.ul.fc.css.weatherwise.dataaccess.exception.RecordNotFoundException;

public class LocalidadeRowDataGateway {

    private int id;
    private String nome;

    // --- SQL ---
    private static final String INSERT_SQL =
        "INSERT INTO localidade (nome) VALUES (?)";
    private static final String GET_BY_ID_SQL =
        "SELECT id, nome FROM localidade WHERE id = ?";
    private static final String GET_BY_NAME_SQL =
        "SELECT id, nome FROM localidade WHERE nome = ?";

    // Construtor público (novo registo, sem id)
    public LocalidadeRowDataGateway(String nome) {
        this.nome = nome;
    }

    // Construtor privado (carregado da BD com id)
    private LocalidadeRowDataGateway(int id, String nome) {
        this.id = id;
        this.nome = nome;
    }

    // Getters/Setters 
    public int getId() { return id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    // INSERT
    public void insert() throws PersistenceException {
        if (nome == null || nome.isBlank()) {
            throw new PersistenceException("Nome de localidade inválido (vazio ou nulo).");
        }
        try (java.sql.Connection conn = DatabaseConnection.getConnection();
            java.sql.PreparedStatement stmt =
                conn.prepareStatement(INSERT_SQL, java.sql.Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, nome.trim());
            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    this.id = rs.getInt(1);
                } else {
                    throw new PersistenceException("Falha ao obter ID gerado para Localidade.");
                }
            }

        } catch (SQLException e) {
            // 23505 = unique_violation no PostgreSQL
            if ("23505".equals(e.getSQLState())) {
                throw new PersistenceException("Nome de localidade já existe: " + nome, e);
            }
            throw new PersistenceException("Erro a inserir Localidade.", e);
        }
    }


    // FIND by id
    public static LocalidadeRowDataGateway find(int id) throws PersistenceException, RecordNotFoundException {
        try (java.sql.Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(GET_BY_ID_SQL)) {
            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (!rs.next()) throw new RecordNotFoundException("Localidade não encontrada");
                return load(rs);
            }
        } catch (SQLException e) {
            throw new PersistenceException("Erro a obter Localidade por id", e);
        }
    }

    // FIND by name
    public static LocalidadeRowDataGateway findByName(String nome) throws PersistenceException, RecordNotFoundException {
        try (java.sql.Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(GET_BY_NAME_SQL)) {
            stmt.setString(1, nome);

            try (ResultSet rs = stmt.executeQuery()) {
                if (!rs.next()) throw new RecordNotFoundException("Localidade não encontrada");
                return load(rs);
            }
        } catch (SQLException e) {
            throw new PersistenceException("Erro a obter Localidade por nome", e);
        }
    }

    

    // Helper: converte ResultSet em RDGW
    private static LocalidadeRowDataGateway load(ResultSet rs) throws SQLException {
        return new LocalidadeRowDataGateway(
            rs.getInt("id"),
            rs.getString("nome")
        );
    }


}
