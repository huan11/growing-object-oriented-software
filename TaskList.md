## Task List for env
1. Upgrade gradle to 6.8.3 so that we can edit in IntelliJ
2. Fix deprecated grammar in build.gradle
3. Remove all code 

## Task List for development 
### 1. Figure out a series of incremental development steps
1. Single item: join, lose without bidding
   This is our starting case where we put together the core infrastructure; it is  the subject of Chapter 10.

2. Single item: join, bid, and lose
   Add bidding to the basic connectivity.

3. Single item: join, bid, and win
   Distinguish who sent the winning bid.
   Show price details
   Start to fill out the user interface.

4. Multiple items
   Support bidding for multiple items in the same application.

5. Add items through the user interface
   Implement input via the user interface.

6. Stop bidding at the stop price
   More intelligence in the Sniper algorithm.



simple version of incremental development steps (TODO list)

> 1. Single item: join, lose without bidding
>
> 2. Single item: join, bid, and lose
>
> 3. Single item: join, bid, and win
>
> 4. Multiple items
>
> 5. Add items through the user interface
>
> 6. Stop bidding at the stop price





## Task1： Walking Skeleton

> Algorithm
>
> 1. Select the shortest path from the task list(Single item: join, lose without bidding) as the entry for building Walking Skeleton
> 2. Program by wishful thinking: write the test as if all the code it needs exist
> 3. Pass the first test
>    1. Enter into  Red-green-blue circle

requirement：must cover all the components of our Auction Sniper system

1. the user interface
2. the sniping component
3. the communication with an auction server



Decision of Task choice：The thinnest slice 

The thinnest slice we can imagine testing, the first item on our to-do list(**Single item: join, lose without bidding**), is that the Auction Sniper can join an auction and then wait for it to close.



Outline of test we want：

1. When an auction is selling an item, 
2. And an Auction Sniper has started to bid in that auction, 
3. Then the auction will receive a Join request from the Auction Sniper.
4. When an auction announces that it is Closed, 
5. Then the Auction Sniper will show that it lost the auction.



Concern of of Task1: Walking Skeleton (E2E test)

1. Start by working through the publicly visible features of the application，  instead of directly invoking its domain objects.
2. written in terms of the relationship between a Sniper and its auction
3. writing the test as if all the code it needs exist



Translate this into something executable:

```
package test;

import org.junit.After;
import org.junit.Test;

public class AuctionSniperEndToEndTest {
    private final FakeAuctionServer auction = new FakeAuctionServer("item-54321");
    private final ApplicationRunner application = new ApplicationRunner();

    @Test
    public void sniperJoinsAuctionUntilAuctionCloses() throws Exception {        			auction.startSellingItem();                 // Step 1
        application.startBiddingIn(auction);        // Step 2
        auction.hasReceivedJoinRequestFromSniper(); // Step 3
        auction.announceClosed();                   // Step 4
        application.showsSniperHasLostAuction();    // Step 5
    }

    // Additional cleanup
    @After
    public void stopAuction() {
        auction.stop();
    }
    @After public void stopApplication() {     application.stop();
    }
}

```



Some Initial Choices：

We need to find or write four components: 

1. an XMPP message broker
2. a stub auction that can communicate over XMPP
3. a GUI testing framework
4. a test harness that can cope with our multithreaded, asynchronous architecture.



We also have to get the project under version control with an automated build/deploy/test process.



Decision：

1. First the package selection, we will need an XMPP message broker to let the application talk to our stub auction house. After some investigation, we decide on an open source implementation called **Openfire** and its associated client library Smack.  
2. We also need a high-level test framework that can work with Swing and Smack, both of which are multithreaded and event-driven. Luckily for us, there are several frameworks for testing Swing applications and the way that they deal with Swing’s multithreaded, event-driven architecture also works well with XMPP messaging. We pick WindowLicker which is open source and supports the asynchronous approach that we need in our tests.

![image-20250622105904310](./img/image-20250622105904310.png)

### How to pass the test ?

> Algorithm
>
> 1. make the code pass the compile quickly
> 2. Setup each main components

Setup (Building the Test Rig) & Task List:

1. Starts up the Openfire server (see another post: goos-guide/goos.md) (no code)
2. Setup Application Runner
3. Setup Fake Auction
4. Setup The Message Broker (no code)



How to setup Application Runner?

> ```
> application.startBiddingIn(auction);        // Step 2
> application.showsSniperHasLostAuction();    // Step 5
> ```



How to setup  Fake Auction

> ```
> auction.startSellingItem();                 // Step 1
> auction.hasReceivedJoinRequestFromSniper(); // Step 3
> auction.announceClosed();                   // Step 4
> ```

### Make the test pass compile asap 

```
package test;

public class ApplicationRunner {
    public void startBiddingIn(final FakeAuctionServer auction) {
    }

    public void showsSniperHasLostAuction() {
    }

    public void stop() {
    }
}

```



```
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

```



```
package auctionsniper;

public class Main {
    public static void main(String... args) {}
}
```



### Fill  Application Runner code

Decision1 :

>We don’t have to do much here, because we can rely on WindowLicker to do the hard work: find and control Swing GUI components, synchronize with Swing’s threads and event queue, and wrap that all up behind a simple API.
>
>Application runner rely on **`AuctionSniperDriver`**

AuctionSniperDriver

```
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
                        named(""),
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

```



Decision2

> We call the application through its main() function to make sure we’ve as-sembled the pieces correctly. 



ApplicationRunner

```
package test;

import auctionsniper.Main;

public class ApplicationRunner {
    private AuctionSniperDriver driver;

    public void startBiddingIn(final FakeAuctionServer auction) {

        Thread thread = new Thread("Test Application") {
            @Override
            public void run() {
                try {
                    Main.main();
                } catch (Exception e) {
                    e.printStackTrace();

                }
            }
        };
    }

    public void showsSniperHasLostAuction() {
    }

    public void stop() {
    }
}

```





Decion3

>To keep things simple at this stage, we’ll assume that we’re only bidding for one item and pass the identifier to main().
>
>If main() throws an exception, we just print it out. Whatever test we’re running will fail and we can look for the stack trace in the output. Later, we’ll handle exceptions properly.

```
public class ApplicationRunner {
    private AuctionSniperDriver driver;

    public static final String XMPP_HOSTNAME = "localhost";
    public static final String SNIPER_ID = "sniper";
    public static final String SNIPER_PASSWORD = "sniper";
    
    public void startBiddingIn(final FakeAuctionServer auction) {
        Thread thread = new Thread("Test Application") {
            @Override
            public void run() {
                try {
                    Main.main(XMPP_HOSTNAME, SNIPER_ID, SNIPER_PASSWORD, auction.getItemId());
                } catch (Exception e) {
                    e.printStackTrace();

                }
            }
        };
        thread.setDaemon(true);
        thread.start();

        
    }

    public void showsSniperHasLostAuction() {
    }

    public void stop() {
    }
}
```



Decision 4

> We turn down the timeout period for finding frames and components. The default values are longer than we need for a simple application like this one and will slow down the tests when they fail. We use one second, which is enough to smooth over minor runtime delays.

```
driver = new AuctionSniperDriver(1000);
```



Decision 5

> We wait for the status to change to Joining so we know that the application has attempted to connect. This assertion says that somewhere in the user interface there’s a label that describes the Sniper’s state.

```
driver.showsSniperStatus("Joining");
```



Decision 6

> When the Sniper loses the auction, we expect it to show a Lost status. If this doesn’t happen, the driver will throw an exception.

```
public void showsSniperHasLostAuction() {
    driver.showsSniperStatus("Lost");
}
```



Decision 7

> After the test, we tell the driver to dispose of the window to make sure it won’t be picked up in another test before being garbage-collected.

```
public void stop() {
    if (driver != null) {
        driver.dispose();
    }
}
```



notice : there is no code for ` auction.getItemId()` now, will implement later

### Fill Auction Server code (startSellingItem methods)

稍微复杂一点，需要耐心

#### Stage 1  

Task: 

1. Connect to the XMPP broker
2. Register a ChatManagerListener



![image-20250622154303190](./img/image-20250622154303190.png)



```
package test;

import org.jivesoftware.smack.Chat;
import org.jivesoftware.smack.ChatManagerListener;
import org.jivesoftware.smack.XMPPConnection;
import org.jivesoftware.smack.XMPPException;

public class FakeAuctionServer {
    private final String itemId;
    private final XMPPConnection connection;

    // using the item identifier to construct the login name
    public static final String ITEM_ID_AS_LOGIN = "auction-%s";
    public static final String AUCTION_PASSWORD = "auction";
    public static final String AUCTION_RESOURCE = "Auction";

    // The fake auction holds on to the chat so it can exchange messages with the Sniper.
    private Chat currentChat;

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
                    }
                }
        );
    }

    public void hasReceivedJoinRequestFromSniper() throws InterruptedException {
    }

    public void announceClosed() throws XMPPException {
    }

    public void stop() {
    }

    public String getItemId() {
        return itemId;
    }
}

```

#### Stage 2

Add a MessageListener to the chat to accept messages from the Sniper.

> There are two levels of events: 
>
> 1. events about a chat, such as people joining
> 2. events within a chat, such as messages being received. 
>
> We need to listen for both.

![image-20250622154322048](./img/image-20250622154322048.png)



Decision :

> we need to coordinate between the thread that runs the test and the Smack thread that feeds messages to the listener—the test has to wait for messages to arrive and time out if they don’t—so we’ll use a single-element BlockingQueue from the java.util.concurrent package.
>
> 
> Just as we only have one chat in the test, we expect to process only one message at a time. To make our intentions clearer, we wrap the queue in a helper class SingleMessageListener. Here’s the rest of FakeAuctionServer:
>
> > .SingleMessageListener
> >
> > ```
> > public class SingleMessageListener implements MessageListener {
> >     private final ArrayBlockingQueue<Message> messages = new ArrayBlockingQueue<>(1);
> > }
> > ```
>
> ![image-20250622155136361](./img/image-20250622155136361.png)





```
package test;

import org.jivesoftware.smack.Chat;
import org.jivesoftware.smack.ChatManagerListener;
import org.jivesoftware.smack.XMPPConnection;
import org.jivesoftware.smack.XMPPException;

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
    }

    public void announceClosed() throws XMPPException {
    }

    public void stop() {
    }

    public String getItemId() {
        return itemId;
    }
}

```





implement `auction.hasReceivedJoinRequestFromSniper(); // Step 3`

> Decision:
>
> The test needs to know when a Join message has arrived. We just check whether any message has arrived, since the Sniper will only be sending Join messages to start with; we’ll fill in more detail as we grow the application. This implementation will fail if no message is received within 5 seconds.

```
public void hasReceivedJoinRequestFromSniper() throws InterruptedException {
    messageListener.receivesAMessage();
}
```

```
public class SingleMessageListener implements MessageListener {
    private final ArrayBlockingQueue<Message> messages = new ArrayBlockingQueue<>(1);

	public void receivesAMessage() throws InterruptedException {
        assertThat("Message", messages.poll(5, SECONDS), is(notNullValue()));
    }
}
```









implement `auction.announceClosed();                   // Step 4`

> Decision:
>
> The test needs to be able to simulate the auction announcing when it closes, which is why we held onto the currentChat when it opened. As with the Join request, the fake auction just sends an empty message, since this is the only event we support so far.

```
public void announceClosed() throws XMPPException {
    currentChat.sendMessage(new Message());
}
```







### Test Failing 1 

> Tried to look for...
>     exactly 1 JLabel (with name "sniper status")
>     in exactly 1 JFrame (with name "Auction Sniper Main" and showing on screen)
>     in all top level windows
> and check that its label text is "Joining"
> but...
>     all top level windows
>     **contained 0 JFrame (with name "Auction Sniper Main" and showing on screen)**



#### Fix 

```
package auctionsniper;

import javax.swing.*;

public class MainWindow extends JFrame {
    public MainWindow() {
        super("Auction Sniper");
        setName("Auction Sniper Main");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setVisible(true);
    }
}
```



```
package auctionsniper;

import javax.swing.*;

public class Main {
    private MainWindow ui;
    public Main() throws Exception { 
        startUserInterface();
    }

    private void startUserInterface() throws Exception {
        SwingUtilities.invokeAndWait(new Runnable() {
            public void run() {
                ui = new MainWindow();
            }
        });
    }

    public static void main(String... args) throws Exception {
        Main main = new Main();
    }
}
```

### Test Failing 2

> Tried to look for...
>     exactly 1 JLabel (with name "sniper status")
>     in exactly 1 JFrame (with name "Auction Sniper Main" and showing on screen)
>     in all top level windows
> and check that its label text is "Joining"
> but...
>     all top level windows
>     contained 1 JFrame (with name "Auction Sniper Main" and showing on screen)
>     **contained 0 JLabel (with name "sniper status")**



Fix

```
package auctionsniper;

import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;

public class MainWindow extends JFrame {
    private final JLabel sniperStatus = createLabel("Joining");

    public MainWindow() {
        super("Auction Sniper");
        setName("Auction Sniper Main");
        add(sniperStatus);
        pack();
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setVisible(true);
    }

    private static JLabel createLabel(String initialText) {
        JLabel result = new JLabel(initialText);
        result.setName("sniper status");
        result.setBorder(new LineBorder(Color.BLACK));
        return result;
    }
}

```



### Test Failing 3

> Message
> Expected: is not null
>      but: was null
> java.lang.AssertionError: Message
> Expected: is not null
>      **but: was null**
> 	at org.hamcrest.MatcherAssert.assertThat(MatcherAssert.java:20)
> 	at test.SingleMessageListener.receivesAMessage(SingleMessageListener.java:23)
> 	**at test.FakeAuctionServer.hasReceivedJoinRequestFromSniper(FakeAuctionServer.java:51)**
> 	at test.AuctionSniperEndToEndTest.sniperJoinsAuctionUntilAuctionCloses(AuctionSniperEndToEndTest.java:14)



Fix

```
package auctionsniper;

import org.jivesoftware.smack.Chat;
import org.jivesoftware.smack.MessageListener;
import org.jivesoftware.smack.XMPPConnection;
import org.jivesoftware.smack.XMPPException;
import org.jivesoftware.smack.packet.Message;

import javax.swing.*;

public class Main {
    private MainWindow ui;

    private static final int ARG_HOSTNAME = 0;
    private static final int ARG_USERNAME = 1;
    private static final int ARG_PASSWORD = 2;
    private static final int ARG_ITEM_ID  = 3;

    public static final String AUCTION_RESOURCE = "Auction";
    public static final String ITEM_ID_AS_LOGIN = "auction-%s";
    public static final String AUCTION_ID_FORMAT =
            ITEM_ID_AS_LOGIN + "@%s/" + AUCTION_RESOURCE;


    public Main() throws Exception {
        startUserInterface();
    }

    private void startUserInterface() throws Exception {
        SwingUtilities.invokeAndWait(new Runnable() {
            public void run() {
                ui = new MainWindow();
            }
        });
    }

    public static void main(String... args) throws Exception {
        Main main = new Main();
        XMPPConnection connection = connectTo(
                args[ARG_HOSTNAME],
                args[ARG_USERNAME],
                args[ARG_PASSWORD]
        );
        Chat chat = connection.getChatManager().createChat(
                auctionId(args[ARG_ITEM_ID], connection),
                new MessageListener() {
                    public void processMessage(Chat aChat, Message message) {
                        // nothing yet
                    }
                }
        );
        chat.sendMessage(new Message());
    }

    private static String auctionId(String itemId, XMPPConnection connection) {
        return String.format(AUCTION_ID_FORMAT, itemId,
                connection.getServiceName());
    }

    private static XMPPConnection connectTo(String hostname, String username, String password) throws XMPPException {
        XMPPConnection connection = new XMPPConnection(hostname);
        connection.connect();
        connection.login(username, password, AUCTION_RESOURCE);
        return connection;
    }
}
```



### Test Failing 4

> Tried to look for...
>     exactly 1 JLabel (with name "sniper status")
>     in exactly 1 JFrame (with name "Auction Sniper Main" and showing on screen)
>     in all top level windows
> and check that its label text is "Lost"
> but...
>     all top level windows
>     contained 1 JFrame (with name "Auction Sniper Main" and showing on screen)
>     contained 1 JLabel (with name "sniper status")
>     **label text was "Joining"**
> java.lang.AssertionError: 
> Tried to look for...
>     exactly 1 JLabel (with name "sniper status")
>     in exactly 1 JFrame (with name "Auction Sniper Main" and showing on screen)
>     in all top level windows
> and check that its label text is "Lost"
> but...
>     all top level windows
>     contained 1 JFrame (with name "Auction Sniper Main" and showing on screen)
>     contained 1 JLabel (with name "sniper status")
>     label text was "Joining"
> 	at com.objogate.wl.PollingProber.check(PollingProber.java:38)
> 	at com.objogate.wl.swing.driver.ComponentDriver.check(ComponentDriver.java:74)
> 	at com.objogate.wl.swing.driver.ComponentDriver.has(ComponentDriver.java:142)
> 	at com.objogate.wl.swing.driver.JLabelDriver.hasText(JLabelDriver.java:30)
> 	at test.AuctionSniperDriver.showsSniperStatus(AuctionSniperDriver.java:33)
> 	**at test.ApplicationRunner.showsSniperHasLostAuction(ApplicationRunner.java:33)**
> 	at test.AuctionSniperEndToEndTest.sniperJoinsAuctionUntilAuctionCloses(AuctionSniperEndToEndTest.java:16)



Analyze why failed :

> ```
> auction.startSellingItem();                 // Step 1
> application.startBiddingIn(auction);        // Step 2
> auction.hasReceivedJoinRequestFromSniper(); // Step 3
> auction.announceClosed();                   // Step 4
> application.showsSniperHasLostAuction();    // Step 5
> ```

Step4 had sent the msg, but UI dont show it :We need to attach the user interface to the chat so it can receive the response from the auction.



通过监听器机制将拍卖服务器的消息实时反映到界面上。

通过 `SwingUtilities.invokeLater()` 在 UI 线程上更新状态标签

Smack 库的网络线程不能直接操作 UI（Swing 不是线程安全的），必须通过 SwingUtilities.invokeLater() 将更新操作交给 UI 线程执行。







Fix

```
package auctionsniper;

import org.jivesoftware.smack.Chat;
import org.jivesoftware.smack.MessageListener;
import org.jivesoftware.smack.XMPPConnection;
import org.jivesoftware.smack.XMPPException;
import org.jivesoftware.smack.packet.Message;

import javax.swing.*;

public class Main {
    private MainWindow ui;

    private static final int ARG_HOSTNAME = 0;
    private static final int ARG_USERNAME = 1;
    private static final int ARG_PASSWORD = 2;
    private static final int ARG_ITEM_ID = 3;

    public static final String AUCTION_RESOURCE = "Auction";
    public static final String ITEM_ID_AS_LOGIN = "auction-%s";
    public static final String AUCTION_ID_FORMAT =
            ITEM_ID_AS_LOGIN + "@%s/" + AUCTION_RESOURCE;

    //  Make sure that the chat is not garbage-collected by the Java runtime.
    @SuppressWarnings("unused")
    private Chat notToBeGCd;


    public Main() throws Exception {
        startUserInterface();
    }

    private void startUserInterface() throws Exception {
        SwingUtilities.invokeAndWait(new Runnable() {
            public void run() {
                ui = new MainWindow();
            }
        });
    }

    public static void main(String... args) throws Exception {
        Main main = new Main();
        main.joinAuction(connectTo(args[ARG_HOSTNAME], args[ARG_USERNAME], args[ARG_PASSWORD]), args[ARG_ITEM_ID]);
    }

    private static String auctionId(String itemId, XMPPConnection connection) {
        return String.format(AUCTION_ID_FORMAT, itemId,
                connection.getServiceName());
    }

    private static XMPPConnection connectTo(String hostname, String username, String password) throws XMPPException {
        XMPPConnection connection = new XMPPConnection(hostname);
        connection.connect();
        connection.login(username, password, AUCTION_RESOURCE);
        return connection;
    }

    private void joinAuction(XMPPConnection connection, String itemId) throws XMPPException {
        // Creates a MessageListener that sets the status label,
        final Chat chat = connection.getChatManager().createChat(
                auctionId(itemId, connection),
                // To update the interface in real-time with the auction server's messages using a listener mechanism.
                new MessageListener() {
                    public void processMessage(Chat aChat, Message message) {
                        // Use an invokeLater() call to avoid blocking the Smack library.
                        SwingUtilities.invokeLater(new Runnable() {
                            public void run() {
                                ui.showStatus("Lost");
                            }
                        });
                    }
                });
        this.notToBeGCd = chat;
        chat.sendMessage(new Message());
    }
}
```



### update task list

1. ~~Single item: join, lose without bidding~~
   This is our starting case where we put together the core infrastructure; it is  the subject of Chapter 10.

2. Single item: join, bid, and lose
   Add bidding to the basic connectivity.

3. Single item: join, bid, and win
   Distinguish who sent the winning bid.
   Show price details
   Start to fill out the user interface.

4. Multiple items
   Support bidding for multiple items in the same application.

5. Add items through the user interface
   Implement input via the user interface.

6. Stop bidding at the stop price
   More intelligence in the Sniper algorithm.



