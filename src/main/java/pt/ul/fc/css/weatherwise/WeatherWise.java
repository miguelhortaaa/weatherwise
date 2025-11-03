package pt.ul.fc.css.weatherwise;

import pt.ul.fc.css.weatherwise.business.WeatherServiceTransactionScripts;
import pt.ul.fc.css.weatherwise.business.exception.ApplicationException;
import pt.ul.fc.css.weatherwise.dataaccess.DataSource;
import pt.ul.fc.css.weatherwise.dataaccess.exception.PersistenceException;
import pt.ul.fc.css.weatherwise.presentation.WeatherService;

public class WeatherWise {

  private WeatherService weatherService;

  public void run() throws ApplicationException {
    try {

      // Configurar base de dados
      // ATENÇÃO: talvez dê erro e terá que ser apagada/Comentada
      // SetupDatabase.run();

      // Estabelecer conexão com a base de dados
      DataSource.INSTANCE.connect();
      System.out.println("Conexão à base de dados estabelecida.");

      // Inicializar os serviços
      weatherService = new WeatherService(new WeatherServiceTransactionScripts());
      System.out.println("Serviços inicializados com sucesso.");

    } catch (PersistenceException e) {
      throw new ApplicationException("Erro ao iniciar a aplicação WeatherWise", e);
    }
  }

  public void stopRun() {
    // Fechar a conexão com a base de dados
    DataSource.INSTANCE.close();
    System.out.println("Aplicação WeatherWise encerrada.");
  }

  public WeatherService getWeatherService() {
    return weatherService;
  }
}
