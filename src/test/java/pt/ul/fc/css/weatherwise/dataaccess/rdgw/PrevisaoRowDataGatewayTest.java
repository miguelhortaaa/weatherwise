package pt.ul.fc.css.weatherwise.dataaccess.rdgw;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pt.ul.fc.css.weatherwise.dataaccess.DataSource;
import pt.ul.fc.css.weatherwise.dataaccess.exception.PersistenceException;
import pt.ul.fc.css.weatherwise.dataaccess.exception.RecordNotFoundException;
import pt.ul.fc.css.weatherwise.dbutils.SetupDatabase;

class PrevisaoRowDataGatewayTest {

  private int localidadeId;

  @BeforeEach
  void setUp() throws PersistenceException, RecordNotFoundException {
    SetupDatabase.run();
    DataSource.INSTANCE.connect();

    // Get Lisboa ID for testing
    LocalidadeRowDataGateway localidade = LocalidadeRowDataGateway.findByName("Lisboa");
    localidadeId = localidade.getId();
  }

  @AfterEach
  void tearDown() {
    DataSource.INSTANCE.close();
  }

  @Test
  void testFindByDate_ExistingPrevisao() throws PersistenceException, RecordNotFoundException {
    LocalDate testDate = LocalDate.of(2025, 10, 10);
    PrevisaoRowDataGateway previsao = PrevisaoRowDataGateway.findByDate(localidadeId, testDate);

    assertNotNull(previsao);
    assertEquals(testDate, previsao.getDataDia());
    assertEquals("Sol", previsao.getCondicao());
    assertEquals(26.5, previsao.getTemperatura(), 0.001);
    assertEquals(localidadeId, previsao.getLocalidadeId());
  }

  @Test
  void testFindByDate_NonExistingPrevisao() {
    LocalDate futureDate = LocalDate.now().plusDays(100);
    assertThrows(
        RecordNotFoundException.class,
        () -> {
          PrevisaoRowDataGateway.findByDate(localidadeId, futureDate);
        });
  }

  @Test
  void testFindLatestByLocalidade() throws PersistenceException, RecordNotFoundException {
    PrevisaoRowDataGateway latest = PrevisaoRowDataGateway.findLatestByLocalidade(localidadeId);

    assertNotNull(latest);
    assertEquals(LocalDate.of(2025, 10, 15), latest.getDataDia());
    assertEquals("Nevoeiro", latest.getCondicao());
  }

  @Test
  void testFindLastNDays() throws PersistenceException {
    int nDias = 3;
    List<PrevisaoRowDataGateway> previsoes =
        PrevisaoRowDataGateway.findLastNDays(localidadeId, nDias);

    assertEquals(nDias, previsoes.size());

    // Should be ordered by date descending
    assertEquals(LocalDate.of(2025, 10, 15), previsoes.get(0).getDataDia());
    assertEquals(LocalDate.of(2025, 10, 14), previsoes.get(1).getDataDia());
    assertEquals(LocalDate.of(2025, 10, 13), previsoes.get(2).getDataDia());
  }

  @Test
  void testInsertOrUpdate_NewPrevisao() throws PersistenceException {
    LocalDate newDate = LocalDate.now().plusDays(1);
    PrevisaoRowDataGateway newPrevisao =
        new PrevisaoRowDataGateway(newDate, "Sol", 25.0, localidadeId);
    newPrevisao.insertOrUpdate();

    assertTrue(newPrevisao.getId() > 0);
  }

  @Test
  void testInsertOrUpdate_UpdateExisting() throws PersistenceException, RecordNotFoundException {
    LocalDate existingDate = LocalDate.of(2025, 10, 10);
    PrevisaoRowDataGateway previsao = PrevisaoRowDataGateway.findByDate(localidadeId, existingDate);

    // Update values
    previsao.setCondicao("Chuva");
    previsao.setTemperatura(18.0);
    previsao.insertOrUpdate();

    // Verify update
    PrevisaoRowDataGateway updated = PrevisaoRowDataGateway.findByDate(localidadeId, existingDate);
    assertEquals("Chuva", updated.getCondicao());
    assertEquals(18.0, updated.getTemperatura(), 0.001);
  }
}
