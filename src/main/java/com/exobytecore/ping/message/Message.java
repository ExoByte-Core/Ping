package com.exobytecore.ping.message;

import com.exobytecore.ping.topic.Topic;
import com.exobytecore.ping.user.User;
import jakarta.persistence.*;
import lombok.*;

import java.util.Set;
import java.util.UUID;

@Entity
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "messages")
public class Message {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID uuid;

    @ManyToOne
    private User sender;

    @ManyToOne
    private Topic topic;

    @Column(nullable = false)
    private String content;

    @ElementCollection
    private Set<String> tags;
}
