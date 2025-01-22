package club.tilitili.minecraft.entity;

public class BaseModel extends BaseDTO{
	private int code;

	public static BaseModel success() {
		return new BaseModel().setCode(0);
	}

	public static BaseModel fail() {
		return new BaseModel().setCode(-1);
	}

	public int getCode() {
		return code;
	}

	public BaseModel setCode(int code) {
		this.code = code;
		return this;
	}
}
