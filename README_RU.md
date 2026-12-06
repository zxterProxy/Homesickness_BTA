# Homesickness

[English](README.md)

Homesickness добавляет в **Better than Adventure! 8.0.1** магический мелок, статуи путника и порталы. Через портал можно попасть к именованной статуе за пределами дальности прогрузки или в другом измерении того же сохранения. Верховое животное перемещается вместе с игроком.

## Установка

Установи Babric для BTA версии **0.18.4-bta.11** или новее и положи JAR Homesickness в папку `mods`. Для сетевой игры установи одну версию мода на сервере и всех клиентах.

## Как открыть портал

1. Сделай статую из восьми каменных блоков и золотого блока в центре. Поставь её и нажми ПКМ, чтобы назвать точку. Чтобы повернуть статую, присядь и нажми ПКМ пустой рукой.
2. Сделай магический мелок из камешка и кожи. Его хватает на шесть применений. Нажми ПКМ по верхней грани блока на свободной площадке 2×2, чтобы нарисовать круг.
3. Брось в круг золотой предмет. Когда портал откроется, войди в него и выбери точку.
4. У статуи назначения откроется портал прибытия. Если спереди есть свободное место, портал появится перед статуей. Исходный портал работает ещё десять секунд после первого перехода.

Оба рецепта есть в книге BTA, а оба предмета доступны в творческом инвентаре.

## Сборка из исходников

Для Gradle нужен JDK 21 или новее, для сборки и запуска мода — JDK 17.

```powershell
.\gradlew.bat build
```

На Linux и macOS используй `./gradlew build`. Готовый JAR находится в `build/libs`. Для запуска BTA из проекта используй задачу `runClient` или `runServer`.

## Credits

This mod was made by the Ariamis team specifically for BTA.

- **zxterProxy** · [X.com](https://x.com/zxterProxy) · [Boosty](https://boosty.to/zxterproxy)
- **Givler** · [X.com](https://x.com/Givlersp) · [Boosty](https://boosty.to/givler)
- [Ariamis website](https://ariamis.cc/)
- [Ariamis Discord](https://discord.com/invite/D4xfqrb3FJ)

## Лицензия

Homesickness распространяется по [лицензии MIT](LICENSE). Для звука портала использован обработанный фрагмент *Ambience_BlackHole_00.wav* автора LittleRobotSoundFactory. [Оригинальная запись](https://freesound.org/people/LittleRobotSoundFactory/sounds/270526/) · [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/).
