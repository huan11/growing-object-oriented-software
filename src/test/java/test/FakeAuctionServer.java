package test;

import org.jivesoftware.smack.Chat;
import org.jivesoftware.smack.ChatManagerListener;
import org.jivesoftware.smack.XMPPConnection;
import org.jivesoftware.smack.XMPPException;
import org.jivesoftware.smack.packet.Message;

public class FakeAuctionServer {
    private final String itemId;
    private final XMPPConnection connection;

    // using the item identifier to construct the login name
    public static final String ITEM_ID_AS_LOGIN = "auction-%s";
    public static final String AUCTION_PASSWORD = "auction";
    public static final String AUCTION_RESOURCE = "Auction";

    // The fake auction holds on to the chat so it can exchange messages with the Sniper.
    private Chat currentChat;

    // To make our intentions clearer, we wrap the queue in a helper class SingleMessageListener
    private final SingleMessageListener messageListener = new SingleMessageListener();

    public FakeAuctionServer(String itemId) {
        this.itemId = itemId;
        this.connection = new XMPPConnection("localhost");
    }

    public void startSellingItem() throws XMPPException {
        // Connect to the XMPP broker
        connection.connect();
        connection.login(
                String.format(ITEM_ID_AS_LOGIN, itemId), // username
                AUCTION_PASSWORD,                        // password
                AUCTION_RESOURCE                         // resource
        );

        // Register a ChatManagerListener
        // Smack will call this listener with a Chat object that represents the session when a Sniper connects in
        connection.getChatManager().addChatListener(
                new ChatManagerListener() {
                    public void chatCreated(Chat chat, boolean createdLocally) {
                        currentChat = chat;
                        chat.addMessageListener(messageListener);
                    }
                }
        );
    }

    public void hasReceivedJoinRequestFromSniper() throws InterruptedException {
        messageListener.receivesAMessage();
    }

    public void announceClosed() throws XMPPException {
        currentChat.sendMessage(new Message());
    }

    public void stop() {
        connection.disconnect();
    }

    public String getItemId() {
        return itemId;
    }
}
