package pt.ul.fc.css.weatherwise.business;

import java.util.List;
import java.util.ArrayList;
import java.time.LocalDate;
import java.time.LocalDateTime;

import pt.ul.fc.css.weatherwise.business.exception.ApplicationException;
import pt.ul.fc.css.weatherwise.dataaccess.exception.PersistenceException;
import pt.ul.fc.css.weatherwise.model.WeatherData;
import pt.ul.fc.css.weatherwise.model.Query;

public class WeatherServiceTransactionScripts {

    /**
     * Consulta a previsão atual para uma localidade específica.
     * Primeiro vai buscar a data do dia atual (pelo LocalDate.now()), depois vai à base de dados para obter a previsão.
     * Se não houver previsão registada devolve que não há previsão registada para a localidade/dia.
     * 
     * @param autor o autor da consulta
     * @param localidade a localidade para a qual se deseja consultar a previsão
     * @return a previsão atual para a localidade
     * @throws ApplicationException se ocorrer um erro de aplicacao
     * @throws PersistenceException se ocorrer um erro de persistencia
     */
    public WeatherData consultarPrevisaoAtual(String autor, String localidade) throws ApplicationException, PersistenceException {
        return new WeatherData(localidade, "sol", 30);
    }

    /**
     * Estima a previsão futura para uma localidade específica com base em dados históricos.
     * Primeiro vai buscar as condições/temperaturas registadas nos @param dias dias na 
     * localidade @param localidade e depois estima a previsão futura através da moda.
     * 
     * @param autor o autor da consulta
     * @param localidade a localidade para a qual se deseja estimar a previsão
     * @param dias o número de dias para a qual se deseja estimar a previsão
     * @return a previsão estimada para a localidade nos dias especificados
     * @throws ApplicationException se ocorrer um erro de aplicacao
     * @throws PersistenceException se ocorrer um erro de persistencia
     */
    public WeatherData estimarPrevisao(String autor, String localidade, int dias) throws ApplicationException, PersistenceException {
        return new WeatherData(localidade, "sol", 30);
    }

    /**
     * Atualiza a previsão para uma localidade específica.
     * Atualiza ou cria (caso não exista) a previsão para a localidade e data especificadas.
     * 
     * @param localidade a localidade para a qual se deseja atualizar a previsão
     * @param data a data para a qual se deseja atualizar a previsão
     * @param condicao a condição climática para a data e localidade
     * @param temperatura a temperatura para a data e localidade
     * @throws ApplicationException se ocorrer um erro de aplicacao
     * @throws PersistenceException se ocorrer um erro de persistencia
     */
    public void atualizarPrevisao(String localidade, LocalDate data, String condicao, int temperatura) throws ApplicationException, PersistenceException {
        
    }

    /**
     * Obtém o histórico de consultas realizadas ao sistema.
     * 
     * @return o histórico de consultas pelo formato Query [autor, localidade, data/hora]
     * @throws ApplicationException se ocorrer um erro de aplicacao
     * @throws PersistenceException se ocorrer um erro de persistencia
     */
    public List<Query> obterHistoricoConsultas() throws ApplicationException, PersistenceException {
        return new ArrayList<>();
    }
}