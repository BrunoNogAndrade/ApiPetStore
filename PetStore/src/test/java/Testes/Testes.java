package Testes;

import Base.TestBase;
import JsonObjects.Category;
import JsonObjects.Order;
import JsonObjects.Pet;
import JsonObjects.Tag;
import Utils.Utils;
import com.aventstack.extentreports.Status;
import io.restassured.response.Response;
import org.testng.annotations.Test;

import static Utils.Constants.*;
import static Utils.ExtentReportsUtils.TEST;
import static io.restassured.RestAssured.given;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class Testes extends TestBase {

    private static final String JSON = "application/json";

    @Test
    public void CadastrarNovoPedidoDePetComSucesso() {
        int orderId = Utils.getRandomNumber(6);
        int petId = Utils.getRandomNumber(6);
        int quantity = 1;
        String shipDate = Utils.getNowDate("yyyy-MM-dd");
        boolean complete = true;
        Order order = new Order(orderId, petId, quantity, shipDate, StatusPlaced, complete);

        TEST.log(Status.INFO, "POST /store/order com o id " + orderId);

        try {
            given()
                    .baseUri(UrlBase)
                    .basePath("/store/order")
                    .header("content-type", JSON)
                    .body(order)
                    .when()
                    .post()
                    .then()
                    .statusCode(statusCode200)
                    .body("id", equalTo(orderId),
                            "petId", equalTo(petId),
                            "quantity", equalTo(quantity),
                            "shipDate", containsString(shipDate),
                            "status", equalTo(StatusPlaced),
                            "complete", equalTo(complete));
        } finally {
            apagarPedido(orderId);
        }
    }

    @Test
    public void CadastrarNovoPedidoDePetComSucesso2() {
        int orderId = Utils.getRandomNumber(6);
        int petId = Utils.getRandomNumber(6);
        String shipDate = Utils.getNowDate("yyyy-MM-dd");
        String body = "{\n" +
                "  \"id\": " + orderId + ",\n" +
                "  \"petId\": " + petId + ",\n" +
                "  \"quantity\": 2,\n" +
                "  \"shipDate\": \"" + shipDate + "T11:44:18.601Z\",\n" +
                "  \"status\": \"placed\",\n" +
                "  \"complete\": true\n" +
                "}";

        TEST.log(Status.INFO, "POST /store/order com body String e o id " + orderId);

        try {
            Response response = given()
                    .baseUri(UrlBase)
                    .header("Content-type", JSON)
                    .and()
                    .body(body)
                    .when()
                    .post("/store/order")
                    .then()
                    .statusCode(statusCode200)
                    .extract().response();

            assertThat(response.jsonPath().getString("id"), equalTo(String.valueOf(orderId)));
            assertThat(response.jsonPath().getString("petId"), equalTo(String.valueOf(petId)));
            assertThat(response.jsonPath().getString("quantity"), equalTo("2"));
            assertThat(response.jsonPath().getString("shipDate"), containsString(shipDate));
            assertThat(response.jsonPath().getString("status"), equalTo(StatusPlaced));
            assertThat(response.jsonPath().getString("complete"), equalTo("true"));
        } finally {
            apagarPedido(orderId);
        }
    }

    @Test
    public void PesquisarPorPetInexistente() {
        int petId = Utils.getRandomNumber(6);

        // Garante que o pet não existe, mesmo que uma execução anterior tenha deixado lixo.
        apagarPet(petId);

        TEST.log(Status.INFO, "GET /pet/" + petId + " esperando 404");

        given()
                .baseUri(UrlBase)
                .basePath("/pet/{petId}")
                .pathParam("petId", petId)
                .when()
                .get()
                .then()
                .statusCode(statusCode404)
                .body("type", equalTo(TypeErrorEsperado),
                        "message", equalTo(MenssagemPetNotFoundEsperada));
    }

    @Test
    public void AtualizarDadosDeUmPetExistente() {
        int petId = Utils.getRandomNumber(6);
        int categoryId = Utils.getRandomNumber(5);
        String categoryName = "felino atualizado";
        String name = "Teló atualizado";
        String photoURL = "https://blog-static.petlove.com.br/wp-content/uploads/2019/06/shutterstock_632318627.jpg";
        int tagId = Utils.getRandomNumber(5);
        String tagName = "persa atualizado";

        Pet petOriginal = new Pet(petId,
                new Category(Utils.getRandomNumber(5), "felino"),
                "Teló",
                new String[]{photoURL},
                new Tag[]{new Tag(Utils.getRandomNumber(5), "persa")},
                StatusAvailable);

        Pet petAtualizado = new Pet(petId,
                new Category(categoryId, categoryName),
                name,
                new String[]{photoURL},
                new Tag[]{new Tag(tagId, tagName)},
                statusPending);

        TEST.log(Status.INFO, "PUT /pet com o id " + petId);

        try {
            // Cria o pet antes de atualizar, para o teste não depender de dado de outra execução.
            given()
                    .baseUri(UrlBase)
                    .basePath("/pet")
                    .header("content-type", JSON)
                    .body(petOriginal)
                    .when()
                    .post()
                    .then()
                    .statusCode(statusCode200);

            given()
                    .baseUri(UrlBase)
                    .basePath("/pet")
                    .header("content-type", JSON)
                    .body(petAtualizado)
                    .when()
                    .put()
                    .then()
                    .statusCode(statusCode200)
                    .body("id", equalTo(petId),
                            "category.id", equalTo(categoryId),
                            "category.name", equalTo(categoryName),
                            "name", equalTo(name),
                            "photoUrls", hasSize(1),
                            "photoUrls[0]", equalTo(photoURL),
                            "tags", hasSize(1),
                            "tags[0].id", equalTo(tagId),
                            "tags[0].name", equalTo(tagName),
                            "status", equalTo(statusPending));
        } finally {
            apagarPet(petId);
        }
    }

    @Test
    public void PesquisarPorPetsComStatusPending() {
        int petId = Utils.getRandomNumber(6);

        Pet pet = new Pet(petId,
                new Category(Utils.getRandomNumber(5), "felino"),
                "Pet pending",
                new String[]{"http://fotosdegato.com.br/pending.png"},
                new Tag[]{new Tag(Utils.getRandomNumber(5), "persa")},
                statusPending);

        TEST.log(Status.INFO, "GET /pet/findByStatus?status=" + statusPending);

        try {
            // Cria um pet pending, para a busca ter pelo menos um resultado.
            given()
                    .baseUri(UrlBase)
                    .basePath("/pet")
                    .header("content-type", JSON)
                    .body(pet)
                    .when()
                    .post()
                    .then()
                    .statusCode(statusCode200);

            given()
                    .baseUri(UrlBase)
                    .basePath("/pet/findByStatus")
                    .queryParam("status", statusPending)
                    .when()
                    .get()
                    .then()
                    .statusCode(statusCode200)
                    .body("status", everyItem(equalToIgnoringCase(statusPending)));
        } finally {
            apagarPet(petId);
        }
    }

    @Test
    public void CadastrarNovoPetComSucesso() {
        int petId = Utils.getRandomNumber(6);
        int categoryId = Utils.getRandomNumber(5);
        String categoryName = "felino";
        String petName = "Shepherd";
        String photoUrl1 = "http://fotosdegato.com.br/foto1.png";
        String photoUrl2 = "http://fotosdegato.com.br/foto2.png";
        int tagId1 = Utils.getRandomNumber(5);
        int tagId2 = Utils.getRandomNumber(5);
        String tagName1 = "Sem raça definida";
        String tagName2 = "Amarelo";

        Pet pet = new Pet(petId,
                new Category(categoryId, categoryName),
                petName,
                new String[]{photoUrl1, photoUrl2},
                new Tag[]{new Tag(tagId1, tagName1), new Tag(tagId2, tagName2)},
                StatusAvailable);

        TEST.log(Status.INFO, "POST /pet com o id " + petId);

        try {
            given()
                    .baseUri(UrlBase)
                    .basePath("/pet")
                    .header("content-type", JSON)
                    .body(pet)
                    .when()
                    .post()
                    .then()
                    .statusCode(statusCode200)
                    .header("content-type", equalToIgnoringCase("Application/json"))
                    .body("id", equalTo(petId),
                            "category.id", equalTo(categoryId),
                            "category.name", equalTo(categoryName),
                            "name", equalTo(petName),
                            "photoUrls[0]", equalTo(photoUrl1),
                            "photoUrls[1]", equalTo(photoUrl2),
                            "tags[0].id", equalTo(tagId1),
                            "tags[0].name", equalTo(tagName1),
                            "tags[1].id", equalTo(tagId2),
                            "tags[1].name", equalTo(tagName2),
                            "status", equalTo(StatusAvailable));
        } finally {
            apagarPet(petId);
        }
    }

    /** Apaga o pedido. O PetStore responde 404 quando o pedido já não existe. */
    private void apagarPedido(int orderId) {
        given()
                .baseUri(UrlBase)
                .basePath("/store/order/{orderId}")
                .pathParam("orderId", orderId)
                .when()
                .delete()
                .then()
                .statusCode(anyOf(is(statusCode200), is(statusCode404)));
    }

    /** Apaga o pet. O PetStore responde 404 quando o pet já não existe. */
    private void apagarPet(int petId) {
        given()
                .baseUri(UrlBase)
                .basePath("/pet/{petId}")
                .pathParam("petId", petId)
                .when()
                .delete()
                .then()
                .statusCode(anyOf(is(statusCode200), is(statusCode404)));
    }
}
