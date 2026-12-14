package com.orangehrm.tests;

import com.orangehrm.pages.BuzzPage;
import com.orangehrm.pages.DashboardPage;
import com.orangehrm.utils.ConfigReader;
import com.orangehrm.utils.TestDataGenerator;
import org.testng.Assert;
import org.testng.Reporter;
import org.testng.annotations.Test;

public class BuzzPostTest extends BaseTest {

    @Test(testName = "Buzz - Create Post", groups = {"regression"}, description = "Verify creating a new text post in Buzz module with dynamic test data")
    public void testCreateBuzzPost() {
        // 1. Precondition: Login using credentials from config
        DashboardPage dashboardPage = loginAsDefaultUser();

        // 2. Steps: Navigate to Buzz module
        BuzzPage buzzPage = dashboardPage.navigateToBuzz();

        // Verify Buzz Newsfeed section is visible
        Assert.assertTrue(buzzPage.isBuzzNewsfeedVisible(), "Buzz Newsfeed section should be visible");

        String postMessage = resolveBuzzMessage();
        Reporter.log("Posting message to Buzz feed: " + postMessage, true);
        buzzPage.createPost(postMessage);

        // 3. Validations: Verify new post appears in the feed
        Assert.assertTrue(buzzPage.isPostPresentInFeed(postMessage),
                "New post with text '" + postMessage + "' should be visible in Buzz feed");

        // 4. Clean up created Buzz post and verify removal
        buzzPage.deletePost(postMessage);
        Assert.assertTrue(buzzPage.isPostRemovedFromFeed(postMessage),
                "Deleted post '" + postMessage + "' should no longer appear in Buzz feed");
    }

    @Test(testName = "Buzz - Edit & Delete Post", groups = {"regression"}, description = "Verify full Buzz post CRUD lifecycle (Create, Edit, Verify, Delete)")
    public void testEditAndDeleteBuzzPost() {
        DashboardPage dashboardPage = loginAsDefaultUser();

        BuzzPage buzzPage = dashboardPage.navigateToBuzz();
        Assert.assertTrue(buzzPage.isBuzzNewsfeedVisible(), "Buzz Newsfeed section should be visible");

        String initialMessage = resolveBuzzMessage();
        String updatedMessage = ConfigReader.isDynamicTestDataEnabled()
                ? TestDataGenerator.getBuzzPostMessage()
                : "Updated Buzz post content";

        buzzPage.createPost(initialMessage);
        Assert.assertTrue(buzzPage.isPostPresentInFeed(initialMessage),
                "Initial post should be visible in Buzz feed");

        buzzPage.editPost(initialMessage, updatedMessage);
        Assert.assertTrue(buzzPage.isPostPresentInFeed(updatedMessage),
                "Updated post text should be visible in Buzz feed after editing");
        Assert.assertTrue(buzzPage.isPostRemovedFromFeed(initialMessage),
                "Original post text should be replaced after editing");

        buzzPage.deletePost(updatedMessage);
        Assert.assertTrue(buzzPage.isPostRemovedFromFeed(updatedMessage),
                "Edited post should no longer appear in Buzz feed after deletion");
    }

    private String resolveBuzzMessage() {
        return ConfigReader.isDynamicTestDataEnabled()
                ? TestDataGenerator.getBuzzPostMessage()
                : ConfigReader.getBuzzPostMessage();
    }
}
