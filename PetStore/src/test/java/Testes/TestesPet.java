package Testes;

import Base.TestBase;
import JsonObjects.Category;
import JsonObjects.Pet;
import JsonObjects.Tag;
import Utils.Utils;
import com.aventstack.extentreports.Status;
import org.testng.annotations.Test;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

import static Utils.Constants.*;
import static Utils.ExtentReportsUtils.TEST;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

/**
 * Endpoints de pet ainda não cobertos: atualização por form data, upload de imagem
 * e busca por tags. Cada teste cria o próprio pet e apaga no fim.
 */
public class TestesPet extends TestBase {

    private static final String JSON = "application/json";

    @Test
    public void AtualizarPetComFormData() {
        int petId = Utils.getRandomNumber(6);
        Pet pet = novoPet(petId, "Nome original", StatusAvailable);

        TEST.log(Status.INFO, "POST /pet/" + petId + " com form data");

        try {
            criarPet(pet);

            given()
                    .baseUri(UrlBase)
                    .basePath("/pet/{petId}")
                    .pathParam("petId", petId)
                    .formParam("name", "Nome via form")
                    .formParam("status", statusPending)
                    .when()
                    .post()
                    .then()
                    .statusCode(statusCode200);

            given()
                    .baseUri(UrlBase)
                    .basePath("/pet/{petId}")
                    .pathParam("petId", petId)
                    .when()
                    .get()
                    .then()
                    .statusCode(statusCode200)
                    .body("id", equalTo(petId),
                            "name", equalTo("Nome via form"),
                            "status", equalTo(statusPending));
        } finally {
            apagarPet(petId);
        }
    }

    @Test
    public void UploadDeImagemDoPet() throws Exception {
        int petId = Utils.getRandomNumber(6);
        Pet pet = novoPet(petId, "Pet com foto", StatusAvailable);
        File arquivo = File.createTempFile("pet-", ".png");
        Files.write(arquivo.toPath(), "conteudo da imagem".getBytes(StandardCharsets.UTF_8));

        TEST.log(Status.INFO, "POST /pet/" + petId + "/uploadImage");

        try {
            criarPet(pet);

            given()
                    .baseUri(UrlBase)
                    .basePath("/pet/{petId}/uploadImage")
                    .pathParam("petId", petId)
                    .multiPart("additionalMetadata", "teste")
                    .multiPart("file", arquivo)
                    .when()
                    .post()
                    .then()
                    .statusCode(statusCode200)
                    .body("message", containsString("File uploaded"));
        } finally {
            apagarPet(petId);
            arquivo.delete();
        }
    }

    @Test
    public void BuscarPetsPorTags() {
        TEST.log(Status.INFO, "GET /pet/findByTags");

        given()
                .baseUri(UrlBase)
                .basePath("/pet/findByTags")
                .queryParam("tags", "tag1")
                .when()
                .get()
                .then()
                .statusCode(statusCode200);
    }

    private Pet novoPet(int petId, String nome, String status) {
        return new Pet(petId,
                new Category(Utils.getRandomNumber(5), "felino"),
                nome,
                new String[]{"http://fotosdegato.com.br/foto1.png"},
                new Tag[]{new Tag(Utils.getRandomNumber(5), "persa")},
                status);
    }

    private void criarPet(Pet pet) {
        given()
                .baseUri(UrlBase)
                .basePath("/pet")
                .header("content-type", JSON)
                .body(pet)
                .when()
                .post()
                .then()
                .statusCode(statusCode200);
    }

    /** Apaga o pet. O PetStore responde 404 quando ele já não existe. */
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
