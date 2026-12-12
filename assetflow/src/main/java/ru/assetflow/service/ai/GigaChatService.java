package ru.assetflow.service.ai;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import ru.assetflow.dto.ai.AssetImageAnalysisResponse;
import ru.assetflow.dto.ai.GigaChatMessage;
import ru.assetflow.dto.ai.GigaChatRequest;
import ru.assetflow.dto.ai.GigaChatResponse;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.core.JacksonException;


import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class GigaChatService {
    private final GigaChatTokenProvider tokenProvider;
    private final RestClient.Builder restClientBuilder;
    private final ObjectMapper objectMapper;

    private static final String CHAT_URL =
            "https://api.giga.chat/v1/chat/completions";

    public String sendMessage(String message) {

        String token = tokenProvider.getAccessToken();
        // Формируется запрос
        GigaChatRequest request = new GigaChatRequest(
                "GigaChat-2-Pro",
                List.of(
                        new GigaChatMessage("user", message)
                )
        );

        // Отправка запроса и получение ответа
        GigaChatResponse response = restClientBuilder.build()
                .post()
                .uri(CHAT_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .header(
                        HttpHeaders.AUTHORIZATION,
                        "Bearer " + token
                )
                .body(request)
                .retrieve()
                .body(GigaChatResponse.class);

        // Проверка ответа
        if (response == null
                || response.choices() == null
                || response.choices().isEmpty()
                || response.choices().get(0).message() == null) {
            throw new IllegalStateException(
                    "GigaChat вернул пустой ответ"
            );
        }

        // Извлечение текста ответа
        String answer = response.choices()
                .get(0)
                .message()
                .content();

        log.info("Получен ответ от GigaChat");

        return answer;
    }

    public AssetImageAnalysisResponse analyzeImage(String fileId) {

        // Проверяем идентификатор файла
        if (fileId == null || fileId.isBlank()) {
            throw new IllegalArgumentException(
                    "Не указан идентификатор изображения"
            );
        }

        // Получение действующий токен
        String token = tokenProvider.getAccessToken();

        // Инструкция для GigaChat
        String prompt = """
                       Ты — специалист по распознаванию технической информации
                               с заводских табличек промышленного оборудования,
                               а также помощник бухгалтера по классификации основных средств
                               для российского учёта.
                
                               Проанализируй приложенную фотографию заводской таблички
                               основного средства для системы бухгалтерского учёта AssetFlow.
                
                               Извлеки следующие сведения:
                
                               1. manufacturer — производитель оборудования.
                               2. model — модель или тип оборудования.
                               3. serialNumber — заводской серийный номер.
                               4. passportNumber — номер технического паспорта,
                                  если он явно указан на табличке.
                               5. passportDate — дата технического паспорта,
                                  если она явно указана на табличке.
                               6. technicalDescription — технические характеристики
                                  оборудования.
                
                               Для technicalDescription включи все читаемые параметры,
                               например:
                               - мощность;
                               - напряжение;
                               - силу тока;
                               - частоту;
                               - скорость вращения;
                               - количество фаз;
                               - степень защиты;
                               - другие технические обозначения.
                
                               Дополнительно определи:
                
                               7. okofCode — предполагаемый код ОКОФ по Приказу от 28.09.2026 № 1191-ст.
                                  — утверждает Изменение 31/2026 ОКОФ,
                                  введено в действие с 1 ноября 2026 года (с правом досрочного применения).
                               8. taxDepreciationGroup — предполагаемая амортизационная
                                  группа по Классификации основных средств,
                                  утверждённой Постановлением Правительства РФ № 1.
                               9. Первоначальную стоимость объекта. Бери без ндс.
                               10. дату  приобретения если она есть. т.е. дата накладной в формате yyyy-MM-d. 
                               Правила распознавания:
                               11.accountingUsefulLifeMonths — предполагаемый срок полезного
                                использования оборудования в месяцах.
                
                   Определяй срок только при наличии достаточных оснований
                   по технической документации или явно указанным сведениям.
                   Если срок не указан и его нельзя достоверно определить,
                   верни null.
                               - Не придумывай отсутствующие сведения.
                               - Не придумывай производителя.
                               - Не делай предположений о технических характеристиках,
                                 которых нет на фотографии или документе.
                               - Если значение отсутствует или неразборчиво,
                                 верни null.
                               - Сохраняй оригинальные числовые значения,
                                 обозначения и единицы измерения.
                               - Не путай модель с серийным номером.
                               - Не путай заводской номер с номером паспорта.
                               - Даты паспорта возвращай в формате yyyy-MM-dd.
                               - Если дату невозможно достоверно определить,
                                 верни null.
                
                               Правила классификации:
                
                               - При выборе ОКОФ учитывай назначение и функциональность
                                 оборудования, а также его технические характеристики.
                               - Не выбирай код только по производителю или модели.
                               - Для определения амортизационной группы используй
                                 действующую Классификацию основных средств,
                                 утверждённую Постановлением Правительства РФ от 01.01.2002 № 1.
                               - Не назначай амортизационную группу без достаточных оснований.
                               - Если невозможно определить код ОКОФ или группу,
                                 верни null для соответствующего поля.
                               - Не выдавай предположение за подтверждённую
                                 нормативную классификацию.
                
                               Не определяй:
                               - инвентарный номер;                                                                                  
                               - дату ввода в эксплуатацию;
                               
                
                               Верни результат строго в формате JSON.
                               Не добавляй Markdown, пояснения и текст вне JSON.
                
                               Правила формата JSON:
                
                               - technicalDescription должен быть строкой (String),
                                 а не JSON-объектом. Перечисляй характеристики
                                 в одной строке, разделяя их точкой с запятой.
                               - taxDepreciationGroup должен быть числом (Integer),
                                 без кавычек.
                               - Если значение отсутствует, возвращай null.
                               -accountingUsefulLifeMonths должен быть числом (Integer),
                                 без кавычек.
                               Структура ответа:
                
                               {
                                 "manufacturer": null,
                                 "model": null,
                                 "serialNumber": null,
                                 "passportNumber": null,
                                 "passportDate": null,
                                 "technicalDescription": null,
                                 "okofCode": null,
                                 "taxDepreciationGroup": null,
                                 "initialCost": null,
                                 "acquisitionDate":null,
                                 "accountingUsefulLifeMonths": null
                                 
                               }
                """;

        // Формирование сообщения с идентификатором изображения
        GigaChatMessage message = new GigaChatMessage(
                "user",
                prompt,
                List.of(fileId)
        );

        GigaChatRequest request = new GigaChatRequest(
                "GigaChat-2-Pro",
                List.of(message)
        );

        GigaChatResponse response = restClientBuilder.build()
                .post()
                .uri(CHAT_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .header(
                        HttpHeaders.AUTHORIZATION,
                        "Bearer " + token
                )
                .body(request)
                .retrieve()
                .body(GigaChatResponse.class);

        // Проверяем ответ
        if (response == null
                || response.choices() == null
                || response.choices().isEmpty()
                || response.choices().get(0).message() == null) {
            throw new IllegalStateException(
                    "GigaChat не смог распознать изображение"
            );
        }

        String answer = response.choices()
                .get(0)
                .message()
                .content();

        try {
            AssetImageAnalysisResponse result = objectMapper.readValue(
                    answer,
                    AssetImageAnalysisResponse.class
            );

            log.info("Получен результат распознавания изображения");

            return result;

        } catch (JacksonException e) {
            throw new IllegalStateException(
                    "Не удалось преобразовать ответ GigaChat в DTO",
                    e
            );
        }
    }
}
