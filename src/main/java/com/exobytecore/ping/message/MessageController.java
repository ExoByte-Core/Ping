package com.exobytecore.ping.message;

import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import java.util.UUID;
import java.util.List;

@RestController
@RequestMapping("/messages")
public class MessageController {
    @Autowired
    private MessageService messageService;

    @PostMapping
    public Message createMessage(@RequestBody Message message) {
        return messageService.createMessage(message);
    }

    @GetMapping("/{id}")
    public Message getMessage(@PathVariable UUID id) {
        return messageService.getMessage(id);
    }

    @GetMapping("/topic/{topicId}")
    public List<Message> getMessagesByTopic(@PathVariable UUID topicId, @RequestParam int page, @RequestParam int size) {
        return messageService.getMessagesByTopic(topicId, page, size);
    }

    @PutMapping("/{id}")
    public Message updateMessage(@PathVariable UUID id, @RequestBody Message message) {
        return messageService.updateMessage(id, message);
    }

    @DeleteMapping("/{id}")
    public void deleteMessage(@PathVariable UUID id) {
        messageService.deleteMessage(id);
    }
}

