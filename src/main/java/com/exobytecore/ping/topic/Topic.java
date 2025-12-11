package com.exobytecore.ping.topic;

import com.exobytecore.ping.user.User;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.Type;

import java.time.Instant;
import java.util.UUID;

@Entity
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "topics")
public class Topic {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    public UUID uuid;

    @Column(unique = true, nullable = false)
    public String name;

    @Column(length = 1024)
    @Builder.Default
    public String description = "";

    @ManyToOne
    @JoinColumn(name = "created_by", nullable = false, updatable = false)
    public User createdBy;

    @Column(nullable = false)
    @Builder.Default
    private boolean isPublic = true;

    @Builder.Default
    private Long deleteMessagesAfterSeconds = 604800L; // Default to 7 days

    @Column(nullable = false, updatable = false)
    @Builder.Default
    @CreationTimestamp
    private Instant createdAt = Instant.now();

    public TopicDTO toDTO() {
        return new TopicDTO(
                this.uuid.toString(),
                this.name,
                this.description,
                this.createdBy.getUsername(),
                this.isPublic,
                this.deleteMessagesAfterSeconds
        );
    }
}
