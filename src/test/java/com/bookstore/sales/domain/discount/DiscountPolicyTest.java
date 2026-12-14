package com.bookstore.sales.domain.discount;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import com.bookstore.shared.domain.CustomerType;
import com.bookstore.shared.domain.Money;
import org.junit.jupiter.api.Test;

class DiscountPolicyTest {

  private static final Money SMALL_ORDER = Money.of(100);
  private static final Money LARGE_ORDER = Money.of(200);

  @Test
  void goldCustomersGetMoreAboveOneHundredEurosAndMoreWithTheSummerCoupon() {
    GoldCustomerDiscount gold = new GoldCustomerDiscount();

    assertEquals(Money.of(10), gold.discountOn(SMALL_ORDER, null));
    assertEquals(Money.of(12), gold.discountOn(SMALL_ORDER, "SUMMER"));
    assertEquals(Money.of(30), gold.discountOn(LARGE_ORDER, null));
    assertEquals(Money.of(40), gold.discountOn(LARGE_ORDER, "SUMMER"));
  }

  @Test
  void studentsGetTenPercentAboveOneHundredEurosEvenWithACoupon() {
    StudentDiscount student = new StudentDiscount();

    assertEquals(Money.of(5), student.discountOn(SMALL_ORDER, null));
    assertEquals(Money.of(8), student.discountOn(SMALL_ORDER, "SUMMER"));
    assertEquals(Money.of(20), student.discountOn(LARGE_ORDER, "SUMMER"));
  }

  @Test
  void staffAlwaysGetsAQuarterOff() {
    assertEquals(Money.of(50), new StaffDiscount().discountOn(LARGE_ORDER, "SUMMER"));
  }

  @Test
  void normalCustomersOnlyGetADiscountWithACoupon() {
    CouponDiscount coupons = new CouponDiscount();

    assertEquals(Money.ZERO, coupons.discountOn(LARGE_ORDER, null));
    assertEquals(Money.of(10), coupons.discountOn(LARGE_ORDER, "SUMMER"));
    assertEquals(Money.of(10), coupons.discountOn(LARGE_ORDER, "WELCOME10"));
  }

  @Test
  void anUnknownCategoryIsTreatedAsANormalCustomer() {
    DiscountPolicy policy = new DiscountPolicies().forType(CustomerType.fromCode("VIP"));

    assertInstanceOf(CouponDiscount.class, policy);
  }
}
