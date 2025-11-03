package pt.ul.fc.css.weatherwise.dataaccess.rdgw;

import static org.junit.jupiter.api.Assertions.*;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pt.ul.fc.css.weatherwise.dataaccess.DataSource;
import pt.ul.fc.css.weatherwise.dataaccess.exception.PersistenceException;
import pt.ul.fc.css.weatherwise.dataaccess.exception.RecordNotFoundException;
import pt.ul.fc.css.weatherwise.dbutils.SetupDatabase;

class ConsultaRowDataGatewayTest {

  private int localidadeId;

  @BeforeEach
  void setUp() throws PersistenceException, RecordNotFoundException {
    SetupDatabase.run();
    DataSource.INSTANCE.connect();

    LocalidadeRowDataGateway localidade = LocalidadeRowDataGateway.findByName("Lisboa");
    localidadeId = localidade.getId();
  }

  @AfterEach
  void tearDown() {
    DataSource.INSTANCE.close();
  }

  @Test
  void testInsert() throws PersistenceException {
    ConsultaRowDataGateway consulta =
        new ConsultaRowDataGateway(
            "TestUser", Timestamp.valueOf(LocalDateTime.now()), localidadeId);
    consulta.insert();

    assertTrue(consulta.getId() > 0);
  }

  @Test
  void testFindAll() throws PersistenceException {
    List<ConsultaRowDataGateway> consultas = ConsultaRowDataGateway.findAll();

    assertNotNull(consultas);
    assertFalse(consultas.isEmpty());
  }

  @Test
  void testFindByLocalidade() throws PersistenceException {
    List<ConsultaRowDataGateway> consultas = ConsultaRowDataGateway.findByLocalidade(localidadeId);

    assertNotNull(consultas);
    // Should have consultas for Lisboa based on data.sql
    assertTrue(consultas.size() >= 3);
  }

  @Test
  void testCountByLocalidade() throws PersistenceException {
    int count = ConsultaRowDataGateway.countByLocalidade(localidadeId);

    // Based on data.sql, Lisboa has 3 consultas from Ana Silva + 1 from Pedro Pedro
    assertEquals(4, count);
  }

  @Test
  void testFindTopUserByLocalidade() throws PersistenceException {
    String[] topUser = ConsultaRowDataGateway.findTopUserByLocalidade(localidadeId);

    assertNotNull(topUser);
    assertEquals(2, topUser.length);
    assertEquals("Ana Silva", topUser[0]);
    assertEquals("3", topUser[1]); // Ana Silva has 3 consultas for Lisboa
  }

  @Test
  void testFindTopUserByLocalidade_NoConsultas()
      throws PersistenceException, RecordNotFoundException {
    // Create a new localidade with no consultas
    LocalidadeRowDataGateway newLocalidade = new LocalidadeRowDataGateway("NovaCidade");
    newLocalidade.insert();

    String[] topUser = ConsultaRowDataGateway.findTopUserByLocalidade(newLocalidade.getId());

    assertEquals("Nenhum", topUser[0]);
    assertEquals("0", topUser[1]);
  }
}
