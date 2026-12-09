package Testes;

import Base.TestBase;
import JsonObjects.Order;
import Utils.Utils;
import com.aventstack.extentreports.Status;
import org.testng.annotations.Test;

import static Utils.Constants.*;
import static Utils.ExtentReportsUtils.TEST;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

/**
 * Endpoints de loja ainda não cobertos: inventário e consulta de pedido por id.
 */
public class TestesLoja extends TestBase {

    private static final String JSON = "application/json";

    // A consulta de pedido por id só responde bem para ids de 1 a 10.
    private static final int ORDER_ID = 9;

    @Test
    public void ConsultarInventario() {
        TEST.log(Status.INFO, "GET /store/inventory");

        given()
                .baseUri(UrlBase)
                .basePath("/store/inventory")
                .when()
                .get()
                .then()
                .statusCode(statusCode200)
                .body("size()", greaterThan(0));
    }

    @Test
    public void BuscarPedidoPorId() {
        Order order = new Order(ORDER_ID, Utils.getRandomNumber(6), 2,
                Utils.getNowDate("yyyy-MM-dd"), StatusPlaced, true);

        TEST.log(Status.INFO, "POST /store/order e GET /store/order/" + ORDER_ID);

        try {
            given()
                    .baseUri(UrlBase)
                    .basePath("/store/order")
                    .header("content-type", JSON)
                    .body(order)
                    .when()
                    .post()
                    .then()
                    .statusCode(statusCode200);

            given()
                    .baseUri(UrlBase)
                    .basePath("/store/order/{orderId}")
                    .pathParam("orderId", ORDER_ID)
                    .when()
                    .get()
                    .then()
                    .statusCode(statusCode200)
                    .body("id", equalTo(ORDER_ID),
                            "quantity", equalTo(2),
                            "status", equalTo(StatusPlaced),
                            "complete", equalTo(true));
        } finally {
            given()
                    .baseUri(UrlBase)
                    .basePath("/store/order/{orderId}")
                    .pathParam("orderId", ORDER_ID)
                    .when()
                    .delete()
                    .then()
                    .statusCode(anyOf(is(statusCode200), is(statusCode404)));
        }
    }
}
