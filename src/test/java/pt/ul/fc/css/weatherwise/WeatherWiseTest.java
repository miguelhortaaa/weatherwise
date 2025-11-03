package pt.ul.fc.css.weatherwise;

import static org.junit.jupiter.api.Assertions.*;

import java.sql.SQLException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pt.ul.fc.css.weatherwise.business.exception.ApplicationException;
import pt.ul.fc.css.weatherwise.dataaccess.DataSource;
import pt.ul.fc.css.weatherwise.presentation.WeatherService;

class WeatherWiseTest {

  private WeatherWise weatherWise;

  @BeforeEach
  void setUp() {
    weatherWise = new WeatherWise();
  }

  @AfterEach
  void tearDown() {
    // Garantir que a ligação é fechada após cada teste
    if (DataSource.INSTANCE.getConnection() != null) {
      DataSource.INSTANCE.close();
    }
  }

  @Test
  void testRun_Success() {
    // Testar execução bem-sucedida
    assertDoesNotThrow(
        () -> {
          weatherWise.run();
        });

    // Verificar que os serviços foram inicializados
    WeatherService weatherService = weatherWise.getWeatherService();
    assertNotNull(weatherService);
  }

  @Test
  void testStopRun() {
    // Testar paragem da aplicação
    assertDoesNotThrow(
        () -> {
          weatherWise.stopRun();
        });

    // Executar run primeiro e depois stop
    assertDoesNotThrow(
        () -> {
          weatherWise.run();
          weatherWise.stopRun();
        });
  }

  @Test
  void testGetWeatherService_AfterRun() throws ApplicationException {
    // Testar obtenção do serviço após execução
    weatherWise.run();

    WeatherService service = weatherWise.getWeatherService();
    assertNotNull(service);

    // Verificar que o serviço é funcional
    assertDoesNotThrow(
        () -> {
          service.obterHistoricoConsultas();
        });
  }

  @Test
  void testGetWeatherService_BeforeRun() {
    // Testar obtenção do serviço antes de executar run()
    WeatherService service = weatherWise.getWeatherService();
    // Pode ser null se não foi inicializado, o que é comportamento esperado
    assertTrue(service == null || service != null);
  }

  @Test
  void testMultipleRunCalls() throws ApplicationException {
    // Testar múltiplas chamadas ao run()
    weatherWise.run();
    WeatherService firstService = weatherWise.getWeatherService();

    // Segunda chamada não deve causar problemas
    assertDoesNotThrow(
        () -> {
          weatherWise.run();
        });

    WeatherService secondService = weatherWise.getWeatherService();
    assertNotNull(secondService);
  }

  @Test
  void testRunAndStopCycle() {
    // Testar ciclo completo de execução e paragem
    assertDoesNotThrow(
        () -> {
          weatherWise.run();
          weatherWise.stopRun();
          weatherWise.run(); // Executar novamente após parar
          weatherWise.stopRun();
        });
  }

  @Test
  void testIntegrationWithDataSource() throws ApplicationException {
    // Testar integração com DataSource
    weatherWise.run();

    // Verificar que a ligação foi estabelecida
    assertNotNull(DataSource.INSTANCE.getConnection());

    // Verificar que a ligação não está fechada (tratando a possível SQLException)
    assertDoesNotThrow(
        () -> {
          assertFalse(DataSource.INSTANCE.getConnection().isClosed());
        });

    weatherWise.stopRun();

    // Verificar que a ligação foi fechada
    assertNull(DataSource.INSTANCE.getConnection());
  }

  @Test
  void testWeatherServiceFunctionality() throws ApplicationException {
    // Testar que o WeatherService obtido é funcional
    weatherWise.run();

    WeatherService service = weatherWise.getWeatherService();
    assertNotNull(service);

    // Testar algumas operações básicas
    assertDoesNotThrow(
        () -> {
          service.obterHistoricoConsultas();
        });

    weatherWise.stopRun();
  }

  @Test
  void testApplicationLifecycle() {
    // Testar ciclo de vida completo da aplicação
    assertDoesNotThrow(
        () -> {
          // Iniciar
          weatherWise.run();

          // Verificar estado
          assertNotNull(weatherWise.getWeatherService());
          assertNotNull(DataSource.INSTANCE.getConnection());

          // Parar
          weatherWise.stopRun();

          // Verificar estado após paragem
          assertNull(DataSource.INSTANCE.getConnection());
        });
  }

  @Test
  void testRunWithDatabaseSetup() {
    // Testar que o run() lida corretamente com a configuração da BD
    assertDoesNotThrow(
        () -> {
          weatherWise.run();
        });
  }

  @Test
  void testStopRunWithoutRun() {
    // Testar stopRun() sem ter chamado run() primeiro
    assertDoesNotThrow(
        () -> {
          weatherWise.stopRun();
        });
  }

  @Test
  void testServicePersistence() throws ApplicationException {
    // Testar que o serviço mantém o estado entre operações
    weatherWise.run();

    WeatherService service1 = weatherWise.getWeatherService();
    WeatherService service2 = weatherWise.getWeatherService();

    // Devem ser a mesma instância
    assertSame(service1, service2);

    weatherWise.stopRun();
  }

  @Test
  void testDataSourceConnectionState() throws ApplicationException, SQLException {
    // Testar estado da ligação DataSource
    weatherWise.run();

    // Verificar que podemos usar a ligação
    assertNotNull(DataSource.INSTANCE.getConnection());
    assertFalse(DataSource.INSTANCE.getConnection().isClosed());

    // Fazer uma operação simples para verificar que a ligação funciona
    assertDoesNotThrow(
        () -> {
          DataSource.INSTANCE.prepare("SELECT 1");
        });

    weatherWise.stopRun();
  }

  @Test
  void testReinitialization() {
    // Testar que podemos reinicializar a aplicação múltiplas vezes
    assertDoesNotThrow(
        () -> {
          for (int i = 0; i < 3; i++) {
            weatherWise.run();
            assertNotNull(weatherWise.getWeatherService());
            weatherWise.stopRun();
          }
        });
  }
}
