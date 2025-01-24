package club.tilitili.minecraft.util;

import com.google.common.base.Supplier;
import com.google.gson.Gson;

import java.util.concurrent.TimeUnit;

public class Util {
	public static final Gson GSONS = new Gson();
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
