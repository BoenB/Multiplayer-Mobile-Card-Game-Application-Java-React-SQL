package onetoone.Services.RoleRequest;

import onetoone.Services.Persons.Person;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RoleRequestRepository extends JpaRepository<RoleRequest, Integer> {

    List<RoleRequest> findByPerson(Person person);
}
