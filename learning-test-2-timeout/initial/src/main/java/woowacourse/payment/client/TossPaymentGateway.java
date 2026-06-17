package woowacourse.payment.client;

import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import woowacourse.payment.PaymentConfirmation;
import woowacourse.payment.PaymentGateway;
import woowacourse.payment.PaymentResult;
import woowacourse.payment.PaymentStatus;
import woowacourse.payment.client.dto.ConfirmRequest;
import woowacourse.payment.client.dto.TossPaymentResponse;

/**
 * PaymentGateway 포트의 Toss 구현(어댑터). 모듈 주제가 타임아웃이라 에러코드 매핑(모듈 1)은 생략했다.
 */
@Component
public class TossPaymentGateway implements PaymentGateway {

  private final RestClient tossRestClient;

  public TossPaymentGateway(RestClient tossRestClient) {
    this.tossRestClient = tossRestClient;
  }

  @Override
  public PaymentResult confirm(PaymentConfirmation confirmation) {
    var request = new ConfirmRequest(
        confirmation.paymentKey(), confirmation.orderId(), confirmation.amount());
    var response = tossRestClient.post()
        .uri("/v1/payments/confirm")
        .contentType(MediaType.APPLICATION_JSON)
            .header("Idempotency-Key", confirmation.orderId())
        .body(request)
        .retrieve()
        .body(TossPaymentResponse.class);
      assert response != null;
      return new PaymentResult(
        response.paymentKey(),
        response.orderId(),
        PaymentStatus.from(response.status()),
        response.totalAmount()
    );
  }

}
