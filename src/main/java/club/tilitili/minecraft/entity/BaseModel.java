package club.tilitili.minecraft.entity;

public class BaseModel<T> extends BaseDTO{
	private int code;
	private T data;

	public static BaseModel<?> success() {
		return new BaseModel<>().setCode(0);
	}

	public static <T> BaseModel<T> success(T data) {
		return new BaseModel<T>().setCode(0).setData(data);
	}

	public static BaseModel<?> fail() {
		return new BaseModel<>().setCode(-1);
	}

	public int getCode() {
		return code;
	}

	public BaseModel<T> setCode(int code) {
		this.code = code;
		return this;
	}

	public T getData() {
		return data;
	}

	public BaseModel<T> setData(T data) {
		this.data = data;
		return this;
	}
}
