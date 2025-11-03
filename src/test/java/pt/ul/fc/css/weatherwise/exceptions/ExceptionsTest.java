package pt.ul.fc.css.weatherwise.exceptions;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import pt.ul.fc.css.weatherwise.business.exception.ApplicationException;
import pt.ul.fc.css.weatherwise.dataaccess.exception.PersistenceException;
import pt.ul.fc.css.weatherwise.dataaccess.exception.RecordNotFoundException;

class ExceptionsTest {

  @Test
  void testPersistenceException() {
    PersistenceException exception = new PersistenceException("Test message");
    assertEquals("Test message", exception.getMessage());

    Exception cause = new RuntimeException("Cause");
    PersistenceException exceptionWithCause = new PersistenceException("Test message", cause);
    assertEquals("Test message", exceptionWithCause.getMessage());
    assertEquals(cause, exceptionWithCause.getCause());
  }

  @Test
  void testRecordNotFoundException() {
    RecordNotFoundException exception = new RecordNotFoundException("Record not found");
    assertEquals("Record not found", exception.getMessage());
    assertTrue(exception instanceof PersistenceException);

    Exception cause = new RuntimeException("Cause");
    RecordNotFoundException exceptionWithCause =
        new RecordNotFoundException("Record not found", cause);
    assertEquals("Record not found", exceptionWithCause.getMessage());
    assertEquals(cause, exceptionWithCause.getCause());
  }

  @Test
  void testApplicationException() {
    ApplicationException exception = new ApplicationException("App error");
    assertEquals("App error", exception.getMessage());

    Exception cause = new RuntimeException("Cause");
    ApplicationException exceptionWithCause = new ApplicationException("App error", cause);
    assertEquals("App error", exceptionWithCause.getMessage());
    assertEquals(cause, exceptionWithCause.getCause());
  }
}
