package onetoone.Controllers;

import onetoone.Services.Bans.Bans;
import onetoone.Services.Bans.BansRepository;
import onetoone.Services.Persons.Person;
import onetoone.Services.Persons.PersonRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
public class BansController {

    @Autowired
    private PersonRepository personRepository;

    @Autowired
    private BansRepository banRepository;

    private String success = "{\"message\":\"success\"}";
    private String failure = "{\"message\":\"failure\"}";

    @GetMapping("/Bans")
    List<Bans> getAllBans(){
        return banRepository.findAll();
    }

    @GetMapping("/Bans/{banUsername}")
    ResponseEntity<Map<String, String>> getPersonsBan(@PathVariable String banUsername) {
        Bans ban = banRepository.findByBanUsername(banUsername);

        Map<String, String> response = new HashMap<>();

        if (ban == null) {
            response.put("message", "account not banned");
        } else {
            response.put("message", "account banned");
            response.put("reason", ban.getReason());
        }

        return ResponseEntity.ok(response);
    }

    @PostMapping(path = "/Bans/{banUsername}/{bannedBy_id}")
    String createBan(@PathVariable String banUsername, @PathVariable int bannedBy_id, @RequestBody Map<String, String> body){
        if (banUsername == null) {
            return failure;
        }
        if (body == null) {
            return failure;
        }
        if (body.get("reason") == null) {
            return failure;
        }

        Person person = personRepository.findByUsername(banUsername);

        if (person == null) {
            return failure;
        }

        Person bannedBy = personRepository.findById(bannedBy_id);

        if (bannedBy == null) {
            return failure;
        }

        if (banRepository.findByBanUsername(person.getUsername()) != null) {
            return "{\"message\":\"failure, user's already banned\"}";
        }

        Bans ban = new Bans(person.getUsername(), bannedBy, body.get("reason"));
        banRepository.save(ban);
        return success;
    }

    @DeleteMapping(path = "/Bans/{banUsername}")
    String deleteBan(@PathVariable String banUsername){
        if (banUsername == null) {
            return failure;
        }
        Bans ban = banRepository.findByBanUsername(banUsername);

        if (ban == null) {
            return failure;
        }

        banRepository.delete(ban);
        return success;
    }
}