package club.tilitili.minecraft.entity;

public class ServerDTO extends BaseDTO {
	private String name;

	public String getName() {
		return name;
	}

	public ServerDTO setName(String name) {
		this.name = name;
		return this;
	}
}
