package dev.ivanvoloshyn.theraflowapi.account;

import dev.ivanvoloshyn.theraflowapi.account.dto.AccountStatus;
import dev.ivanvoloshyn.theraflowapi.account.dto.AccountType;
import dev.ivanvoloshyn.theraflowapi.account.model.Account;
import dev.ivanvoloshyn.theraflowapi.authentication.model.AuthProvider;
import dev.ivanvoloshyn.theraflowapi.exception.EntityNotFoundException;
import dev.ivanvoloshyn.theraflowapi.exception.model.ErrorCode;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AccountServiceTest {

    @Mock
    private AccountRepository accountRepository;
    @InjectMocks
    private AccountService accountService;

    @DisplayName("createAccount should create a pending account with the requested type")
    @Test
    void createAccount_success() {
        when(accountRepository.save(any(Account.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Account actual = accountService.createAccount(AccountType.THERAPIST);

        assertThat(actual.getType()).isEqualTo(AccountType.THERAPIST);
        assertThat(actual.getStatus()).isEqualTo(AccountStatus.PENDING_VERIFICATION);
        verify(accountRepository).save(any(Account.class));
    }

    @DisplayName("findById should throw when the account does not exist")
    @Test
    void findById_whenAccountDoesNotExist_throwsException() {
        UUID accountId = UUID.randomUUID();
        when(accountRepository.findById(accountId)).thenReturn(Optional.empty());

        assertThatExceptionOfType(EntityNotFoundException.class)
                .isThrownBy(() -> accountService.findById(accountId))
                .matches(exception -> exception.getErrorCode() == ErrorCode.ACCOUNT_NOT_FOUND);

        verify(accountRepository).findById(accountId);
    }

    @DisplayName("findByEmailAndProvider should throw when the account does not exist")
    @Test
    void findByEmailAndProvider_whenAccountDoesNotExist_throwsException() {
        String email = "missing@example.com";
        when(accountRepository.findByEmailAndProvider(email, AuthProvider.PASSWORD))
                .thenReturn(Optional.empty());

        assertThatExceptionOfType(EntityNotFoundException.class)
                .isThrownBy(() -> accountService.findByEmailAndProvider(email, AuthProvider.PASSWORD))
                .matches(exception -> exception.getErrorCode() == ErrorCode.ACCOUNT_NOT_FOUND);

        verify(accountRepository).findByEmailAndProvider(email, AuthProvider.PASSWORD);
    }
}
