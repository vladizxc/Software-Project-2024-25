package festivalmanager.festival.accounts;

import org.jetbrains.annotations.NotNull;
import org.salespointframework.useraccount.UserAccount;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.util.Streamable;

import java.util.Optional;

interface FestivalUserRepository extends CrudRepository<FestivalUserAccount, Long>{

	@NotNull
	@Override
	Streamable<FestivalUserAccount> findAll();

	FestivalUserAccount findByUserAccountUsername(String username);

	@NotNull
	Optional<FestivalUserAccount> findById(Long id);

	@NotNull
	Optional<FestivalUserAccount> findByUserAccount(UserAccount userAccount);

}
