package festivalmanager.festival.lager;

import jakarta.persistence.Embeddable;

/**
 * interface of a Subscriber
 * part of the Observer Pattern
 */
@Embeddable
public interface LagerWatcher {
	void stockBelowMinimum();
}
