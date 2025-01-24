package club.tilitili.minecraft.util;

import java.util.Optional;
import java.util.concurrent.TimeUnit;

public class Util {
	public static <T> T timeoutGet(Optional<T> optional, long timeout) {
		for (int i = 0; i < timeout; i++) {
			if (optional.isPresent()) {
				return optional.get();
			}
			try {
				TimeUnit.SECONDS.sleep(1);
			} catch (InterruptedException ignore) {

			}
		}
		return optional.orElseThrow();
	}
}
