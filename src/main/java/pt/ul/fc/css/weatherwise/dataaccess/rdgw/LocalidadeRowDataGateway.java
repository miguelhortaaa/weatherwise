package pt.ul.fc.css.weatherwise.dataaccess.rdgw;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import pt.ul.fc.css.weatherwise.dataaccess.DatabaseConnection;

/**
 * Row Data Gateway para a tabela Localidade.
 */
public class LocalidadeRowDataGateway {

    private int id;
    private String nome;

    // --- SQL Statements ---
    private static final String INSERT_SQL =
            "INSERT INTO Localidade (nome) VALUES (?)";

    private static final String FIND_BY_ID_SQL =
            "SELECT id, nome FROM Localidade WHERE id = ?";

    private static final String FIND_BY_NAME_SQL =
            "SELECT id, nome FROM Localidade WHERE nome = ?";

    // --- Construtores ---
    public LocalidadeRowDataGateway(String nome) {
        this.nome = nome;
    }

    public LocalidadeRowDataGateway(int id, String nome) {
        this.id = id;
        this.nome = nome;
    }

    // --- Getters ---
    public int getId() { return id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    // --- Métodos principais ---

    /** Insere uma nova localidade na base de dados */
    public void insert() throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(INSERT_SQL, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, nome);
            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    this.id = rs.getInt(1);
                    System.out.println("Localidade inserida com ID: " + id);
                }
            }
        }
    }

    /** Procura uma localidade pelo ID */
    public static LocalidadeRowDataGateway find(int id) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(FIND_BY_ID_SQL)) {

            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new LocalidadeRowDataGateway(rs.getInt("id"), rs.getString("nome"));
                } else {
                    return null; // não encontrada
                }
            }
        }
    }

    /** Procura uma localidade pelo nome */
    public static LocalidadeRowDataGateway findByName(String nome) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(FIND_BY_NAME_SQL)) {

            stmt.setString(1, nome);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new LocalidadeRowDataGateway(rs.getInt("id"), rs.getString("nome"));
                } else {
                    return null;
                }
            }
        }
    }

    // --- Teste rápido ---
    public static void main(String[] args) {
        try {
            LocalidadeRowDataGateway nova = new LocalidadeRowDataGateway("CidadeTeste");
            nova.insert();

            LocalidadeRowDataGateway encontrada = LocalidadeRowDataGateway.findByName("CidadeTeste");
            if (encontrada != null)
                System.out.println("Encontrada localidade: " + encontrada.getNome() + " (ID " + encontrada.getId() + ")");
            else
                System.out.println("Localidade não encontrada.");

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
