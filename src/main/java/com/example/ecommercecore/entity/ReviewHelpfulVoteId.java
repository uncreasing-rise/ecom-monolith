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
public class ReviewHelpfulVoteId implements Serializable {
    private static final long serialVersionUID = -7915391279193505896L;
    @NotNull
    @Column(name = "review_id", nullable = false)
    private UUID reviewId;

    @NotNull
    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || Hibernate.getClass(this) != Hibernate.getClass(o)) return false;
        ReviewHelpfulVoteId entity = (ReviewHelpfulVoteId) o;
        return Objects.equals(this.reviewId, entity.reviewId) &&
                Objects.equals(this.userId, entity.userId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(reviewId, userId);
    }

}