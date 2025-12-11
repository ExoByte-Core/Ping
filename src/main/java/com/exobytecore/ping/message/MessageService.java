package com.exobytecore.ping.message;

import org.springframework.stereotype.Service;
import java.util.UUID;
import java.util.List;

@Service
public class MessageService {
    public Message createMessage(Message message) {
        // TODO: implement message creation
        return null;
    }
    public Message getMessage(UUID id) {
        // TODO: implement message retrieval by ID
        return null;
    }
    public List<Message> getMessagesByTopic(UUID topicId, int page, int size) {
        // TODO: implement paginated retrieval by topic
        return null;
    }
    public Message updateMessage(UUID id, Message message) {
        // TODO: implement message update
        return null;
    }
    public void deleteMessage(UUID id) {
        // TODO: implement message deletion
    }
}

