package festivalmanager.festival.messenger;

import festivalmanager.festival.accounts.AccountManagement;
import org.salespointframework.useraccount.UserAccount;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.util.Streamable;

import java.util.Collection;
import java.util.UUID;

/**
 * repository to store messages
 */
public interface MessageRepository extends JpaRepository<Message, UUID> {
	/**
	 * find all messages sent to a specific user
	 * @param recipient String of the UserAccountIdentifier of the user
	 * @param sort Sort to order the messages by timestamp
	 * @return Streamable of the found messages
	 */
	Streamable<Message> findByRecipient(String recipient, Sort sort);

	/**
	 * find all messages sent to a specific user by another specified user
	 * @param recipient String of the UserAccountIdentifier of the receiving user
	 * @param sender UserAccountIdentifier of the sending user
	 * @param sort Sort to order the messages by timestamp
	 * @return Streamable of the found messages
	 */
	Streamable<Message> findByRecipientAndSender(String recipient, UserAccount.UserAccountIdentifier sender, Sort sort);

	/**
	 * find all messages that were sent between 2 users
	 * @param recipient Collection of Strings of the UserAccountIdentifiers of both users
	 * @param sender Collection of the UserAccountIdentifiers of both users
	 * @param sort Sort to order the messages by timestamp
	 * @return Streamable of the found messages
	 */
	Streamable<Message> findByRecipientInAndSenderIn(Collection<String> recipient, Collection<UserAccount.UserAccountIdentifier> sender, Sort sort);

	/**
	 * find all unique group messages sent to a role ordered by timestamp
	 * @param receivingRole the role
	 * @return Streamable of the found messages
	 */
	@Query("""
    SELECT m FROM Message m
    WHERE m.receivingRole = :receivingRole
    AND m.id IN (
        SELECT MIN(subM.id) FROM Message subM
        WHERE subM.receivingRole = :receivingRole
        GROUP BY subM.sharedId
    )
    ORDER BY m.timeStamp ASC
    """)
	Streamable<Message> findDistinctByReceivingRoleOrderByTimeStampAsc(@Param("receivingRole") AccountManagement.UserRole receivingRole);

	/**
	 * find all group messages sent to a user for a group
	 * @param recipient String of the UserAccountIdentifier of the user
	 * @param receivingRole the group
	 * @param sort Sort to order the messages by timestamp
	 * @return Streamable of the found messages
	 */
	Streamable<Message> findByRecipientAndReceivingRole(String recipient, AccountManagement.UserRole receivingRole, Sort sort);

	/**
	 * find all group messages sent to a user for a group with a certain read status
	 * @param recipient String of the UserAccountIdentifier of the user
	 * @param receivingRole the group
	 * @param read the read status
	 * @return Streamable of the found messages
	 */
	Streamable<Message> findByRecipientAndReceivingRoleAndRead(String recipient, AccountManagement.UserRole receivingRole, Boolean read);

	/**
	 * find all messages to a specific user with a specific read status
	 * will be used to notify users of new messages when not in the messenger
	 * @param recipient String of the UserAccountIdentifier of the user
	 * @param read read status
	 * @return Streamable of the found messages
	 */
	Streamable<Message> findByRecipientAndRead(String recipient, Boolean read);

	/**
	 * find all messages sent to a specific user by another specified user with a specific read status
	 * @param recipient String of the UserAccountIdentifier of the receiving user
	 * @param read read status
	 * @param sender UserAccountIdentifier of the sending user
	 * @return Streamable of the found messages
	 */
	Streamable<Message> findByRecipientAndReadAndSender(String recipient, Boolean read, UserAccount.UserAccountIdentifier sender);
}
