package Testes;

import Base.TestBase;
import JsonObjects.User;
import Utils.Utils;
import com.aventstack.extentreports.Status;
import org.testng.annotations.Test;

import static Utils.Constants.*;
import static Utils.ExtentReportsUtils.TEST;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

/**
 * Endpoints de usuário do PetStore: POST, GET, PUT, DELETE, login e logout.
 * Cada teste cria o próprio usuário e apaga no fim.
 */
public class TestesUsuario extends TestBase {

    private static final String JSON = "application/json";

    @Test
    public void CriarEBuscarUsuario() {
        String username = novoUsername();
        User user = new User(Utils.getRandomNumber(5), username, "Bruno", "Andrade",
                "bruno@teste.com", "senha123", "37999999999", 1);

        TEST.log(Status.INFO, "POST /user e GET /user/" + username);

        try {
            given()
                    .baseUri(UrlBase)
                    .basePath("/user")
                    .header("content-type", JSON)
                    .body(user)
                    .when()
                    .post()
                    .then()
                    .statusCode(statusCode200);

            given()
                    .baseUri(UrlBase)
                    .basePath("/user/{username}")
                    .pathParam("username", username)
                    .when()
                    .get()
                    .then()
                    .statusCode(statusCode200)
                    .body("username", equalTo(username),
                            "firstName", equalTo("Bruno"),
                            "lastName", equalTo("Andrade"),
                            "email", equalTo("bruno@teste.com"));
        } finally {
            apagarUsuario(username);
        }
    }

    @Test
    public void AtualizarUsuario() {
        String username = novoUsername();
        User user = new User(Utils.getRandomNumber(5), username, "Bruno", "Andrade",
                "bruno@teste.com", "senha123", "37999999999", 1);
        User atualizado = new User(user.getId(), username, "Bruno", "Silva",
                "bruno.silva@teste.com", "senha456", "37988888888", 0);

        TEST.log(Status.INFO, "PUT /user/" + username);

        try {
            given()
                    .baseUri(UrlBase)
                    .basePath("/user")
                    .header("content-type", JSON)
                    .body(user)
                    .when()
                    .post()
                    .then()
                    .statusCode(statusCode200);

            given()
                    .baseUri(UrlBase)
                    .basePath("/user/{username}")
                    .pathParam("username", username)
                    .header("content-type", JSON)
                    .body(atualizado)
                    .when()
                    .put()
                    .then()
                    .statusCode(statusCode200);

            given()
                    .baseUri(UrlBase)
                    .basePath("/user/{username}")
                    .pathParam("username", username)
                    .when()
                    .get()
                    .then()
                    .statusCode(statusCode200)
                    .body("lastName", equalTo("Silva"),
                            "email", equalTo("bruno.silva@teste.com"),
                            "phone", equalTo("37988888888"),
                            "userStatus", equalTo(0));
        } finally {
            apagarUsuario(username);
        }
    }

    @Test
    public void LoginELogout() {
        String username = novoUsername();
        User user = new User(Utils.getRandomNumber(5), username, "Bruno", "Andrade",
                "bruno@teste.com", "senha123", "37999999999", 1);

        TEST.log(Status.INFO, "GET /user/login e GET /user/logout");

        try {
            given()
                    .baseUri(UrlBase)
                    .basePath("/user")
                    .header("content-type", JSON)
                    .body(user)
                    .when()
                    .post()
                    .then()
                    .statusCode(statusCode200);

            given()
                    .baseUri(UrlBase)
                    .basePath("/user/login")
                    .queryParam("username", username)
                    .queryParam("password", "senha123")
                    .when()
                    .get()
                    .then()
                    .statusCode(statusCode200)
                    .body(not(emptyString()));

            given()
                    .baseUri(UrlBase)
                    .basePath("/user/logout")
                    .when()
                    .get()
                    .then()
                    .statusCode(statusCode200);
        } finally {
            apagarUsuario(username);
        }
    }

    @Test
    public void ApagarUsuario() {
        String username = novoUsername();
        User user = new User(Utils.getRandomNumber(5), username, "Bruno", "Andrade",
                "bruno@teste.com", "senha123", "37999999999", 1);

        TEST.log(Status.INFO, "DELETE /user/" + username);

        given()
                .baseUri(UrlBase)
                .basePath("/user")
                .header("content-type", JSON)
                .body(user)
                .when()
                .post()
                .then()
                .statusCode(statusCode200);

        given()
                .baseUri(UrlBase)
                .basePath("/user/{username}")
                .pathParam("username", username)
                .when()
                .delete()
                .then()
                .statusCode(statusCode200);

        given()
                .baseUri(UrlBase)
                .basePath("/user/{username}")
                .pathParam("username", username)
                .when()
                .get()
                .then()
                .statusCode(statusCode404);
    }

    private String novoUsername() {
        return "bruno_teste_" + Utils.getRandomNumber(6);
    }

    /** Apaga o usuário. O PetStore responde 404 quando ele já não existe. */
    private void apagarUsuario(String username) {
        given()
                .baseUri(UrlBase)
                .basePath("/user/{username}")
                .pathParam("username", username)
                .when()
                .delete()
                .then()
                .statusCode(anyOf(is(statusCode200), is(statusCode404)));
    }
}
