package onetoone.BoenSystemTest;

import onetoone.Services.Persons.Person;
import onetoone.Services.RoleRequest.RoleRequest;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;

public class RoleRequestTest {

    @Test
    void testRoleRequestEntityFields() throws Exception {
        Person fakePerson = new Person("TestUser", "pass", "email@test.com");
        RoleRequest req = new RoleRequest(fakePerson, true, false, "I want admin");
        Field idField = RoleRequest.class.getDeclaredField("id");
        idField.setAccessible(true);
        idField.set(req, 10);
        assertEquals(10, req.getId());
        assertEquals(fakePerson, req.getPerson());
        assertTrue(req.isAdmin());
        assertFalse(req.isModerator());
        assertEquals("I want admin", req.getReason());
    }
}





