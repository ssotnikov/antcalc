# AntCalc · Изменения после 2.15.3 / Changes since 2.15.3

## Русский

### 2.19.0

- В разделе «Инструменты» появилась таблица длин антенн для девяти диапазонов от 160 м до 70 см. Нажмите на диапазон, чтобы сравнить длину штыря, полную длину двух типов диполей и длину каждого плеча Inverted V с углом 90°.

### 2.18.3

- На экране «Расчет размеров» убрали кнопку «Развернуть» под схемой антенны. Схема и размеры по-прежнему видны в карточке результата.

### 2.18.2

- Справочник антенн открывается быстрее. Приложение загружает карточки по мере прокрутки и пропускает поиск по названиям и синонимам при пустом запросе.
- Исправили мерцание верхней панели при переключении темы. Обновили цвета поля поиска, диалогов, графиков и руководства в обеих темах.
- При масштабировании Яги — Уда выбранный элемент отмечен тонкой линией слева в таблицах и выделен тем же цветом на схеме. Исправили выбор элемента при удалении директора.

### 2.18.1

Исправили отображение экрана «Масштабирование Яги — Уда».

- При переходе на вкладку «Геометрия» начало раздела остается видимым даже с двумя элементами антенны.
- Статус проверки NEC отображается один раз под вкладками.
- Заголовки и значения в таблице выровнены по столбцам. Незаполненные ячейки отмечены прочерками.

### 2.18.0

- В «Расчете размеров» можно быстро выбрать частоту и коэффициент укорочения, сравнить штырь и диполь на схеме и проверить другую частоту на графике до применения.
- Из результата можно сразу перейти к подстройке выбранной антенны. Целевая частота общая для двух экранов. Для штыря и диполя отдельно сохраняются длина и резонанс.
- Введите частоту вручную или выберите ее на трассе S1P по переходу реактивности через ноль, минимуму КСВ или конкретной точке. Минимум КСВ может отличаться от резонанса.
- Подстройка показывает длину до и после изменения и поправку для каждого плеча диполя. Можно записать до 20 замеров за сеанс для каждой антенны. Для предварительной оценки доступна расчетная длина.
- Фон схемы RC-цепи теперь соответствует светлой и темной темам приложения.

### 2.17.0

- На экране RC-цепи появилась схема заряда и разряда в цепи постоянного тока. Запустите демонстрацию или выберите момент на графике, чтобы увидеть напряжение, ток, мощность на резисторе и энергию конденсатора.
- В конвертере можно выбрать категорию и типовое значение, а затем нажать на нужный результат, чтобы показать его крупно.
- В автомобильной карточке можно сравнить свои замеры на 145 и 430 МГц, попробовать пример и вернуться к своим значениям. Для данных NIJ на 150 и 460 МГц добавили таблицу по секторам и выбор видимых кривых.
- На графике КСВ можно перемещать порог и увеличивать найденную полосу. Введите границы нужного диапазона, чтобы проверить перекрытие и запас по частоте.
- В масштабировании Яги — Уда появились переходы между разделами, редактор элементов и сравнение геометрии. Графики КСВ, Смита и направленности OpenNEC используют общий выбор частоты.

### 2.16.3

- В калькуляторе RC-цепи переработаны поля и выбор единиц, пояснения ошибок, график и таблица характерных точек. Результаты легче читать на узком экране.
- В импорте S1P проще найти действия с замерами и перейти к расчету полосы по КСВ. На экране полосы виднее итог и состояние без найденных диапазонов.
- В инструментах Яги — Уда уточнено, почему режимы пересчета или проверка NEC могут быть недоступны. Уточнены также подсказки конвертера и сообщения о недостающих замерах в автомобильной карточке.
- Веб-справочник использует фирменную иконку при добавлении ярлыка через Safari на iPhone.

### 2.16.2

- В автомобильной карточке можно сравнить два места крепления по диаграммам NIJ на 150 и 460 МГц. Для 460 МГц доступны замеры с маяками и сиреной и без них.
- Для 145 и 430 МГц используется вкладка «Мои замеры». Значения сохраняются при переключении вкладок.
- Выбор места на схеме синхронизирован со списком креплений. Результат сравнения появляется после ввода необходимых замеров.

### 2.16.1

- На вкладке Larsen в автомобильном инструменте появились памятки по выбору крепления и установке антенны на неметаллическую крышу.
- Из инструмента можно открыть в справочнике сравнение диаграмм четвертьволнового штыря и коллинеарной антенны.
- В RC-цепи результаты и время, выбранное на графике, отображаются максимум с тремя знаками после запятой.

### 2.16.0

- **Потери в фидере при рассогласовании.** Оценка потерь и мощности на нагрузке с учетом отражения сигнала.
- **Яги — Уда и OpenNEC.** Пояснения рядом с входным импедансом, КСВ, усилением и отношением вперед/назад. Для прямого диполя добавлены графики R, X и КСВ по частоте и сравнение двух сеток сегментации.
- **Границы расчетов.** Уточнены допущения для Моксона, диполя, J-антенны и HB9CV. Для HB9CV добавлена опубликованная конструкция на 2 м.
- **Измерения S1P, журнал и диаграмма Смита.** В результатах и сравнении видны опорное сопротивление, плоскость отсчета и условия измерения.
- **RC-цепь.** Расчет напряжения и времени при заряде и разряде конденсатора. Есть график и постоянная времени.
- **Размещение автомобильной антенны.** Сравнение 11 способов крепления на 800 МГц по каталогу Larsen и расчет по собственным замерам на 145 и 430 МГц.

## English

### 2.19.0

- Open the antenna length table in Tools to compare nine bands from 160 m to 70 cm. Tap a band to see the quarter-wave vertical, both dipoles end to end and the length of each leg of a 90° inverted V.

### 2.18.3

- Removed the Expand button below the antenna diagram on the sizing screen. The diagram and dimensions remain visible in the results card.

### 2.18.2

- The antenna handbook opens faster. Cards load as you scroll, and an empty search skips title and alias lookups.
- Fixed the top bar flicker when switching themes. Updated the colors of search fields, dialogs, charts and the user guide in both themes.
- In Yagi–Uda scaling, a thin line marks the selected element in both tables. The diagram highlights it in the same color. Fixed selection after removing a director.

### 2.18.1

Fixed the layout of the Yagi–Uda scaling screen.

- Selecting Geometry brings the section heading into view even with only two antenna elements.
- The NEC status appears once below the tabs.
- Table headers now align with their values. Dashes mark empty cells.

### 2.18.0

- In antenna sizing, pick a frequency and shortening factor, compare monopole and dipole dimensions on the diagram and preview a different frequency on the graph before applying it.
- Open tuning directly from the selected antenna. Both screens share a target frequency. The app remembers length and resonance separately for the monopole and dipole.
- Enter a frequency or select a reactance zero crossing, the SWR minimum or an individual sample from an S1P trace. The SWR minimum can differ from resonance.
- Compare current and predicted lengths and see the adjustment for each dipole arm. Record up to 20 measurements per antenna during a session or preview tuning with a calculated length.
- The RC schematic background now follows the light and dark app themes.

### 2.17.0

- Explore charging and discharging in a DC circuit with a live RC schematic. Play the demonstration or select a point on the curve to inspect voltage, current, resistor power and stored energy.
- Choose a conversion category and a preset, then tap a result to enlarge it.
- Compare vehicle antenna measurements at 145 and 430 MHz. Try sample readings and switch back to your own. The 150 and 460 MHz NIJ charts now offer a sector table and independent trace visibility.
- Drag the SWR threshold and zoom in on a passband. Enter the frequency range you need to check coverage and margins.
- Jump between Yagi–Uda scaling sections, edit elements and compare the two geometries. The OpenNEC SWR plot, Smith chart and radiation pattern share a frequency selector.

### 2.16.3

- Refined the RC calculator's input fields, unit selectors, validation, graph, and reference-point table for narrow screens.
- Made S1P measurement actions and the link to SWR bandwidth easier to find. The bandwidth screen makes the summary and no-band result clearer.
- Clarified when Yagi–Uda rescaling options or NEC checks are unavailable, improved converter hints, and identified missing measurements in the vehicle antenna tool.
- Added the AntCalc Home Screen icon for the web handbook in Safari on iPhone.

### 2.16.2

- Compare two vehicle antenna mounting locations using NIJ patterns at 150 and 460 MHz. The 460 MHz data is available with and without lights and siren.
- Use the My Measurements tab for 145 and 430 MHz. Values are retained while switching tabs.
- Selecting a location on the vehicle diagram updates the mounting options. Comparison results appear after the required measurements are entered.

### 2.16.1

- The Larsen tab in the vehicle antenna tool now explains mount selection and installation on a nonmetallic roof.
- The tool links to a handbook comparison of quarter-wave whip and collinear antenna radiation patterns.
- RC circuit results and times selected on the graph display up to three decimal places.

### 2.16.0

- **Feed-line loss with a mismatched load.** Estimate feed-line loss and power delivered to the load while accounting for reflections.
- **Yagi–Uda and OpenNEC.** In-place explanations for input impedance, SWR, forward gain, and front-to-back ratio. The straight dipole now has frequency plots for R, X, and SWR and a comparison of two segmentation meshes.
- **Calculator assumptions.** Clarified the Moxon, dipole, J-pole, and HB9CV sizing limits. Added a published 2 m HB9CV design.
- **S1P measurements, project journal, and Smith chart.** Results and comparisons show reference impedance, measurement plane, and measurement conditions.
- **RC circuit.** Calculate capacitor charge and discharge voltage or time, with a plot and the time constant.
- **Vehicle antenna placement.** Compare 11 mounting options at 800 MHz using the Larsen catalog, or enter your own measurements at 145 and 430 MHz.
