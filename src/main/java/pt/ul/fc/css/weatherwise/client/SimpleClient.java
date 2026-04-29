package pt.ul.fc.css.weatherwise.client;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.List;
import pt.ul.fc.css.weatherwise.business.WeatherServiceTransactionScripts;
import pt.ul.fc.css.weatherwise.business.exception.ApplicationException;
import pt.ul.fc.css.weatherwise.dataaccess.DataSource;
import pt.ul.fc.css.weatherwise.dataaccess.exception.PersistenceException;
import pt.ul.fc.css.weatherwise.dataaccess.rdgw.ConsultaRowDataGateway;
import pt.ul.fc.css.weatherwise.dataaccess.rdgw.LocalidadeRowDataGateway;
import pt.ul.fc.css.weatherwise.dataaccess.rdgw.PrevisaoRowDataGateway;
import pt.ul.fc.css.weatherwise.dbutils.SetupDatabase;
import pt.ul.fc.css.weatherwise.model.Query;
import pt.ul.fc.css.weatherwise.model.WeatherData;

/** Cliente simples para testar a ligação à BD e as RDGW. */
public class SimpleClient {

  public static void main(String[] args) {
    try {
      // 1. Configurar e criar a BD
      SetupDatabase.run();

      // 2. Reabrir ligação (SetupDatabase fecha-a no final)
      DataSource.INSTANCE.connect();
      System.out.println("Ligação confirmada.");

      // 3. Inserir e ler localidades
      LocalidadeRowDataGateway nova = new LocalidadeRowDataGateway("Braga");
      nova.insert();
      System.out.println("Localidade inserida com ID " + nova.getId());

      // 4. Inserir previsão
      PrevisaoRowDataGateway previsao =
          new PrevisaoRowDataGateway(LocalDate.now(), "Sol", 26.7, nova.getId());
      previsao.insertOrUpdate();
      System.out.println("Previsão registada para " + nova.getNome());

      // 5. Inserir consulta
      ConsultaRowDataGateway consulta =
          new ConsultaRowDataGateway(
              "duarte", Timestamp.valueOf(java.time.LocalDateTime.now()), nova.getId());
      consulta.insert();
      System.out.println("Consulta registada.");

      System.out.println("=== WeatherServiceTransactionScripts Tests ===");

      WeatherServiceTransactionScripts service = new WeatherServiceTransactionScripts();

      // Teste: consultar previsão atual
      try {
        WeatherData data = service.consultarPrevisaoAtual("Artur", "Lisboa");
        System.out.println(
            "[Consultar Previsão Atual] Lisboa -> "
                + data.getCondicao()
                + " "
                + data.getTemperatura()
                + "ºC");
      } catch (ApplicationException e) {
        System.err.println("[Consultar Previsão Atual] Erro: " + e.getMessage());
      }

      // Teste: atualizar/criar previsão
      try {
        LocalDate dataHoje = LocalDate.now();
        service.atualizarPrevisao("Lisboa", dataHoje, "Nublado", 20);
        System.out.println(
            "[Atualizar Previsão] Previsão de Lisboa para " + dataHoje + " atualizada/criada.");
      } catch (ApplicationException e) {
        System.err.println("[Atualizar Previsão] Erro: " + e.getMessage());
      }

      // Teste: consultar previsão atual
      try {
        WeatherData data = service.consultarPrevisaoAtual("Artur", "Lisboa");
        System.out.println(
            "[Consultar Previsão Atual] Lisboa -> "
                + data.getCondicao()
                + " "
                + data.getTemperatura()
                + "ºC");
      } catch (ApplicationException e) {
        System.err.println("[Consultar Previsão Atual] Erro: " + e.getMessage());
      }

      // Teste: obter histórico de consultas
      try {
        List<Query> historico = service.obterHistoricoConsultas();
        System.out.println("[Histórico de Consultas]");
        for (Query q : historico) {
          System.out.println(
              " - "
                  + q.getAutor()
                  + " consultou "
                  + q.getLocalidade()
                  + " em "
                  + q.getDateTimeFormatted());
        }
      } catch (ApplicationException e) {
        System.err.println("[Histórico de Consultas] Erro: " + e.getMessage());
      }

      // Teste: estimar previsão futura
      try {
        String estimada = service.estimarPrevisao("Duarte", "Lisboa", 5);
        System.out.println("[Estimar Previsão] Estimada para Lisboa (últimos 5 dias): " + estimada);
      } catch (ApplicationException e) {
        System.err.println("[Estimar Previsão] Erro: " + e.getMessage());
      }

      // Teste: estimar previsão futura usando coordenadas
      try {
        String estimada = service.estimarPrevisao("Miguel", 30.000000, 30.000000, 5);
        System.out.println("[Estimar Previsão por Coordenadas] Estimada para (30.0, 30.0) (últimos 5 dias): " + estimada);
      } catch (ApplicationException e) {
        System.err.println("[Estimar Previsão por Coordenadas] Erro: " + e.getMessage());
      }

      // Teste: estimar temperatura média usando nome
      try {
        double temperaturaMedia = service.estimarTemperatura("Miguel", "Lisboa", 5);
        System.out.println("[Estimar Temperatura] Temperatura média para Lisboa (últimos 5 dias): " + String.format("%.2f", temperaturaMedia) + "ºC");
      } catch (ApplicationException e) {
        System.err.println("[Estimar Temperatura] Erro: " + e.getMessage());
      }

      // Teste: estimar temperatura média usando coordenadas
      try {
        double temperaturaMedia = service.estimarTemperatura("Miguel", 20.000000, 20.000000, 3);
        System.out.println("[Estimar Temperatura por Coordenadas] Temperatura média para (20.0, 20.0) (últimos 3 dias): " + String.format("%.2f", temperaturaMedia) + "ºC");
      } catch (ApplicationException e) {
        System.err.println("[Estimar Temperatura por Coordenadas] Erro: " + e.getMessage());
      }

      // Teste: usar condição e temperatura juntos
      try {
        String condicao = service.estimarPrevisao("Miguel", "Porto", 3);
        double temperatura = service.estimarTemperatura("Miguel", "Porto", 3);
        System.out.println("[Previsão Completa] Porto (últimos 3 dias): " + condicao + ", " + String.format("%.2f", temperatura) + "ºC");
      } catch (ApplicationException e) {
        System.err.println("[Previsão Completa] Erro: " + e.getMessage());
      }

      System.out.println("=== Teste concluído com sucesso ===");

      System.out.println("\n=== Novas Funcionalidades ===");

      // 2. Quantas vezes a previsão para o "Porto" já foi consultada?
      try {
        int count = service.contarConsultasPorLocalidade("Porto");
        System.out.println("[Contar Consultas] Porto foi consultado " + count + " vezes");
      } catch (ApplicationException e) {
        System.err.println("[Contar Consultas] Erro: " + e.getMessage());
      }

      // 3. Qual utilizador fez mais consultas para a localidade "Braga"?
      try {
        String[] topUser = service.encontrarTopUtilizadorPorLocalidade("Braga");
        System.out.println(
            "[Top Utilizador] Em Braga: " + topUser[0] + " com " + topUser[1] + " consulta(s)");
      } catch (ApplicationException e) {
        System.err.println("[Top Utilizador] Erro: " + e.getMessage());
      }

      // 5/4. Qual foi a condição climática mais frequente em "Coimbra" nos últimos 6 dias?

      try {
        int dias = 6;
        String condicaoFrequente = service.estimarPrevisao("Miguel", "Coimbra", dias);
        System.out.println(
            "[Condição Mais Frequente] Em Coimbra no(s) último(s) "
                + dias
                + "dia(s): "
                + condicaoFrequente);
      } catch (ApplicationException e) {
        System.err.println("[Condição Mais Frequente] Erro: " + e.getMessage());
      }

    } catch (PersistenceException e) {
      System.err.println("Erro de persistência: " + e.getMessage());
      e.printStackTrace();
    } catch (Exception e) {
      e.printStackTrace();
    } finally {
      if (DataSource.INSTANCE.getConnection() != null) DataSource.INSTANCE.close();
    }
  }
}
