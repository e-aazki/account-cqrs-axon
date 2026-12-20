package net.youssfi.accountservice.query.repository;

import net.youssfi.accountservice.query.entities.Account;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AccountRepository extends JpaRepository<Account, String> {
}
