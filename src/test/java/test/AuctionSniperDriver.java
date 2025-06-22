package test;

import com.objogate.wl.swing.AWTEventQueueProber;
import com.objogate.wl.swing.driver.JFrameDriver;
import com.objogate.wl.swing.driver.JLabelDriver;
import com.objogate.wl.swing.gesture.GesturePerformer;

import static org.hamcrest.CoreMatchers.equalTo;

public class AuctionSniperDriver extends JFrameDriver {

    /**
     * @param timeoutMillis timeout period for finding frames and components
     */
    public AuctionSniperDriver(int timeoutMillis) {
        super(
                new GesturePerformer(),
                JFrameDriver.topLevelFrame(
                        named("Auction Sniper Main"),
                        showingOnScreen()
                ),
                new AWTEventQueueProber(timeoutMillis, 100)
        );
    }

    /**
     * This assertion says that somewhere in the user interface there’s a label that describes the Sniper’s state.
     * @param statusText a label that describes the Sniper’s state
     */
    public void showsSniperStatus(String statusText) {
        new JLabelDriver(
                this, named("sniper status")
        ).hasText(equalTo(statusText));
    }
}
