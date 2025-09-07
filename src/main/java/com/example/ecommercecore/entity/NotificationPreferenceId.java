package com.example.ecommercecore.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.Hibernate;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

@Getter
@Setter
@Embeddable
public class NotificationPreferenceId implements Serializable {
    private static final long serialVersionUID = -1225801330508065702L;
    @NotNull
    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @NotNull
    @Column(name = "channel", nullable = false, length = Integer.MAX_VALUE)
    private String channel;

    @NotNull
    @Column(name = "category", nullable = false, length = Integer.MAX_VALUE)
    private String category;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || Hibernate.getClass(this) != Hibernate.getClass(o)) return false;
        NotificationPreferenceId entity = (NotificationPreferenceId) o;
        return Objects.equals(this.channel, entity.channel) &&
                Objects.equals(this.category, entity.category) &&
                Objects.equals(this.userId, entity.userId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(channel, category, userId);
    }

}