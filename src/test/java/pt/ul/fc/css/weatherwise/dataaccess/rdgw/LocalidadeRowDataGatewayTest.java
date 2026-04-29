package pt.ul.fc.css.weatherwise.dataaccess.rdgw;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pt.ul.fc.css.weatherwise.dataaccess.DataSource;
import pt.ul.fc.css.weatherwise.dataaccess.exception.PersistenceException;
import pt.ul.fc.css.weatherwise.dataaccess.exception.RecordNotFoundException;
import pt.ul.fc.css.weatherwise.dbutils.SetupDatabase;

class LocalidadeRowDataGatewayTest {

  @BeforeEach
  void setUp() throws PersistenceException {
    SetupDatabase.run();
    DataSource.INSTANCE.connect();
  }

  @AfterEach
  void tearDown() {
    DataSource.INSTANCE.close();
  }

  @Test
  void testFindByName_ExistingLocalidade() throws PersistenceException, RecordNotFoundException {
    // Test finding existing location
    LocalidadeRowDataGateway localidade = LocalidadeRowDataGateway.findByName("Lisboa");

    assertNotNull(localidade);
    assertEquals("Lisboa", localidade.getNome());
    assertTrue(localidade.getId() > 0);
  }

  @Test
  void testFindByName_NonExistingLocalidade() {
    // Test finding non-existing location
    assertThrows(
        RecordNotFoundException.class,
        () -> {
          LocalidadeRowDataGateway.findByName("CidadeInexistente");
        });
  }

  @Test
  void testFindById_ExistingLocalidade() throws PersistenceException, RecordNotFoundException {
    // First find by name to get ID, then find by ID
    LocalidadeRowDataGateway expected = LocalidadeRowDataGateway.findByName("Porto");
    LocalidadeRowDataGateway actual = LocalidadeRowDataGateway.find(expected.getId());

    assertNotNull(actual);
    assertEquals(expected.getId(), actual.getId());
    assertEquals(expected.getNome(), actual.getNome());
  }

  @Test
  void testFindById_NonExistingLocalidade() {
    assertThrows(
        RecordNotFoundException.class,
        () -> {
          LocalidadeRowDataGateway.find(9999);
        });
  }

  @Test
  void testInsert_NewLocalidade() throws PersistenceException {
    LocalidadeRowDataGateway newLocalidade = new LocalidadeRowDataGateway("Aveiro");
    newLocalidade.insert();

    assertTrue(newLocalidade.getId() > 0);
    assertEquals("Aveiro", newLocalidade.getNome());
  }

  @Test
  void testInsert_DuplicateLocalidade() throws PersistenceException {
    LocalidadeRowDataGateway localidade = new LocalidadeRowDataGateway("CidadeUnica");
    localidade.insert();

    LocalidadeRowDataGateway duplicate = new LocalidadeRowDataGateway("CidadeUnica");
    assertThrows(PersistenceException.class, duplicate::insert);
  }

  @Test
  void testInsert_EmptyName() {
    // Com a nova lógica, uma localidade com nome vazio mas sem coordenadas deve falhar
    // Mas uma string vazia "" não é null, então precisa verificar se está blank
    LocalidadeRowDataGateway localidade = new LocalidadeRowDataGateway("");
    assertThrows(PersistenceException.class, localidade::insert);
  }
}
