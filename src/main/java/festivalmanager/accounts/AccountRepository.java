package festivalmanager.accounts;

import org.salespointframework.useraccount.UserAccount;
import org.springframework.data.repository.CrudRepository;

interface AccountRepository extends CrudRepository<UserAccount, Long>{

}
