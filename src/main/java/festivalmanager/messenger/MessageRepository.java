package festivalmanager.messenger;

import org.salespointframework.useraccount.UserAccount;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.util.Streamable;

import java.util.Collection;
import java.util.UUID;

public interface MessageRepository extends JpaRepository<Message, UUID> {
	Streamable<Message> findByRecipient(String recipient, Sort sort);
	Streamable<Message> findByRecipientAndSender(String recipient, UserAccount.UserAccountIdentifier sender, Sort sort);
	Streamable<Message> findByRecipientAndRead(String recipient, Boolean read);
	Streamable<Message> findByRecipientAndReadAndSender(String recipient, Boolean read, UserAccount.UserAccountIdentifier sender);
	Streamable<Message> findByRecipientInAndSenderIn(Collection<String> recipient, Collection<UserAccount.UserAccountIdentifier> sender, Sort sort);
}
