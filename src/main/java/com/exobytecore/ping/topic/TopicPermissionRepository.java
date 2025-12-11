package com.exobytecore.ping.topic;

import com.exobytecore.ping.user.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface TopicPermissionRepository extends JpaRepository<TopicPermission, UUID> {
    boolean existsByTopicAndUser(Topic topic, User user);

    Optional<TopicPermission> findByTopicAndUser(Topic topic, User user);
}
