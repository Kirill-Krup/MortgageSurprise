---
tags:
  - api
  - use-case
  - age-rules
  - rest
base_url: /api/v1/rules/age-rules
controller: AgeRuleController
---

# API Use Cases: Age Rules

Базовый путь контроллера: `/api/v1/rules/age-rules`
Фасад бизнес-логики: `AgeRuleFacade`

---

## UC-1: Rules Set Aquirement (Получение списка возрастных правил)

> [!info] Метаданные эндпоинта
> - **Method:** `GET`
> - **Endpoint:** `/api/v1/rules/age-rules`
> - **Controller Method:** `findAll()`
> - **Facade Method:** `ageRuleFacade.findAll()`

### Описание
Получение полного набора (множества) всех настроенных возрастных правил в системе.

### Параметры запроса
Отсутствуют.

### Ответы (Responses)
- **`200 OK`**: Успешное получение данных.
  - **Body:** `Set<AgeRuleSet>` (JSON-массив уникальных объектов `AgeRuleSet`).

```json
[
    {
      "id": 1,
      "minAge": 18,
      "maxAge": 65,
      "description": "Стандартный возрастной диапазон"
    }
]
```
