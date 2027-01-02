package com.kingplus.social;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class MessageOutbox269Test {
    @Test public void sendingAccountsNeverShareAnOutbox() {
        assertNotEquals(ChatActivity.pendingKey269("Alice123","Bob456"),
                        ChatActivity.pendingKey269("Bob456","Alice123"));
    }
    @Test public void firebaseIdentityCaseIsPreserved() {
        assertNotEquals(ChatActivity.pendingKey269("Alice123","Bob456"),
                        ChatActivity.pendingKey269("alice123","Bob456"));
    }
    @Test public void identityBoundariesCannotCollide() {
        assertNotEquals(ChatActivity.pendingKey269("abc_def","ghi"),
                        ChatActivity.pendingKey269("abc","def_ghi"));
    }
    @Test public void sameConversationRestoresSameSenderQueue() {
        assertEquals(ChatActivity.pendingKey269("Alice123","Bob456"),
                     ChatActivity.pendingKey269("Alice123","Bob456"));
    }
}
