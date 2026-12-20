package ma.enset.accountservice.query.repository;

import ma.enset.accountservice.query.entities.Account;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AccountRepository extends JpaRepository<Account, String> {
}
