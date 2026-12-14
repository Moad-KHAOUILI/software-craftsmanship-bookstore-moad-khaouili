package com.bookstore.sales.domain.discount;

import com.bookstore.shared.domain.CustomerType;
import java.util.EnumMap;
import java.util.Map;

/** Knows which discount policy applies to which category of customers. */
public final class DiscountPolicies {

  private final Map<CustomerType, DiscountPolicy> policies = new EnumMap<>(CustomerType.class);

  /** Creates the policies the bookstore uses today. */
  public DiscountPolicies() {
    policies.put(CustomerType.NORMAL, new CouponDiscount());
    policies.put(CustomerType.GOLD, new GoldCustomerDiscount());
    policies.put(CustomerType.STUDENT, new StudentDiscount());
    policies.put(CustomerType.STAFF, new StaffDiscount());
  }

  /** Returns the policy for a category of customers. */
  public DiscountPolicy forType(CustomerType type) {
    return policies.get(type);
  }
}
