package com.parking.parkinglot.ejb;

import jakarta.ejb.Stateful;
import jakarta.enterprise.context.SessionScoped;

import java.io.Serializable;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

@Stateful
@SessionScoped
public class InvoiceBean implements Serializable {
    private static final long serialVersionUID = 1L;

    private Set<Long> userIds = new HashSet<>();

    public Set<Long> getUserIds() {
        return new HashSet<>(userIds);
    }

    public void setUserIds(Collection<Long> userIds) {
        this.userIds = userIds == null ? new HashSet<>() : new HashSet<>(userIds);
    }
}
