package onetoone.Controllers;

import onetoone.Services.RoleRequest.RoleRequestRepository;
import onetoone.Services.RoleRequest.RoleRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import onetoone.Services.Persons.Person;
import onetoone.Services.Persons.PersonRepository;

import java.util.*;

@RestController
public class RoleRequestController {

    @Autowired
    public RoleRequestRepository roleRequestRepository;

    @Autowired
    public PersonRepository personRepository;

    // POST create role request
    @PostMapping("/RoleRequests/{personId}/{role}")
    public Map<String, Object> createRoleRequest(
            @PathVariable int personId,
            @PathVariable String role,
            @RequestBody Map<String, String> body) {

        Map<String, Object> resp = new LinkedHashMap<>(); // preserves order
        Person person = personRepository.findById(personId);

        if (person == null) {
            resp.put("message", "failure");
            resp.put("error", "Person not found");
            return resp;
        }

        boolean admin = false;
        boolean moderator = false;
        if (role.equalsIgnoreCase("admin")) admin = true;
        else if (role.equalsIgnoreCase("moderator")) moderator = true;
        else {
            resp.put("message", "failure");
            resp.put("error", "Invalid role");
            return resp;
        }
        List<RoleRequest> existingRequests = roleRequestRepository.findByPerson(person);
        for (RoleRequest req : existingRequests) {
            if ((admin && req.isAdmin()) || (moderator && req.isModerator())) {
                resp.put("message", "failure");
                resp.put("error", "You already have a pending request for this role");
                return resp;
            }
        }
        String reason = body.getOrDefault("reason", "No reason provided");
        RoleRequest req = new RoleRequest(person, admin, moderator, reason);
        roleRequestRepository.save(req);
        // Determine role as string
        String roleRequested = admin ? "admin" : "moderator";
        resp.put("reason", reason);
        resp.put("role", roleRequested);
        resp.put("username", person.getUsername());
        resp.put("personId", person.getId());
        resp.put("requestId", req.getId());
        resp.put("message", "success");
        return resp;
    }

    // GET requests for one person
    @GetMapping("/RoleRequests/Person/{id}")
    public List<Map<String, Object>> getRequestsByPerson(@PathVariable int id) {
        Person person = personRepository.findById(id);
        if (person == null) return new ArrayList<>();
        List<RoleRequest> requests = roleRequestRepository.findByPerson(person);
        List<Map<String, Object>> result = new ArrayList<>();
        for (RoleRequest req : requests) {
            Map<String, Object> m = new LinkedHashMap<>(); // preserves insertion order
            // Determine which role they requested
            String roleRequested = req.isAdmin() ? "admin" : req.isModerator() ? "moderator" : "unknown";
            m.put("reason", req.getReason());
            m.put("role", roleRequested);
            m.put("username", person.getUsername());
            m.put("personId", person.getId());
            m.put("requestId", req.getId());

            result.add(m);
        }
        return result;
    }

    // Get All role reqeusts
    @GetMapping("/RoleRequests")
    public List<Map<String, Object>> getAllRoleRequests() {
        List<RoleRequest> requests = roleRequestRepository.findAll();
        List<Map<String, Object>> result = new ArrayList<>();
        for (RoleRequest req : requests) {
            Map<String, Object> m = new LinkedHashMap<>(); // preserve order
            String roleRequested = req.isAdmin() ? "admin" : req.isModerator() ? "moderator" : "unknown";

            m.put("reason", req.getReason());
            m.put("role", roleRequested);
            m.put("username", req.getPerson().getUsername());
            m.put("personId", req.getPerson().getId());
            m.put("requestId", req.getId());

            result.add(m);
        }
        return result;
    }


    @PostMapping("RoleRequests/approve/{requestId}")
    public Map<String, Object> approveRequest(@PathVariable int requestId) {
        return handleRequest(requestId, true);
    }

    @PostMapping("RoleRequests/disprove/{requestId}")
    public Map<String, Object> disproveRequest(@PathVariable int requestId) {
        return handleRequest(requestId, false);
    }

    // Aprove or disprove requests
    private Map<String, Object> handleRequest(int requestId, boolean approve) {
        Map<String, Object> resp = new LinkedHashMap<>();
        Optional<RoleRequest> reqOpt = roleRequestRepository.findById(requestId);

        if (reqOpt.isEmpty()) {
            resp.put("message", "failure");
            resp.put("error", "Role request not found");
            return resp;
        }

        RoleRequest req = reqOpt.get();
        Person person = req.getPerson();

        if (person == null) {
            resp.put("message", "failure");
            resp.put("error", "Person not found");
            roleRequestRepository.delete(req);
            return resp;
        }

        if (approve) {
            if (req.isAdmin()) person.setAdmin(true);
            if (req.isModerator()) person.setModerator(true);
            personRepository.save(person);
            roleRequestRepository.delete(req);
            resp.put("approvedRole", req.isAdmin() ? "admin" : "moderator");
            resp.put("username", person.getUsername());
            resp.put("personId", person.getId());
            resp.put("message", "success");

        } else { // disprove
            roleRequestRepository.delete(req);
            resp.put("message", "success");
            resp.put("disprovedRequestId", requestId);
        }
        return resp;
    }

    // Remove User roles
    @PutMapping("/RoleRequests/RemoveRole/{personId}")
    public Map<String, Object> removeAllRoles(@PathVariable int personId) {
        Map<String, Object> resp = new LinkedHashMap<>();
        Person person = personRepository.findById(personId);

        if (person == null) {
            resp.put("message", "failure");
            resp.put("error", "Person not found");
            return resp;
        }
        person.setAdmin(false);
        person.setModerator(false);
        personRepository.save(person);
        resp.put("message", "success");
        resp.put("personId", person.getId());
        resp.put("username", person.getUsername());
        resp.put("admin", person.isAdmin());
        resp.put("moderator", person.isModerator());
        return resp;
    }

    // Get user roles
    @GetMapping("RoleRequests/{id}/roles")
    public Map<String, Object> getUserRoles(@PathVariable int id) {
        Map<String, Object> response = new HashMap<>();
        Person person = personRepository.findById(id);

        if (person == null) {
            response.put("message", "failure");
            response.put("error", "Person not found");
            return response;
        }

        response.put("message", "success");
        response.put("username", person.getUsername());
        response.put("admin", person.isAdmin());
        response.put("moderator", person.isModerator());
        return response;
    }

    // Give user Role
    @PutMapping("/RoleRequests/giveRole/{personId}/{role}")
    public Map<String, Object> giveRole(
            @PathVariable int personId,
            @PathVariable String role) {

        Map<String, Object> response = new LinkedHashMap<>();
        Person person = personRepository.findById(personId);

        if (person == null) {
            response.put("message", "failure");
            response.put("error", "Person not found");
            return response;
        }

        boolean validRole = true;
        if (role.equalsIgnoreCase("admin")) {
            person.setAdmin(true);
        } else if (role.equalsIgnoreCase("moderator")) {
            person.setModerator(true);
        } else {
            validRole = false;
            response.put("message", "failure");
            response.put("error", "Invalid role");
        }

        if (validRole) {
            personRepository.save(person);
            response.put("message", "success");
            response.put("personId", person.getId());
            response.put("username", person.getUsername());
            response.put("admin", person.isAdmin());
            response.put("moderator", person.isModerator());
            response.put("roleGiven", role.toLowerCase());
        }

        return response;
    }
}

