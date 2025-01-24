package club.tilitili.minecraft.entity;

public class TellRequestDTO extends BaseDTO {
	private String message;

	public String getMessage() {
		return message;
	}

	public TellRequestDTO setMessage(String message) {
		this.message = message;
		return this;
	}
}
