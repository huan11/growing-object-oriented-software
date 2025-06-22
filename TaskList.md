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

Setup (Building the Test Rig) & Task List:

1. Starts up the Openfire server (see another post: goos-guide/goos.md) (no code)
2. Setup Application Runner
3. Setup Fake Auction
4. Setup The Message Broker (no code)



How to setup Application Runner?

> 









