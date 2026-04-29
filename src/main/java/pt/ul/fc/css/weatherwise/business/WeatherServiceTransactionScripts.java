package pt.ul.fc.css.weatherwise.business;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import pt.ul.fc.css.weatherwise.business.exception.ApplicationException;
import pt.ul.fc.css.weatherwise.dataaccess.exception.PersistenceException;
import pt.ul.fc.css.weatherwise.dataaccess.exception.RecordNotFoundException;
import pt.ul.fc.css.weatherwise.dataaccess.rdgw.ConsultaRowDataGateway;
import pt.ul.fc.css.weatherwise.dataaccess.rdgw.LocalidadeRowDataGateway;
import pt.ul.fc.css.weatherwise.dataaccess.rdgw.PrevisaoRowDataGateway;
import pt.ul.fc.css.weatherwise.model.Query;
import pt.ul.fc.css.weatherwise.model.WeatherData;

public class WeatherServiceTransactionScripts {

  /**
   * Consulta a previsão atual para uma localidade específica. Primeiro vai buscar a data do dia
   * atual (pelo LocalDate.now()), depois vai à base de dados para obter a previsão. Se não houver
   * previsão registada devolve que não há previsão registada para a localidade/dia. Além disso
   * adiciona a consulta ao registo de consultas.
   *
   * @param autor o autor da consulta
   * @param localidade a localidade para a qual se deseja consultar a previsão
   * @return a previsão atual para a localidade
   * @throws ApplicationException se ocorrer um erro de aplicacao
   */
  public WeatherData consultarPrevisaoAtual(String autor, String localidade)
      throws ApplicationException {

    Integer localidadeId = null;

    // Get localidade and localidadeId
    try {
      localidadeId = LocalidadeRowDataGateway.findByName(localidade).getId();
    } catch (RecordNotFoundException e) {
      throw new ApplicationException("Localidade não encontrada");
    } catch (PersistenceException e) {
      throw new ApplicationException("Erro ao obter localidade");
    }

    PrevisaoRowDataGateway previsaoGateway = null;

    // Get previsao for localidade given todayDate
    try {
      previsaoGateway = PrevisaoRowDataGateway.findByDate(localidadeId, LocalDate.now());
    } catch (RecordNotFoundException e) {
      throw new ApplicationException("Nenhuma previsão encontrada.");
    } catch (PersistenceException e) {
      throw new ApplicationException("Erro ao obter previsão.");
    }

    // Add consulta
    try {
      ConsultaRowDataGateway newConsulta =
          new ConsultaRowDataGateway(autor, Timestamp.valueOf(LocalDateTime.now()), localidadeId);
      newConsulta.insert();
    } catch (PersistenceException e) {
      throw new ApplicationException("Erro ao adicionar consulta.");
    }

    return new WeatherData(
        localidade, previsaoGateway.getCondicao(), previsaoGateway.getTemperatura());
  }

  /**
   * Estima a previsão futura para uma localidade específica com base em dados históricos. Primeiro
   * vai buscar as condições/temperaturas registadas nos @param dias dias na localidade @param
   * localidade e depois estima a previsão futura através da moda.
   *
   * @param autor o autor da consulta
   * @param localidade a localidade para a qual se deseja estimar a previsão
   * @param dias o número de dias para a qual se deseja estimar a previsão
   * @return a condição futura para a localidade, devolve a última moda com valor mais alto
   * @throws ApplicationException se ocorrer um erro de aplicacao (ou se não houver previsões
   *     registadas)
   */
  public String estimarPrevisao(String autor, String localidade, int dias)
      throws ApplicationException {

    Integer localidadeId = null;

    // Get localidade and localidadeId
    try {
      localidadeId = LocalidadeRowDataGateway.findByName(localidade).getId();
    } catch (RecordNotFoundException e) {
      throw new ApplicationException("Localidade não encontrada");
    } catch (PersistenceException e) {
      throw new ApplicationException("Erro ao obter localidade");
    }

    List<PrevisaoRowDataGateway> previsoes = null;

    // Get last N previsions for localidade
    try {
      previsoes = PrevisaoRowDataGateway.findLastNDays(localidadeId, dias);
    } catch (PersistenceException e) {
      throw new ApplicationException("Erro ao obter previsões.");
    }

    // Check if previsoes has dias number of forecasts
    if (previsoes.size() != dias) {
      throw new ApplicationException(
          "Não foram encontradas previsões suficientes. Encontradas "
              + previsoes.size()
              + " de "
              + dias
              + ".");
    }

    Map<String, Integer> modaCount = new HashMap<>();

    // Iterate over previsions and add to modaCount
    for (PrevisaoRowDataGateway previsao : previsoes) {
      modaCount.put(previsao.getCondicao(), modaCount.getOrDefault(previsao.getCondicao(), 0) + 1);
    }

    // Get moda (2 phase)
    String moda = null;
    int maxCount = 0;

    for (Integer count : modaCount.values()) {
      if (count > maxCount) {
        maxCount = count;
      }
    }

    for (PrevisaoRowDataGateway previsao : previsoes) {
      String currentCondicao = previsao.getCondicao();
      if (modaCount.get(currentCondicao) == maxCount) {
        moda = currentCondicao;
        break;
      }
    }

    return moda;
  }

  /**
   * Estima a previsão futura para uma localidade específica usando coordenadas.
   *
   * @param autor o autor da consulta
   * @param latitude a latitude da localidade
   * @param longitude a longitude da localidade
   * @param dias o número de dias para a qual se deseja estimar a previsão
   * @return a condição futura para a localidade, devolve a última moda com valor mais alto
   * @throws ApplicationException se ocorrer um erro de aplicacao (ou se não houver previsões
   *     registadas)
   */
  public String estimarPrevisao(String autor, double latitude, double longitude, int dias)
      throws ApplicationException {

    Integer localidadeId = null;

    // Get localidade and localidadeId
    try {
      localidadeId = LocalidadeRowDataGateway.findByCoordinates(latitude, longitude).getId();
    } catch (RecordNotFoundException e) {
      throw new ApplicationException("Localidade não encontrada para as coordenadas fornecidas");
    } catch (PersistenceException e) {
      throw new ApplicationException("Erro ao obter localidade");
    }

    List<PrevisaoRowDataGateway> previsoes = null;

    // Get last N previsions for localidade
    try {
      previsoes = PrevisaoRowDataGateway.findLastNDays(localidadeId, dias);
    } catch (PersistenceException e) {
      throw new ApplicationException("Erro ao obter previsões.");
    }

    // Check if previsoes has dias number of forecasts
    if (previsoes.size() != dias) {
      throw new ApplicationException(
          "Não foram encontradas previsões suficientes. Encontradas "
              + previsoes.size()
              + " de "
              + dias
              + ".");
    }

    Map<String, Integer> modaCount = new HashMap<>();

    // Iterate over previsions and add to modaCount
    for (PrevisaoRowDataGateway previsao : previsoes) {
      modaCount.put(previsao.getCondicao(), modaCount.getOrDefault(previsao.getCondicao(), 0) + 1);
    }

    // Get moda (2 phase)
    String moda = null;
    int maxCount = 0;

    for (Integer count : modaCount.values()) {
      if (count > maxCount) {
        maxCount = count;
      }
    }

    for (PrevisaoRowDataGateway previsao : previsoes) {
      String currentCondicao = previsao.getCondicao();
      if (modaCount.get(currentCondicao) == maxCount) {
        moda = currentCondicao;
        break;
      }
    }

    return moda;
  }

  /**
   * Estima a temperatura média futura para uma localidade específica com base em dados históricos.
   * Calcula a média das temperaturas dos últimos N dias.
   *
   * @param autor o autor da consulta
   * @param localidade a localidade para a qual se deseja estimar a temperatura
   * @param dias o número de dias para calcular a média
   * @return a temperatura média dos últimos N dias
   * @throws ApplicationException se ocorrer um erro de aplicacao (ou se não houver previsões
   *     registadas)
   */
  public double estimarTemperatura(String autor, String localidade, int dias)
      throws ApplicationException {

    Integer localidadeId = null;

    // Get localidade and localidadeId
    try {
      localidadeId = LocalidadeRowDataGateway.findByName(localidade).getId();
    } catch (RecordNotFoundException e) {
      throw new ApplicationException("Localidade não encontrada");
    } catch (PersistenceException e) {
      throw new ApplicationException("Erro ao obter localidade");
    }

    List<PrevisaoRowDataGateway> previsoes = null;

    // Get last N previsions for localidade
    try {
      previsoes = PrevisaoRowDataGateway.findLastNDays(localidadeId, dias);
    } catch (PersistenceException e) {
      throw new ApplicationException("Erro ao obter previsões.");
    }

    // Check if previsoes has dias number of forecasts
    if (previsoes.size() != dias) {
      throw new ApplicationException(
          "Não foram encontradas previsões suficientes. Encontradas "
              + previsoes.size()
              + " de "
              + dias
              + ".");
    }

    // Calculate average temperature
    double somaTemperaturas = 0.0;
    for (PrevisaoRowDataGateway previsao : previsoes) {
      somaTemperaturas += previsao.getTemperatura();
    }

    return somaTemperaturas / dias;
  }

  /**
   * Estima a temperatura média futura para uma localidade específica usando coordenadas.
   *
   * @param autor o autor da consulta
   * @param latitude a latitude da localidade
   * @param longitude a longitude da localidade
   * @param dias o número de dias para calcular a média
   * @return a temperatura média dos últimos N dias
   * @throws ApplicationException se ocorrer um erro de aplicacao (ou se não houver previsões
   *     registadas)
   */
  public double estimarTemperatura(String autor, double latitude, double longitude, int dias)
      throws ApplicationException {

    Integer localidadeId = null;

    // Get localidade and localidadeId
    try {
      localidadeId = LocalidadeRowDataGateway.findByCoordinates(latitude, longitude).getId();
    } catch (RecordNotFoundException e) {
      throw new ApplicationException("Localidade não encontrada para as coordenadas fornecidas");
    } catch (PersistenceException e) {
      throw new ApplicationException("Erro ao obter localidade");
    }

    List<PrevisaoRowDataGateway> previsoes = null;

    // Get last N previsions for localidade
    try {
      previsoes = PrevisaoRowDataGateway.findLastNDays(localidadeId, dias);
    } catch (PersistenceException e) {
      throw new ApplicationException("Erro ao obter previsões.");
    }

    // Check if previsoes has dias number of forecasts
    if (previsoes.size() != dias) {
      throw new ApplicationException(
          "Não foram encontradas previsões suficientes. Encontradas "
              + previsoes.size()
              + " de "
              + dias
              + ".");
    }

    // Calculate average temperature
    double somaTemperaturas = 0.0;
    for (PrevisaoRowDataGateway previsao : previsoes) {
      somaTemperaturas += previsao.getTemperatura();
    }

    return somaTemperaturas / dias;
  }

  /**
   * Atualiza a previsão para uma localidade específica. Atualiza ou cria (caso não exista) a
   * previsão para a localidade (que também é criada caso não exista) e data especificadas.
   *
   * @param localidade a localidade para a qual se deseja atualizar a previsão
   * @param data a data para a qual se deseja atualizar a previsão
   * @param condicao a condição climática para a data e localidade
   * @param temperatura a temperatura para a data e localidade
   * @throws ApplicationException se ocorrer um erro de aplicacao
   */
  public void atualizarPrevisao(String localidade, LocalDate data, String condicao, int temperatura)
      throws ApplicationException {

    Integer localidadeId = null;

    // Get localidade and localidadeId
    try {
      localidadeId = LocalidadeRowDataGateway.findByName(localidade).getId();
    } catch (RecordNotFoundException e) {
      LocalidadeRowDataGateway newLocalidade = new LocalidadeRowDataGateway(localidade);
      try {
        newLocalidade.insert();
      } catch (PersistenceException e1) {
        throw new ApplicationException("Erro de persistencia ao criar localidade");
      }
      localidadeId = newLocalidade.getId();
    } catch (PersistenceException e) {
      throw new ApplicationException("Erro de persistencia ao obter localidade");
    }

    PrevisaoRowDataGateway previsao = null;

    // Get previsao for localidade given todayDate
    try {
      previsao = PrevisaoRowDataGateway.findByDate(localidadeId, data);
    } catch (RecordNotFoundException e) {
      // if not found, create a new one
      previsao = new PrevisaoRowDataGateway(data, condicao, temperatura, localidadeId);
    } catch (PersistenceException e) {
      throw new ApplicationException("Erro ao obter previsão.");
    }

    // Insert/Update previsao
    try {
      previsao.insertOrUpdate();
    } catch (PersistenceException e) {
      throw new ApplicationException("Erro ao inserir/atualizar previsão.");
    }
  }

  /**
   * Obtém o histórico de consultas realizadas ao sistema.
   *
   * @return o histórico de consultas numa lista de objetos Query
   * @throws ApplicationException se ocorrer um erro de aplicacao
   */
  public List<Query> obterHistoricoConsultas() throws ApplicationException {

    try {
      List<ConsultaRowDataGateway> consultas = ConsultaRowDataGateway.findAll();
      List<Query> queries = new ArrayList<>();

      // To optimize a bit
      Map<Integer, String> idToLocalidade = new HashMap<>();

      for (ConsultaRowDataGateway consulta : consultas) {
        String autor = consulta.getAutor();
        int localidadeId = consulta.getLocalidadeId();

        String localidade = idToLocalidade.get(localidadeId);
        if (localidade == null) {
          localidade = LocalidadeRowDataGateway.find(localidadeId).getNome();
          idToLocalidade.put(localidadeId, localidade);
        }

        LocalDateTime dateTime = consulta.getDataHora().toLocalDateTime();
        Query query = new Query(autor, localidade, dateTime);
        queries.add(query);
      }

      return queries;

    } catch (PersistenceException e) {
      throw new ApplicationException("Erro ao obter historico de consultas.");
    }
  }

  /** Conta quantas vezes uma localidade foi consultada */
  public int contarConsultasPorLocalidade(String localidade) throws ApplicationException {
    try {
      LocalidadeRowDataGateway localidadeGateway = LocalidadeRowDataGateway.findByName(localidade);
      return ConsultaRowDataGateway.countByLocalidade(localidadeGateway.getId());
    } catch (RecordNotFoundException e) {
      throw new ApplicationException("Localidade não encontrada: " + localidade);
    } catch (PersistenceException e) {
      throw new ApplicationException("Erro ao contar consultas para " + localidade);
    }
  }

  /** Encontra o utilizador com mais consultas para uma localidade */
  public String[] encontrarTopUtilizadorPorLocalidade(String localidade)
      throws ApplicationException {
    try {
      LocalidadeRowDataGateway localidadeGateway = LocalidadeRowDataGateway.findByName(localidade);
      return ConsultaRowDataGateway.findTopUserByLocalidade(localidadeGateway.getId());
    } catch (RecordNotFoundException e) {
      throw new ApplicationException("Localidade não encontrada: " + localidade);
    } catch (PersistenceException e) {
      throw new ApplicationException("Erro ao encontrar top utilizador para " + localidade);
    }
  }
}
