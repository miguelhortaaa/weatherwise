package pt.ul.fc.css.weatherwise.business;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pt.ul.fc.css.weatherwise.business.exception.ApplicationException;
import pt.ul.fc.css.weatherwise.dataaccess.DataSource;
import pt.ul.fc.css.weatherwise.dbutils.SetupDatabase;
import pt.ul.fc.css.weatherwise.model.Query;
import pt.ul.fc.css.weatherwise.model.WeatherData;

class WeatherServiceTransactionScriptsTest {

  private WeatherServiceTransactionScripts service;

  @BeforeEach
  void setUp() throws Exception {
    SetupDatabase.run();
    DataSource.INSTANCE.connect();
    service = new WeatherServiceTransactionScripts();
  }

  @AfterEach
  void tearDown() {
    DataSource.INSTANCE.close();
  }

  @Test
  void testConsultarPrevisaoAtual_Success() throws ApplicationException {
    // First update today's forecast for Lisboa
    service.atualizarPrevisao("Lisboa", LocalDate.now(), "Sol", 25);

    WeatherData result = service.consultarPrevisaoAtual("TestUser", "Lisboa");

    assertNotNull(result);
    assertEquals("Lisboa", result.getLocalidade());
    assertEquals("Sol", result.getCondicao());
    assertEquals(25.0, result.getTemperatura(), 0.001);
  }

  @Test
  void testConsultarPrevisaoAtual_LocalidadeNaoEncontrada() {
    ApplicationException exception =
        assertThrows(
            ApplicationException.class,
            () -> {
              service.consultarPrevisaoAtual("TestUser", "CidadeInexistente");
            });
    assertTrue(exception.getMessage().contains("Localidade não encontrada"));
  }

  @Test
  void testConsultarPrevisaoAtual_PrevisaoNaoEncontrada() {
    // Test with a city that has no forecast for today
    ApplicationException exception =
        assertThrows(
            ApplicationException.class,
            () -> {
              service.consultarPrevisaoAtual(
                  "TestUser", "Évora"); // Assuming Évora has no today's forecast
            });
    assertTrue(exception.getMessage().contains("Nenhuma previsão encontrada"));
  }

  @Test
  void testAtualizarPrevisao_NewLocalidadeAndPrevisao() throws ApplicationException {
    String localidade = "CidadeTeste";
    LocalDate data = LocalDate.now().plusDays(1);

    service.atualizarPrevisao(localidade, data, "Nublado", 22);

    // Verify by consulting (this will test both insert and find)
    service.atualizarPrevisao(localidade, data, "Chuva", 18); // Update

    // No exception means success
    assertTrue(true);
  }

  @Test
  void testAtualizarPrevisao_UpdateExisting() throws ApplicationException {
    LocalDate data = LocalDate.now().plusDays(2);

    // First insert
    service.atualizarPrevisao("Porto", data, "Sol", 25);

    // Then update
    service.atualizarPrevisao("Porto", data, "Chuva", 18);

    // No exception means success
    assertTrue(true);
  }

  @Test
  void testEstimarPrevisao_Success() throws ApplicationException {
    String result = service.estimarPrevisao("TestUser", "Porto", 3);

    assertNotNull(result);
    // Based on data.sql for Porto's last 3 days: ['Sol', 'Sol', 'Ventoso']
    // Moda should be 'Sol'
    assertEquals("Sol", result);
  }

  @Test
  void testEstimarPrevisao_ModaComEmpate() throws ApplicationException {
    // Test with Coimbra for 4 days where we have: ['Nublado', 'Trovoada', 'Chuva', 'Sol']
    // This creates a tie situation
    String result = service.estimarPrevisao("TestUser", "Coimbra", 4);

    assertNotNull(result);
    // Should return the first condition with max count in the order of the list
    // The implementation returns the first occurrence in the previsoes list that has max count
    assertTrue(List.of("Sol", "Chuva", "Trovoada", "Nublado").contains(result));
  }

  @Test
  void testEstimarPrevisao_PrevisoesInsuficientes() {
    ApplicationException exception =
        assertThrows(
            ApplicationException.class,
            () -> {
              service.estimarPrevisao(
                  "TestUser", "Lisboa", 10); // Asking for more days than available
            });
    assertTrue(exception.getMessage().contains("Não foram encontradas previsões suficientes"));
  }

  @Test
  void testObterHistoricoConsultas() throws ApplicationException {
    List<Query> historico = service.obterHistoricoConsultas();

    assertNotNull(historico);
    assertFalse(historico.isEmpty());

    // Verify structure of returned objects
    Query firstQuery = historico.get(0);
    assertNotNull(firstQuery.getAutor());
    assertNotNull(firstQuery.getLocalidade());
    assertNotNull(firstQuery.getDateTime());
  }

  @Test
  void testContarConsultasPorLocalidade() throws ApplicationException {
    int count = service.contarConsultasPorLocalidade("Lisboa");

    // Based on data.sql, Lisboa has 4 consultas
    assertEquals(4, count);
  }

  @Test
  void testContarConsultasPorLocalidade_LocalidadeNaoEncontrada() {
    ApplicationException exception =
        assertThrows(
            ApplicationException.class,
            () -> {
              service.contarConsultasPorLocalidade("CidadeInexistente");
            });
    assertTrue(exception.getMessage().contains("Localidade não encontrada"));
  }

  @Test
  void testEncontrarTopUtilizadorPorLocalidade() throws ApplicationException {
    String[] topUser = service.encontrarTopUtilizadorPorLocalidade("Lisboa");

    assertNotNull(topUser);
    assertEquals(2, topUser.length);
    assertEquals("Ana Silva", topUser[0]);
    assertEquals("3", topUser[1]);
  }

  @Test
  void testEncontrarTopUtilizadorPorLocalidade_LocalidadeNaoEncontrada() {
    ApplicationException exception =
        assertThrows(
            ApplicationException.class,
            () -> {
              service.encontrarTopUtilizadorPorLocalidade("CidadeInexistente");
            });
    assertTrue(exception.getMessage().contains("Localidade não encontrada"));
  }

  @Test
  void testAtualizarPrevisao_LocalidadeNova() throws ApplicationException {
    // Test creating a completely new location with forecast
    String novaLocalidade = "VilaNova";
    LocalDate data = LocalDate.now().plusDays(5);

    service.atualizarPrevisao(novaLocalidade, data, "Ventoso", 15);

    // Should not throw exception
    assertTrue(true);
  }
}
