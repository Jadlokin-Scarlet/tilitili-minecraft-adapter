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
				public <T> TypeAdapter<T> create(Gson gson, TypeToken<T> type) {
					try {
						final TypeAdapter<T> delegate = gson.getDelegateAdapter(this, type);
//						return createCustomTypeAdapter(delegate);
						return delegate;
					} catch (Exception e) {
						return null;
					}
				}

//				private <T> TypeAdapter<T> createCustomTypeAdapter(TypeAdapter<T> delegate) {
//					return new TypeAdapter<T>() {
//						@Override
//						public void write(JsonWriter out, T value) throws IOException {
//							delegate.write(out, value);
//						}
//
//						@Override
//						public T read(JsonReader in) throws IOException {
//							try {
//								return delegate.read(in);
//							} catch (Exception e) {
//								in.skipValue();
//								return null;
//							}
//						}
//					};
//				}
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
