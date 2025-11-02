package pt.ul.fc.css.weatherwise.client;

import java.sql.Timestamp;
import java.time.LocalDate;

import pt.ul.fc.css.weatherwise.dataaccess.DataSource;
import pt.ul.fc.css.weatherwise.dataaccess.exception.PersistenceException;
import pt.ul.fc.css.weatherwise.dataaccess.rdgw.ConsultaRowDataGateway;
import pt.ul.fc.css.weatherwise.dataaccess.rdgw.LocalidadeRowDataGateway;
import pt.ul.fc.css.weatherwise.dataaccess.rdgw.PrevisaoRowDataGateway;
import pt.ul.fc.css.weatherwise.dbutils.SetupDatabase;

/**
 * Cliente simples para testar a ligação à BD e as RDGW.
 */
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
            PrevisaoRowDataGateway previsao = new PrevisaoRowDataGateway(
                    LocalDate.now(), "Sol", 26.7, nova.getId());
            previsao.insertOrUpdate();
            System.out.println("Previsão registada para " + nova.getNome());

            // 5. Inserir consulta
            ConsultaRowDataGateway consulta = new ConsultaRowDataGateway(
                    "duarte", Timestamp.valueOf(java.time.LocalDateTime.now()), nova.getId());
            consulta.insert();
            System.out.println("Consulta registada.");

            System.out.println("=== Teste concluído com sucesso ===");

        } catch (PersistenceException e) {
            System.err.println("Erro de persistência: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (DataSource.INSTANCE.getConnection() != null)
                DataSource.INSTANCE.close();
        }
    }
}
