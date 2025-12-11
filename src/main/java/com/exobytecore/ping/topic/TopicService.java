package com.exobytecore.ping.topic;

import com.exobytecore.ping.auth.AuthService;
import com.exobytecore.ping.user.User;
import com.exobytecore.ping.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TopicService {
    private final TopicRepository repository;
    private final TopicPermissionRepository permissionRepository;
    private final UserRepository userRepository;
    private final AuthService authService;

    @Transactional
    public Topic createTopic(String name, String description, String owner, Boolean isPublic, Long deleteMessageAfterSeconds) {
        User user = userRepository.findByUsername(owner)
                .orElse(null);
        if (user == null) {
            throw new RuntimeException("User not found");
        }

        if (name == null || name.isEmpty()) {
            throw new RuntimeException("Topic name cannot be empty");
        }

        Topic topic = Topic.builder()
                .name(name)
                .description(description)
                .createdBy(user)
                .isPublic(isPublic)
                .deleteMessagesAfterSeconds(deleteMessageAfterSeconds)
                .build();

        return repository.save(topic);
    }

    public TopicDTO getTopic(UUID id) {
        return repository.findById(id)
                // Check if the current user has access to the topic
                .filter(topic -> hasAccess(topic, authService.getCurrentUser()))
                .map(Topic::toDTO)
                .orElse(null);
    }

    public Page<TopicDTO> getAllTopics(Pageable pageable) {
        // 1. Fetch the original Page<Topic> to retain metadata
        Page<Topic> topicPage = repository.findAll(pageable);

        // 2. Process the content using stream operations
        List<TopicDTO> dtoList = topicPage.getContent().stream()
                .map(topic -> hasAccess(topic, authService.getCurrentUser()) ? topic.toDTO() : null)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        // 3. Construct a new PageImpl<TopicDTO>
        return new PageImpl<>(
                dtoList,
                pageable,
                topicPage.getTotalElements()
        );
    }

    @Transactional
    public TopicDTO updateTopic(UUID id, String name, String description, Boolean isPublic, Long deleteMessageAfterSeconds) {
        Topic topic = repository.findById(id)
                .orElse(null);
        if (topic == null) {
            throw new RuntimeException("Topic not found");
        }

        User user = authService.getCurrentUser();

        TopicPermission permission = permissionRepository.findByTopicAndUser(topic, user)
                .orElse(null);

        // if user is owner skip permission check else if user has permission TOPIC_OWNER or TOPIC_MANAGE_TOPIC then allow update else throw exception

        if (!isOwner(topic, user) && (permission == null ||
                (permission.getPermissionType() != TopicPermission.TopicPermissionType.TOPIC_OWNER &&
                        permission.getPermissionType() != TopicPermission.TopicPermissionType.TOPIC_MANAGE_TOPIC))) {
            throw new AccessDeniedException("You do not have permission to update this topic");
        }

        topic.setName(name);
        topic.setDescription(description);
        topic.setPublic(isPublic);
        topic.setDeleteMessagesAfterSeconds(deleteMessageAfterSeconds);

        return repository.save(topic).toDTO(); // Save and return an updated topic as DTO
    }

    @Transactional
    public void deleteTopic(UUID id) {
        Topic topic = repository.findById(id)
                .orElse(null);
        if (topic == null) {
            throw new RuntimeException("Topic not found");
        }

        User user = authService.getCurrentUser();

        if (!topic.getCreatedBy().equals(user)) {
            throw new AccessDeniedException("Only the owner can delete the topic");
        }

        repository.delete(topic);
    }

    private boolean hasAccess(Topic topic, User user) {
        return topic.isPublic() ||
                topic.getCreatedBy().equals(user) ||
                permissionRepository.existsByTopicAndUser(topic, user);
    }

    private boolean isOwner(Topic topic, User user) {
        return topic.getCreatedBy().equals(user);
    }
}
