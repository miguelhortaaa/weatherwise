package pt.ul.fc.css.weatherwise.dataaccess.rdgw;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import pt.ul.fc.css.weatherwise.dataaccess.DataSource;
import pt.ul.fc.css.weatherwise.dataaccess.exception.PersistenceException;
import pt.ul.fc.css.weatherwise.dataaccess.exception.RecordNotFoundException;

public class PrevisaoRowDataGateway {

  private int id;
  private LocalDate dataDia;
  private String condicao;
  private double temperatura;
  private int localidadeId;

  // SQL
  private static final String INSERT_SQL =
      "INSERT INTO previsao (data_dia, condicao, temperatura, localidade_id) VALUES (?, ?, ?, ?)";

  private static final String UPDATE_SQL =
      "UPDATE previsao SET condicao = ?, temperatura = ? WHERE localidade_id = ? AND data_dia = ?";

  private static final String FIND_BY_DATE_SQL =
      "SELECT id, data_dia, condicao, temperatura, localidade_id FROM previsao WHERE localidade_id"
          + " = ? AND data_dia = ?";

  private static final String FIND_LATEST_SQL =
      "SELECT id, data_dia, condicao, temperatura, localidade_id "
          + "FROM previsao WHERE localidade_id = ? ORDER BY data_dia DESC LIMIT 1";

  private static final String FIND_LAST_N_SQL =
      "SELECT id, data_dia, condicao, temperatura, localidade_id "
          + "FROM previsao WHERE localidade_id = ? ORDER BY data_dia DESC LIMIT ?";

  private static final String FIND_MOST_FREQUENT_CONDICAO_IN_RANGE_SQL =
      "SELECT condicao FROM previsao WHERE localidade_id = ? AND data_dia BETWEEN ? AND ? "
          + "GROUP BY condicao ORDER BY COUNT(*) DESC LIMIT 1";

  // Construtor público (novo registo)
  public PrevisaoRowDataGateway(
      LocalDate dataDia, String condicao, double temperatura, int localidadeId) {
    this.dataDia = dataDia;
    this.condicao = condicao;
    this.temperatura = temperatura;
    this.localidadeId = localidadeId;
  }

  // Construtor privado (já na BD)
  private PrevisaoRowDataGateway(
      int id, LocalDate dataDia, String condicao, double temperatura, int localidadeId) {
    this.id = id;
    this.dataDia = dataDia;
    this.condicao = condicao;
    this.temperatura = temperatura;
    this.localidadeId = localidadeId;
  }

  //  Getters/setters
  public int getId() {
    return id;
  }

  public LocalDate getDataDia() {
    return dataDia;
  }

  public String getCondicao() {
    return condicao;
  }

  public double getTemperatura() {
    return temperatura;
  }

  public int getLocalidadeId() {
    return localidadeId;
  }

  public void setId(int id) {
    this.id = id;
  }

  public void setDataDia(LocalDate dataDia) {
    this.dataDia = dataDia;
  }

  public void setCondicao(String condicao) {
    this.condicao = condicao;
  }

  public void setTemperatura(double temperatura) {
    this.temperatura = temperatura;
  }

  public void setLocalidadeId(int localidadeId) {
    this.localidadeId = localidadeId;
  }

  // INSERT de uma nova previsão ou atualiza-a se esta já existe para a data/localidade em questão.
  public void insertOrUpdate() throws PersistenceException {
    try (Connection conn = DataSource.INSTANCE.newConnection()) {
      try (PreparedStatement stmt =
          conn.prepareStatement(
              FIND_BY_DATE_SQL)) { // Verifica se já existe previsão para a data/localidade
        stmt.setInt(1, localidadeId);
        stmt.setDate(2, java.sql.Date.valueOf(dataDia));

        try (ResultSet rs = stmt.executeQuery()) {
          if (rs.next()) { // se já existe dá update
            try (PreparedStatement update = conn.prepareStatement(UPDATE_SQL)) {
              update.setString(1, condicao);
              update.setDouble(2, temperatura);
              update.setInt(3, localidadeId);
              update.setDate(4, java.sql.Date.valueOf(dataDia));
              update.executeUpdate();
            }
            return;
          }
        }
      }

      // se não insere um registo brand new
      try (PreparedStatement insert =
          conn.prepareStatement(INSERT_SQL, Statement.RETURN_GENERATED_KEYS)) {
        insert.setDate(1, java.sql.Date.valueOf(dataDia));
        insert.setString(2, condicao);
        insert.setDouble(3, temperatura);
        insert.setInt(4, localidadeId);
        insert.executeUpdate();

        try (ResultSet rs = insert.getGeneratedKeys()) {
          if (rs.next()) this.id = rs.getInt(1);
        }
      }

    } catch (SQLException e) {
      throw new PersistenceException("Erro ao inserir/atualizar a previsão.", e);
    }
  }

  // Devolve a previsão para uma data/localidade.
  public static PrevisaoRowDataGateway findByDate(int localidadeId, LocalDate dataDia)
      throws PersistenceException, RecordNotFoundException {
    try (Connection conn = DataSource.INSTANCE.newConnection();
        PreparedStatement stmt = conn.prepareStatement(FIND_BY_DATE_SQL)) {
      stmt.setInt(1, localidadeId);
      stmt.setDate(2, java.sql.Date.valueOf(dataDia));

      try (ResultSet rs = stmt.executeQuery()) {
        if (!rs.next()) throw new RecordNotFoundException("Nenhuma previsão encontrada.");
        return load(rs);
      }
    } catch (SQLException e) {
      throw new PersistenceException("Erro ao procurar previsão.", e);
    }
  }

  // Devolve a previsão mais recente para uma localidade.
  public static PrevisaoRowDataGateway findLatestByLocalidade(int localidadeId)
      throws PersistenceException, RecordNotFoundException {
    try (Connection conn = DataSource.INSTANCE.newConnection();
        PreparedStatement stmt = conn.prepareStatement(FIND_LATEST_SQL)) {
      stmt.setInt(1, localidadeId);

      try (ResultSet rs = stmt.executeQuery()) {
        if (!rs.next()) throw new RecordNotFoundException("Nenhuma previsão encontrada.");
        return load(rs);
      }

    } catch (SQLException e) {
      throw new PersistenceException("Erro ao procurar a previsão mais recente.", e);
    }
  }

  // Retorna as últimas N previsões para uma localidade.
  public static List<PrevisaoRowDataGateway> findLastNDays(int localidadeId, int nDias)
      throws PersistenceException {
    List<PrevisaoRowDataGateway> lista = new ArrayList<>();
    try (Connection conn = DataSource.INSTANCE.newConnection();
        PreparedStatement stmt = conn.prepareStatement(FIND_LAST_N_SQL)) {

      stmt.setInt(1, localidadeId);
      stmt.setInt(2, nDias);

      try (ResultSet rs = stmt.executeQuery()) {
        while (rs.next()) lista.add(load(rs));
      }
      return lista;

    } catch (SQLException e) {
      throw new PersistenceException("Erro ao obter o histórico das previsões.", e);
    }
  }

  // Encontrar condição mais frequente num período
  public static String findMostFrequentCondicao(
      int localidadeId, LocalDate startDate, LocalDate endDate)
      throws PersistenceException, RecordNotFoundException {

    try (Connection conn = DataSource.INSTANCE.newConnection();
        PreparedStatement stmt = conn.prepareStatement(FIND_MOST_FREQUENT_CONDICAO_IN_RANGE_SQL)) {

      stmt.setInt(1, localidadeId);
      stmt.setDate(2, java.sql.Date.valueOf(startDate));
      stmt.setDate(3, java.sql.Date.valueOf(endDate));

      try (ResultSet rs = stmt.executeQuery()) {
        if (rs.next()) {
          return rs.getString("condicao");
        }
        throw new RecordNotFoundException(
            "Nenhuma previsão encontrada para o período especificado.");
      }

    } catch (SQLException e) {
      throw new PersistenceException("Erro ao encontrar condição mais frequente.", e);
    }
  }

  // Helper
  private static PrevisaoRowDataGateway load(ResultSet rs) throws SQLException {
    return new PrevisaoRowDataGateway(
        rs.getInt("id"),
        rs.getDate("data_dia").toLocalDate(),
        rs.getString("condicao"),
        rs.getDouble("temperatura"),
        rs.getInt("localidade_id"));
  }
}
