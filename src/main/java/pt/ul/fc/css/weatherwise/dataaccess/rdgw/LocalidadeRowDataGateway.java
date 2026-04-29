package pt.ul.fc.css.weatherwise.dataaccess.rdgw;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import pt.ul.fc.css.weatherwise.dataaccess.DataSource;
import pt.ul.fc.css.weatherwise.dataaccess.exception.PersistenceException;
import pt.ul.fc.css.weatherwise.dataaccess.exception.RecordNotFoundException;

public class LocalidadeRowDataGateway {

    private int id;
    private String nome;
    private Double latitude;
    private Double longitude;

    // SQL 
    private static final String INSERT_SQL =
        "INSERT INTO localidade (nome, latitude, longitude) VALUES (?, ?, ?)";
    private static final String GET_BY_ID_SQL =
        "SELECT id, nome, latitude, longitude FROM localidade WHERE id = ?";
    private static final String GET_BY_NAME_SQL =
        "SELECT id, nome, latitude, longitude FROM localidade WHERE nome = ?";
    private static final String GET_BY_COORDINATES_SQL =
        "SELECT id, nome, latitude, longitude FROM localidade WHERE latitude = ? AND longitude = ?";

    // Construtor público (novo registo quando id é gerado) - por nome
    public LocalidadeRowDataGateway(String nome) {
        this.nome = nome;
        this.latitude = null;
        this.longitude = null;
    }

    // Construtor público (novo registo quando id é gerado) - por coordenadas
    public LocalidadeRowDataGateway(Double latitude, Double longitude) {
        this.nome = null;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    // Construtor público (novo registo quando id é gerado) - por nome e coordenadas
    public LocalidadeRowDataGateway(String nome, Double latitude, Double longitude) {
        this.nome = nome;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    // Construtor privado (carregado da BD id já existe)
    private LocalidadeRowDataGateway(int id, String nome, Double latitude, Double longitude) {
        this.id = id;
        this.nome = nome;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    // Getters/Setters 
    public int getId() { return id; }
    public String getNome() { return nome; }
    public Double getLatitude() { return latitude; }
    public Double getLongitude() { return longitude; }
    
    public void setNome(String nome) { this.nome = nome; }
    public void setLatitude(Double latitude) { this.latitude = latitude; }
    public void setLongitude(Double longitude) { this.longitude = longitude; }

    // INSERT
    public void insert() throws PersistenceException {
        // Verificar se tem nome válido OU coordenadas válidas
        boolean nomeValido = nome != null && !nome.isBlank();
        boolean coordenadasValidas = latitude != null && longitude != null;
        
        if (!nomeValido && !coordenadasValidas) {
            throw new PersistenceException("Localidade deve ter nome ou coordenadas (latitude e longitude).");
        }
        
        if (latitude != null && (latitude < -90 || latitude > 90)) {
            throw new PersistenceException("Latitude deve estar entre -90 e 90 graus.");
        }
        if (longitude != null && (longitude < -180 || longitude > 180)) {
            throw new PersistenceException("Longitude deve estar entre -180 e 180 graus.");
        }
        
        try (java.sql.Connection conn = DataSource.INSTANCE.newConnection();
            java.sql.PreparedStatement stmt =
                conn.prepareStatement(INSERT_SQL, java.sql.Statement.RETURN_GENERATED_KEYS)) {

            if (nome != null && !nome.isBlank()) {
                stmt.setString(1, nome.trim());
            } else {
                stmt.setObject(1, null);
            }
            if (latitude != null) {
                stmt.setDouble(2, latitude);
            } else {
                stmt.setObject(2, null);
            }
            if (longitude != null) {
                stmt.setDouble(3, longitude);
            } else {
                stmt.setObject(3, null);
            }
            
            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    this.id = rs.getInt(1);
                } else {
                    throw new PersistenceException("Erro ao tentar obter ID gerado para Localidade.");
                }
            }

        } catch (SQLException e) {
            if ("23505".equals(e.getSQLState())) {  // 23505 = código para unique_violation no PostgreSQL
                if (nome != null && !nome.isBlank()) {
                    throw new PersistenceException("Nome de localidade já existe: " + nome, e);
                } else {
                    throw new PersistenceException("Coordenadas já existem: (" + latitude + ", " + longitude + ")", e);
                }
            }
            throw new PersistenceException("Erro a inserir a Localidade.", e);
        }
    }


    // FIND by id
    public static LocalidadeRowDataGateway find(int id) throws PersistenceException, RecordNotFoundException {
        try (java.sql.Connection conn = DataSource.INSTANCE.newConnection();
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
        try (java.sql.Connection conn = DataSource.INSTANCE.newConnection();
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

    // FIND by coordinates
    public static LocalidadeRowDataGateway findByCoordinates(double latitude, double longitude)
        throws PersistenceException, RecordNotFoundException {
        try (java.sql.Connection conn = DataSource.INSTANCE.newConnection();
             PreparedStatement stmt = conn.prepareStatement(GET_BY_COORDINATES_SQL)) {
            stmt.setDouble(1, latitude);
            stmt.setDouble(2, longitude);

            try (ResultSet rs = stmt.executeQuery()) {
                if (!rs.next()) throw new RecordNotFoundException("Localidade não encontrada para as coordenadas fornecidas");
                return load(rs);
            }
        } catch (SQLException e) {
            throw new PersistenceException("Erro a obter Localidade por coordenadas", e);
        }
    }

    

    // Helper
    private static LocalidadeRowDataGateway load(ResultSet rs) throws SQLException {
        String nome = rs.getString("nome");
        if (rs.wasNull()) nome = null;
        
        Double latitude = rs.getDouble("latitude");
        if (rs.wasNull()) latitude = null;
        
        Double longitude = rs.getDouble("longitude");
        if (rs.wasNull()) longitude = null;
        
        return new LocalidadeRowDataGateway(
            rs.getInt("id"),
            nome,
            latitude,
            longitude
        );
    }


}
