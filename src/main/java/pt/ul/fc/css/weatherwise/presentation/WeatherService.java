package pt.ul.fc.css.weatherwise.presentation;

import java.time.LocalDate;
import java.util.List;
import pt.ul.fc.css.weatherwise.business.WeatherServiceTransactionScripts;
import pt.ul.fc.css.weatherwise.business.exception.ApplicationException;
import pt.ul.fc.css.weatherwise.model.Query;
import pt.ul.fc.css.weatherwise.model.WeatherData;

public class WeatherService {

  private WeatherServiceTransactionScripts weatherTS;

  public WeatherService(WeatherServiceTransactionScripts weatherTS) {
    this.weatherTS = weatherTS;
  }

  /** Consulta a previsão atual para uma localidade */
  public WeatherData consultarPrevisaoAtual(String autor, String localidade)
      throws ApplicationException {
    return weatherTS.consultarPrevisaoAtual(autor, localidade);
  }

  /** Atualiza ou cria uma previsão para uma localidade e data específicas */
  public void atualizarPrevisao(String localidade, LocalDate data, String condicao, int temperatura)
      throws ApplicationException {
    weatherTS.atualizarPrevisao(localidade, data, condicao, temperatura);
  }

  /** Obtém o histórico completo de consultas */
  public List<Query> obterHistoricoConsultas() throws ApplicationException {
    return weatherTS.obterHistoricoConsultas();
  }

  /** Estima a previsão futura baseada nos últimos N dias */
  public String estimarPrevisao(String autor, String localidade, int dias)
      throws ApplicationException {
    return weatherTS.estimarPrevisao(autor, localidade, dias);
  }

  /** Estima a previsão futura baseada nos últimos N dias usando coordenadas */
  public String estimarPrevisao(String autor, double latitude, double longitude, int dias)
      throws ApplicationException {
    return weatherTS.estimarPrevisao(autor, latitude, longitude, dias);
  }

  /** Estima a temperatura média futura baseada nos últimos N dias */
  public double estimarTemperatura(String autor, String localidade, int dias)
      throws ApplicationException {
    return weatherTS.estimarTemperatura(autor, localidade, dias);
  }

  /** Estima a temperatura média futura baseada nos últimos N dias usando coordenadas */
  public double estimarTemperatura(String autor, double latitude, double longitude, int dias)
      throws ApplicationException {
    return weatherTS.estimarTemperatura(autor, latitude, longitude, dias);
  }

  /** Conta quantas vezes uma localidade foi consultada */
  public int contarConsultasPorLocalidade(String localidade) throws ApplicationException {
    return weatherTS.contarConsultasPorLocalidade(localidade);
  }

  /** Encontra o utilizador com mais consultas para uma localidade */
  public String[] encontrarTopUtilizadorPorLocalidade(String localidade)
      throws ApplicationException {
    return weatherTS.encontrarTopUtilizadorPorLocalidade(localidade);
  }
}
