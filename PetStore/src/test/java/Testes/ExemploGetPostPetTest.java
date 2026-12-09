package Testes;

import Base.TestBase;
import JsonObjects.Category;
import JsonObjects.Pet;
import JsonObjects.Tag;
import com.aventstack.extentreports.Status;
import io.restassured.RestAssured;
import io.restassured.specification.RequestSpecification;
import org.apache.http.params.CoreConnectionPNames;
import org.testng.annotations.Test;

import static Utils.Constants.*;
import static Utils.ExtentReportsUtils.TEST;
import static io.restassured.RestAssured.given;
import static io.restassured.config.HttpClientConfig.httpClientConfig;
import static org.hamcrest.Matchers.equalTo;

/**
 * Fluxo completo com REST Assured 4.3.0:
 * POST cria o pet, extrai o id da resposta, GET consulta o pet pelo id extraído
 * e DELETE apaga o pet no fim, para o sandbox não acumular lixo.
 */
public class ExemploGetPostPetTest extends TestBase {

    // Id fixo: o teste é reproduzível e o POST sobrescreve o pet de uma execução anterior.
    private static final int PET_ID = 99997;
    private static final int TIMEOUT_MS = 10000;

    @Test
    public void CadastrarPetDepoisConsultarPeloIdExtraido() {
        String categoryName = "felino";
        String petName = "Rex Exemplo";
        String photoUrl = "http://fotosdegato.com.br/foto1.png";
        String tagName = "persa";

        Pet pet = new Pet(PET_ID,
                new Category(77777, categoryName),
                petName,
                new String[]{photoUrl},
                new Tag[]{new Tag(77777, tagName)},
                StatusAvailable);

        TEST.log(Status.INFO, "POST /pet com o id " + PET_ID);

        int idCriado = 0;

        try {
            // 1) POST: cria o pet, valida status e corpo, e extrai o id para o próximo request.
            idCriado = comTimeout()
                    .baseUri(UrlBase)
                    .basePath("/pet")
                    .header("content-type", "application/json")
                    .body(pet)
                    .when()
                    .post()
                    .then()
                    .statusCode(statusCode200)
                    .body("id", equalTo(PET_ID),
                            "name", equalTo(petName),
                            "photoUrls[0]", equalTo(photoUrl),
                            "tags[0].name", equalTo(tagName),
                            "status", equalTo(StatusAvailable))
                    .extract().path("id");

            // 2) GET: usa o id extraído e valida status e corpo.
            comTimeout()
                    .baseUri(UrlBase)
                    .basePath("/pet/{petId}")
                    .pathParam("petId", idCriado)
                    .when()
                    .get()
                    .then()
                    .statusCode(statusCode200)
                    .body("id", equalTo(idCriado),
                            "name", equalTo(petName),
                            "category.name", equalTo(categoryName),
                            "status", equalTo(StatusAvailable));
        } finally {
            // 3) DELETE: apaga o pet criado, mesmo se o GET falhar.
            if (idCriado != 0) {
                comTimeout()
                        .baseUri(UrlBase)
                        .basePath("/pet/{petId}")
                        .pathParam("petId", idCriado)
                        .when()
                        .delete()
                        .then()
                        .statusCode(statusCode200);
            }
        }
    }

    /** Request com timeout de conexão e de leitura, para o sandbox lento não travar a suíte. */
    private RequestSpecification comTimeout() {
        return given().config(RestAssured.config().httpClient(httpClientConfig()
                .setParam(CoreConnectionPNames.CONNECTION_TIMEOUT, TIMEOUT_MS)
                .setParam(CoreConnectionPNames.SO_TIMEOUT, TIMEOUT_MS)));
    }
}
