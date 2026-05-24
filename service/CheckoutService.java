package com.kannan.project.DeskHub.service;

import com.kannan.project.DeskHub.Entity.Reservation;

public interface CheckoutService {
    String getCheckoutSession(Reservation reservation, String successUrl, String failureUrl);
}
