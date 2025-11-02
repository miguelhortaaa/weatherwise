package pt.ul.fc.css.weatherwise.dataaccess.rdgw;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import pt.ul.fc.css.weatherwise.dataaccess.DataSource;
import pt.ul.fc.css.weatherwise.dataaccess.exception.PersistenceException;

public class ConsultaRowDataGateway {

  private int id;
  private String autor;
  private Timestamp dataHora;
  private int localidadeId;

  // SQL
  private static final String INSERT_SQL =
      "INSERT INTO consulta (autor, data_hora, localidade_id) VALUES (?, ?, ?)";

  private static final String FIND_ALL_SQL =
      "SELECT id, autor, data_hora, localidade_id FROM consulta ORDER BY data_hora DESC";

  private static final String FIND_BY_LOCALIDADE_SQL =
      "SELECT id, autor, data_hora, localidade_id FROM consulta WHERE localidade_id = ? ORDER BY"
          + " data_hora DESC";

  private static final String COUNT_BY_LOCALIDADE_SQL =
      "SELECT COUNT(*) as total FROM consulta WHERE localidade_id = ?";

  private static final String FIND_TOP_USER_BY_LOCALIDADE_SQL =
      "SELECT autor, COUNT(*) as total_consultas "
          + "FROM consulta WHERE localidade_id = ? "
          + "GROUP BY autor ORDER BY total_consultas DESC LIMIT 1";

  // contrutor publico (novo registo)
  public ConsultaRowDataGateway(String autor, Timestamp dataHora, int localidadeId) {
    this.autor = autor;
    this.dataHora = dataHora;
    this.localidadeId = localidadeId;
  }

  // construtor privado (já tem na BD)
  private ConsultaRowDataGateway(int id, String autor, Timestamp dataHora, int localidadeId) {
    this.id = id;
    this.autor = autor;
    this.dataHora = dataHora;
    this.localidadeId = localidadeId;
  }

  // Getters/Setters
  public int getId() {
    return id;
  }

  public String getAutor() {
    return autor;
  }

  public Timestamp getDataHora() {
    return dataHora;
  }

  public int getLocalidadeId() {
    return localidadeId;
  }

  public void setId(int id) {
    this.id = id;
  }

  public void setAutor(String autor) {
    this.autor = autor;
  }

  public void setDataHora(Timestamp dataHora) {
    this.dataHora = dataHora;
  }

  public void setLocalidadeId(int localidadeId) {
    this.localidadeId = localidadeId;
  }

  // INSERT
  public void insert() throws PersistenceException {
    try (Connection conn = DataSource.INSTANCE.newConnection();
        PreparedStatement stmt =
            conn.prepareStatement(INSERT_SQL, Statement.RETURN_GENERATED_KEYS)) {

      stmt.setString(1, autor);
      stmt.setTimestamp(2, dataHora);
      stmt.setInt(3, localidadeId);
      stmt.executeUpdate();

      try (ResultSet rs = stmt.getGeneratedKeys()) {
        if (rs.next()) this.id = rs.getInt(1);
      }

    } catch (SQLException e) {
      throw new PersistenceException("Erro ao inserir consulta.", e);
    }
  }

  // Histórico completo
  public static List<ConsultaRowDataGateway> findAll() throws PersistenceException {
    List<ConsultaRowDataGateway> consultas = new ArrayList<>();

    try (Connection conn = DataSource.INSTANCE.newConnection();
        PreparedStatement stmt = conn.prepareStatement(FIND_ALL_SQL);
        ResultSet rs = stmt.executeQuery()) {

      while (rs.next()) consultas.add(load(rs));
      return consultas;

    } catch (SQLException e) {
      throw new PersistenceException("Erro ao obter histórico de consultas.", e);
    }
  }

  // Histórico por localidade
  public static List<ConsultaRowDataGateway> findByLocalidade(int localidadeId)
      throws PersistenceException {
    List<ConsultaRowDataGateway> consultas = new ArrayList<>();
    try (Connection conn = DataSource.INSTANCE.newConnection();
        PreparedStatement stmt = conn.prepareStatement(FIND_BY_LOCALIDADE_SQL)) {
      stmt.setInt(1, localidadeId);

      try (ResultSet rs = stmt.executeQuery()) {
        while (rs.next()) consultas.add(load(rs));
      }
      return consultas;

    } catch (SQLException e) {
      throw new PersistenceException("Erro ao obter consultas por localidade.", e);
    }
  }

  // Contar consultas por localidade
  public static int countByLocalidade(int localidadeId) throws PersistenceException {
    try (Connection conn = DataSource.INSTANCE.newConnection();
        PreparedStatement stmt = conn.prepareStatement(COUNT_BY_LOCALIDADE_SQL)) {

      stmt.setInt(1, localidadeId);

      try (ResultSet rs = stmt.executeQuery()) {
        if (rs.next()) {
          return rs.getInt("total");
        }
        return 0;
      }

    } catch (SQLException e) {
      throw new PersistenceException("Erro ao contar consultas por localidade.", e);
    }
  }

  // Encontrar utilizador com mais consultas por localidade
  public static String[] findTopUserByLocalidade(int localidadeId) throws PersistenceException {
    try (Connection conn = DataSource.INSTANCE.newConnection();
        PreparedStatement stmt = conn.prepareStatement(FIND_TOP_USER_BY_LOCALIDADE_SQL)) {

      stmt.setInt(1, localidadeId);

      try (ResultSet rs = stmt.executeQuery()) {
        if (rs.next()) {
          String autor = rs.getString("autor");
          int total = rs.getInt("total_consultas");
          return new String[] {autor, String.valueOf(total)};
        }
        return new String[] {"Nenhum", "0"};
      }

    } catch (SQLException e) {
      throw new PersistenceException("Erro ao encontrar top utilizador por localidade.", e);
    }
  }

  // Helper
  private static ConsultaRowDataGateway load(ResultSet rs) throws SQLException {
    return new ConsultaRowDataGateway(
        rs.getInt("id"),
        rs.getString("autor"),
        rs.getTimestamp("data_hora"),
        rs.getInt("localidade_id"));
  }
}
