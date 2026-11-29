package dev.init.account;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface UserAccountRepository extends JpaRepository<UserAccount, Long> {

	Optional<UserAccount> findByProviderAndProviderUserId(AuthProvider provider, String providerUserId);

}
