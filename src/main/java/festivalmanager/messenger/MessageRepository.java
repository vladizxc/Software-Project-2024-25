package festivalmanager.messenger;

import org.salespointframework.useraccount.UserAccount;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.util.Streamable;

import java.util.UUID;

public interface MessageRepository extends JpaRepository<Message, UUID> {
	Streamable<Message> findByRecipient(String recipient, Sort sort);
	Streamable<Message> findByRecipientAndRead(String recipient, Boolean read);
	Streamable<Message> findByRecipientAndReadAndSender(String recipient, Boolean read, UserAccount.UserAccountIdentifier sender);
}
