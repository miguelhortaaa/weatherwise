package pt.ul.fc.css.weatherwise.dataaccess;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;

import pt.ul.fc.css.weatherwise.dataaccess.exception.PersistenceException;


public enum DataSource {
    INSTANCE;

    private Connection connection;

    // Configurações ajustadas ao Docker do projeto WeatherWise
    private static final String DB_URL = "jdbc:postgresql://localhost:5432/testdb";
    private static final String DB_USER = "postgres";
    private static final String DB_PASSWORD = "admin";
    private static final int MAX_RETRIES = 5;
    private static final long RETRY_DELAY_MS = 3000;

    
    public DataSource connect() throws PersistenceException {
        if (connection != null) return INSTANCE;

        int attempt = 0;
        while (attempt < MAX_RETRIES) {
            try {
                System.out.println("Ligação à base de dados... (tentativa " + (attempt + 1) + ")");
                connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
                System.out.println("Ligação estabelecida com sucesso.");
                return INSTANCE;
            } catch (SQLException e) {
                attempt++;
                if (attempt < MAX_RETRIES) {
                    System.out.println("Falha na ligação. A tentar novamente em " + (RETRY_DELAY_MS / 1000) + " segundos...");
                    try {
                        Thread.sleep(RETRY_DELAY_MS);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                    }
                } else {
                    System.err.println("Não foi possível ligar à base de dados após " + MAX_RETRIES + " tentativas.");
                    throw new PersistenceException("Erro ao ligar à base de dados.", e);
                }
            }
        }
        return INSTANCE;
    }

    
    public Connection getConnection() { 
        return connection; 
    }

    
    public Connection newConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
    }

    
    public void close() {
        if (connection != null) {
            try {
                connection.close();
                connection = null;
                System.out.println("Ligação à base de dados fechada.");
            } catch (SQLException e) {
                System.err.println("Erro ao fechar ligação: " + e.getMessage());
            }
        }
    }

    /** Prepara um statement normal (usa a ligação global) */
    public PreparedStatement prepare(String sql) throws PersistenceException {
        try {
            return connection.prepareStatement(sql);
        } catch (SQLException e) {
            throw new PersistenceException("Erro ao preparar comando SQL.", e);
        }
    }

    /** Prepara um statement com retorno de chave gerada (usa a ligação global) */
    public PreparedStatement prepareGetGenKey(String sql) throws SQLException {
        return connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
    }

    // Métodos de transação (caso venham a ser úteis no futuro)
    public void beginTransaction() throws PersistenceException {
        try {
            connection.setAutoCommit(false);
        } catch (SQLException e) {
            throw new PersistenceException("Erro ao iniciar transação.", e);
        }
    }

    public void commit() throws PersistenceException {
        try {
            connection.commit();
        } catch (SQLException e) {
            throw new PersistenceException("Erro no commit da transação.", e);
        }
        startAutoCommit();
    }

    public void rollback() throws PersistenceException {
        try {
            connection.rollback();
        } catch (SQLException e) {
            throw new PersistenceException("Erro no rollback!", e);
        }
        startAutoCommit();
    }

    private void startAutoCommit() throws PersistenceException {
        try {
            connection.setAutoCommit(true);
        } catch (SQLException e) {
            throw new PersistenceException("Erro ao reativar o auto-commit.", e);
        }
    }
}
