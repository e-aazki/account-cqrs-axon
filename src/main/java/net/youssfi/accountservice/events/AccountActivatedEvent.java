package net.youssfi.accountservice.events;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;
import net.youssfi.accountservice.enums.AccountStatus;

@Getter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode
@ToString
public class AccountActivatedEvent {
    private String accountId;
    private AccountStatus status;
}
