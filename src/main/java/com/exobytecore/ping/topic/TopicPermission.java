package com.exobytecore.ping.topic;

import com.exobytecore.ping.user.User;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "topic_permissions")
public class TopicPermission {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID uuid;

    @ManyToOne
    private Topic topic;

    @ManyToOne
    private User user;

    @Enumerated(EnumType.STRING)
    private TopicPermissionType permissionType;

    public enum TopicPermissionType {
        TOPIC_SEND_MESSAGES,
        TOPIC_READ_MESSAGES,
        TOPIC_DELETE_MESSAGES,
        TOPIC_MANAGE_PERMISSIONS,
        TOPIC_MANAGE_TOPIC,
        TOPIC_OWNER
    }
}
