package hotelhub.pricing;

import hotelhub.model.MembershipLevel;

import java.time.LocalDate;

public record PricingContext(LocalDate checkIn, int nights, MembershipLevel level) {
}
