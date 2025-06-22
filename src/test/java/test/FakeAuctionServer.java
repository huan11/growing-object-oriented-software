package test;

import org.jivesoftware.smack.XMPPConnection;
import org.jivesoftware.smack.XMPPException;

public class FakeAuctionServer {
    private final String itemId;
    private final XMPPConnection connection;

    public FakeAuctionServer(String itemId) {
        this.itemId = itemId;
        this.connection = new XMPPConnection("localhost");
    }

    public void startSellingItem() throws XMPPException {
    }

    public void hasReceivedJoinRequestFromSniper() throws InterruptedException {
    }

    public void announceClosed() throws XMPPException {
    }

    public void stop() {
    }
}
