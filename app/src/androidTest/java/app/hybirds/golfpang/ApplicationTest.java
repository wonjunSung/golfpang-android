package app.hybirds.golfpang;

import android.app.Application;
import android.content.Context;
import androidx.test.InstrumentationRegistry;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * <a href="http://d.android.com/tools/testing/testing_android.html">Testing Fundamentals</a>
 */
public class ApplicationTest {
    @Test
    public void useAppContext() {
        // Context of the app under test.
        Context appContext = InstrumentationRegistry.getInstrumentation().getTargetContext();

        assertEquals("app.hybirds.golfpang", appContext.getPackageName());
    }
}
