package club.tilitili.minecraft.util;

import com.google.common.base.Supplier;
import com.google.common.collect.ImmutableMap;
import com.google.gson.*;
import com.google.gson.reflect.TypeToken;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

public class Util {
	public static final Gson GSONS = new Gson();
	public static final Gson GSONS_WITH_ERROR = new GsonBuilder()
			.registerTypeAdapterFactory(new TypeAdapterFactory() {
				@Override
				public <T> TypeAdapter<T> create(Gson gson, TypeToken<T> type) {
					return new TypeAdapter<T>() {
						@Override
						public void write(JsonWriter out, T value) throws IOException {
							try {
								gson.getAdapter(type).write(out, value);
							} catch (JsonSyntaxException e) {
								// 当遇到无法序列化的字段时忽略，继续序列化其他字段
								System.out.println("Error serializing: " + type + " -> " + e.getMessage());
							}
						}

						@Override
						public T read(JsonReader in) throws IOException {
							return gson.getAdapter(type).read(in);
						}
					};
				}
			})
			.create();

	public static void main(String[] args) {
		GSONS_WITH_ERROR.toJson(ImmutableMap.of("1", "2"));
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
