package com.exobytecore.ping.topic;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/topics")
public class TopicController {
    @Autowired
    private TopicService topicService;

    @PostMapping
    public Topic createTopic(@RequestBody CreateTopicRequest request) {
        return topicService.createTopic(
                request.name(),
                request.description(),
                request.owner(),
                request.isPublic(),
                request.deleteMessageAfterSeconds()
        );
    }

    @GetMapping("/{id}")
    public TopicDTO getTopic(@PathVariable UUID id) {
        return topicService.getTopic(id);
    }

    @GetMapping
    public Page<TopicDTO> getAllTopics(Pageable pageable) {
        return topicService.getAllTopics(pageable);
    }

    @PutMapping("/{id}")
    public TopicDTO updateTopic(@PathVariable UUID id, @RequestBody UpdateTopicRequest request) {
        return topicService.updateTopic(id, request.name, request.description, request.isPublic, request.deleteMessageAfterSeconds);
    }

    @DeleteMapping("/{id}")
    public void deleteTopic(@PathVariable UUID id) {
        topicService.deleteTopic(id);
    }

    // Records
    public record CreateTopicRequest(String name, String description, String owner,
                                     Boolean isPublic, Long deleteMessageAfterSeconds) {
    }

    public record UpdateTopicRequest(String name, String description, Boolean isPublic, Long deleteMessageAfterSeconds) {
    }
}
