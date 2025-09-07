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
public class VariantOptionValueId implements Serializable {
    private static final long serialVersionUID = 6164908514062283772L;
    @NotNull
    @Column(name = "variant_id", nullable = false)
    private UUID variantId;

    @NotNull
    @Column(name = "option_value_id", nullable = false)
    private UUID optionValueId;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || Hibernate.getClass(this) != Hibernate.getClass(o)) return false;
        VariantOptionValueId entity = (VariantOptionValueId) o;
        return Objects.equals(this.variantId, entity.variantId) &&
                Objects.equals(this.optionValueId, entity.optionValueId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(variantId, optionValueId);
    }

}