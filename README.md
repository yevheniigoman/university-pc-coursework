# Пошукова система

## Зміст
- [OpenAPI Specification](#openapi-specification)
- [Веб інтерфейс](#веб-інтерфейс)
- [Інструкція із запуску в Docker](#інструкція-із-запуску-в-docker)

## OpenAPI Specification
OpenAPI Specification можна переглянути у файлі [docs/openapi.yml](docs/openapi.yml)

## Веб інтерфейс
### Вигляд до індексаціїї
![До індексаціїї](docs/webui-before-indexing.png)

### Вигляд після індексаціїї
![Після індексації](docs/webui-after-indexing.png)

### Вигляд результатів пошуку
![Результати пошуку](docs/webui-search.png)

## Інструкція із запуску в Docker
1. Склонуйте репозиторій:
```
git clone https://github.com/yevheniigoman/university-pc-coursework
```

2. Підготуйте датасет для індексації. Завантажити датасет можна за посиланням [https://zenodo.org/records/3360392](https://zenodo.org/records/3360392). Покладіть документи для індексації у директорію ```./searchsystem/data/D1GB```. Документи для індексації повинні мати розширення ```.txt```.

3. Виконайте команду для запуску бекенду та фронтенду:
```
docker compose up
```