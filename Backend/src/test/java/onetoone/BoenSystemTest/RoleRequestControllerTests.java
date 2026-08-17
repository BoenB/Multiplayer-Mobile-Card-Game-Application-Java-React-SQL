package onetoone.BoenSystemTest;

import onetoone.Controllers.RoleRequestController;
import onetoone.Services.Persons.Person;
import onetoone.Services.Persons.PersonRepository;
import onetoone.Services.RoleRequest.RoleRequest;
import onetoone.Services.RoleRequest.RoleRequestRepository;
import org.junit.Before;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class RoleRequestControllerTests {

    private RoleRequestController controller;
    private PersonRepository personRepo;
    private RoleRequestRepository requestRepo;

    private Person mockPerson;
    private RoleRequest mockRequest;

    @Before
    public void setup() {
        personRepo = mock(PersonRepository.class);
        requestRepo = mock(RoleRequestRepository.class);

        controller = new RoleRequestController();
        controller.personRepository = personRepo;
        controller.roleRequestRepository = requestRepo;

        mockPerson = mock(Person.class);
        when(mockPerson.getId()).thenReturn(1);
        when(mockPerson.getUsername()).thenReturn("TestUser");
        when(mockPerson.isAdmin()).thenReturn(false);
        when(mockPerson.isModerator()).thenReturn(false);

        mockRequest = mock(RoleRequest.class);
        when(mockRequest.getId()).thenReturn(10);
        when(mockRequest.getPerson()).thenReturn(mockPerson);
        when(mockRequest.getReason()).thenReturn("Because I am cool");
        when(mockRequest.isAdmin()).thenReturn(false);
        when(mockRequest.isModerator()).thenReturn(true);
    }

    @Test
    public void createRoleRequestTest() {
        when(personRepo.findById(1)).thenReturn(mockPerson);
        when(requestRepo.findByPerson(mockPerson)).thenReturn(new ArrayList<>());
        Map<String, String> body = new HashMap<>();
        body.put("reason", "Because I am cool");
        when(requestRepo.save(any(RoleRequest.class))).thenReturn(mockRequest);
        Map<String, Object> result = controller.createRoleRequest(1, "moderator", body);
        assertEquals("success", result.get("message"));
        assertEquals("TestUser", result.get("username"));
    }

    @Test
    public void getRequestsByPersonTest() {
        when(personRepo.findById(1)).thenReturn(mockPerson);
        when(requestRepo.findByPerson(mockPerson)).thenReturn(List.of(mockRequest));

        List<Map<String, Object>> result = controller.getRequestsByPerson(1);

        assertEquals(1, result.size());
        assertEquals("moderator", result.get(0).get("role"));
    }

    @Test
    public void getAllRoleRequestsTest() {
        when(requestRepo.findAll()).thenReturn(List.of(mockRequest));

        List<Map<String, Object>> result = controller.getAllRoleRequests();

        assertEquals(1, result.size());
        assertEquals("moderator", result.get(0).get("role"));
    }

    @Test
    public void approveRequestTest() {
        when(requestRepo.findById(10)).thenReturn(Optional.of(mockRequest));

        when(mockRequest.isModerator()).thenReturn(true);
        when(mockRequest.isAdmin()).thenReturn(false);
        Map<String, Object> result = controller.approveRequest(10);
        assertEquals("success", result.get("message"));
        assertEquals("moderator", result.get("approvedRole"));
    }

    @Test
    public void disproveRequestTest() {
        when(requestRepo.findById(10)).thenReturn(Optional.of(mockRequest));
        Map<String, Object> result = controller.disproveRequest(10);
        assertEquals("success", result.get("message"));
        assertEquals(10, result.get("disprovedRequestId"));
    }

    @Test
    public void removeAllRolesTest() {
        when(personRepo.findById(1)).thenReturn(mockPerson);
        Map<String, Object> result = controller.removeAllRoles(1);
        assertEquals("success", result.get("message"));
        assertEquals(1, result.get("personId"));
    }

    @Test
    public void getUserRolesTest() {
        when(personRepo.findById(1)).thenReturn(mockPerson);

        Map<String, Object> result = controller.getUserRoles(1);

        assertEquals("success", result.get("message"));
        assertEquals("TestUser", result.get("username"));
    }

    @Test
    public void giveRoleTest() {
        when(personRepo.findById(1)).thenReturn(mockPerson);
        Map<String, Object> result = controller.giveRole(1, "admin");
        assertEquals("success", result.get("message"));
        assertEquals("admin", result.get("roleGiven"));
    }
}





