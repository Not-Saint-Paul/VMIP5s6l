# Документация проекта

Неверов Никита и Станковский Павел.

| Документ | Содержимое |
| --- | --- |
| [SolidAnalysis.md](SolidAnalysis.md) | Исходный анализ проекта по SOLID |
| [refactoringPlan.md](refactoringPlan.md) | План, подготовленный во второй лабораторной |
| [cleanArchitecture.md](cleanArchitecture.md) | Целевая архитектура из плана |
| [sonarcloudIntegration.md](sonarcloudIntegration.md) | Актуальный порядок подключения SonarCloud |
| [refactoringResult.md](refactoringResult.md) | Что сделано в лабораторной №4 и как оформить pull request |

## Сборка и запуск

Из корня проекта запустите следующие команды. Покрытие записывается в `out/coverage/jacoco.xml`.

```bash
bash scripts/coverage.sh
bash scripts/init-db.sh
bash scripts/run.sh --help
```
