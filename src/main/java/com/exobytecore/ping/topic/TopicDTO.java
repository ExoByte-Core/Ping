package com.exobytecore.ping.topic;

public record TopicDTO(String uuid, String name, String description, String owner, boolean isPublic, Long deleteMessageAfterSeconds) {
}
