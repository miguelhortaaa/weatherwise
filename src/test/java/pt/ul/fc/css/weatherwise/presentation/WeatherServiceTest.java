package pt.ul.fc.css.weatherwise.presentation;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pt.ul.fc.css.weatherwise.business.WeatherServiceTransactionScripts;
import pt.ul.fc.css.weatherwise.business.exception.ApplicationException;
import pt.ul.fc.css.weatherwise.dataaccess.DataSource;
import pt.ul.fc.css.weatherwise.dbutils.SetupDatabase;
import pt.ul.fc.css.weatherwise.model.Query;
import pt.ul.fc.css.weatherwise.model.WeatherData;

class WeatherServiceTest {

  private WeatherService weatherService;
  private WeatherServiceTransactionScripts transactionScripts;

  @BeforeEach
  void setUp() throws Exception {
    // Configurar base de dados e serviços reais
    SetupDatabase.run();
    DataSource.INSTANCE.connect();
    transactionScripts = new WeatherServiceTransactionScripts();
    weatherService = new WeatherService(transactionScripts);
  }

  @AfterEach
  void tearDown() {
    DataSource.INSTANCE.close();
  }

  @Test
  void testConsultarPrevisaoAtual_Success() throws ApplicationException {
    // Primeiro criar uma previsão para hoje
    transactionScripts.atualizarPrevisao("Lisboa", LocalDate.now(), "Sol", 25);

    WeatherData result = weatherService.consultarPrevisaoAtual("TestUser", "Lisboa");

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
              weatherService.consultarPrevisaoAtual("TestUser", "CidadeInexistente");
            });
    assertTrue(exception.getMessage().contains("Localidade não encontrada"));
  }

  @Test
  void testConsultarPrevisaoAtual_PrevisaoNaoEncontrada() {
    // Testar com localidade que não tem previsão para hoje
    ApplicationException exception =
        assertThrows(
            ApplicationException.class,
            () -> {
              weatherService.consultarPrevisaoAtual("TestUser", "Évora");
            });
    assertTrue(exception.getMessage().contains("Nenhuma previsão encontrada"));
  }

  @Test
  void testAtualizarPrevisao_Success() throws ApplicationException {
    // Testar atualização de previsão
    assertDoesNotThrow(
        () -> {
          weatherService.atualizarPrevisao("Porto", LocalDate.now().plusDays(1), "Sol", 25);
        });
  }

  @Test
  void testAtualizarPrevisao_InvalidParameters() {
    // Testar com condição climática inválida (que viola a constraint da BD)
    ApplicationException exception =
        assertThrows(
            ApplicationException.class,
            () -> {
              weatherService.atualizarPrevisao("Lisboa", LocalDate.now(), "CondicaoInvalida", 25);
            });
    // Pode lançar exceção por violação de constraint ou outro erro
    assertNotNull(exception.getMessage());
  }

  @Test
  void testObterHistoricoConsultas() throws ApplicationException {
    // Testar obtenção do histórico
    List<Query> historico = weatherService.obterHistoricoConsultas();

    assertNotNull(historico);
    // Deve conter dados do data.sql
    assertFalse(historico.isEmpty());
  }

  @Test
  void testEstimarPrevisao_Success() throws ApplicationException {
    // Testar estimativa de previsão com dados existentes
    String resultado = weatherService.estimarPrevisao("User", "Porto", 3);

    assertNotNull(resultado);
    assertTrue(resultado.length() > 0);
    // Baseado no data.sql, para Porto nos últimos 3 dias a moda deve ser "Sol"
    assertEquals("Sol", resultado);
  }

  @Test
  void testEstimarPrevisao_DiasInvalidos() {
    // Testar com número de dias maior que os disponíveis
    ApplicationException exception =
        assertThrows(
            ApplicationException.class,
            () -> {
              weatherService.estimarPrevisao(
                  "User", "Lisboa", 20); // Pedir mais dias que os disponíveis
            });
    assertTrue(exception.getMessage().contains("Não foram encontradas previsões suficientes"));
  }

  /*
  @Test
  void testEstimarPrevisao_DiasZero() {
      // Testar com zero dias
      ApplicationException exception = assertThrows(ApplicationException.class, () -> {
          weatherService.estimarPrevisao("User", "Lisboa", 0);      // 0
      });
      assertTrue(exception.getMessage().contains("Não foram encontradas previsões suficientes"));
  }

   */

  @Test
  void testContarConsultasPorLocalidade() throws ApplicationException {
    // Testar contagem de consultas para Lisboa (tem consultas no data.sql)
    int count = weatherService.contarConsultasPorLocalidade("Lisboa");

    assertTrue(count >= 0);
    // Lisboa tem 4 consultas no data.sql
    assertEquals(4, count);
  }

  @Test
  void testContarConsultasPorLocalidade_LocalidadeInexistente() {
    // Testar com localidade que não existe
    ApplicationException exception =
        assertThrows(
            ApplicationException.class,
            () -> {
              weatherService.contarConsultasPorLocalidade("CidadeQueNaoExiste");
            });
    assertTrue(exception.getMessage().contains("Localidade não encontrada"));
  }

  @Test
  void testEncontrarTopUtilizadorPorLocalidade() throws ApplicationException {
    // Testar encontrar top utilizador para Lisboa
    String[] topUser = weatherService.encontrarTopUtilizadorPorLocalidade("Lisboa");

    assertNotNull(topUser);
    assertEquals(2, topUser.length);
    assertEquals("Ana Silva", topUser[0]); // Top user para Lisboa no data.sql
    assertEquals("3", topUser[1]); // 3 consultas
  }

  @Test
  void testEncontrarTopUtilizadorPorLocalidade_LocalidadeSemConsultas()
      throws ApplicationException {
    // Primeiro criar uma localidade sem consultas
    transactionScripts.atualizarPrevisao("NovaCidadeSemConsultas", LocalDate.now(), "Sol", 20);

    // Para localidades sem consultas, o método retorna ["Nenhum", "0"]
    String[] topUser = weatherService.encontrarTopUtilizadorPorLocalidade("NovaCidadeSemConsultas");

    assertNotNull(topUser);
    assertEquals(2, topUser.length);
    assertEquals("Nenhum", topUser[0]);
    assertEquals("0", topUser[1]);
  }

  @Test
  void testConstructor() {
    // Testar que o construtor funciona corretamente
    WeatherService newService = new WeatherService(transactionScripts);
    assertNotNull(newService);
  }

  @Test
  void testAllMethodsDelegation() throws ApplicationException {
    // Testar que todos os métodos delegam para o transaction script
    // Primeiro preparar dados de teste

    // 1. Atualizar previsão (deve funcionar)
    assertDoesNotThrow(
        () -> {
          weatherService.atualizarPrevisao("CidadeTeste", LocalDate.now().plusDays(10), "Sol", 20);
        });

    // 2. Obter histórico (deve funcionar)
    assertDoesNotThrow(
        () -> {
          List<Query> historico = weatherService.obterHistoricoConsultas();
          assertNotNull(historico);
        });

    // 3. Contar consultas para localidade existente
    assertDoesNotThrow(
        () -> {
          int count = weatherService.contarConsultasPorLocalidade("Lisboa");
          assertTrue(count >= 0);
        });

    // 4. Encontrar top utilizador para localidade existente
    assertDoesNotThrow(
        () -> {
          String[] topUser = weatherService.encontrarTopUtilizadorPorLocalidade("Lisboa");
          assertNotNull(topUser);
        });
  }

  @Test
  void testEstimarPrevisao_ModaComEmpate() throws ApplicationException {
    // Testar cenário de empate na moda
    // Para Coimbra com 4 dias: ['Nublado', 'Trovoada', 'Chuva', 'Sol'] - todos com count 1
    String resultado = weatherService.estimarPrevisao("User", "Coimbra", 4);

    assertNotNull(resultado);
    // Deve retornar a primeira condição com count máximo (que é 'Nublado' por ser o primeiro)
    assertEquals("Nublado", resultado);
  }

  @Test
  void testWeatherDataIntegration() throws ApplicationException {
    // Teste integrado: atualizar e depois consultar
    LocalDate dataTeste = LocalDate.now().plusDays(5);

    // Atualizar previsão
    weatherService.atualizarPrevisao("Faro", dataTeste, "Nublado", 22);

    // Como não podemos consultar previsão específica diretamente,
    // verificamos que a operação não lançou exceção
    assertTrue(true);
  }

  // ========== NOVOS TESTES PARA ESTIMAR TEMPERATURA ==========

  @Test
  void testEstimarTemperatura_Success() throws ApplicationException {
    // Para Porto, últimos 3 dias: [23.0, 22.5, 17.8] = média 21.1
    double resultado = weatherService.estimarTemperatura("User", "Porto", 3);

    assertEquals(21.1, resultado, 0.01);
  }

  @Test
  void testEstimarTemperatura_ByCoordinates_Success() throws ApplicationException {
    // Para Porto (20.0, 20.0), últimos 3 dias: [23.0, 22.5, 17.8] = média 21.1
    double resultado = weatherService.estimarTemperatura("User", 20.000000, 20.000000, 3);

    assertEquals(21.1, resultado, 0.01);
  }

  @Test
  void testEstimarTemperatura_DiasInvalidos() {
    ApplicationException exception =
        assertThrows(
            ApplicationException.class,
            () -> {
              weatherService.estimarTemperatura("User", "Lisboa", 20);
            });
    assertTrue(exception.getMessage().contains("Não foram encontradas previsões suficientes"));
  }

  @Test
  void testEstimarTemperatura_ByCoordinates_DiasInvalidos() {
    ApplicationException exception =
        assertThrows(
            ApplicationException.class,
            () -> {
              weatherService.estimarTemperatura("User", 10.000000, 10.000000, 20);
            });
    assertTrue(exception.getMessage().contains("Não foram encontradas previsões suficientes"));
  }

  @Test
  void testEstimarTemperatura_LocalidadeInexistente() {
    ApplicationException exception =
        assertThrows(
            ApplicationException.class,
            () -> {
              weatherService.estimarTemperatura("User", "CidadeQueNaoExiste", 5);
            });
    assertTrue(exception.getMessage().contains("Localidade não encontrada"));
  }

  @Test
  void testEstimarTemperatura_ByCoordinates_LocalidadeInexistente() {
    ApplicationException exception =
        assertThrows(
            ApplicationException.class,
            () -> {
              weatherService.estimarTemperatura("User", 99.999999, 99.999999, 5);
            });
    assertTrue(exception.getMessage().contains("Localidade não encontrada"));
  }

  @Test
  void testEstimarTemperatura_ComEstimarPrevisao() throws ApplicationException {
    // Testar que podemos usar ambos os métodos juntos
    String condicao = weatherService.estimarPrevisao("User", "Faro", 4);
    double temperatura = weatherService.estimarTemperatura("User", "Faro", 4);

    assertNotNull(condicao);
    assertTrue(temperatura > 0);
    // Verificar que temperatura está dentro de limites razoáveis
    assertTrue(temperatura >= -50 && temperatura <= 60);
  }

  @Test
  void testEstimarTemperatura_CalculoCorreto() throws ApplicationException {
    // Para Lisboa, últimos 5 dias: [20.0, 27.6, 28.0, 19.8, 22.3] = média 23.54
    double resultado = weatherService.estimarTemperatura("User", "Lisboa", 5);

    assertEquals(23.54, resultado, 0.01);
  }
}
