package festivalmanager.accounts;

import festivalmanager.artist.Artist;
import org.jetbrains.annotations.NotNull;
import org.salespointframework.useraccount.UserAccount;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.util.Streamable;

interface AccountRepository extends CrudRepository<UserAccount, Long>{

	@NotNull
	@Override
	Streamable<UserAccount> findAll();

}
