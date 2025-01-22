package club.tilitili.minecraft.entity;

import com.google.gson.Gson;

public class BaseDTO {
	private static final Gson gson = new Gson();
	@Override
	public String toString() {
		return gson.toJson(this);
	}
}
