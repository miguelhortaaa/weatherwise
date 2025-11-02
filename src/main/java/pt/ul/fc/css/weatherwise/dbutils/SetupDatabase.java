package pt.ul.fc.css.weatherwise.dbutils;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.sql.Connection;
import java.sql.Statement;
import java.util.stream.Collectors;

import pt.ul.fc.css.weatherwise.dataaccess.DataSource;
import pt.ul.fc.css.weatherwise.dataaccess.exception.PersistenceException;


public class SetupDatabase {

    public static void run() throws PersistenceException {
        System.out.println("A configurar base de dados WeatherWise");
        Connection conn = null;
        try {
            // Estabelecer ligação
            DataSource.INSTANCE.connect();
            conn = DataSource.INSTANCE.getConnection();

            // Executar scripts
            executeScript(conn, "src/main/resources/schema.sql");
            executeScript(conn, "src/main/resources/data.sql");

            System.out.println("Base de dados configurada com sucesso.");
        } catch (Exception e) {
            throw new PersistenceException("Erro na configuração da base de dados.", e);
        } finally {
            DataSource.INSTANCE.close();
        }
    }

    private static void executeScript(Connection conn, String resourceName)throws IOException, PersistenceException {

        InputStream is = new java.io.FileInputStream(resourceName);
        System.out.println("A executar " + resourceName + "...");
        String script;
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(is))) {
            script = reader.lines().collect(Collectors.joining("\n"));  //ler os ficheiros
        }

        String[] commands = script.split(";");
        for (String command : commands) {         // dividir executar e ignorar linhas vazias
            String trimmed = command.trim();
            if (trimmed.isEmpty()) continue;

            try (Statement stmt = conn.createStatement()) {
                stmt.execute(trimmed);
            } catch (Exception e) {
                System.out.println("Erro ao executar comando: " + trimmed);
                System.out.println("Motivo: " + e.getMessage());
            }
        }
    }
}
