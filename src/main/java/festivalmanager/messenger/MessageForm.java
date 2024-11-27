package festivalmanager.messenger;

import jakarta.validation.constraints.NotEmpty;

public class MessageForm {
	private final @NotEmpty String content, id;
	public MessageForm(String content, String id) {
		this.content =  content;
		this.id = id;
	}

	public String getContent() {
		return content;
	}

	public String getId() {
		return id;
	}
}
