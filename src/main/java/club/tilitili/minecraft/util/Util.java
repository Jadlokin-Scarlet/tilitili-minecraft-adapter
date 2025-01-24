package club.tilitili.minecraft.util;

import com.google.common.base.Supplier;
import com.google.common.collect.ImmutableMap;
import com.google.gson.*;
import com.google.gson.reflect.TypeToken;

import java.util.concurrent.TimeUnit;

public class Util {
	public static final Gson GSONS = new Gson();
	public static final Gson GSONS_WITHOUT_ERROR = new GsonBuilder()
			.registerTypeAdapterFactory(new TypeAdapterFactory() {
				public <T> TypeAdapter<T> create(Gson gson, TypeToken<T> type) {
					try {
						return gson.getDelegateAdapter(this, type);
					} catch (Exception e) {
						return null;
					}
				}
			})
			.create();

	public static void main(String[] args) {
		GSONS_WITHOUT_ERROR.toJson(ImmutableMap.of("1", "2"));
	}
//	public static <T> T timeoutGet(Optional<T> optional, long timeout) {
//		for (int i = 0; i < timeout; i++) {
//			if (optional.isPresent()) {
//				return optional.get();
//			}
//			try {
//				TimeUnit.SECONDS.sleep(1);
//			} catch (InterruptedException ignore) {
//
//			}
//		}
//		return optional.orElseThrow();
//	}
	public static <T> T timeoutGet(Supplier<T> getFunc, long timeout) {
		for (int i = 0; i < timeout; i++) {
			T result = getFunc.get();
			if (result != null) {
				return result;
			}
			try {
				TimeUnit.SECONDS.sleep(1);
			} catch (InterruptedException ignore) {

			}
		}
		return getFunc.get();
	}
}
